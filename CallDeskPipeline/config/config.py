# call_quality/config.py
import os
# Thư mục chứa JSON transcripts
PREVIEW_FOLDER = r"D:/preview"
# Excel output
OUTPUT_XLSX = r"D:/preview/exportscore.xlsx"
# list (mẫu)
PROFANITY_LIST = [
    "đ*m", "c*m", "đ**", "chó", "đm", "ngu", "vãi", "đéo", "địt", "điên", "ngáo", "thần kinh"
]
# Sentiment model (HuggingFace)
SENTIMENT_MODEL = "uitnlp/bert-base-vietnamese-sentiment"

# Email 
SMTP = {
    "host": "smtp.gmail.com",
    "port": 587,
    "use_tls": True,
    "username": "vuongnguyen251203@gmail.com",     
    "password": "fhdo qnzr jmer rjyi",             
    "from_addr": "vuongnguyen251203@gmail.com",    
    "to_addrs": ["vuongnguyenduc556@gmail.com"],   
    "subject": "Call Quality Report",
    "body": "Dear Manager,\n\nPlease find attached the latest call quality report.\n\nRegards,\nQA System"
}


USE_MODEL = True   # nếu False -> chỉ dùng keyword fallback
MAX_TEXT_LEN = 512
