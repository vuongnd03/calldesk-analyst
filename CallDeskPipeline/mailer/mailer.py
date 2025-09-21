
import smtplib, ssl
from email.message import EmailMessage
from typing import List
from config.config import SMTP

def send_mail_with_attachment(attachment_path: str, smtp_config: dict = SMTP):
    msg = EmailMessage()
    msg["Subject"] = smtp_config.get("subject", "Report")
    msg["From"] = smtp_config.get("from_addr")
    msg["To"] = ", ".join(smtp_config.get("to_addrs", []))
    msg.set_content(smtp_config.get("body", "See attached."))

    # attach file
    with open(attachment_path, "rb") as f:
        data = f.read()
    import os
    filename = os.path.basename(attachment_path)
    msg.add_attachment(data, maintype="application", subtype="vnd.openxmlformats-officedocument.spreadsheetml.sheet", filename=filename)

    host = smtp_config["host"]
    port = smtp_config["port"]
    username = smtp_config["username"]
    password = smtp_config["password"]
    use_tls = smtp_config.get("use_tls", True)

    context = ssl.create_default_context()
    if use_tls:
        with smtplib.SMTP(host, port) as server:
            server.starttls(context=context)
            server.login(username, password)
            server.send_message(msg)
    else:
        with smtplib.SMTP_SSL(host, port, context=context) as server:
            server.login(username, password)
            server.send_message(msg)
