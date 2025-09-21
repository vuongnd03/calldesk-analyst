# call_quality/sentiment.py

from typing import Tuple
from transformers import AutoTokenizer, AutoModelForSequenceClassification, pipeline
from config.config import SENTIMENT_MODEL, MAX_TEXT_LEN, USE_MODEL
import logging

logger = logging.getLogger(__name__)

class SentimentAnalyzer:
    def __init__(self, model_name: str = SENTIMENT_MODEL, use_model: bool = USE_MODEL):
        self.use_model = use_model
        self.model = None
        self.pipeline = None
        if use_model:
            try:
                logger.info(f"Loading sentiment model {model_name} ...")
                tokenizer = AutoTokenizer.from_pretrained(model_name)
                model = AutoModelForSequenceClassification.from_pretrained(model_name)
                self.pipeline = pipeline("sentiment-analysis", model=model, tokenizer=tokenizer)
                logger.info("Model loaded.")
            except Exception as e:
                logger.exception("Không tải được model sentiment, sẽ fallback về rule-based.")
                self.use_model = False
                self.pipeline = None

    def analyze(self, text: str) -> str:
        """
        Trả về label: 'positive' | 'neutral' | 'negative'
        """
        txt = (text or "").strip()
        if not txt:
            return "neutral"

        if self.use_model and self.pipeline:
            try:
                out = self.pipeline(txt[:MAX_TEXT_LEN])
                # out is list of dicts like [{'label': 'positive', 'score': 0.99}]
                label = out[0]["label"].lower()
                # Một số model trả 'POSITIVE'/'NEGATIVE' hay 'positive' — chuẩn hoá:
                if "positive" in label:
                    return "positive"
                if "negative" in label:
                    return "negative"
                if "neutral" in label:
                    return "neutral"
                # fallback
                return "neutral"
            except Exception as e:
                logger.exception("Error when running sentiment pipeline, fallback to neutral.")
                return "neutral"
        else:
            # simple fallback: rule-based using keywords
            lc = txt.lower()
            negative_keywords = ["không", "khó", "lỗi", "bực", "tệ", "chán", "ghét", "đm", "đm", "đm", "không hiểu"]
            positive_keywords = ["cảm ơn", "được rồi", "ok", "được", "vâng", "cám ơn", "tốt", "ổn"]
            neg_count = sum(1 for k in negative_keywords if k in lc)
            pos_count = sum(1 for k in positive_keywords if k in lc)
            if neg_count > pos_count:
                return "negative"
            if pos_count > neg_count:
                return "positive"
            return "neutral"
