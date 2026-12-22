package com.linkiq.service;

import com.linkiq.dto.AiAnalyzeResponse;
import com.linkiq.dto.CreateUrlRequest;
import com.linkiq.model.ClickEvent;
import com.linkiq.model.ShortUrl;
import com.linkiq.repository.ClickEventRepository;
import com.linkiq.repository.ShortUrlRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class UrlService {

    private final ShortUrlRepository shortUrlRepo;
    private final ClickEventRepository clickEventRepo;
    private final Base62Encoder encoder;
    private final GeminiAiService aiService;

    public UrlService(ShortUrlRepository shortUrlRepo,
                      ClickEventRepository clickEventRepo,
                      Base62Encoder encoder,
                      GeminiAiService aiService) {
        this.shortUrlRepo = shortUrlRepo;
        this.clickEventRepo = clickEventRepo;
        this.encoder = encoder;
        this.aiService = aiService;
    }

    @Transactional
    public ShortUrl createShortUrl(CreateUrlRequest req) {
        String finalUrl = req.originalUrl().trim();
        if (req.utmSource() != null && !req.utmSource().isBlank()) {
            String sep = finalUrl.contains("?") ? "&" : "?";
            finalUrl += sep + "utm_source=" + URLEncoder.encode(req.utmSource().trim(), StandardCharsets.UTF_8);
        }

        String code;
        if (req.customAlias() != null && !req.customAlias().isBlank()) {
            code = req.customAlias().trim().toLowerCase();
            if (shortUrlRepo.existsByShortCode(code)) {
                throw new IllegalArgumentException("Alias already exists: " + code);
            }
        } else {
            do {
                code = encoder.generateCode(6);
            } while (shortUrlRepo.existsByShortCode(code));
        }

        AiAnalyzeResponse ai = aiService.analyzeUrl(finalUrl);

        ShortUrl entity = new ShortUrl();
        entity.setShortCode(code);
        entity.setOriginalUrl(finalUrl);
        entity.setTitle((req.title() == null || req.title().isBlank()) ? ai.category() + " Link (" + code + ")" : req.title().trim());
        entity.setCategory(ai.category());
        entity.setSafetyScore(ai.safetyScore());
        entity.setSafetyStatus(ai.safetyStatus());
        entity.setAiSummary(ai.summary());
        entity.setExpiryDate(req.expiryDate());
        entity.setMaxClicks(req.maxClicks());

        return shortUrlRepo.save(entity);
    }

    public List<ShortUrl> getAllUrls() {
        return shortUrlRepo.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public ShortUrl resolveAndTrack(String code, boolean viaQr, String userAgent, String referrer) {
        ShortUrl url = shortUrlRepo.findByShortCode(code)
            .orElseThrow(() -> new IllegalArgumentException("Short link not found: " + code));

        if (!url.isActive()) {
            throw new IllegalStateException("Short link is inactive.");
        }
        if (url.getExpiryDate() != null && url.getExpiryDate().isBefore(LocalDate.now())) {
            throw new IllegalStateException("Short link has expired.");
        }
        if (url.getMaxClicks() != null && url.getClickCount() >= url.getMaxClicks()) {
            throw new IllegalStateException("Short link has reached its maximum click limit.");
        }

        url.setClickCount(url.getClickCount() + 1);
        if (viaQr) {
            url.setQrScanCount(url.getQrScanCount() + 1);
        }
        shortUrlRepo.save(url);
        clickEventRepo.save(new ClickEvent(url, viaQr, userAgent, referrer));
        return url;
    }

    @Transactional
    public void deleteByCode(String code) {
        shortUrlRepo.findByShortCode(code).ifPresent(shortUrlRepo::delete);
    }

    public Map<String, Object> getAnalyticsSummary() {
        List<ShortUrl> all = shortUrlRepo.findAll();
        long totalLinks = all.size();
        long totalClicks = all.stream().mapToLong(ShortUrl::getClickCount).sum();
        long totalQrScans = all.stream().mapToLong(ShortUrl::getQrScanCount).sum();
        long safeCount = all.stream().filter(u -> "Safe".equalsIgnoreCase(u.getSafetyStatus())).count();
        int safetyPassRate = totalLinks == 0 ? 100 : (int) Math.round((safeCount * 100.0) / totalLinks);

        return Map.of(
            "totalLinks", totalLinks,
            "totalClicks", totalClicks,
            "totalQrScans", totalQrScans,
            "safetyPassRate", safetyPassRate
        );
    }
}
