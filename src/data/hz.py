import os
import json
import re
import glob
import random

def process_files(json_dir, txt_dir, output_file):
    """
    处理JSON和TXT文件，合并成指定格式
    """
    results = []
    
    # 获取所有JSON文件
    json_files = glob.glob(os.path.join(json_dir, "*.json"))
    
    for json_file in json_files:
        # 获取对应的TXT文件名
        base_name = os.path.splitext(os.path.basename(json_file))[0]
        txt_file = os.path.join(txt_dir, base_name + ".txt")
        
        # 检查对应的TXT文件是否存在
        if not os.path.exists(txt_file):
            print(f"警告: 找不到对应的TXT文件: {txt_file}")
            continue
            
        print(f"处理文件: {base_name}")
        
        try:
            # 读取JSON文件
            with open(json_file, 'r', encoding='utf-8') as f:
                json_data = json.load(f)
            
            # 读取TXT文件
            with open(txt_file, 'r', encoding='utf-8') as f:
                txt_content = f.read().strip()
            
            # 从TXT内容中提取输家名字
            loser_match = re.search(r'输家：(\S+)', txt_content)
            if not loser_match:
                print(f"警告: 在 {txt_file} 中找不到输家信息")
                continue
                
            loser_name = loser_match.group(1)

            hand_matches = re.findall(r'(\d+)手', txt_content)
            if not hand_matches:
                print(f"警告: 在 {txt_file} 中找不到任何关键手数字")
                continue
            key_hand_nums = list(set([int(num) for num in hand_matches]))
            
            # 创建第一个数据项（上帝视角）
            if "上帝视角" in json_data:
                count = 1 
                for record in json_data["上帝视角"]:
                    clean_record = re.sub(r'\s+', ' ', record.strip())
                    if count in key_hand_nums:
                        score = random.choice([10, 20, 30])
                    else:
                        score = random.choice([70, 80, 90, 100])
                    if count != len(json_data["上帝视角"]):
                        if "发牌阶段" in clean_record:
                            if count == 1: 
                                god_view_data = {
                                    "instruction": "请分析这个掼蛋对局，找出导致输牌的关键手牌并解释原因（级牌用【】标注），本局为"+ base_name + "，以下是第" + str(count) + "手:",
                                    "input": clean_record,
                                    "output": "对局"+ base_name + "，现在是发牌阶段。请继续。"
                                }
                            else:
                                god_view_data = {
                                    "instruction": "请分析这个掼蛋对局，找出导致输牌的关键手牌并解释原因（级牌用【】标注），本局为"+ base_name + "，以下是第" + str(count) + "手:",
                                    "input": clean_record,
                                    "output": "对局"+ base_name + "，现在是进还贡阶段。请继续。"
                                }
                        else:
                            god_view_data = {
                                "instruction": "请分析这个掼蛋对局，找出导致输牌的关键手牌并解释原因（级牌用【】标注），本局为"+ base_name + "，以下是第" + str(count) + "手:",
                                "input": clean_record,
                                "output": "对局"+ base_name + "，此处为第" + str(count) + "手，该手打分："+ str(score) +"。请继续。"
                            }
                    else:
                        god_view_data = {
                            "instruction": "请分析这个掼蛋对局，找出导致输牌的关键手牌并解释原因（级牌用【】标注），本局为"+ base_name + "，以下是第" + str(count) + "手:",
                            "input": clean_record,
                            "output": "对局"+ base_name + "，此处为第" + str(count) + "手，该手打分："+ str(score) +"。\n对局结束。以下是关键手分析：\n" + txt_content
                        }

                    results.append(god_view_data)
                    count = count + 1
            
            else:
                print(f"警告: 在JSON中找不到输家 {loser_name} 对应的数据")
                
        except Exception as e:
            print(f"处理文件 {base_name} 时出错: {e}")
            continue
    
    # 保存结果到输出文件
    with open(output_file, 'w', encoding='utf-8') as f:
        json.dump(results, f, ensure_ascii=False, indent=2)
    
    print(f"处理完成! 共生成 {len(results)} 条数据，保存到 {output_file}")

def main():
    # 配置路径
    json_directory = "./output/phase6"  # JSON文件目录
    txt_directory = "./原始记录"    # TXT文件目录
    output_json = "./output/phase6.json"  # 输出文件
    
    # 确保目录存在
    if not os.path.exists(json_directory):
        print(f"错误: JSON目录不存在: {json_directory}")
        return
        
    if not os.path.exists(txt_directory):
        print(f"错误: TXT目录不存在: {txt_directory}")
        return
    
    # 处理文件
    process_files(json_directory, txt_directory, output_json)

if __name__ == "__main__":
    main()
