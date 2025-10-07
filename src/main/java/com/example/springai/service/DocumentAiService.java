package com.example.springai.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class DocumentAiService {

    private static final String DEFAULT_LANGUAGE = "en";

    private final ChatClient chatClient;
    private final PromptTemplate ocrPrompt;
    private final PromptTemplate classificationPrompt;
    private final PromptTemplate nerPrompt;

    public DocumentAiService(
            ChatClient chatClient,
            @Value("classpath:prompts/ocr.st") Resource ocrResource,
            @Value("classpath:prompts/classify.st") Resource classifyResource,
            @Value("classpath:prompts/ner.st") Resource nerResource) {

        this.chatClient = chatClient;
        this.ocrPrompt = new PromptTemplate(ocrResource);
        this.classificationPrompt = new PromptTemplate(classifyResource);
        this.nerPrompt = new PromptTemplate(nerResource);
    }

    public String performOcr(String documentBase64, String language, String additionalInstructions) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("document", documentBase64);
        variables.put("language", language != null && !language.isBlank() ? language : DEFAULT_LANGUAGE);
        variables.put("instructions", additionalInstructions != null && !additionalInstructions.isBlank()
                ? additionalInstructions
                : "Follow standard OCR best practices and return plain text.");
        return chatClient.prompt(ocrPrompt.create(variables))
                .call()
                .content();
    }

    public String classifyDocument(String text, List<String> candidateLabels, String instructions) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("text", text);
        variables.put("labels", joinValues(candidateLabels));
        variables.put("instructions", instructions != null && !instructions.isBlank() ? instructions
                : "Choose the single best matching label.");
        return chatClient.prompt(classificationPrompt.create(variables))
                .call()
                .content();
    }

    public String extractEntities(String text, List<String> entityTypes, String formatInstruction) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("text", text);
        variables.put("entities", joinValues(entityTypes));
        variables.put("format", formatInstruction != null && !formatInstruction.isBlank() ? formatInstruction
                : "Return JSON array of objects with fields: type, value, span.");
        return chatClient.prompt(nerPrompt.create(variables))
                .call()
                .content();
    }

    private static String joinValues(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "None provided.";
        }
        StringJoiner joiner = new StringJoiner(", ");
        values.stream()
                .filter(value -> value != null && !value.isBlank())
                .forEach(joiner::add);
        String joined = joiner.toString();
        return joined.isBlank() ? "None provided." : joined;
    }
}
