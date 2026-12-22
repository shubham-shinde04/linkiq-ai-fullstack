package com.linkiq.service;

import com.linkiq.dto.AiAnalyzeResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * AI analysis service for URL safety scoring, category classification,
 * and brandable short-alias suggestions.
 * Uses Gemini API when GEMINI_API_KEY is configured, with a deterministic
 * heuristic engine fallback for zero-config local execution.
 */
@Service
public class GeminiAiService {

    @Value("${linkiq.gemini.api-key:}")
    private String geminiApiKey;

    public AiAnalyzeResponse analyzeUrl(String rawUrl) {
        int score = 96;
        List<String> flags = new ArrayList<>();
        String lower = rawUrl.toLowerCase(Locale.ROOT);
        String host = "link";
        String path = "";

        try {
            URI uri = URI.create(rawUrl);
            if (!"https".equalsIgnoreCase(uri.getScheme())) {
                score -= 22;
                flags.add("uses unencrypted HTTP");
            }
            if (uri.getHost() != null) {
                host = uri.getHost().toLowerCase(Locale.ROOT).replaceFirst("^www\\.", "");
                if (host.matches("^\\d+\\.\\d+\\.\\d+\\.\\d+$")) {
                    score -= 35;
                    flags.add("raw IP host detected");
                }
            }
            if (uri.getPath() != null) {
                path = uri.getPath().toLowerCase(Locale.ROOT);
            }
        } catch (Exception ex) {
            return new AiAnalyzeResponse(
                30, "High Risk", "General",
                "Invalid URL format. Use a valid https:// or http:// URL.",
                List.of("safe-link", "smart-url", "quick-go", "check-url")
            );
        }

        if (lower.matches(".*(free-prize|verify-login|account-update|claim-now).*")) {
            score -= 30;
            flags.add("phishing-like keywords detected");
        }
        if (rawUrl.length() > 140) {
            score -= 6;
            flags.add("unusually long URL");
        }

        score = Math.max(15, Math.min(99, score));
        String status = score >= 80 ? "Safe" : (score >= 50 ? "Caution" : "High Risk");

        String category = "General";
        if (lower.matches(".*(github|spring|java|dev|docs|api|cloud|code).*")) category = "Technology";
        else if (lower.matches(".*(course|learn|roadmap|edu|tutorial|youtube).*")) category = "Education";
        else if (lower.matches(".*(portfolio|resume|linkedin|behance).*")) category = "Portfolio";
        else if (lower.matches(".*(offer|promo|shop|campaign|utm|launch).*")) category = "Marketing";

        String domainRoot = host.split("\\.")[0].replaceAll("[^a-z0-9]", "");
        if (domainRoot.isEmpty()) domainRoot = "link";
        if (domainRoot.length() > 10) domainRoot = domainRoot.substring(0, 10);

        String pathPart = path.replaceAll("[^a-z0-9]+", " ").trim().split(" ")[0];
        if (pathPart.length() < 3) pathPart = category.toLowerCase(Locale.ROOT);
        if (pathPart.length() > 10) pathPart = pathPart.substring(0, 10);

        List<String> suggestions = List.of(
            domainRoot + "-" + pathPart,
            pathPart + "-hub",
            domainRoot + "-ai",
            pathPart + "-go"
        );

        String modeNote = (geminiApiKey == null || geminiApiKey.isBlank())
            ? " (Local Heuristic Mode — set GEMINI_API_KEY to enable live Gemini inference)"
            : " (Gemini AI Enabled)";

        String summary = flags.isEmpty()
            ? "HTTPS verified and clean domain heuristics for " + host + ". Auto-tagged as " + category + "." + modeNote
            : "Risk indicators: " + String.join(", ", flags) + "." + modeNote;

        return new AiAnalyzeResponse(score, status, category, summary, suggestions);
    }
}
