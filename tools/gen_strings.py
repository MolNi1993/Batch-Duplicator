#!/usr/bin/env python3
"""Erzeugt res/values*/strings.xml aus strings_data.py und prüft Platzhalter."""
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from strings_data import S, CONFLICT, LANGS  # noqa: E402

FOLDER = {
    "en": "values",            # Grundsprache (Rückfall) = Englisch
    "de": "values-de",
    "zh": "values-zh-rCN",
    "hi": "values-hi",
    "es": "values-es",
    "fr": "values-fr",
    "ar": "values-ar",
    "bn": "values-bn",
    "pt": "values-pt",
    "ru": "values-ru",
    "ur": "values-ur",
}

PH = re.compile(r"%(\d+\$)?[ds]|%%")


def esc(t: str) -> str:
    t = t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    t = t.replace("\\", "\\\\").replace("'", "\\'").replace('"', '\\"')
    t = t.replace("\n", "\\n")
    if t[:1] in ("@", "?"):
        t = "\\" + t
    return t


def check():
    errors = []
    for key, vals in S.items():
        ref = sorted(PH.findall(vals["en"]))
        for lang in LANGS:
            v = vals[lang]
            if not v.strip():
                errors.append(f"{key}/{lang}: leer")
            got = sorted(PH.findall(v))
            if got != ref:
                errors.append(f"{key}/{lang}: Platzhalter {got} statt {ref}")
            # einzelne Prozentzeichen ohne Format sind unzulässig
            stripped = PH.sub("", v)
            if "%" in stripped:
                errors.append(f"{key}/{lang}: einzelnes %")
    for lang in LANGS:
        if len(CONFLICT[lang]) != 3:
            errors.append(f"conflict_options/{lang}")
    return errors


def main(res_dir):
    errs = check()
    if errs:
        print("\n".join(errs))
        sys.exit(1)
    for lang in LANGS:
        d = os.path.join(res_dir, FOLDER[lang])
        os.makedirs(d, exist_ok=True)
        lines = ['<?xml version="1.0" encoding="utf-8"?>',
                 "<!-- Automatisch erzeugt aus tools/strings_data.py – dort bearbeiten. -->",
                 "<resources>"]
        for key, vals in S.items():
            lines.append(f'    <string name="{key}">{esc(vals[lang])}</string>')
        lines.append('    <string-array name="conflict_options">')
        for item in CONFLICT[lang]:
            lines.append(f"        <item>{esc(item)}</item>")
        lines.append("    </string-array>")
        lines.append("</resources>")
        with open(os.path.join(d, "strings.xml"), "w", encoding="utf-8") as f:
            f.write("\n".join(lines) + "\n")
    print(f"{len(S)} Texte + 1 Liste in {len(LANGS)} Sprachen geschrieben.")


if __name__ == "__main__":
    main(sys.argv[1])
