package com.urlShortener.controller;

import com.urlShortener.dto.ShortenRequest;
import com.urlShortener.utls.GlobalExceptions;
import com.urlShortener.service.UrlShortenerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api")
public class UrlController {

    @Value("${app.base-url}")
    private String baseUrl;

    private final UrlShortenerService urlShortenerService;

    public UrlController(UrlShortenerService service){
        this.urlShortenerService = service;
    }

    @PostMapping("/Shorten")
    public ResponseEntity<Void> shorten(
            @Valid @RequestBody ShortenRequest request,
            @RequestParam(required = false) String alias
    ){
        String shortCode = urlShortenerService.createShortUrl(request.getLongUrl(),alias);
        String shortUrl = baseUrl+"/"+shortCode;
//        int x =1 ;
//        if(x==1){
//            throw new RuntimeException("Chech");
//        }
        return ResponseEntity.status(HttpStatus.SEE_OTHER)
                .location(URI.create(shortUrl))
                .build();
    }

    @GetMapping("/{ShortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String ShortCode){
        String longUrl = urlShortenerService.getLongUrl(ShortCode);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(longUrl))
                .build();
    }

}
