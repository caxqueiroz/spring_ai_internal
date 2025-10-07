#!/usr/bin/env python3
"""
Simple helper to exercise the Spring AI service:
1. Upload a document to /api/ocr.
2. Classify the OCR text via /api/classify.
3. Extract entities from the same OCR text via /api/ner.

Requires the `requests` package: `pip install requests`.
"""

from __future__ import annotations

import argparse
import json
from pathlib import Path
from typing import List, Optional

import requests


def call_ocr(
    base_url: str,
    document_path: Path,
    language: Optional[str],
    instructions: Optional[str],
) -> str:
    url = f"{base_url}/ocr"
    with document_path.open("rb") as fh:
        files = {"file": (document_path.name, fh, "application/octet-stream")}
        data = {}
        if language:
            data["language"] = language
        if instructions:
            data["instructions"] = instructions

        response = requests.post(url, files=files, data=data, timeout=60)

    response.raise_for_status()
    payload = response.json()
    return payload.get("result", "")


def call_classify(
    base_url: str,
    text: str,
    labels: List[str],
    instructions: Optional[str],
) -> str:
    url = f"{base_url}/classify"
    body = {
        "text": text,
        "labels": labels,
        "instructions": instructions,
    }
    response = requests.post(url, json=body, timeout=60)
    response.raise_for_status()
    payload = response.json()
    return payload.get("result", "")


def call_ner(
    base_url: str,
    text: str,
    entities: List[str],
    format_instruction: Optional[str],
) -> str:
    url = f"{base_url}/ner"
    body = {
        "text": text,
        "entities": entities,
        "formatInstruction": format_instruction,
    }
    response = requests.post(url, json=body, timeout=60)
    response.raise_for_status()
    payload = response.json()
    return payload.get("result", "")


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Call OCR, classification, and NER endpoints sequentially."
    )

    parser.add_argument(
        "document",
        type=Path,
        help="Path to the document to upload for OCR.",
    )
    parser.add_argument(
        "--base-url",
        default="http://localhost:8080/api",
        help="Base URL for the API (default: http://localhost:8080/api).",
    )
    parser.add_argument(
        "--language",
        help="Optional language hint passed to the OCR endpoint.",
    )
    parser.add_argument(
        "--ocr-instructions",
        help="Optional additional instructions for the OCR prompt.",
    )
    parser.add_argument(
        "--classify-instructions",
        help="Optional instructions for the classification prompt.",
    )
    parser.add_argument(
        "--ner-format",
        help="Optional formatting instruction for the NER prompt.",
    )
    parser.add_argument(
        "--label",
        dest="labels",
        action="append",
        help="Classification label. Repeat for multiple labels.",
    )
    parser.add_argument(
        "--entity",
        dest="entities",
        action="append",
        help="Entity type for NER. Repeat for multiple entities.",
    )

    return parser.parse_args()


def main() -> None:
    args = parse_args()

    if not args.document.exists():
        raise SystemExit(f"Document not found: {args.document}")

    labels = args.labels or ["identity_document", "invoice", "receipt"]
    entities = args.entities or ["PERSON", "ORG", "DATE", "TOTAL"]

    print(f"[1/3] Uploading {args.document} for OCR...")
    ocr_text = call_ocr(
        base_url=args.base_url,
        document_path=args.document,
        language=args.language,
        instructions=args.ocr_instructions,
    )
    print("OCR result preview:")
    print(json.dumps(ocr_text, ensure_ascii=False, indent=2))

    print("\n[2/3] Classifying OCR text...")
    classification = call_classify(
        base_url=args.base_url,
        text=ocr_text,
        labels=labels,
        instructions=args.classify_instructions,
    )
    print("Classification response:")
    print(json.dumps(classification, ensure_ascii=False, indent=2))

    print("\n[3/3] Extracting entities from OCR text...")
    ner_result = call_ner(
        base_url=args.base_url,
        text=ocr_text,
        entities=entities,
        format_instruction=args.ner_format,
    )
    print("NER response:")
    print(json.dumps(ner_result, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
