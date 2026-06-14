package com.surya.urlshortener.service;

import com.surya.urlshortener.entity.Url;
import com.surya.urlshortener.repository.UrlRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UrlService {

    @Autowired
    private UrlRepository urlRepository;

    @Value("${app.base-url}")
    private String baseUrl;

    private static final String BASE62 =
        "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    // Generate a unique 6-character short code
    private String generateShortCode() {
        String shortCode;
        do {
            StringBuilder sb = new StringBuilder();
            long num = System.nanoTime();
            while (sb.length() < 6) {
                sb.append(BASE62.charAt((int)(num % 62)));
                num /= 62;
            }
            shortCode = sb.toString();
        } while (urlRepository.existsByShortCode(shortCode));
        return shortCode;
    }

    // Shorten a long URL
    public String shortenUrl(String originalUrl) {
        String shortCode = generateShortCode();
        Url url = new Url();
        url.setOriginalUrl(originalUrl);
        url.setShortCode(shortCode);
        url.setClickCount(0L);
        urlRepository.save(url);
        return baseUrl + "/" + shortCode;
    }

    // Get original URL and increment click count
    public Optional<String> getOriginalUrl(String shortCode) {
        Optional<Url> url = urlRepository.findByShortCode(shortCode);
        url.ifPresent(u -> {
            u.setClickCount(u.getClickCount() + 1);
            urlRepository.save(u);
        });
        return url.map(Url::getOriginalUrl);
    }

    // Get analytics for a short code
    public Optional<Url> getAnalytics(String shortCode) {
        return urlRepository.findByShortCode(shortCode);
    }
}