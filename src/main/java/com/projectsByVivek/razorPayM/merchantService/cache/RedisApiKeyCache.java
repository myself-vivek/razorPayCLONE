package com.projectsByVivek.razorPayM.merchantService.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisApiKeyCache implements ApiKeyCache{

    private static final String PREFIX = "apikey:";
    private static final Duration TTL = Duration.ofMinutes(5);

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public Optional<ApiKeyCacheEntry> get(String keyId) {

        try{
            String json = stringRedisTemplate.opsForValue().get(PREFIX+keyId);

            String redisKey = PREFIX + keyId;
            log.info("Redis GET: {}", redisKey); // debug

            if(json == null){
                log.info("Redis CACHE MISS: {}", keyId);
                return Optional.empty();
            }
            log.info("Redis CACHE HIT: {}", keyId);

            return Optional.of(objectMapper.readValue(json,ApiKeyCacheEntry.class));
        } catch (Exception e){
            log.warn("ApiKey cache read failed, keyId {}", keyId, e);
            return Optional.empty();
        }
    }

    @Override
    public void put(String keyId, ApiKeyCacheEntry entry) {
        try{
            stringRedisTemplate.opsForValue().set(PREFIX+keyId, objectMapper.writeValueAsString(entry),TTL);
        } catch (Exception e){
            log.warn("ApiKey cache put failed, keyId {}", keyId, e);
        }
    }

    @Override
    public void evict(String keyId) {
        stringRedisTemplate.delete(PREFIX+keyId);
    }
}
