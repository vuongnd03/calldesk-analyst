# call_quality/profanity.py

from typing import List, Tuple
import re
from config.config import PROFANITY_LIST

# build regex for profanity detection (word boundaries)
_prof_patterns = [re.compile(re.escape(w), re.IGNORECASE) for w in PROFANITY_LIST]

def find_profanity(text: str) -> List[str]:
    found = []
    for pat in _prof_patterns:
        for m in pat.finditer(text):
            found.append(m.group(0))
    return found

def profanity_summary(texts: List[str]) -> Tuple[int, List[str]]:
    """
    texts: list of strings (all CTM utterances)
    returns: (count, unique_list)
    """
    all_found = []
    for t in texts:
        all_found.extend(find_profanity(t))
    # normalize lower
    normalized = [w.lower() for w in all_found]
    return len(normalized), sorted(set(normalized))
#tìm từ bậy bạ