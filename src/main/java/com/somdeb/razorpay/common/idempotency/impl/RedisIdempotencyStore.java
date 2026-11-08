package com.somdeb.razorpay.common.idempotency.impl;

import com.somdeb.razorpay.common.idempotency.IdempotencyStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
@Component
@Slf4j
@RequiredArgsConstructor
public class RedisIdempotencyStore implements IdempotencyStore {

    private static final String PREFIX = "idempotency:";
    private final StringRedisTemplate redisTemplate;

    @Override
    public boolean setIfAbsent(String key, Duration ttl) {
        try{
            Boolean result = redisTemplate.opsForValue().setIfAbsent(PREFIX+key,IN_PROGRESS,ttl);
            return Boolean.TRUE.equals(result);
        } catch (DataAccessException e) {
            //fail open, log the error and return false
            log.error("Error while setting idempotency key in Redis: {}", e.getMessage());
            return true;
        }
    }

    @Override
    public void store(String key, String value, Duration ttl) {
        try{
            redisTemplate.opsForValue().set(PREFIX+key,value,ttl);
        }
        catch(DataAccessException e){
            log.error("Error while storing idempotency key in Redis: {}", e.getMessage());
        }
    }

    @Override
    public Optional<String> get(String key) {
        try{
            return Optional.ofNullable(redisTemplate.opsForValue().get(PREFIX+key));
        } catch (DataAccessException e) {
            log.error("Error while fetching idempotency key from Redis: {}", e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public void delete(String key) {
        try{
            redisTemplate.delete(PREFIX+key);
        } catch (DataAccessException e) {
            log.error("Error while deleting idempotency key from Redis: {}", e.getMessage());
        }
    }
}
