---
name: pdf-extractor
description: 用于提取PDF文档内容的技能。当用户需要从PDF文件中提取文本、表格或图片时使用此技能。
---

# PDF Extractor

PDF 文档内容提取技能，支持从 PDF 文件中提取各种内容。

## 功能

- 文本提取：从 PDF 中提取纯文本内容
- 表格提取：识别并提取 PDF 中的表格数据
- 元数据提取：获取 PDF 文件的元信息（作者、创建日期、页数等）
- 批量处理：支持多文件批量处理

## 使用方法

1. 首先使用 `read_skill(pdf-extractor)` 加载完整技能说明
2. 准备要处理的 PDF 文件
3. 调用相应的提取函数

## 可用函数

- `extract_text(pdf_path)` - 提取文本内容
- `extract_tables(pdf_path)` - 提取表格
- `extract_metadata(pdf_path)` - 提取元数据

## 示例

```
用户：请帮我提取这份PDF的技术报告内容
助手：好的，让我先加载PDF提取技能。
     [调用 read_skill(pdf-extractor)]
     现在我将提取PDF内容...
     [调用 extract_text(report.pdf)]
```
