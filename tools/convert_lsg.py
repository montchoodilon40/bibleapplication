#!/usr/bin/env python3
"""Convert the supplied Louis Segond JSON into the Room v1 asset database."""

import json
import os
import re
import sqlite3
import tempfile
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "data-source" / "lsg.json"
OUTPUT = ROOT / "app" / "src" / "main" / "assets" / "bible.db"
SCHEMA = (
    ROOT
    / "app"
    / "schemas"
    / "com.example.bibleapplication.data.local.BibleDatabase"
    / "1.json"
)
CANONICAL_BOOK_IDS = (
    "GEN", "EXO", "LEV", "NUM", "DEU", "JOS", "JDG", "RUT",
    "1SA", "2SA", "1KI", "2KI", "1CH", "2CH", "EZR", "NEH",
    "EST", "JOB", "PSA", "PRO", "ECC", "SNG", "ISA", "JER",
    "LAM", "EZK", "DAN", "HOS", "JOL", "AMO", "OBA", "JON",
    "MIC", "NAM", "HAB", "ZEP", "HAG", "ZEC", "MAL", "MAT",
    "MRK", "LUK", "JHN", "ACT", "ROM", "1CO", "2CO", "GAL",
    "EPH", "PHP", "COL", "1TH", "2TH", "1TI", "2TI", "TIT",
    "PHM", "HEB", "JAS", "1PE", "2PE", "1JN", "2JN", "3JN",
    "JUD", "REV",
)
SMALL_FRENCH_WORDS = {"de", "des", "du", "la", "le", "les"}
ALLOWED_SEGMENT_KEYS = {"text", "poem", "wordsOfJesus", "lineBreak"}


def fail(message):
    raise SystemExit(f"Erreur de conversion : {message}")


def french_book_name(name):
    words = name.lower().split()
    return " ".join(
        word if index and word in SMALL_FRENCH_WORDS else word.capitalize()
        for index, word in enumerate(words)
    )


def verse_text(content, reference):
    if not isinstance(content, list):
        fail(f"contenu de verset invalide pour {reference}")

    segments = []
    for segment in content:
        if isinstance(segment, str):
            segments.append(segment)
            continue
        if not isinstance(segment, dict) or set(segment) - ALLOWED_SEGMENT_KEYS:
            fail(f"segment de texte inconnu pour {reference}: {segment!r}")
        text = segment.get("text")
        if text is not None:
            if not isinstance(text, str):
                fail(f"segment textuel invalide pour {reference}")
            segments.append(text)

    return re.sub(r"\s+", " ", " ".join(segments)).strip()


def load_source():
    if not SOURCE.is_file():
        fail(f"fichier source absent : {SOURCE}")
    if SOURCE.stat().st_size == 0:
        fail(f"fichier source vide : {SOURCE}")

    try:
        data = json.loads(SOURCE.read_text(encoding="utf-8-sig"))
    except (OSError, UnicodeError, json.JSONDecodeError) as error:
        fail(f"fichier source illisible : {error}")

    books = data.get("books") if isinstance(data, dict) else None
    if not isinstance(books, list):
        fail("le JSON doit contenir une liste 'books'")
    if [book.get("id") for book in books if isinstance(book, dict)] != list(
        CANONICAL_BOOK_IDS
    ):
        fail("la liste des livres ne respecte pas l'ordre canonique protestant")

    book_rows = []
    verse_rows = []
    chapter_total = 0

    for position, book in enumerate(books, start=1):
        if book.get("order") != position:
            fail(f"ordre de livre incohérent pour {book['id']}")
        source_name = book.get("commonName") or book.get("name")
        if not isinstance(source_name, str) or not source_name.strip():
            fail(f"nom de livre absent pour {book['id']}")
        chapters = book.get("chapters")
        if not isinstance(chapters, list):
            fail(f"liste de chapitres invalide pour {book['id']}")

        book_rows.append(
            (
                book["id"],
                french_book_name(source_name),
                "AT" if position <= 39 else "NT",
                position,
                len(chapters),
            )
        )
        book_verse_count = 0

        for chapter_position, chapter_wrapper in enumerate(chapters, start=1):
            chapter = chapter_wrapper.get("chapter", {})
            chapter_number = chapter.get("number")
            if chapter_number != chapter_position:
                fail(f"numérotation de chapitre incohérente pour {book['id']}")
            chapter_total += 1
            chapter_verse_count = 0

            for item in chapter.get("content", []):
                if item.get("type") != "verse":
                    continue
                verse_number = item.get("number")
                if not isinstance(verse_number, int) or verse_number < 1:
                    fail(f"numéro de verset invalide pour {book['id']} {chapter_number}")
                reference = f"{book['id']} {chapter_number}:{verse_number}"
                text = verse_text(item.get("content"), reference)
                if not text:
                    fail(f"texte de verset vide pour {reference}")
                verse_rows.append((book["id"], chapter_number, verse_number, text))
                chapter_verse_count += 1
                book_verse_count += 1

            if chapter_verse_count != chapter_wrapper.get("numberOfVerses"):
                fail(f"compte de versets incohérent pour {book['id']} {chapter_number}")

        if len(chapters) != book.get("numberOfChapters"):
            fail(f"compte de chapitres incohérent pour {book['id']}")
        if book_verse_count != book.get("totalNumberOfVerses"):
            fail(f"compte de versets incohérent pour {book['id']}")

    declared_total = data.get("translation", {}).get("totalNumberOfVerses")
    if declared_total != len(verse_rows):
        fail("le compte total des versets diffère des métadonnées source")
    return book_rows, verse_rows, chapter_total


def create_database(book_rows, verse_rows):
    if not SCHEMA.is_file():
        fail(f"schéma Room exporté absent : {SCHEMA}; compilez d'abord l'application")
    try:
        schema = json.loads(SCHEMA.read_text(encoding="utf-8"))
    except (OSError, UnicodeError, json.JSONDecodeError) as error:
        fail(f"schéma Room illisible : {error}")

    database = schema.get("database", {})
    if database.get("version") != 1:
        fail("le convertisseur attend le schéma Room version 1")
    entities = database.get("entities", [])
    if {entity.get("tableName") for entity in entities} != {
        "books",
        "verses",
        "verse_fts",
    }:
        fail("le schéma exporté ne correspond pas aux entités attendues")

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    temporary_path = None
    try:
        with tempfile.NamedTemporaryFile(
            prefix="bible-", suffix=".db", dir=OUTPUT.parent, delete=False
        ) as temporary:
            temporary_path = Path(temporary.name)

        connection = sqlite3.connect(temporary_path)
        try:
            for entity in entities:
                create_sql = entity["createSql"].replace(
                    "${TABLE_NAME}", entity["tableName"]
                )
                connection.execute(create_sql)
                for index in entity.get("indices", []):
                    connection.execute(
                        index["createSql"].replace(
                            "${TABLE_NAME}", entity["tableName"]
                        )
                    )

            fts_entity = next(
                entity for entity in entities if entity["tableName"] == "verse_fts"
            )
            for trigger_sql in fts_entity.get("contentSyncTriggers", []):
                connection.execute(trigger_sql)

            connection.executemany(
                "INSERT INTO books (id, name, testament, position, chapterCount) "
                "VALUES (?, ?, ?, ?, ?)",
                book_rows,
            )
            connection.executemany(
                "INSERT INTO verses (bookId, chapter, verse, text) VALUES (?, ?, ?, ?)",
                verse_rows,
            )

            for query in database.get("setupQueries", []):
                connection.execute(query)
            connection.execute("PRAGMA user_version = 1")

            integrity = connection.execute("PRAGMA integrity_check").fetchone()[0]
            if integrity != "ok":
                fail(f"vérification SQLite échouée : {integrity}")
            connection.commit()
        finally:
            connection.close()

        os.replace(temporary_path, OUTPUT)
    finally:
        if temporary_path is not None and temporary_path.exists():
            temporary_path.unlink()


def main():
    book_rows, verse_rows, chapter_total = load_source()
    create_database(book_rows, verse_rows)
    print(f"Livres générés   : {len(book_rows)}")
    print(f"Chapitres générés: {chapter_total}")
    print(f"Versets générés  : {len(verse_rows)}")
    print(f"Base générée     : {OUTPUT.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
