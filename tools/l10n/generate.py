#!/usr/bin/env python3
"""Writes Lumen's Turkish strings from tools/l10n/tr.tsv.

Each line is the English text as the Kotlin source writes it, a tab, and its Turkish. A line whose English has
Kotlin templates ($name, ${...}) is a sentence: its Turkish says where each part goes with {0}, {1}... in the English
order. Output: res/values/ui_strings.xml (English), res/values-tr/ui_strings.xml and UiStringIds.kt, the ids UiText
looks the strings up by. Run it after editing tr.tsv: python3 tools/l10n/generate.py
"""
import os, re, sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
RES = os.path.join(ROOT, "app/src/main/res")
KT = os.path.join(ROOT, "app/src/main/kotlin/dev/odinportal/lumen/home/ui/UiStringIds.kt")


def placeholders(text):
    """The English text split into literal parts and Kotlin template parts; None when a ${...} doesn't close."""
    parts, lit, i = [], "", 0
    while i < len(text):
        c = text[i]
        if c == "$" and i + 1 < len(text) and text[i + 1] == "{":
            depth, j = 0, i + 1
            while j < len(text):
                if text[j] == "{":
                    depth += 1
                elif text[j] == "}":
                    depth -= 1
                    if depth == 0:
                        break
                j += 1
            if j >= len(text):
                return None
            parts.append(lit); lit = ""
            parts.append(None)
            i = j + 1
        elif c == "$" and i + 1 < len(text) and (text[i + 1].isalpha() or text[i + 1] == "_"):
            j = i + 1
            while j < len(text) and (text[j].isalnum() or text[j] == "_"):
                j += 1
            parts.append(lit); lit = ""
            parts.append(None)
            i = j
        else:
            lit += c
            i += 1
    parts.append(lit)
    return parts


def xml(text):
    s = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    s = s.replace("\\", "\\\\").replace("'", "\\'").replace('"', '\\"').replace("\n", "\\n")
    if s[:1] in ("@", "?"):
        s = "\\" + s
    if s != s.strip() or "  " in s:
        # aapt trims and folds spaces outside quotes
        s = '"' + s + '"'
    return s


def slug(text, used):
    base = re.sub(r"[^a-z0-9]+", "_", re.sub(r"\{\d\}|%\d\$s", "x", text.lower())).strip("_")[:40] or "text"
    name, n = "ui_" + base, 2
    while name in used:
        name, n = f"ui_{base}_{n}", n + 1
    used.add(name)
    return name


def main():
    plain, sentences, used = [], [], set()
    for line in open(os.path.join(ROOT, "tools/l10n/tr.tsv"), encoding="utf-8"):
        if line.startswith("#") or not line.strip():
            continue
        english, turkish = line.rstrip("\n").split("\t", 1)
        if re.search(r"\{\d\}", turkish):
            parts = placeholders(english)
            slots = sum(1 for p in parts or [] if p is None)
            wanted = len(set(re.findall(r"\{(\d)\}", turkish)))
            if parts is None or slots != wanted:
                print(f"skipped (parts don't match): {english}", file=sys.stderr)
                continue
            n, fmt = 0, ""
            for p in parts:
                if p is None:
                    n += 1
                    fmt += f"%{n}$s"
                else:
                    fmt += p.replace("%", "%%")
            tr = re.sub(r"\{(\d)\}", lambda m: f"%{int(m.group(1)) + 1}$s", turkish.replace("%", "%%"))
            sentences.append((slug(english, used), fmt, tr))
        else:
            plain.append((slug(english, used), english, turkish))

    def write(path, pick):
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "w", encoding="utf-8") as f:
            f.write('<?xml version="1.0" encoding="utf-8"?>\n<!-- Written by tools/l10n/generate.py from tools/l10n/tr.tsv: edit that, not this. -->\n<resources>\n')
            for name, en, tr in plain:
                f.write(f'    <string name="{name}" formatted="false">{xml(pick(en, tr))}</string>\n')
            for name, en, tr in sentences:
                f.write(f'    <string name="{name}">{xml(pick(en, tr))}</string>\n')
            f.write("</resources>\n")

    write(os.path.join(RES, "values/ui_strings.xml"), lambda en, tr: en)
    write(os.path.join(RES, "values-tr/ui_strings.xml"), lambda en, tr: tr)

    def ids(items):
        return ",\n".join(f"    R.string.{name}" for name, _, _ in items)

    with open(KT, "w", encoding="utf-8") as f:
        f.write(f"""package dev.odinportal.lumen.home.ui

import dev.odinportal.lumen.home.R

// Written by tools/l10n/generate.py from tools/l10n/tr.tsv: edit that, not this.

/** The fixed texts [UiText] translates: each one's English is the text as Lumen's code writes it. */
internal val UI_TEXT_IDS = intArrayOf(
{ids(plain)},
)

/** The sentences with parts filled in at run time: each English is a format string, `%1$s` where a part goes. */
internal val UI_SENTENCE_IDS = intArrayOf(
{ids(sentences)},
)
""")
    print(f"{len(plain)} texts, {len(sentences)} sentences")


main()
