# 🚀 scan-env Virtual Environment - Quick Start Guide

## ✅ Environment Setup Complete!

Virtual environment `scan-env` has been created with all required packages installed.

---

## 📦 Installed Packages

| Package | Version | Purpose |
|---------|---------|---------|
| **sentence-transformers** | 5.2.2 | Semantic embeddings and NLP |
| **pandas** | 3.0.0 | Data manipulation & Excel export |
| **pdfplumber** | 0.11.9 | PDF text extraction |
| **python-docx** | 1.2.0 | DOCX file extraction |
| **tqdm** | 4.67.3 | Progress bars |
| **xlsxwriter** | 3.2.9 | Excel formatting |

---

## 🎯 How to Use

### 1. Activate the Environment
```powershell
scan-env\Scripts\activate
```

### 2. Run the Scanner
```powershell
python nlpSCANNER.py
```

### 3. Deactivate When Done
```powershell
deactivate
```

---

## ⚠️ Before Running

Make sure you have:
- [ ] Created `Resumes` folder with resume files (.pdf or .docx)
- [ ] Copied `job_description.json` to root directory (currently in `uploads/`)
- [ ] `merged_fixed_dataset.json` exists in root ✅

---

## 🔧 Quick Fix for job_description.json Location

**Option 1**: Copy to root
```powershell
Copy-Item "uploads\job_description.json" "."
```

**Option 2**: Update `nlpSCANNER.py` line 18 to:
```python
job_file = os.path.join(os.path.dirname(__file__), "uploads", "job_description.json")
```

---

## 📂 Expected Directory Structure

```
mama/
├── scan-env/              ← Virtual environment
├── nlpSCANNER.py         ← Main script
├── job_description.json   ← Should be here (or update path)
├── merged_fixed_dataset.json ✅
├── Resumes/              ← Create and add resume files here
│   ├── resume1.pdf
│   ├── resume2.docx
│   └── ...
└── NLP_Analysis.xlsx     ← Output file (generated after run)
```

---

## 🎉 Ready to Scan!

Your environment is fully configured. Happy resume scanning! 🚀
