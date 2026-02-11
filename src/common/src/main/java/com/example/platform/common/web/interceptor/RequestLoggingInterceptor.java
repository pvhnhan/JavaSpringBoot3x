package com.example.platform.common.web.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.UUID;

@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    private static final String REQUEST_ID_HEADER = "X-Request-Id";
    private static final String MDC_REQUEST_ID = "requestId";
    private static final String MDC_REQUEST_URI = "requestUri";
    private static final String MDC_METHOD = "method";

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        String requestId = request.getHeader(REQUEST_ID_HEADER);
        if (requestId == null || requestId.isBlank()) requestId = UUID.randomUUID().toString();
        response.setHeader(REQUEST_ID_HEADER, requestId);
        MDC.put(MDC_REQUEST_ID, requestId);
        MDC.put(MDC_REQUEST_URI, request.getRequestURI());
        MDC.put(MDC_METHOD, request.getMethod());
        request.setAttribute("requestStartTime", System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler, Exception ex) {
        Long start = (Long) request.getAttribute("requestStartTime");
        if (start != null) {
            long ms = System.currentTimeMillis() - start;
            var log = org.slf4j.LoggerFactory.getLogger(RequestLoggingInterceptor.class);
            if (ex != null) log.warn("{} {} {} {}ms error={}", request.getMethod(), request.getRequestURI(), response.getStatus(), ms, ex.getMessage());
            else log.debug("{} {} {} {}ms", request.getMethod(), request.getRequestURI(), response.getStatus(), ms);
        }
        MDC.remove(MDC_REQUEST_ID);
        MDC.remove(MDC_REQUEST_URI);
        MDC.remove(MDC_METHOD);
    }
}
