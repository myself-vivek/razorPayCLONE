package com.projectsByVivek.razorPayM.merchantService.security;

import com.projectsByVivek.razorPayM.common.exception.RateLimitException;
import com.projectsByVivek.razorPayM.common.ratelimit.RateLimitResult;
import com.projectsByVivek.razorPayM.common.ratelimit.RateLimiter;
import com.projectsByVivek.razorPayM.merchantService.cache.ApiKeyCache;
import com.projectsByVivek.razorPayM.merchantService.cache.ApiKeyCacheEntry;
import com.projectsByVivek.razorPayM.merchantService.entity.ApiKey;
import com.projectsByVivek.razorPayM.merchantService.mapper.ApiKeyMapper;
import com.projectsByVivek.razorPayM.merchantService.repository.ApiKeyRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private final ApiKeyRepository apiKeyRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final MerchantContext merchantContext;
    private final HandlerExceptionResolver handlerExceptionResolver;
    private final ApiKeyCache apiKeyCache;
    private final ApiKeyMapper apiKeyMapper;
    private final RateLimiter rateLimiter;

    private static final String BASIC_PREFIX = "Basic ";

    @Value("${app.rate-limit.use-case.api-key.requests-per-minute}")
    private Integer requestPerMinutes;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        log.info("Incoming Request {}",request.getRequestURI());

        try{
            String authorizationHeader = request.getHeader("Authorization");

            if(authorizationHeader == null || !authorizationHeader.startsWith(BASIC_PREFIX)){
                filterChain.doFilter(request,response);
                return;
            }
            String []credential = decode(authorizationHeader);

            if(credential == null){
                throw new BadRequestException("Malformed API Key header");
            }

            String keyId = credential[0];
            String rawSecret = credential[1];

            ApiKeyCacheEntry apiKeyCacheEntry = apiKeyCache.get(keyId).orElseGet(()-> loadAndCache(keyId));

            if(apiKeyCacheEntry == null || !apiKeyCacheEntry.enabled() || !secretMatches(rawSecret,apiKeyCacheEntry)){
                throw new BadRequestException("Invalid or Missing API Key");
            }

            RateLimitResult rateLimitResult = rateLimiter.check("apikey:"+keyId,requestPerMinutes,60);

            if(!rateLimitResult.isAllowed()){
                log.warn("too many request keyId = {}",keyId);
                throw new RateLimitException("Too many request ", rateLimitResult.retryAfterSeconds());
            }

            response.setHeader("X-RateLimit-Limit",String.valueOf(requestPerMinutes));
            response.setHeader("X-RateLimit-Remaining",String.valueOf(rateLimitResult.remaining()));
            var auth = new UsernamePasswordAuthenticationToken(keyId,null,

                    List.of(new SimpleGrantedAuthority("API_KEY_ROLE"))
            );
            SecurityContextHolder.getContext().setAuthentication(auth);
            merchantContext.setMerchantId(apiKeyCacheEntry.merchantId());
            merchantContext.setKeyId(apiKeyCacheEntry.keyId());

            filterChain.doFilter(request,response);

        } catch (Exception e){
            log.error("API KEY FILTER FAILED", e);
            handlerExceptionResolver.resolveException(request,response,null,e);
        }
    }

    private ApiKeyCacheEntry loadAndCache(String keyId){

        ApiKey apiKey = apiKeyRepository.findByKeyId(keyId).orElse(null);

        if(apiKey == null) return null;

        ApiKeyCacheEntry apiKeyCacheEntry = apiKeyMapper.toCacheEntry(apiKey);


        apiKeyCache.put(keyId,apiKeyCacheEntry);

        return apiKeyCacheEntry;
    }

    private boolean secretMatches(String rawSecret, ApiKeyCacheEntry apiKey){
        if(passwordEncoder.matches(rawSecret,apiKey.keySecretHash())){
            return true;
        }

        return apiKey.isInGracePeriod() && apiKey.previousKeySecretHash() != null
                && passwordEncoder.matches(rawSecret, apiKey.previousKeySecretHash());
    }

    private String[] decode(String header){
        String encoded = header.substring(BASIC_PREFIX.length());
        String decoded = new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);

        int colon = decoded.indexOf(":");

        if(colon == -1){
            return null;
        }

        return new String[]{decoded.substring(0,colon),decoded.substring(colon+1)};
    }
}
