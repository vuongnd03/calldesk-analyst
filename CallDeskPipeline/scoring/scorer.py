# call_quality/scorer.py

from typing import List, Dict
from sentiment.sentiment import SentimentAnalyzer

# điểm mapping cho label
_LABEL_SCORE = {
    "negative": 0.0,
    "neutral": 0.5,
    "positive": 1.0
}

class TimelineScorer:
    def __init__(self, sentiment_analyzer: SentimentAnalyzer):
        self.sent = sentiment_analyzer

    def compute_score_for_customer_utts(self, customer_utts: List[Dict]) -> Dict:
        """
        customer_utts: list of dicts with keys: text, start, end
        Trả về dict: { 'avg_start', 'avg_middle', 'avg_end', 'final_score', 'per_utt': [...] }
        """
        if not customer_utts:
            return {
                "avg_start": 0, "avg_middle": 0, "avg_end": 0, "final_score": 0, "per_utt": []
            }

        # ensure sorted
        customer_utts = sorted(customer_utts, key=lambda x: x.get("start", 0.0))
        t0 = customer_utts[0].get("start", 0.0)
        tlast = customer_utts[-1].get("end", t0)
        total_time = max(1e-6, tlast - t0)  # avoid div by zero

        def get_segment_for_mid(mid_time):
            ratio = (mid_time - t0) / total_time
            if ratio <= 0.3:
                return "start"
            elif ratio <= 0.7:
                return "middle"
            else:
                return "end"

        per_utt = []
        groups = {"start": [], "middle": [], "end": []}

        for utt in customer_utts:
            text = utt.get("text", "").strip()
            mid = (utt.get("start", 0.0) + utt.get("end", 0.0)) / 2.0
            seg = get_segment_for_mid(mid)
            label = self.sent.analyze(text)
            score = _LABEL_SCORE.get(label, 0.5)
            per_utt.append({
                "start": utt.get("start"),
                "end": utt.get("end"),
                "text": text,
                "segment": seg,
                "label": label,
                "score": score
            })
            groups[seg].append(score)

        def avg(lst):
            return sum(lst) / len(lst) if lst else 0.0

        avg_start = avg(groups["start"])
        avg_middle = avg(groups["middle"])
        avg_end = avg(groups["end"])

        # trọng số: 30, 30, 40
        final_score = (avg_start * 30.0) + (avg_middle * 30.0) + (avg_end * 40.0)

        return {
            "avg_start": avg_start,
            "avg_middle": avg_middle,
            "avg_end": avg_end,
            "final_score": final_score,
            "per_utt": per_utt
        }
