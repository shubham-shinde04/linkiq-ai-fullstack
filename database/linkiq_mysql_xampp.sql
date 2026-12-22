-- LinkIQ AI URL Shortener — MySQL Schema for XAMPP / phpMyAdmin
-- Open http://localhost/phpmyadmin -> Import -> Select this file -> Go

CREATE DATABASE IF NOT EXISTS linkiq_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE linkiq_db;

CREATE TABLE IF NOT EXISTS short_urls (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    short_code VARCHAR(32) NOT NULL UNIQUE,
    original_url VARCHAR(2048) NOT NULL,
    title VARCHAR(160) NOT NULL,
    category VARCHAR(40) NOT NULL,
    safety_score INT NOT NULL DEFAULT 95,
    safety_status VARCHAR(24) DEFAULT 'Safe',
    ai_summary VARCHAR(500),
    click_count BIGINT NOT NULL DEFAULT 0,
    qr_scan_count BIGINT NOT NULL DEFAULT 0,
    expiry_date DATE NULL,
    max_clicks INT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_short_code (short_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS click_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    short_url_id BIGINT NOT NULL,
    via_qr TINYINT(1) NOT NULL DEFAULT 0,
    user_agent VARCHAR(120),
    referrer VARCHAR(200),
    clicked_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_click_short_url
      FOREIGN KEY (short_url_id) REFERENCES short_urls(id)
      ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Sample permanent records
INSERT IGNORE INTO short_urls (short_code, original_url, title, category, safety_score, safety_status, ai_summary, click_count, qr_scan_count)
VALUES
('spring-ai', 'https://spring.io/projects/spring-ai', 'Spring AI Docs', 'Technology', 98, 'Safe', 'HTTPS verified clean domain.', 54, 16),
('java-roadmap', 'https://roadmap.sh/java', 'Java Developer Roadmap', 'Education', 96, 'Safe', 'HTTPS verified clean domain.', 41, 12);
