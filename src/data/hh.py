import json
import os
import sys
import re

def format_json_value(value, indent_level=1):
    """
    递归格式化JSON值，在内部字段之间添加换行
    
    Args:
        value: 要格式化的值
        indent_level: 当前缩进级别
    """
    indent = '  ' * indent_level
    
    if isinstance(value, dict):
        if not value:
            return '{}'
        
        # 对字典进行格式化
        parts = []
        for key, val in value.items():
            formatted_key = f'"{key}"'
            formatted_val = format_json_value(val, indent_level + 1)
            parts.append(f'{indent}{formatted_key}: {formatted_val}')
        
        return '{\n' + ',\n'.join(parts) + '\n' + '  ' * (indent_level - 1) + '}'
    
    elif isinstance(value, list):
        if not value:
            return '[]'
        
        # 对数组进行格式化
        parts = []
        for item in value:
            formatted_item = format_json_value(item, indent_level + 1)
            parts.append(f'{indent}{formatted_item}')
        
        return '[\n' + ',\n'.join(parts) + '\n' + '  ' * (indent_level - 1) + ']'
    
    else:
        # 基本类型直接返回
        return json.dumps(value, ensure_ascii=False)

def format_json_file(input_file, output_file=None):
    """
    格式化JSON文件，在所有层级添加换行
    
    Args:
        input_file: 输入文件路径
        output_file: 输出文件路径，如果为None则覆盖原文件
    """
    try:
        # 读取文件内容
        with open(input_file, 'r', encoding='utf-8') as f:
            content = f.read().strip()
        
        # 如果是空文件，直接返回
        if not content:
            print(f"文件 {input_file} 为空")
            return
        
        # 确保内容以 { 开头，以 } 结尾
        if not content.startswith('{') or not content.endswith('}'):
            print(f"文件 {input_file} 不是有效的JSON对象格式")
            return
        
        # 解析JSON
        try:
            data = json.loads(content)
        except json.JSONDecodeError as e:
            print(f"JSON解析错误: {e}")
            return
        
        # 格式化整个JSON
        formatted_content = format_json_value(data, 1)
        
        # 写入输出文件
        if output_file is None:
            output_file = input_file
        
        with open(output_file, 'w', encoding='utf-8') as f:
            f.write(formatted_content)
        
        print(f"成功格式化文件: {input_file} -> {output_file}")
        
    except Exception as e:
        print(f"处理文件 {input_file} 时出错: {str(e)}")

def process_json_string(json_string):
    """
    处理JSON字符串并返回格式化后的结果
    
    Args:
        json_string: JSON字符串
    """
    try:
        data = json.loads(json_string)
        return format_json_value(data, 1)
    except json.JSONDecodeError as e:
        return f"JSON解析错误: {e}"

def process_directory(directory_path, output_dir=None, file_extension='.json'):
    """
    处理目录中的所有JSON文件
    
    Args:
        directory_path: 目录路径
        output_dir: 输出目录，如果为None则覆盖原文件
        file_extension: 文件扩展名
    """
    if not os.path.exists(directory_path):
        print(f"目录不存在: {directory_path}")
        return
    
    for filename in os.listdir(directory_path):
        if filename.endswith(file_extension):
            input_file = os.path.join(directory_path, filename)
            
            if output_dir:
                os.makedirs(output_dir, exist_ok=True)
                output_file = os.path.join(output_dir, filename)
            else:
                output_file = None
            
            format_json_file(input_file, output_file)

def main():
    if len(sys.argv) < 2:
        print("用法:")
        print("  python format_json.py <文件或目录路径> [输出路径]")
        print("")
        print("示例:")
        print("  python format_json.py data.json")
        print("  python format_json.py data.json formatted_data.json")
        print("  python format_json.py ./json_files ./formatted_files")
        print("")
        sys.exit(1)
    
    input_path = sys.argv[1]
    output_path = sys.argv[2] if len(sys.argv) > 2 else None
    
    if os.path.isfile(input_path):
        # 处理单个文件
        format_json_file(input_path, output_path)
    elif os.path.isdir(input_path):
        # 处理目录
        process_directory(input_path, output_path)
    else:
        print(f"路径不存在: {input_path}")

if __name__ == "__main__":
    main()