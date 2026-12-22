package com.linkiq.dto;

import java.util.List;

public record AiAnalyzeResponse(
    int safetyScore,
    String safetyStatus,
    String category,
    String summary,
    List<String> suggestions
) {}
