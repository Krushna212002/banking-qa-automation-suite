package com.banking.qa.utils;

import com.banking.qa.config.ConfigManager;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Generates negative and boundary-value test payloads for fund transfers using
 * Gemini REST API (Java 21 HttpClient + gemini-3.8-flash default) with deterministic fallbacks.
 */
public final class GeminiTestDataGenerator {

    private static final Logger LOG = LogManager.getLogger(GeminiTestDataGenerator.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public record NegativeTransferCase(
            String caseName,
            String fromAccount,
            String toAccount,
            String amount,
            String expectedErrorFragment
    ) {
    }

    private GeminiTestDataGenerator() {
    }

    public static List<NegativeTransferCase> generateNegativeTransferCases() {
        List<NegativeTransferCase> cases = new ArrayList<>(deterministicFallbackCases());
        String apiKey = ConfigManager.getGeminiApiKey();
        if (apiKey.isBlank()) {
            LOG.info("GEMINI_API_KEY not set; using deterministic BVA & negative transfer payloads.");
            return cases;
        }

        try {
            String model = ConfigManager.getGeminiModel();
            String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent";
            String prompt = """
                    Generate 2 JSON objects in a JSON array for negative boundary-value Indian Rupee (INR) banking fund transfer QA tests.
                    Customer context: Marathi retail & corporate profiles (e.g., Atharva Kulkarni ACC1001 in Pune, balance INR 85,000.00, daily_limit INR 25,000.00; Snehal Patil ACC1002 in Mumbai; Siddharth Sawant ACC1005 in Thane).
                    Valid active source account is ACC1005 (balance INR 215,000.00, daily_limit INR 75,000.00) and valid active target is ACC1006 (Madhuri Chitale, Kolhapur).
                    Each object must have keys: caseName, fromAccount, toAccount, amount, expectedErrorFragment.
                    Only test negative amounts, zero amount, or >2 decimal places in INR so expectedErrorFragment is a short phrase like 'greater than zero' or '2 decimal places'.
                    Return ONLY raw JSON array.
                    """;

            String requestBody = MAPPER.writeValueAsString(Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
            ));

            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonNode root = MAPPER.readTree(response.body());
                String rawText = root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");
                String cleaned = rawText.replaceAll("```json", "").replaceAll("```", "").trim();
                JsonNode arr = MAPPER.readTree(cleaned);
                if (arr.isArray()) {
                    for (JsonNode item : arr) {
                        String name = item.path("caseName").asText("AI_BVA_Case");
                        String from = item.path("fromAccount").asText("ACC1001");
                        String to = item.path("toAccount").asText("ACC1002");
                        String amt = item.path("amount").asText("-1.00");
                        String frag = item.path("expectedErrorFragment").asText("");
                        if (!from.isBlank() && !to.isBlank() && !amt.isBlank() && !frag.isBlank()) {
                            cases.add(new NegativeTransferCase("AI_" + name, from, to, amt, frag));
                        }
                    }
                    LOG.info("Appended AI-generated BVA test cases from Gemini model {}", model);
                }
            } else {
                LOG.warn("Gemini API returned HTTP {}; continuing with deterministic fallback payloads.", response.statusCode());
            }
        } catch (Exception e) {
            LOG.warn("Gemini API call unavailable ({}); continuing with deterministic fallback payloads.", e.getMessage());
        }

        return cases;
    }

    public static List<NegativeTransferCase> deterministicFallbackCases() {
        return List.of(
                new NegativeTransferCase("ZeroAmountBoundary", "ACC1005", "ACC1006", "0.00", "greater than zero"),
                new NegativeTransferCase("NegativeAmount", "ACC1005", "ACC1006", "-250.00", "greater than zero"),
                new NegativeTransferCase("ThreeDecimalPrecision", "ACC1005", "ACC1006", "125.555", "2 decimal places"),
                new NegativeTransferCase("SameAccountSelfTransfer", "ACC1005", "ACC1005", "100.00", "cannot be the same"),
                new NegativeTransferCase("FrozenDestinationAccount", "ACC1005", "ACC1004", "100.00", "FROZEN"),
                new NegativeTransferCase("ExceedsDailyLimit", "ACC1005", "ACC1006", "75000.01", "daily limit"),
                new NegativeTransferCase("ExceedsAvailableBalance", "ACC1003", "ACC1006", "999999.00", "Insufficient balance")
        );
    }
}
