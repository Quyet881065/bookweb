package com.bookweb.api_gateway.configuration;

import com.bookweb.api_gateway.repository.IdentityClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
//Đánh dấu class này là cấu hình Spring, Spring Boot sẽ scan và nạp các @Bean bên trong vào ApplicationContext.
public class WebClientConfiguration {
    @Bean
    WebClient webClient(){
        return WebClient.builder()
                .baseUrl("http://localhost:8081/identity") // mọi request từ client này sẽ bắt đầu từ base URL
                .build();
    }

    //IdentityClient (được đánh dấu bằng các annotation như @PostExchange, @GetExchange) thành một REST client tự động.
    @Bean
    IdentityClient identityClient(WebClient webClient){
        HttpServiceProxyFactory httpServiceProxyFactory = HttpServiceProxyFactory
                .builderFor(WebClientAdapter.create(webClient)).build();

        return httpServiceProxyFactory.createClient(IdentityClient.class);
    }
}
