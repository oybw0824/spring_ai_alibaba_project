# 代码分析工具使用指南

## 环境要求

- Python 3.8+
- javalang (Java解析)
- ast (Python解析)
- esprima (JavaScript解析)

## 安装依赖

```bash
pip install javalang esprima
```

## 使用示例

```python
from code_analyzer import analyze_structure, detect_smells

# 分析Java代码
java_code = """
public class Example {
    public void process() {
        // ...
    }
}
"""

result = analyze_structure(java_code, "java")
print(f"Classes: {result['classes']}")
print(f"Methods: {result['methods']}")

# 检测代码异味
smells = detect_smells(java_code, "java")
for smell in smells:
    print(f"{smell['type']} at line {smell['line']}")
```
