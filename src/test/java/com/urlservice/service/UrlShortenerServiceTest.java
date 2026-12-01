package com.urlservice.service;

import com.urlservice.domain.ShortUrl;
import com.urlservice.exception.ShortUrlNotFoundException;
import com.urlservice.repository.ShortUrlRepository;
import com.urlservice.web.dto.ShortenResponse;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class UrlShortenerServiceTest {

    private final ShortUrlRepository repository = Mockito.mock(ShortUrlRepository.class);
    private final ShortCodeGenerator codeGenerator = Mockito.mock(ShortCodeGenerator.class);
    private final UrlShortenerService service =
            new UrlShortenerService(repository, codeGenerator, "http://localhost:8080");

    @Test
    void shorten_retriesOnCollision() {
        when(codeGenerator.generate()).thenReturn("abc123", "def456");
        when(repository.existsByShortCode("abc123")).thenReturn(true);
        when(repository.existsByShortCode("def456")).thenReturn(false);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ShortenResponse response = service.shorten("https://example.com");

        assertEquals("def456", response.shortCode());
        assertEquals("http://localhost:8080/def456", response.shortUrl());
        assertEquals("https://example.com", response.longUrl());
    }

    @Test
    void getByShortCode_returnsStoredUrl() {
        ShortUrl stored = new ShortUrl("xyz789", "https://example.com", Instant.now());
        when(repository.findByShortCode("xyz789")).thenReturn(Optional.of(stored));

        ShortenResponse response = service.getByShortCode("xyz789");

        assertEquals("xyz789", response.shortCode());
        assertEquals("https://example.com", response.longUrl());
    }

    @Test
    void getByShortCode_throwsWhenMissing() {
        when(repository.findByShortCode("missing")).thenReturn(Optional.empty());

        assertThrows(ShortUrlNotFoundException.class, () -> service.getByShortCode("missing"));
    }
}
