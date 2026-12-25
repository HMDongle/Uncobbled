"""Prints one version's part of CHANGELOG.md, used as the text of its release."""
import re, sys
from pathlib import Path

text = (Path(__file__).resolve().parent.parent / "CHANGELOG.md").read_text("utf-8")
found = re.search(rf"^## {re.escape(sys.argv[1])}\b.*?\n(.*?)(?=^## |\Z)", text, re.S | re.M)
if not found:
    sys.exit(f"CHANGELOG.md has nothing about {sys.argv[1]} yet.")
sys.stdout.reconfigure(encoding="utf-8")
print(found.group(1).strip())
print("\n**To install:** download the `.jar` below and put it in your `mods` folder. Remove older versions first.")
