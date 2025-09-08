package com.bookweb.api_gateway.service;

import com.bookweb.api_gateway.dto.ApiResponse;
import com.bookweb.api_gateway.dto.request.IntrospectRequest;
import com.bookweb.api_gateway.dto.response.IntrospectResponse;
import com.bookweb.api_gateway.repository.IdentityClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class IdentityService {
    private final IdentityClient identityClient;

    public Mono<ApiResponse<IntrospectResponse>> introspect(String token){
        return identityClient.introspect(IntrospectRequest.builder()
                .token(token)
                .build());
    }
}
