# call_quality/main.py

import logging
import os
from reader.reader import list_json_files, load_json, extract_customer_utts
from sentiment.sentiment import SentimentAnalyzer
from scoring.scorer import TimelineScorer
from profanity.profanity import profanity_summary
from reporter.reporter import write_report
from mailer.mailer import send_mail_with_attachment
from config.config import PREVIEW_FOLDER, OUTPUT_XLSX, USE_MODEL

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

def process_all():
    files = list_json_files(PREVIEW_FOLDER)
    logger.info(f"Found {len(files)} json files in {PREVIEW_FOLDER}")
    if not files:
        logger.warning("No json files found. Exiting.")
        return

    # init sentiment analyzer
    sent = SentimentAnalyzer(use_model=USE_MODEL)
    scorer = TimelineScorer(sent)

    rows = []
    for fp in files:
        fname = os.path.basename(fp)
        logger.info(f"Processing {fname} ...")
        data = load_json(fp)
        customer_utts = extract_customer_utts(data)
        # compute profanity over all customer texts
        texts = [u.get("text", "") for u in customer_utts]
        prof_count, prof_list = profanity_summary(texts)

        # compute scoreboard
        result = scorer.compute_score_for_customer_utts(customer_utts)
        final_score = round(result["final_score"], 2)

        rows.append({
            "audio_name": fname,
            "score": final_score,
            "profanity_count": prof_count,
            "profanity_list": ",".join(prof_list) if prof_list else ""
        })

        logger.info(f"{fname} -> score: {final_score}, profanities: {prof_count}")

    # write report
    out_path = write_report(rows, OUTPUT_XLSX)
    logger.info(f"Report written to {out_path}")

    # send mail
    try:
        send_mail_with_attachment(out_path)
        logger.info("Mail sent to manager.")
    except Exception as e:
        logger.exception("Failed to send mail.")

if __name__ == "__main__":
    process_all()
