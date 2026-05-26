---
name: code-analyzer
description: 代码分析技能，用于分析代码结构、检测代码异味、生成代码文档。当用户需要分析代码或理解代码逻辑时使用。
---

# Code Analyzer

代码分析与理解技能，能够深入理解代码结构并生成分析报告。

## 功能

- 代码结构分析：解析类、方法、变量定义
- 调用关系分析：构建方法调用图
- 代码度量：计算圈复杂度、代码行数等指标
- 代码异味检测：识别常见的代码问题
- 文档生成：自动生成代码文档

## 支持语言

- Java
- Python
- JavaScript
- Go
- Rust

## 使用方法

1. 调用 `read_skill(code-analyzer)` 加载技能
2. 指定要分析的代码或代码路径
3. 选择分析类型

## 可用函数

- `analyze_structure(code)` - 分析代码结构
- `analyze_complexity(code)` - 计算代码复杂度
- `detect_smells(code)` - 检测代码异味
- `generate_docs(code)` - 生成代码文档

## 分析报告示例

```json
{
  "file": "example.java",
  "classes": 3,
  "methods": 15,
  "lines": 450,
  "complexity": 12,
  "smells": [
    {"type": "long-method", "line": 45, "severity": "warning"}
  ]
}
```
