import re
import sqlite3
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
REFS_FILE = ROOT / "app/src/main/java/com/example/bibleapplication/ui/home/DailyVerseRefs.kt"
DATABASE = ROOT / "app/src/main/assets/bible.db"
OUTPUT = ROOT / "docs/versets_du_jour.txt"


def main():
    source = REFS_FILE.read_text(encoding="utf-8")
    refs = [
        tuple(map(int, match))
        for match in re.findall(
            r"DailyVerseRef\((\d+),\s*(\d+),\s*(\d+)\)", source
        )
    ]
    lines = []
    warnings = []

    with sqlite3.connect(DATABASE) as connection:
        for book_position, chapter, verse in refs:
            row = connection.execute(
                """
                SELECT books.name, verses.text
                FROM books
                JOIN verses ON verses.bookId = books.id
                WHERE books.position = ? AND verses.chapter = ? AND verses.verse = ?
                """,
                (book_position, chapter, verse),
            ).fetchone()
            if row is None:
                raise RuntimeError(
                    f"Missing verse for {book_position} {chapter}:{verse}"
                )
            book_name, text = row
            lines.append(f"{book_name} {chapter}:{verse} | {text[:90]}")
            if len(text) < 20:
                warnings.append(
                    f"{book_name} {chapter}:{verse}: texte de {len(text)} caractères"
                )
            if re.match(r"^(?:[—–-]\s*)?(?:titre|psaume|cantique)\b", text, re.I):
                warnings.append(
                    f"{book_name} {chapter}:{verse}: texte ressemblant à un titre"
                )

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(f"{len(lines)} références écrites dans {OUTPUT.relative_to(ROOT)}")
    for warning in warnings:
        print(f"AVERTISSEMENT: {warning}")


if __name__ == "__main__":
    main()
