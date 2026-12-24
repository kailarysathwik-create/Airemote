"""Offline checks for the static browser demo. No camera access is required."""

from html.parser import HTMLParser
from pathlib import Path
import unittest
from urllib.parse import unquote, urlsplit


WEB_ROOT = Path(__file__).resolve().parents[1] / "www"


class PageParser(HTMLParser):
    def __init__(self):
        super().__init__()
        self.references = []
        self.camera_buttons = []

    def handle_starttag(self, tag, attrs):
        attributes = dict(attrs)
        for attribute in ("href", "src"):
            if attributes.get(attribute):
                self.references.append(attributes[attribute])
        if tag == "button" and "startCamera()" in attributes.get("onclick", ""):
            self.camera_buttons.append(attributes)


def parse_page(path):
    parser = PageParser()
    parser.feed(path.read_text(encoding="utf-8-sig"))
    return parser


class WebDemoTests(unittest.TestCase):
    def test_camera_control_is_a_labeled_button(self):
        buttons = parse_page(WEB_ROOT / "index.html").camera_buttons
        self.assertTrue(buttons, "The demo needs a keyboard-accessible camera button")
        self.assertTrue(buttons[0].get("aria-label"), "The camera button needs a label")

    def test_local_page_references_exist(self):
        missing = []
        for page in WEB_ROOT.glob("*.html"):
            for reference in parse_page(page).references:
                url = urlsplit(reference)
                if url.scheme or url.netloc or not url.path:
                    continue
                path = unquote(url.path)
                target = (WEB_ROOT / path.lstrip("/") if path.startswith("/")
                          else page.parent / path).resolve()
                if target.is_dir():
                    target /= "index.html"
                if not target.exists() and not target.suffix:
                    target = target.with_suffix(".html")
                if not target.is_file() or not target.is_relative_to(WEB_ROOT):
                    missing.append(f"{page.name}: {reference}")
        self.assertEqual([], missing)


if __name__ == "__main__":
    unittest.main()
