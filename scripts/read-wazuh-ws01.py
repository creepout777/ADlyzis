"""Emit a sanitized TSV snapshot of recent WS01 failed sign-ins."""

from collections import deque
from datetime import datetime, timezone
import gzip
import json
from pathlib import Path


def matching_alerts(path):
    open_log = gzip.open if path.suffix == ".gz" else open
    events = deque(maxlen=12)
    with open_log(path, "rt", encoding="utf-8", errors="replace") as log:
        for line in log:
            if "4625" not in line or "ws01" not in line.lower():
                continue
            try:
                alert = json.loads(line)
                if alert.get("agent", {}).get("name", "").lower() != "ws01":
                    continue
                event_id = alert["data"]["win"]["system"]["eventID"]
                if str(event_id) != "4625":
                    continue
                time = datetime.fromisoformat(alert["timestamp"]).astimezone(timezone.utc)
                rule = alert["rule"]
                level, rule_id = int(rule["level"]), int(rule["id"])
                if 0 <= level <= 99 and rule_id >= 0:
                    events.append((time, level, rule_id))
            except (AttributeError, ValueError, KeyError, TypeError):
                continue
    return events


base = Path("/var/ossec/logs/alerts")
current = base / "alerts.json"
rotated = sorted(base.rglob("ossec-alerts-*.json.gz"),
                 key=lambda path: path.stat().st_mtime, reverse=True)[:7]
paths = ([current] if current.is_file() else []) + rotated
if not paths:
    raise SystemExit("No Wazuh manager alert logs were found")

events = set()
for path in paths:
    events.update(matching_alerts(path))
    if len(events) >= 12:
        break

print(datetime.now(timezone.utc).isoformat().replace("+00:00", "Z"))
for time, level, rule_id in sorted(events, reverse=True)[:12]:
    print(time.isoformat().replace("+00:00", "Z"), level, rule_id, sep="\t")
