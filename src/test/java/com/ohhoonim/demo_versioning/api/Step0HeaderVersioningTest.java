package com.ohhoonim.demo_versioning.api;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ApiVersionInserter;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@WebMvcTest(AccountController.class)
@Import({WebHeaderConfig.class})
public class Step0HeaderVersioningTest {

    @Autowired
    MockMvcTester mockMvc;

    @Test
    void basicVersioning() {
        mockMvc.get().uri("/account/1")
            .header("API-Version", "1.1")
            // .apiVersionInserter(ApiVersionInserter.builder().useHeader("API-Version").build())
            // .apiVersion("1.1")
            .assertThat().apply(print())
            .hasStatusOk();
    }
}

@TestConfiguration
class WebHeaderConfig implements WebMvcConfigurer {
    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        configurer.useRequestHeader("API-Version");
    }
}

@RestController
class AccountController {
    @GetMapping(path="/account/{id}", version="1.1")
    public Account getAccount() {
        return new Account("matthew");
    }

    record Account(String username) {}
}