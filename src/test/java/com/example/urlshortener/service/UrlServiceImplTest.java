package com.example.urlshortener.service;

import com.example.urlshortener.entity.UrlMapping;
import com.example.urlshortener.exception.ResourceNotFoundException;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.service.cache.CacheService;
import com.example.urlshortener.service.impl.UrlServiceImpl;
import com.example.urlshortener.util.Base62Encoder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceImplTest {

    @Mock
    private UrlMappingRepository repository;

    @Mock
    private CacheService cacheService;

    @InjectMocks
    private UrlServiceImpl service;

    @Test
    void shouldReturnOriginalUrl() {

        UrlMapping url = new UrlMapping();

        url.setShortCode("abc");

        url.setOriginalUrl(
                "https://google.com"
        );

        url.setClickCount(0L);

        when(repository.findByShortCode("abc"))
                .thenReturn(Optional.of(url));

        UrlMapping result =
                service.getOriginalUrl("abc");

        assertEquals(
                "https://google.com",
                result.getOriginalUrl()
        );

        verify(repository, times(1))
                .save(any(UrlMapping.class));
    }

    @Test
    void shouldThrowExceptionWhenNotFound() {

        when(repository.findByShortCode("xyz"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getOriginalUrl("xyz")
        );
    }

    @Test
    void shouldThrowExceptionWhenExpired() {

        UrlMapping url = new UrlMapping();

        url.setShortCode("abc");

        url.setOriginalUrl(
                "https://google.com"
        );

        url.setClickCount(0L);

        url.setExpiresAt(
                LocalDateTime.now().minusDays(1)
        );

        when(repository.findByShortCode("abc"))
                .thenReturn(Optional.of(url));

        assertThrows(
                RuntimeException.class,
                () -> service.getOriginalUrl("abc")
        );
    }

    @Test
    void shouldEncodeBase62Correctly() {

        String encoded =
                Base62Encoder.encode(125L);

        assertNotNull(encoded);

        assertFalse(encoded.isBlank());
    }
}