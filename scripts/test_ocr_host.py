#!/usr/bin/env python3
"""Optional synthetic text smoke using the existing pinned OCR language files.
Requires Pillow (RAQM with shaping) and Tesseract CLI 5.x; not Android acceptance.
"""
from pathlib import Path
import tempfile
import subprocess
import hashlib
from PIL import Image, ImageDraw, ImageFont, features

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'app/src/main/assets'
MODELS = ASSETS / 'tessdata'
FONT = ROOT / 'app/src/main/res/font/noto_sans_arabic.ttf'
HASHES = {'ara': 'e3206d3dc87fd50c24a0fb9f01838615911d25168f4e64415244b67d2bb3e729',
          'eng': '7d4322bd2a7749724879683fc3912cb542f19906c83bcc1a52132556427170b2'}

def recognize(image, lang, psm, filename):
    image.save(filename, dpi=(300, 300))
    output = subprocess.check_output(['tesseract', str(filename), 'stdout', '--tessdata-dir', str(MODELS), '-l', lang, '--psm', str(psm)], text=True)
    return ' '.join(output.split())

if __name__ == '__main__':
    if not features.check('raqm'):
        raise RuntimeError('Arabic shaping support required')
    for lang, digest in HASHES.items():
        if hashlib.sha256((MODELS / (lang + '.traineddata')).read_bytes()).hexdigest() != digest:
            raise RuntimeError('Model checksum mismatch: ' + lang)
    with tempfile.TemporaryDirectory() as tmp:
        tmp = Path(tmp)
        image = Image.new('RGB', (1100, 250), 'white')
        ImageDraw.Draw(image).text((550, 125), 'MADAR LOCAL OCR', anchor='mm', font=ImageFont.truetype(str(FONT), 80), fill='black', direction='ltr')
        english = recognize(image, 'eng', 7, tmp / 'eng.png')
        assert english == 'MADAR LOCAL OCR', repr(english)
        image = Image.new('RGB', (800, 180), 'white')
        draw = ImageDraw.Draw(image)
        font = ImageFont.truetype(str(FONT), 48)
        draw.text((750, 35), 'الجمهورية اليمنية', font=font, fill='black', anchor='ra', direction='rtl')
        draw.text((750, 100), 'السلام عليكم ورحمة الله', font=font, fill='black', anchor='ra', direction='rtl')
        arabic = recognize(image, 'ara', 3, tmp / 'ara.png')
        assert arabic == 'الجمهورية اليمنية السلام عليكم ورحمة الله', repr(arabic)
        print('PASS 2 exact synthetic OCR samples, host CLI only; no broad accuracy claim')
