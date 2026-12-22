package com.linkiq.controller;

import com.linkiq.dto.AiAnalyzeResponse;
import com.linkiq.dto.CreateUrlRequest;
import com.linkiq.model.ShortUrl;
import com.linkiq.service.GeminiAiService;
import com.linkiq.service.QrCodeService;
import com.linkiq.service.UrlService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class UrlController {

    private final UrlService urlService;
    private final GeminiAiService aiService;
    private final QrCodeService qrService;

    @Value("${linkiq.base-url:http://localhost:8080}")
    private String baseUrl;

    public UrlController(UrlService urlService, GeminiAiService aiService, QrCodeService qrService) {
        this.urlService = urlService;
        this.aiService = aiService;
        this.qrService = qrService;
    }

    @PostMapping("/api/urls")
    public ResponseEntity<?> create(@Valid @RequestBody CreateUrlRequest request) {
        try {
            ShortUrl created = urlService.createShortUrl(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/api/urls")
    public List<ShortUrl> listAll() {
        return urlService.getAllUrls();
    }

    @DeleteMapping("/api/urls/{code}")
    public ResponseEntity<Void> delete(@PathVariable String code) {
        urlService.deleteByCode(code);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/ai/analyze")
    public AiAnalyzeResponse analyze(@RequestBody Map<String, String> body) {
        String url = body.getOrDefault("url", "");
        return aiService.analyzeUrl(url);
    }

    @GetMapping("/api/analytics/summary")
    public Map<String, Object> analyticsSummary() {
        return urlService.getAnalyticsSummary();
    }

    @GetMapping(value = "/api/urls/{code}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qrCode(
            @PathVariable String code,
            @RequestParam(defaultValue = "320") int size,
            @RequestParam(defaultValue = "0F172A") String fg,
            @RequestParam(defaultValue = "FFFFFF") String bg) throws Exception {
        String redirectUrl = baseUrl + "/r/" + code + "?src=qr";
        byte[] png = qrService.generatePngQr(redirectUrl, size, fg, bg);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=linkiq-" + code + ".png")
            .contentType(MediaType.IMAGE_PNG)
            .body(png);
    }

    @GetMapping("/r/{code}")
    public ResponseEntity<Void> redirect(
            @PathVariable String code,
            @RequestParam(required = false) String src,
            HttpServletRequest request) {
        boolean viaQr = "qr".equalsIgnoreCase(src);
        ShortUrl url = urlService.resolveAndTrack(
            code,
            viaQr,
            request.getHeader("User-Agent"),
            request.getHeader("Referer")
        );
        return ResponseEntity.status(HttpStatus.FOUND)
            .location(URI.create(url.getOriginalUrl()))
            .build();
    }
}
