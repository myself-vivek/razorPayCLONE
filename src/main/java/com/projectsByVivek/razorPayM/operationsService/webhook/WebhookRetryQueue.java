package com.projectsByVivek.razorPayM.operationsService.webhook;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebhookRetryQueue {

    private final StringRedisTemplate stringRedisTemplate;

    @Value("${app.webhook.delivery.redis-key}")
    private String key;

    private long getTime(LocalDateTime retryAt){
        return retryAt.atZone(ZoneId.of("Asia/Kolkata"))
                .toInstant()
                .toEpochMilli();
    }

    public void enqueue(UUID webhookEventId, LocalDateTime retryAt){
        long time = getTime(retryAt);
        log.debug(
                "Enqueue webhook: id={}, retryAt={}, timezone={}, redisScore={}, currentEpoch={}",
                webhookEventId,
                retryAt,
                ZoneId.systemDefault(),
                time,
                System.currentTimeMillis()
        );
        stringRedisTemplate.opsForZSet().add(key, webhookEventId.toString(), time);
        log.debug("Enqueue a webhook event Id: {}", webhookEventId);
    }

    public Set<UUID> pollDue(int limit){
        long now = System.currentTimeMillis();

        log.debug("Polling webhook queue: key={}, currentEpoch={}", key, now);

        Set<ZSetOperations.TypedTuple<String>> due =
                stringRedisTemplate.opsForZSet().rangeByScoreWithScores(key, 0, now, 0, limit);

        if(due == null || due.isEmpty()){
            return Set.of();
        }

        due.forEach(tuple ->
                stringRedisTemplate.opsForZSet().remove(key, tuple.getValue()));

        return due.stream().map(tuple -> UUID.fromString(tuple.getValue()))
                .collect(Collectors.toSet());
    }

    public void enqueueIfAbsent(UUID webhookEventId, LocalDateTime retryAt){
        long time = getTime(retryAt);
        stringRedisTemplate.opsForZSet().addIfAbsent(key, webhookEventId.toString(), time);
    }
}
