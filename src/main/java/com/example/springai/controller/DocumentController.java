package com.example.springai.controller;

import java.io.IOException;
import java.util.Base64;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.springai.model.AiResponse;
import com.example.springai.model.ClassificationRequest;
import com.example.springai.model.NerRequest;
import com.example.springai.service.DocumentAiService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
@Validated
public class DocumentController {

    private final DocumentAiService aiService;

    public DocumentController(DocumentAiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping(value = "/ocr", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public AiResponse ocr(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "language", required = false) String language,
            @RequestParam(value = "instructions", required = false) String instructions) {

        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file is empty");
        }

        String encoded;
        try {
            encoded = Base64.getEncoder().encodeToString(file.getBytes());
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to read uploaded file", ex);
        }

        String result = aiService.performOcr(encoded, language, instructions);
        return new AiResponse(result);
    }

    @PostMapping(value = "/classify", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public AiResponse classify(@Valid @RequestBody ClassificationRequest request) {
        String result = aiService.classifyDocument(request.text(), request.labels(), request.instructions());
        return new AiResponse(result);
    }

    @PostMapping(value = "/ner", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public AiResponse namedEntityRecognition(@Valid @RequestBody NerRequest request) {
        String result = aiService.extractEntities(request.text(), request.entities(), request.formatInstruction());
        return new AiResponse(result);
    }
}

