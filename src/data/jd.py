import os
import json
import re
import glob
import random

def process_files(json_dir, output_file):
    results = []
    
    # 获取所有JSON文件
    json_files = glob.glob(os.path.join(json_dir, "*.json"))
    
    for json_file in json_files:

        base_name = os.path.basename(json_file)
        print(f"处理文件: {base_name}")
        
        try:
            # 读取JSON文件
            with open(json_file, 'r', encoding='utf-8') as f:
                json_data = json.load(f)
            
            # 创建第一个数据项（上帝视角）
            if "上帝视角" in json_data:
                god_view_records = []
                ran_list = []
                ra = 0
                for i in range (5):
                    ra = random.randint(6,len(json_data["上帝视角"]))
                    while (ra in ran_list):
                        ra = random.randint(6,len(json_data["上帝视角"]))
                    ran_list.append(ra)
                    count = 0
                    for record in json_data["上帝视角"]:
                        if count >= ra:
                            break
                        # 移除记录中的换行符和多余空格
                        # clean_record = re.sub(r'\s+', ' ', record.strip())
                        god_view_records.append(record)
                        count += 1
                
                    god_view_input = "；\n".join(god_view_records)
                
                    god_view_data = {
                        "instruction": f"请分析这个掼蛋对局记录，评价第 {ra} 手玩家出牌，0-100分，给这一手打分并解释原因（级牌用【】标注）",
                        "input": god_view_input,
                        "output": ""
                    }
                    results.append(god_view_data)
                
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
    output_json = "./output/phase5.json"  # 输出文件
    
    # 确保目录存在
    if not os.path.exists(json_directory):
        print(f"错误: JSON目录不存在: {json_directory}")
        return
        
    # 处理文件
    process_files(json_directory, output_json)

if __name__ == "__main__":
    main()
