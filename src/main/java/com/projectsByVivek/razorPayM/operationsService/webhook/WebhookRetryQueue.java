package com.projectsByVivek.razorPayM.operationsService.webhook;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class WebhookRetryQueue {

    private final StringRedisTemplate stringRedisTemplate;

    @Value("${app.webhook.delivery.redis-key}")
    private String key;

    public void enqueue(UUID webhookEventId, LocalDateTime retryAt){
        stringRedisTemplate.opsForZSet().add(key, webhookEventId.toString(),
                retryAt.toInstant(ZoneOffset.UTC).toEpochMilli());
    }

    public Set<UUID> pollDue(int limit){
        long now = LocalDateTime.now().toInstant(ZoneOffset.UTC).toEpochMilli();

        Set<ZSetOperations.TypedTuple<String>> due =
                stringRedisTemplate.opsForZSet().rangeByScoreWithScores(key, 0, now, 0, limit);

        if(due == null || due.isEmpty()){
            return Set.of();
        }

        due.forEach(tuple ->
                stringRedisTemplate.opsForZSet().remove(key, tuple.getScore()));

        return due.stream().map(tuple -> UUID.fromString(tuple.getValue()))
                .collect(Collectors.toSet());
    }

    public void enqueueIfAbsent(UUID webhookEventId, LocalDateTime retryAt){
        stringRedisTemplate.opsForZSet().addIfAbsent(key, webhookEventId.toString(),
                retryAt.toInstant(ZoneOffset.UTC).toEpochMilli());
    }
}
