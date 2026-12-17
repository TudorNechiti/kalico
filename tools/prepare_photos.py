"""Prepare cat photos for the app.

Takes the original photos (for example the Google Drive folder, downloaded and unzipped
into raw-photos/) and turns them into small, phone-friendly copies inside
app/src/main/assets/memories/, then updates memories.json so the app can find them.

How it decides things:
  * Year: a folder or file name with a year in it (e.g. raw-photos/2016/...), otherwise the
    date the photo was taken (from the camera's EXIF data), otherwise a date in the file
    name such as IMG_20190512_... . Photos with no year at all are skipped and listed.
  * Cats: "kali" or "mitura" (also "mițura" or "mitzura") anywhere in the folder or file name. No name means "both".
  * Duplicates: a photo that is already in the app is skipped, even under another name.
  * Captions: memories.json keeps any captions you already wrote; new photos get empty
    captions ("caption_ro" / "caption_en") for you to fill in.

Usage (from the project folder):
    python tools/prepare_photos.py                 # raw-photos -> app assets
    python tools/prepare_photos.py path/to/photos  # a different source folder

Needs Pillow:  python -m pip install Pillow
For iPhone .heic photos also:  python -m pip install pillow-heif
"""

from __future__ import annotations

import hashlib
import json
import re
import sys
import unicodedata
from pathlib import Path

try:
    from PIL import Image, ImageOps
except ImportError:
    sys.exit("Pillow is missing. Install it with:  python -m pip install Pillow")

try:
    from pillow_heif import register_heif_opener

    register_heif_opener()
    HEIC = True
except ImportError:
    HEIC = False

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_SOURCE = ROOT / "raw-photos"
OUT_DIR = ROOT / "app" / "src" / "main" / "assets" / "memories"
INDEX = OUT_DIR / "memories.json"

MAX_SIDE = 1600
QUALITY = 84
EXTENSIONS = {".jpg", ".jpeg", ".png", ".webp"} | ({".heic", ".heif"} if HEIC else set())
CATS = ("kali", "mitura")
YEAR_RE = re.compile(r"(?<!\d)(19[89]\d|20[0-4]\d)(?!\d)")
DATE_IN_NAME_RE = re.compile(r"(?<!\d)(19[89]\d|20[0-4]\d)[-_]?(0[1-9]|1[0-2])[-_]?(0[1-9]|[12]\d|3[01])")
EXIF_DATETIME_ORIGINAL = 36867
EXIF_DATETIME = 306


def year_of(path: Path, rel: Path, image: Image.Image) -> int | None:
    # 1. A folder named like a year.
    for part in rel.parts[:-1]:
        if re.fullmatch(r"(19[89]\d|20[0-4]\d)", part.strip()):
            return int(part)
    # 2. The camera date.
    try:
        exif = image.getexif()
        stamp = exif.get_ifd(0x8769).get(EXIF_DATETIME_ORIGINAL) or exif.get(EXIF_DATETIME)
        if stamp:
            return int(str(stamp)[:4])
    except Exception:
        pass
    # 3. A date in the file name (IMG_20190512_123456.jpg).
    m = DATE_IN_NAME_RE.search(path.stem)
    if m:
        return int(m.group(1))
    # 4. A year anywhere in the folder names.
    for part in rel.parts[:-1]:
        m = YEAR_RE.search(part)
        if m:
            return int(m.group(1))
    return None


def cats_of(rel: Path) -> list[str]:
    # Drop the accents, so that Mițura, Mitzura and mitura all count.
    text = unicodedata.normalize("NFKD", str(rel).lower())
    text = "".join(ch for ch in text if not unicodedata.combining(ch)).replace("mitzura", "mitura")
    return [c for c in CATS if c in text]


def slug(text: str) -> str:
    s = re.sub(r"[^a-z0-9]+", "_", text.lower()).strip("_")
    return s[:60] or "photo"


def main() -> None:
    source = Path(sys.argv[1]).resolve() if len(sys.argv) > 1 else DEFAULT_SOURCE
    if not source.is_dir():
        sys.exit(f"Photo folder not found: {source}")

    existing: list[dict] = json.loads(INDEX.read_text(encoding="utf-8")) if INDEX.exists() else []
    by_source = {e.get("source"): e for e in existing if e.get("source")}
    used_names = {e["file"] for e in existing}
    hashes = {e["hash"]: e["source"] for e in existing if e.get("hash") and (OUT_DIR / e["file"]).exists()}

    files = sorted(p for p in source.rglob("*") if p.is_file() and p.suffix.lower() in EXTENSIONS)
    skipped_heic = [p for p in source.rglob("*") if p.suffix.lower() in {".heic", ".heif"}] if not HEIC else []
    added, kept, no_year, failed, duplicates = 0, 0, [], [], []

    for path in files:
        rel = path.relative_to(source)
        key = rel.as_posix()
        if key in by_source and (OUT_DIR / by_source[key]["file"]).exists():
            kept += 1
            continue
        digest = hashlib.md5(path.read_bytes()).hexdigest()
        if digest in hashes:
            duplicates.append(f"{key} (same as {hashes[digest]})")
            continue
        try:
            with Image.open(path) as im:
                year = year_of(path, rel, im)
                if year is None:
                    no_year.append(key)
                    continue
                im = ImageOps.exif_transpose(im)  # turn it the right way up before EXIF is dropped
                im = im.convert("RGB")
                im.thumbnail((MAX_SIDE, MAX_SIDE), Image.LANCZOS)

                name = f"{year}/{slug(path.stem)}.jpg"
                n = 2
                while name in used_names:
                    name = f"{year}/{slug(path.stem)}_{n}.jpg"
                    n += 1
                used_names.add(name)

                out = OUT_DIR / name
                out.parent.mkdir(parents=True, exist_ok=True)
                # Saved without EXIF, so no GPS location ends up in the app.
                im.save(out, "JPEG", quality=QUALITY, optimize=True, progressive=True)
        except Exception as e:  # a broken or unsupported file shouldn't stop the rest
            failed.append(f"{key} ({e})")
            continue

        entry = by_source.get(key, {})
        entry.update({
            "file": name,
            "year": year,
            "cats": entry.get("cats", cats_of(rel)),
            "caption_ro": entry.get("caption_ro", ""),
            "caption_en": entry.get("caption_en", ""),
            "source": key,
            "hash": digest,
        })
        hashes[digest] = key
        by_source[key] = entry
        if entry not in existing:
            existing.append(entry)
        added += 1

    # Drop entries whose photo is gone; keep the rest in year order.
    entries = [e for e in existing if (OUT_DIR / e["file"]).exists()]
    entries.sort(key=lambda e: (e["year"], e["file"]))
    INDEX.parent.mkdir(parents=True, exist_ok=True)
    INDEX.write_text(json.dumps(entries, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    size_mb = sum(p.stat().st_size for p in OUT_DIR.rglob("*.jpg")) / 1_000_000
    print(f"Added {added} photo(s), {kept} already done. {len(entries)} in the app, {size_mb:.1f} MB.")
    if duplicates:
        print("\nSkipped, already in the app:")
        for f in duplicates:
            print("  ", f)
    if no_year:
        print("\nNo year found for these. Put them in a folder named after the year (e.g. raw-photos/2017/):")
        for f in no_year:
            print("  ", f)
    if skipped_heic:
        print(f"\n{len(skipped_heic)} .heic photo(s) skipped. Install support with:  python -m pip install pillow-heif")
    if failed:
        print("\nCould not read:")
        for f in failed:
            print("  ", f)
    print(f"\nNow add captions in {INDEX.relative_to(ROOT)} (caption_ro / caption_en).")


if __name__ == "__main__":
    main()
