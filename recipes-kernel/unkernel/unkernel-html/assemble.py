#!/usr/bin/env python3
# SPDX-License-Identifier: MIT
"""Fill the placeholders of an HTML template.

assemble.py TEMPLATE OUTPUT NAME=FILE...

@@NAME@@ becomes the text of FILE; @@NAME:gzip@@ becomes FILE compressed with
gzip and encoded in base64.
"""
import base64
import gzip
import re
import sys
from pathlib import Path


def main():
    template, output, *pairs = sys.argv[1:]
    files = dict(pair.split("=", 1) for pair in pairs)

    def fill(match):
        data = Path(files[match[1]]).read_bytes()
        if match[2]:
            # mtime=0 keeps the output reproducible
            return base64.b64encode(gzip.compress(data, 9, mtime=0)).decode("ascii")
        # The text must not end the element it is placed in
        return re.sub(r"</(script|style)", r"<\\/\1", data.decode("utf-8"), flags=re.I)

    text = Path(template).read_text(encoding="utf-8")
    Path(output).write_text(re.sub(r"@@(\w+)(:gzip)?@@", fill, text), encoding="utf-8")


if __name__ == "__main__":
    main()
