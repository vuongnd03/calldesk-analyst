# call_quality/reader.py

import os
import json
from typing import List, Dict
from config.config import PREVIEW_FOLDER

def list_json_files(folder: str = PREVIEW_FOLDER) -> List[str]:
    files = []
    for fname in os.listdir(folder):
        if fname.lower().endswith(".json"):
            files.append(os.path.join(folder, fname))
    return sorted(files)

def load_json(path: str) -> Dict:
    with open(path, "r", encoding="utf-8") as f:
        return json.load(f)

def extract_customer_utts(json_obj: Dict):
    """
    Trả về list các utt của khách hàng CTM, mỗi item là dict có keys: text, start, end, utt_segment ...
    """
    contents = json_obj.get("result", {}).get("content", [])
    customer_utts = [c for c in contents if c.get("channel", "").upper() == "CTM"]
    return customer_utts
