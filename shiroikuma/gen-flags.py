#!/usr/bin/env python3
"""The flags of the App language picker, as bundled images.

One PNG per listed language's country, drawn from Google's Noto Color Emoji (SIL Open Font
License) — never left to the phone's own emoji font, which may lack flags or draw them differently.

    python3 shiroikuma/gen-flags.py     # writes app/src/doksho/res/drawable-nodpi/doksho_flag_*.png

Run it again when a language joins the list in shiroikuma/doksho/DokshoLanguage.java: add its
country here. "System default" and a language without a country show the globe glyph the app has.
"""
import os
import sys

from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/noto/NotoColorEmoji.ttf"
OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "doksho", "res", "drawable-nodpi")
COUNTRIES = ("JP US EG BY BG ES CZ DE GR IR FI FR IE IL IN HU ID IT KZ KR VA LT NL NO PL PT RO RU "
             "SK SE TZ TH TR UA VN CN TW").split()
SIZE = (136, 128)


def main() -> int:
    font = ImageFont.truetype(FONT, 109)
    os.makedirs(OUT, exist_ok=True)
    for country in COUNTRIES:
        flag = "".join(chr(0x1F1E6 + ord(letter) - ord("A")) for letter in country)
        image = Image.new("RGBA", SIZE, (0, 0, 0, 0))
        draw = ImageDraw.Draw(image)
        box = draw.textbbox((0, 0), flag, font=font, embedded_color=True)
        x = (SIZE[0] - (box[2] - box[0])) // 2 - box[0]
        y = (SIZE[1] - (box[3] - box[1])) // 2 - box[1]
        draw.text((x, y), flag, font=font, embedded_color=True)
        # "in" and "id"/"is" style names are fine as resources; "do"/"in" are Java keywords only in code
        image.save(os.path.join(OUT, f"doksho_flag_{country.lower()}.png"), optimize=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
