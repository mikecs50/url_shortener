package com.urlshortener.url_shortener.controller;

import java.net.URI;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.urlshortener.url_shortener.dto.CreateShortUrlRequest;
import com.urlshortener.url_shortener.dto.CreateShortUrlResponse;
import com.urlshortener.url_shortener.service.UrlService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/")
public class UrlController {
    private UrlService service;
    
    @Autowired
    public UrlController(UrlService service) {
        this.service = service;
    }

    @PostMapping("/api/shorten")
    public CreateShortUrlResponse shorten(@RequestBody @Valid CreateShortUrlRequest request) {
        String shortCode = service.createShortUrl(request.getUrl());
        CreateShortUrlResponse response = new CreateShortUrlResponse(shortCode, request.getUrl());
        return response;
    }

    @GetMapping("/s/{shortCode}")
    public ResponseEntity<?> redirect(@PathVariable String shortCode) {
        String originalUrl = service.getOriginalUrl(shortCode);
        // Redireciona com 302
        return ResponseEntity.status(302).location(URI.create(originalUrl)).build();
    }
}
