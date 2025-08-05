package co.in.humancloud.llms.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
public class LlmCompareService {
    @Value("${openai.api.key}")
    private String openaiApiKey;

    @Value("${anthropic.api.key}")
    private String anthropicApiKey;

    @Value("${huggingface.api.key}")
    private String huggingfaceApiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void compareLlms(String prompt) throws IOException {
        String openaiResponse = callOpenAi(prompt);
        String claudeResponse = callClaude(prompt);
        String hfResponse = callHuggingFace(prompt);

        System.out.println("OpenAI GPT-3.5 Response:\n" + openaiResponse);
        System.out.println("\nClaude Response:\n" + claudeResponse);
        System.out.println("\nHuggingFace Response:\n" + hfResponse);

        String discussion = "# LLM Comparison\n\n" +
                "## Prompt\n" + prompt + "\n\n" +
                "## OpenAI GPT-3.5 Response\n" + openaiResponse + "\n\n" +
                "## Claude Response\n" + claudeResponse + "\n\n" +
                "## HuggingFace Response\n" + hfResponse + "\n\n" +
                "## Discussion\n" + compareDiscussion(openaiResponse, claudeResponse, hfResponse);

        try (FileWriter writer = new FileWriter("llm_comparison_report.md")) {
            writer.write(discussion);
        }
    }

    private String callOpenAi(String prompt) {
        String url = "https://api.openai.com/v1/chat/completions";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(openaiApiKey);

        Map<String, Object> body = new HashMap<>();
        body.put("model", "gpt-3.5-turbo");
        body.put("messages", new Object[] { Map.of("role", "user", "content", prompt) });
        body.put("max_tokens", 512);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            JsonNode root = objectMapper.readTree(response.getBody());
            return root.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            return "OpenAI API error: " + e.getMessage();
        }
    }

    private String callClaude(String prompt) {
        String url = "https://api.anthropic.com/v1/messages";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", anthropicApiKey);
        headers.set("anthropic-version", "2023-06-01");

        Map<String, Object> body = new HashMap<>();
        body.put("model", "claude-3-sonnet-20240229");
        body.put("max_tokens", 512);
        body.put("messages", new Object[] { Map.of("role", "user", "content", prompt) });
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            JsonNode root = objectMapper.readTree(response.getBody());
            return root.path("content").get(0).path("text").asText();
        } catch (Exception e) {
            return "Claude API error: " + e.getMessage();
        }
    }

    private String compareDiscussion(String openai, String claude, String hf) {
        // Simple auto-discussion placeholder
        StringBuilder sb = new StringBuilder();
        sb.append("OpenAI length: ").append(openai.length()).append(", Claude length: ").append(claude.length()).append(", HuggingFace length: ").append(hf.length()).append(". ");
        if (openai.length() > claude.length() && openai.length() > hf.length()) {
            sb.append("OpenAI's response is the most detailed. ");
        } else if (claude.length() > openai.length() && claude.length() > hf.length()) {
            sb.append("Claude's response is the most detailed. ");
        } else if (hf.length() > openai.length() && hf.length() > claude.length()) {
            sb.append("HuggingFace's response is the most detailed. ");
        } else {
            sb.append("Responses are similar in length. ");
        }
        sb.append("Review for differences in reasoning, formatting, and clarity.");
        return sb.toString();
    }

    private String callHuggingFace(String prompt) {
        String url = "https://api-inference.huggingface.co/models/gpt2"; // You can change to another model if desired
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + huggingfaceApiKey);

        Map<String, Object> body = new HashMap<>();
        body.put("inputs", prompt);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            JsonNode root = objectMapper.readTree(response.getBody());
            if (root.isArray() && root.size() > 0) {
                return root.get(0).path("generated_text").asText();
            }
            return "HuggingFace API returned no text.";
        } catch (Exception e) {
            return "HuggingFace API error: " + e.getMessage();
        }
    }
}
