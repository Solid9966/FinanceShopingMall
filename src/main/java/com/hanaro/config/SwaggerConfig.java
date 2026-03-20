package com.hanaro.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import io.swagger.v3.oas.models.security.*;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.*;
import org.springdoc.core.models.GroupedOpenApi;

import java.util.List;

@Configuration
public class SwaggerConfig {

    // 일반 유저
    @Bean
    public GroupedOpenApi userApi() {
        return GroupedOpenApi.builder()
                .group("USER")
                .pathsToMatch("/api/**")
                .pathsToExclude("/api/admin/**")
                .build();
    }

    // 관리자
    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder()
                .group("ADMIN")
                .pathsToMatch("/api/admin/**")
                .build();
    }

    @Bean
    public OpenAPI openAPI() {

        // 서버 구분 (Swagger UI에서 선택 가능)
        Server devServer = new Server()
                .url("/")
                .description("개발 서버");

        Server prodServer = new Server()
                .url("/api")
                .description("운영 서버");

        return new OpenAPI()
                .servers(List.of(devServer, prodServer))
                .info(apiInfo())

                // JWT 인증 적용
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))

                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        )
                );
    }

    private Info apiInfo() {
        return new Info()
                .title("Hanaro 예적금 API")
                .version("1.0.0")
                .description("예금/적금 금융 서비스 API 문서")

                // 평가 포인트🔥
                .contact(new Contact()
                        .name("Hanaro Backend Team")
                        .email("hanaro@bank.com")
                )

                .license(new License()
                        .name("Apache 2.0")
                );
    }
}
