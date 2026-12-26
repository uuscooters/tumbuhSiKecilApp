package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.security;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.response.ApiResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final String AUTH_BASE_PATH = "/api/v1/auth";
    private static final int EVICTION_THRESHOLD = 4096;

    private final Clock clock;
    private final ObjectMapper objectMapper;
    private final int maxRequests;
    private final long windowMillis;
    private final ConcurrentHashMap<String, IpWindow> ipWindows = new ConcurrentHashMap<>();

    public AuthRateLimitFilter(
            Clock clock,
            ObjectMapper objectMapper,
            @Value("${rate-limit.auth.max-requests:20}") int maxRequests,
            @Value("${rate-limit.auth.window-seconds:60}") long windowSeconds
    ) {
        if (maxRequests <= 0 || windowSeconds <= 0) {
            throw new IllegalStateException("Konfigurasi rate-limit.auth harus bernilai positif.");
        }
        this.clock = clock;
        this.objectMapper = objectMapper;
        this.maxRequests = maxRequests;
        this.windowMillis = windowSeconds * 1000L;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = extractApplicationPath(request);
        return !(AUTH_BASE_PATH.equals(path) || path.startsWith(AUTH_BASE_PATH + "/"));
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        long nowMillis = clock.millis();
        if (ipWindows.size() > EVICTION_THRESHOLD) {
            ipWindows.entrySet().removeIf(entry -> nowMillis - entry.getValue().windowStartMillis() >= windowMillis);
        }

        String clientIp = resolveClientIp(request);
        AtomicBoolean allowed = new AtomicBoolean(false);

        IpWindow updatedWindow = ipWindows.compute(clientIp, (ip, existing) -> {
            if (existing == null || nowMillis - existing.windowStartMillis() >= windowMillis) {
                allowed.set(true);
                return new IpWindow(nowMillis, 1);
            }
            if (existing.requestCount() < maxRequests) {
                allowed.set(true);
                return new IpWindow(existing.windowStartMillis(), existing.requestCount() + 1);
            }
            allowed.set(false);
            return existing;
        });

        if (!allowed.get()) {
            long remainingMillis = Math.max(1L, (updatedWindow.windowStartMillis() + windowMillis) - nowMillis);
            long retryAfterSeconds = Math.max(1L, (remainingMillis + 999L) / 1000L);

            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(
                    response.getOutputStream(),
                    ApiResponse.error("Terlalu banyak permintaan autentikasi. Silakan coba lagi nanti.")
            );
            return;
        }

        filterChain.doFilter(request, response);
    }

    private static String extractApplicationPath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
            return uri.substring(contextPath.length());
        }
        return uri;
    }

    private static String resolveClientIp(HttpServletRequest request) {
        String remoteAddr = request.getRemoteAddr();
        return (remoteAddr == null || remoteAddr.isBlank()) ? "unknown" : remoteAddr.trim();
    }

    private record IpWindow(long windowStartMillis, int requestCount) {
    }
}
