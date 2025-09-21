# call_quality/reporter.py

import pandas as pd
from typing import List, Dict
from config.config import OUTPUT_XLSX

def write_report(rows: List[Dict], out_path: str = OUTPUT_XLSX):
    """
    rows: list of dicts with keys: 'audio_name', 'score', 'profanity_count', 'profanity_list'
    """
    df = pd.DataFrame(rows)
    # sort by score descending
    df = df.sort_values(by="score", ascending=False)
    df.to_excel(out_path, index=False)
    return out_path
