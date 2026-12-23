package com.hung.roomrental.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.CacheControl;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.filter.ShallowEtagHeaderFilter;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Cấu hình Web tối ưu truyền tải HTTP:
 * 1. Cache JS/CSS 7 ngày (đã có ?v=), còn HTML luôn no-cache để trình duyệt luôn nhận bản mới nhất.
 * 2. ETag (304 Not Modified) cho API GET (loại trừ SSE stream để không buffer).
 * 3. Server-Timing header giúp đo thời gian xử lý thực tế từng API (ms).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/")
                .setCacheControl(CacheControl.maxAge(7, TimeUnit.DAYS).cachePublic());

        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/")
                .setCacheControl(CacheControl.maxAge(7, TimeUnit.DAYS).cachePublic());

        registry.addResourceHandler("/*.html", "/")
                .addResourceLocations("classpath:/static/")
                .setCacheControl(CacheControl.noCache().mustRevalidate());
    }

    @Bean
    public FilterRegistrationBean<ShallowEtagHeaderFilter> shallowEtagHeaderFilter() {
        ShallowEtagHeaderFilter etagFilter = new ShallowEtagHeaderFilter() {
            @Override
            protected boolean shouldNotFilter(HttpServletRequest request) {
                String uri = request.getRequestURI();
                String accept = request.getHeader("Accept");
                return (uri != null && uri.endsWith("-stream"))
                        || (accept != null && accept.contains("text/event-stream"));
            }
        };
        FilterRegistrationBean<ShallowEtagHeaderFilter> filterRegistrationBean =
                new FilterRegistrationBean<>(etagFilter);
        filterRegistrationBean.addUrlPatterns("/api/*");
        filterRegistrationBean.setName("etagFilter");
        filterRegistrationBean.setOrder(Ordered.LOWEST_PRECEDENCE - 10);
        return filterRegistrationBean;
    }

    @Bean
    public FilterRegistrationBean<OncePerRequestFilter> serverTimingFilter() {
        OncePerRequestFilter timingFilter = new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(
                    HttpServletRequest request,
                    HttpServletResponse response,
                    FilterChain filterChain
            ) throws ServletException, IOException {
                long startNanos = System.nanoTime();
                try {
                    filterChain.doFilter(request, response);
                } finally {
                    double durationMs = (System.nanoTime() - startNanos) / 1_000_000.0;
                    if (!response.isCommitted()) {
                        response.addHeader("Server-Timing", String.format(Locale.US, "app;dur=%.1f", durationMs));
                    }
                }
            }
        };
        FilterRegistrationBean<OncePerRequestFilter> registration = new FilterRegistrationBean<>(timingFilter);
        registration.addUrlPatterns("/api/*");
        registration.setName("serverTimingFilter");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        return registration;
    }
}
