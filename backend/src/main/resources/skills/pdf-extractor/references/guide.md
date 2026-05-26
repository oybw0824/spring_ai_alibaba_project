# PDF 提取工具使用指南

## 环境要求

- Python 3.8+
- PyMuPDF (fitz)
- pandas
- pdfplumber

## 安装依赖

```bash
pip install PyMuPDF pandas pdfplumber
```

## 使用示例

```python
from pdf_extractor import extract_text, extract_tables

# 提取文本
text = extract_text("document.pdf")
print(text[:500])

# 提取表格
tables = extract_tables("document.pdf")
for i, table in enumerate(tables):
    print(f"Table {i+1}:")
    print(table)
```
