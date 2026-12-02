package com.banking.qa.ai;

import com.banking.qa.utils.ConfigReader;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Generates structured BVA & negative financial test payloads via Gemini REST API (Java 21 HttpClient + Jackson).
 * Includes strict JSON schema validation, suite-level in-memory caching, and deterministic fallback payloads.
 */
public final class GeminiTestDataGenerator {

    private static final Logger LOG = LogManager.getLogger(GeminiTestDataGenerator.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final AtomicReference<List<TransferPayload>> CACHE = new AtomicReference<>();
    private static final Set<String> VALID_TEST_ACCOUNTS = Set.of("ACC1001", "ACC1002", "ACC1003");
    private static final String DEFAULT_GEMINI_MODEL = "gemini-3.8-flash";

    private GeminiTestDataGenerator() {
    }

    public static synchronized List<TransferPayload> getNegativeTransferPayloads() {
        List<TransferPayload> cached = CACHE.get();
        if (cached != null) {
            return cached;
        }

        String apiKey = ConfigReader.getGeminiApiKey();
        if (apiKey.isBlank()) {
            LOG.info("GEMINI_API_KEY not configured; using deterministic fallback BVA/negative payloads.");
            List<TransferPayload> fallback = deterministicFallbackPayloads();
            CACHE.set(fallback);
            return fallback;
        }

        try {
            List<TransferPayload> aiPayloads = fetchFromGemini(apiKey);
            if (isValidDataset(aiPayloads)) {
                LOG.info("Generated and validated {} AI negative transfer payloads using model '{}'.",
                        aiPayloads.size(), ConfigReader.getGeminiModel());
                CACHE.set(aiPayloads);
                return aiPayloads;
            }
            LOG.warn("Gemini payload failed strict validation checks; falling back to deterministic payloads.");
        } catch (Exception e) {
            LOG.warn("Gemini API call unavailable or rate-limited ({}); using deterministic fallback payloads.",
                    e.getMessage());
        }

        List<TransferPayload> fallback = deterministicFallbackPayloads();
        CACHE.set(fallback);
        return fallback;
    }

    private static List<TransferPayload> fetchFromGemini(String apiKey) throws Exception {
        String model = ConfigReader.getGeminiModel();
        if (isBlank(model)) {
            model = DEFAULT_GEMINI_MODEL;
        }
        int timeoutSeconds = ConfigReader.getInt("gemini.timeout.seconds", 15);
        String endpoint = String.format(
                "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent", model);

        String prompt = """
                Generate exactly 8 boundary-value and negative fund-transfer test cases as a JSON array.
                Available accounts:
                - ACC1001: balance 50000.00, daily_limit 25000.00, status ACTIVE
                - ACC1002: balance 15000.00, daily_limit 25000.00, status ACTIVE
                - ACC1003: balance 25000.00, daily_limit 10000.00, status FROZEN

                Cover these 8 scenarios (1 each):
                1. Zero amount (expectedErrorSnippet: "greater than zero")
                2. Negative amount (expectedErrorSnippet: "greater than zero")
                3. More than 2 decimal places e.g. "10.125" (expectedErrorSnippet: "2 decimal")
                4. Malformed non-numeric amount e.g. "ABC_100" (expectedErrorSnippet: "numeric")
                5. Exceeding daily transfer limit from ACC1001 -> ACC1002 e.g. "25000.01" (expectedErrorSnippet: "daily transfer limit")
                6. Over-balance transfer from ACC1002 -> ACC1001 e.g. "15000.01" (expectedErrorSnippet: "insufficient balance")
                7. Same-account transfer ACC1001 -> ACC1001 amount "100.00" (expectedErrorSnippet: "Same-account")
                8. Frozen account transfer ACC1003 -> ACC1002 amount "100.00" (expectedErrorSnippet: "FROZEN")

                Return ONLY a JSON array of objects with exact keys:
                scenarioName, category, fromAccount, toAccount, amount, expectedErrorSnippet
                """;

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of(
                        "temperature", 0.1,
                        "responseMimeType", "application/json"
                )
        );

        String bodyJson = MAPPER.writeValueAsString(requestBody);
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(timeoutSeconds))
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(bodyJson))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("HTTP " + response.statusCode() + " from Gemini API");
        }

        JsonNode root = MAPPER.readTree(response.body());
        JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
        if (textNode.isMissingNode() || textNode.asText().isBlank()) {
            throw new IllegalStateException("Empty Gemini response content");
        }

        String rawJson = stripCodeFences(textNode.asText());
        return MAPPER.readValue(rawJson, new TypeReference<>() {
        });
    }

    private static boolean isValidDataset(List<TransferPayload> payloads) {
        if (payloads == null || payloads.size() < 6) {
            return false;
        }
        for (TransferPayload p : payloads) {
            if (isBlank(p.scenarioName())
                    || isBlank(p.category())
                    || !VALID_TEST_ACCOUNTS.contains(p.fromAccount())
                    || !VALID_TEST_ACCOUNTS.contains(p.toAccount())
                    || p.amount() == null
                    || isBlank(p.expectedErrorSnippet())) {
                return false;
            }
        }
        return true;
    }

    private static String stripCodeFences(String raw) {
        String trimmed = raw.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            int lastFence = trimmed.lastIndexOf("```");
            if (firstNewline > 0 && lastFence > firstNewline) {
                return trimmed.substring(firstNewline + 1, lastFence).trim();
            }
        }
        return trimmed;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static List<TransferPayload> deterministicFallbackPayloads() {
        return List.of(
                new TransferPayload("Zero Transfer Amount", "BVA_ZERO",
                        "ACC1001", "ACC1002", "0", "greater than zero"),
                new TransferPayload("Negative Transfer Amount", "NEGATIVE_AMOUNT",
                        "ACC1001", "ACC1002", "-250.00", "greater than zero"),
                new TransferPayload("Excessive Decimal Precision", "PRECISION_BVA",
                        "ACC1001", "ACC1002", "10.125", "2 decimal"),
                new TransferPayload("Malformed Non-Numeric Amount", "MALFORMED_INPUT",
                        "ACC1001", "ACC1002", "ABC_100", "numeric"),
                new TransferPayload("Exceed Daily Transfer Limit", "DAILY_LIMIT_BVA",
                        "ACC1001", "ACC1002", "25000.01", "daily transfer limit"),
                new TransferPayload("Insufficient Account Balance", "OVER_BALANCE",
                        "ACC1002", "ACC1001", "15000.01", "insufficient balance"),
                new TransferPayload("Same Account Self Transfer", "BUSINESS_RULE",
                        "ACC1001", "ACC1001", "100.00", "Same-account"),
                new TransferPayload("Frozen Source Account Transfer", "ACCOUNT_STATE",
                        "ACC1003", "ACC1002", "100.00", "FROZEN")
        );
    }
}
