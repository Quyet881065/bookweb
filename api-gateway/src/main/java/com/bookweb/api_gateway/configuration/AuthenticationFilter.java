package com.bookweb.api_gateway.configuration;

import com.bookweb.api_gateway.dto.ApiResponse;
import com.bookweb.api_gateway.service.IdentityService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthenticationFilter implements GlobalFilter, Ordered {

    private final IdentityService identityService;
    private final ObjectMapper objectMapper;

    private String[] publicEndpoints = {"/identity/auth/.*", "/identity/users/registration"};
    @Value("${app.api-prefix}")
    private String apiPrefix;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        log.info("Enter authentication filter ...");

        // Kiểm tra request có thuộc public endpoint không (isPublicEndpoint).
        // Nếu có → bỏ qua xác thực (chain.filter(exchange)).
        if (isPublicEndpoint(exchange.getRequest()))
            return chain.filter(exchange);


        // get token form authorization header
        List<String> authHeader = exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION); // Nếu không phải public → lấy header Authorization.
        if(CollectionUtils.isEmpty(authHeader)){  // Nếu thiếu → gọi unauthenticated(response) để trả về 401.
            return unauthenticated(exchange.getResponse());
        }
        String token = authHeader.getFirst().replace("Bearer ", ""); // Nếu có → lấy token bằng cách bỏ "Bearer ".
        log.info("Token: {}", token);

        identityService.introspect(token).subscribe(introspectResponseApiResponse ->
                log.info("Result:{}", introspectResponseApiResponse.getResult().isValid()));

       return identityService.introspect(token).flatMap(introspectResponse -> {
           if(introspectResponse.getResult().isValid()){ // để kiểm tra token có hợp lệ không.
               return chain.filter(exchange);  // Nếu hợp lệ → cho request đi tiếp (chain.filter(exchange)).
           }else{
               return unauthenticated(exchange.getResponse());
           }
       }).onErrorResume(throwable -> unauthenticated(exchange.getResponse())); // Nếu có lỗi trong quá trình introspect → cũng trả về 401.
    }

    // Xác định độ ưu tiên của filter trong chuỗi filter của Spring Cloud Gateway.
    @Override
    public int getOrder() {
        return -1;  // Trả về -1 → filter này chạy sớm hơn nhiều filter khác (ưu tiên cao).
    }

    // xác định request có thuộc danh sách public endpoint không.
    private boolean isPublicEndpoint(ServerHttpRequest request){
        // request.getURI().getPath() → lấy path thật sự client gửi lên
        // apiPrefix + s → tạo ra chuỗi so sánh
        // .matches(...) → so sánh toàn bộ path có khớp 100% với chuỗi regex đó không. tra ve true and false
        return Arrays.stream(publicEndpoints)
                .anyMatch(s -> request.getURI().getPath().matches(apiPrefix + s));
    }

    // trả về JSON response khi xác thực thất bại.
    Mono<Void>  unauthenticated(ServerHttpResponse response){
        ApiResponse<?> apiResponse = ApiResponse.builder()
                .code(1501)
                .message("Unauthenticated")
                .build();
        String body = null;
        try {
            body = objectMapper.writeValueAsString(apiResponse);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body.getBytes())));
    }
}
