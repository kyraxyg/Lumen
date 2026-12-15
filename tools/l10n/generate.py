#!/usr/bin/env python3
"""Writes Lumen's translated strings from tools/l10n/<language>.tsv.

Each line is the English text as the Kotlin source writes it, a tab, and its translation. A line whose English has
Kotlin templates ($name, ${...}) is a sentence: its translation says where each part goes with {0}, {1}... in the
English order. tr.tsv is the list of texts: a text in it gets an id, and each other language (it, es, fr, de) gives
its translation by the same English; a text a language doesn't have stays English there. Output:
res/values/ui_strings.xml (English), res/values-<language>/ui_strings.xml and UiStringIds.kt, the ids UiText looks the
strings up by. Run it after editing a .tsv: python3 tools/l10n/generate.py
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


# The languages besides Turkish, each from tools/l10n/<language>.tsv; tr.tsv says which texts there are.
OTHERS = ["it", "es", "fr", "de"]


def read(language):
    """[language]'s lines as (English, translation), in the file's order."""
    rows = []
    for line in open(os.path.join(ROOT, f"tools/l10n/{language}.tsv"), encoding="utf-8"):
        if line.startswith("#") or not line.strip():
            continue
        english, translated = line.rstrip("\n").split("\t", 1)
        rows.append((english, translated))
    return rows


def sentence(english, translated, language):
    """[english]'s format and [translated]'s, `%1$s` where each part goes; None when their parts don't match."""
    parts = placeholders(english)
    slots = sum(1 for p in parts or [] if p is None)
    wanted = set(re.findall(r"\{(\d)\}", translated))
    if parts is None or slots != len(wanted) or any(int(n) >= slots for n in wanted):
        print(f"skipped in {language} (parts don't match): {english}", file=sys.stderr)
        return None
    n, fmt = 0, ""
    for p in parts:
        if p is None:
            n += 1
            fmt += f"%{n}$s"
        else:
            fmt += p.replace("%", "%%")
    return fmt, re.sub(r"\{(\d)\}", lambda m: f"%{int(m.group(1)) + 1}$s", translated.replace("%", "%%"))


def main():
    # each text: (id, English as Android keeps it, {language: translation}); a sentence's are formats
    plain, sentences, used = [], [], set()
    for english, turkish in read("tr"):
        if re.search(r"\{\d\}", turkish):
            made = sentence(english, turkish, "tr")
            if made is None:
                continue
            sentences.append((slug(english, used), english, made[0], {"tr": made[1]}))
        else:
            plain.append((slug(english, used), english, english, {"tr": turkish}))
    for language in OTHERS:
        given = dict(read(language))
        for _, english, _, out in plain:
            if english in given:
                out[language] = given[english]
        for _, english, _, out in sentences:
            if english in given:
                made = sentence(english, given[english], language)
                if made is not None:
                    out[language] = made[1]
        missing = sum(1 for items in (plain, sentences) for _, english, _, out in items if language not in out)
        if missing:
            print(f"{language}: {missing} texts stay English", file=sys.stderr)

    def write(path, language):
        os.makedirs(os.path.dirname(path), exist_ok=True)
        source = "tr.tsv" if language in (None, "tr") else f"{language}.tsv and tr.tsv"
        with open(path, "w", encoding="utf-8") as f:
            f.write(f'<?xml version="1.0" encoding="utf-8"?>\n<!-- Written by tools/l10n/generate.py from tools/l10n/{source}: edit that, not this. -->\n<resources>\n')
            for name, _, en, out in plain:
                f.write(f'    <string name="{name}" formatted="false">{xml(out.get(language, en))}</string>\n')
            for name, _, en, out in sentences:
                f.write(f'    <string name="{name}">{xml(out.get(language, en))}</string>\n')
            f.write("</resources>\n")

    write(os.path.join(RES, "values/ui_strings.xml"), None)
    for language in ["tr"] + OTHERS:
        write(os.path.join(RES, f"values-{language}/ui_strings.xml"), language)

    def ids(items):
        return ",\n".join(f"    R.string.{name}" for name, _, _, _ in items)

    with open(KT, "w", encoding="utf-8") as f:
        f.write(f"""package dev.odinportal.lumen.home.ui

import dev.odinportal.lumen.home.R

// Written by tools/l10n/generate.py from tools/l10n/*.tsv: edit those, not this.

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
