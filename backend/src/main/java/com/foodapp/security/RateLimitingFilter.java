package com.foodapp.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {
  private static final class Bucket {
    private long windowStartEpochMs;
    private int count;

    private Bucket(long windowStartEpochMs, int count) {
      this.windowStartEpochMs = windowStartEpochMs;
      this.count = count;
    }
  }

  private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();
  private final long windowSeconds;
  private final int maxRequestsPerWindow;
  private final ObjectMapper objectMapper;

  public RateLimitingFilter(
      @Value("${app.ratelimit.windowSeconds}") long windowSeconds,
      @Value("${app.ratelimit.maxRequestsPerWindow}") int maxRequestsPerWindow,
      ObjectMapper objectMapper
  ) {
    this.windowSeconds = windowSeconds;
    this.maxRequestsPerWindow = maxRequestsPerWindow;
    this.objectMapper = objectMapper;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain
  ) throws ServletException, IOException {
    String path = request.getRequestURI();
    if (!path.startsWith("/api/")) {
      filterChain.doFilter(request, response);
      return;
    }

    String key = request.getRemoteAddr();
    long nowMs = Instant.now().toEpochMilli();
    long windowMs = windowSeconds * 1000L;

    Bucket bucket = buckets.compute(key, (k, existing) -> {
      if (existing == null) {
        return new Bucket(nowMs, 1);
      }
      if (nowMs - existing.windowStartEpochMs > windowMs) {
        return new Bucket(nowMs, 1);
      }
      existing.count++;
      return existing;
    });

    if (bucket.count > maxRequestsPerWindow) {
      response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
      response.setContentType("application/json");

      Map<String, Object> body = new HashMap<>();
      body.put("status", HttpStatus.TOO_MANY_REQUESTS.value());
      body.put("message", "Too many requests. Please try again shortly.");
      body.put("path", path);
      body.put("timestamp", Instant.now().toString());

      response.getWriter().write(objectMapper.writeValueAsString(body));
      return;
    }

    filterChain.doFilter(request, response);
  }
}

