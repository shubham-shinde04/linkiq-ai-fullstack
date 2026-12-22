package com.linkiq.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "click_events")
public class ClickEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "short_url_id", nullable = false)
    private ShortUrl shortUrl;

    private boolean viaQr;

    @Column(length = 120)
    private String userAgent;

    @Column(length = 200)
    private String referrer;

    private LocalDateTime clickedAt = LocalDateTime.now();

    public ClickEvent() {}

    public ClickEvent(ShortUrl shortUrl, boolean viaQr, String userAgent, String referrer) {
        this.shortUrl = shortUrl;
        this.viaQr = viaQr;
        this.userAgent = userAgent;
        this.referrer = referrer;
    }

    public Long getId() { return id; }
    public ShortUrl getShortUrl() { return shortUrl; }
    public boolean isViaQr() { return viaQr; }
    public String getUserAgent() { return userAgent; }
    public String getReferrer() { return referrer; }
    public LocalDateTime getClickedAt() { return clickedAt; }
}
