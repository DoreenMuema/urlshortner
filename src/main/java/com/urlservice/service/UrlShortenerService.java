package com.urlservice.service;

import com.urlservice.domain.ShortUrl;
import com.urlservice.exception.ShortUrlNotFoundException;
import com.urlservice.repository.ShortUrlRepository;
import com.urlservice.web.dto.ShortenResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class UrlShortenerService {

    private final ShortUrlRepository repository;
    private final ShortCodeGenerator codeGenerator;
    private final String baseUrl;

    public UrlShortenerService(ShortUrlRepository repository,
                                ShortCodeGenerator codeGenerator,
                                @Value("${app.base-url}") String baseUrl) {
        this.repository = repository;
        this.codeGenerator = codeGenerator;
        this.baseUrl = baseUrl;
    }

    public ShortenResponse shorten(String longUrl) {
        String shortCode = codeGenerator.generate();
        while (repository.existsByShortCode(shortCode)) {
            shortCode = codeGenerator.generate();
        }

        ShortUrl saved = repository.save(new ShortUrl(shortCode, longUrl, Instant.now()));
        return toResponse(saved);
    }

    public ShortenResponse getByShortCode(String shortCode) {
        ShortUrl shortUrl = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ShortUrlNotFoundException(shortCode));
        return toResponse(shortUrl);
    }

    private ShortenResponse toResponse(ShortUrl shortUrl) {
        return new ShortenResponse(
                shortUrl.getShortCode(),
                baseUrl + "/" + shortUrl.getShortCode(),
                shortUrl.getLongUrl(),
                shortUrl.getCreatedAt()
        );
    }
}
