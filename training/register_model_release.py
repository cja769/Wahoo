"""Record the actor being deployed, after its promotion is independently validated."""
import argparse
from datetime import date, datetime, timezone
import hashlib
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def register(actor, registry, release_date):
    digest = hashlib.sha256(actor.read_bytes()).hexdigest()
    text = registry.read_text()
    entries = dict(line.split("=", 1) for line in text.splitlines()
                   if line and not line.startswith("#"))
    if digest in entries:
        return entries[digest]
    version = max(int(entry.split(",", 1)[0][1:]) for entry in entries.values()) + 1
    entry = f"v{version},{release_date.isoformat()}"
    with registry.open("a") as stream:
        stream.write(f"{digest}={entry}\n")
    return entry


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--actor", type=Path, default=ROOT / "models/best.wah")
    parser.add_argument("--date", type=date.fromisoformat, default=datetime.now(timezone.utc).date())
    args = parser.parse_args()
    print(register(args.actor, ROOT / "backend/src/main/resources/model-releases.properties", args.date))
