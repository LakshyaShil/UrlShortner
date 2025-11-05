package com.urlShortener.service;

import com.urlShortener.Repository.UrlMappingRepository;
import com.urlShortener.config.Base62;
import com.urlShortener.model.UrlMapping;
import com.urlShortener.utls.DuplicateAliasException;
import com.urlShortener.utls.UrlNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class UrlShortenerService {

    private final UrlMappingRepository repository;
    private final StringRedisTemplate redisTemplate;
    private static final String ID_KEY = "url:nextId";
    private static final Duration CACHE_TTL = Duration.ofDays(7);


    public UrlShortenerService(UrlMappingRepository repository, StringRedisTemplate redisTemplate){
        this.repository=repository;
        this.redisTemplate = redisTemplate;
    }
    Random random = new Random();


    @Transactional
    public String createShortUrl(String longUrl,String alias){
        if(alias!=null && !alias.isBlank()){
            validateAlias(alias);

            UrlMapping mapping = new UrlMapping(longUrl,alias);
            try{
                UrlMapping saved = repository.save(mapping);
                redisTemplate.opsForValue().set(alias,longUrl,CACHE_TTL);
                return saved.getShortCode();
            }catch (DataIntegrityViolationException e){
                throw new DuplicateAliasException("Alias already in use: " + alias);
            }
        }else {
            Long id = redisTemplate.opsForValue().increment(ID_KEY);
            if(id==null){
                throw new IllegalArgumentException("Failed to generate id from Redis");
            }
            String shortCode = Base62.encode(id);
            UrlMapping mapping = new UrlMapping(longUrl,shortCode);
            repository.save(mapping);

            redisTemplate.opsForValue().set(shortCode,longUrl,CACHE_TTL);
            return shortCode;
        }
    }

//    @Transactional
//    public String getLongUrl(String shortUrl){
//
//        String longUrl = redisTemplate.opsForValue().get(shortUrl);
//        if(longUrl!=null) return longUrl;
//
//        Optional<UrlMapping> mapping = repository.findByShortCode(shortUrl);
//        if(mapping.isPresent()){
//            longUrl = mapping.get().getLongUrl();
//            redisTemplate.opsForValue().set(shortUrl,longUrl,CACHE_TTL);
//            return longUrl;
//        }
//       throw new UrlNotFoundException("URL not found for code: " + shortUrl);
//    }

    @Cacheable(value = "urls", key = "#shortUrl")
    public String getLongUrl(String shortUrl) {
        return repository.findByShortCode(shortUrl)
                .map(UrlMapping::getLongUrl)
                .orElseThrow(() -> new UrlNotFoundException("URL not found for code: " + shortUrl));
    }

    private void validateAlias(String alias) {
        if (!alias.matches("^[A-Za-z0-9_-]{1,100}$")) {
            throw new IllegalArgumentException("Invalid alias format");
        }
    }

//    private String randomKey(String longUrl){
//        String s = "qwertyuiopasdfghjklzxcvbnmQWERTYUIOPASDFGHJKLZXCVBNM1234567890";
//
//        StringBuilder shortCode = new StringBuilder();
//        for(int i=0;i<6;i++){
//            shortCode.append(s.charAt(random.nextInt(s.length())));
//        }
//        return shortCode.toString();
//    }
}
