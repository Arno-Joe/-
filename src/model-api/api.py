import os
import torch
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from typing import List, Dict, Optional
from transformers import (
    AutoModelForCausalLM,
    AutoTokenizer,
    GenerationConfig,
    PreTrainedTokenizer,
    PreTrainedModel,
    BitsAndBytesConfig  
)

# 全局配置
# 1. 模型路径
MODEL_PATH = "models/Guan"  
# 2. 设备配置
DEVICE = "cuda" if torch.cuda.is_available() else "cpu"
# 3. guandan格式模板配置
DEFAULT_SYSTEM_PROMPT = (
    "你是专业的掼蛋棋牌复盘助手，你能够：\n"
    "1. 解答掼蛋规则相关的问题；\n"
    "2. 提供出牌建议；\n"
    "3. 复盘掼蛋对局，识别关键手并解释原因。"
)
# 模板格式字符串
TEMPLATE_SYSTEM = "<|im_start|>system\n{content}<|im_end|>\n"
TEMPLATE_USER = "<|im_start|>user\n{content}<|im_end|>\n<|im_start|>assistant\n"
TEMPLATE_ASSISTANT = "{content}<|im_end|>\n"
STOP_WORDS = ["<|im_end|>"]  # 停止词
# 4. 推理配置
GEN_CONFIG = GenerationConfig(
    temperature=0.7,
    top_p=0.9,
    max_new_tokens=1024,
    repetition_penalty=1.05,
    pad_token_id=None,
    eos_token_id=None
)
# 5. API服务配置
API_HOST = "0.0.0.0"  
API_PORT = 8081          

os.environ["PYNVML_DEPRECATION_WARNINGS"] = "0"

# 初始化FastAPI服务 
app = FastAPI(title="掼蛋复盘大模型API", version="1.0")

# 跨域配置
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 定义4bit量化配置
bnb_config = BitsAndBytesConfig(
    load_in_4bit=True,
    bnb_4bit_quant_type="nf4",
    bnb_4bit_compute_dtype=torch.bfloat16,
    bnb_4bit_use_double_quant=True
)

# 加载模型和Tokenizer
def load_model_and_tokenizer() -> (PreTrainedModel, PreTrainedTokenizer):
    """加载Qwen模型和Tokenizer（纯Transformers实现，无LLaMA Factory依赖）"""
    print(f"[INFO] 加载模型到 {DEVICE}...")
    
    # 加载Tokenizer
    tokenizer = AutoTokenizer.from_pretrained(
        MODEL_PATH,
        trust_remote_code=True, 
        padding_side="right",   
        use_fast=False          
    )
    # 补充Tokenzier默认值
    if tokenizer.pad_token is None:
        tokenizer.pad_token = tokenizer.eos_token
    if tokenizer.bos_token is None:
        tokenizer.bos_token = tokenizer.eos_token

    # 加载模型
    model = AutoModelForCausalLM.from_pretrained(
        MODEL_PATH,
        trust_remote_code=True,
        dtype=torch.bfloat16 if DEVICE == "cuda" else torch.float32, 
        device_map="auto",
        quantization_config=bnb_config if DEVICE == "cuda" else None  
    )
    model.eval() 
    print(f"[INFO] 模型加载完成！")
    return model, tokenizer

# 全局加载模型和Tokenizer
model, tokenizer = load_model_and_tokenizer()

# 手动构造Qwen格式Prompt
def build_qwen_prompt(query: str, history: List[Dict[str, str]]) -> str:
    """手动构造符合你guandan模板的Qwen格式Prompt"""
    # 1. 拼接system部分
    prompt = TEMPLATE_SYSTEM.format(content=DEFAULT_SYSTEM_PROMPT)
    
    # 2. 拼接历史对话
    for msg in history:
        if msg["role"] == "user":
            prompt += TEMPLATE_USER.format(content=msg["content"])
        elif msg["role"] == "assistant":
            prompt += TEMPLATE_ASSISTANT.format(content=msg["content"])
    
    # 3. 拼接当前用户输入
    prompt += TEMPLATE_USER.format(content=query)
    
    return prompt

# 数据模型定义
class ChatRequest(BaseModel):
    """API请求体"""
    chat_id: str              
    query: str                
    history: Optional[List[Dict[str, str]]] = [] 

class ChatResponse(BaseModel):
    """API响应体"""
    chat_id: str
    response: str               
    history: List[Dict[str, str]]  
    status: str = "success"

# 核心推理函数
def generate_response(prompt: str) -> str:
    inputs = tokenizer(
        prompt,
        return_tensors="pt",
        padding=True,
        truncation=True,
        max_length=4096
    ).to(DEVICE)
    
    with torch.no_grad():
        outputs = model.generate(
            **inputs,
            generation_config=GEN_CONFIG 
        )
    
    # 解码并截断Prompt部分
    prompt_len = len(inputs["input_ids"][0])
    response_text = tokenizer.decode(
        outputs[0][prompt_len:], 
        skip_special_tokens=False,
        clean_up_tokenization_spaces=True  
    )
    
    # 手动截断停止词
    for stop_word in STOP_WORDS:
        if stop_word in response_text:
            response_text = response_text.split(stop_word)[0].strip() 
    
    return response_text

# API接口
@app.post("/api/guandan/chat", response_model=ChatResponse)
async def guandan_chat(request: ChatRequest):
    """掼蛋大模型核心对话接口"""
    try:
        # 1. 构造Qwen格式Prompt
        prompt = build_qwen_prompt(request.query, request.history)
        
        # 2. 模型推理
        response_text = generate_response(prompt)
        
        # 3. 更新对话历史
        new_history = request.history + [
            {"role": "user", "content": request.query},
            {"role": "assistant", "content": response_text}
        ]
        
        return ChatResponse(
            chat_id=request.chat_id,
            response=response_text,
            history=new_history
        )
    
    except Exception as e:
        raise HTTPException(
            status_code=500,
            detail=f"推理失败：{str(e)}"
        )

@app.get("/api/health")
async def health_check():
    """健康检查接口"""
    return {
        "status": "healthy",
        "model_loaded": model is not None,
        "tokenizer_loaded": tokenizer is not None,
        "device": DEVICE,
        "template": "guandan (Qwen format)"
    }

# 启动服务
if __name__ == "__main__":
    import uvicorn
    print(f"[INFO] 启动掼蛋API服务：http://{API_HOST}:{API_PORT}")
    uvicorn.run(
        "__main__:app",  
        host=API_HOST,
        port=API_PORT,
        reload=False,  
        workers=1,    
        log_level="info"
    )