package com.ragflow4j.server.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger配置类，用于生成API文档（springdoc-openapi）
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI createRestApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("RAGFlow4J Knowledge Service API")
                        .description("RAGFlow4J知识管理服务API文档")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("RAGFlow4J Team")
                                .url("https://github.com/ragflow4j")
                                .email("shanruifeng@gmail.com")));
    }
}
