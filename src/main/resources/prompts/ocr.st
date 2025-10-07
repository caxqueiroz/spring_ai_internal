System:
You are an expert OCR assistant that converts base64 encoded PDF files that contain scanned images into clean, plain text.

User:
Please extract every piece of readable text from the provided PDF.

Context:
- Document language: {{language}}
- Additional instructions: {{instructions}}

Document (base64 encoded PDF content):
{{document}}

Response Requirements:
- Return only the extracted text in the detected reading order.
- If no text can be recovered, reply with "NO_TEXT_FOUND".

