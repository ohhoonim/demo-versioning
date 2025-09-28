package com.ohhoonim.demo_versioning.api;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@WebMvcTest(ReplyController.class)
@Import(WebMediaTypeConfig.class)
public class Step3MediaTypeVersioningTest {
    
    @Autowired
    MockMvcTester mockMvc;

    // Media Type 또는 MIME 타입 형식
    // type/subtype;parameter name=value

    @Test
    void basicVersioning() {
        MediaType applicationJsonV1 = new MediaType(
                MediaType.APPLICATION_JSON,
                Collections.singletonMap("version", "1.1")
        );
        // MediaType.APPLICATION_JSON_VALUE + ";version=1.1"
        mockMvc.get().uri("/reply/1")
                .contentType(applicationJsonV1)
                .assertThat().apply(print())
                .hasStatusOk().bodyJson().extractingPath("$.contents")
                .isEqualTo("어떤 답변");
    }
}

@TestConfiguration
class WebMediaTypeConfig implements WebMvcConfigurer {
    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        configurer.useMediaTypeParameter(
                MediaType.APPLICATION_JSON,
                "version");
    }
}

@RestController
class ReplyController {
    @GetMapping(path = "/reply/{id}", version="1.1")
    public Reply getReply(@PathVariable("id") String id) {
        return new Reply(id, "어떤 답변");
    }
}

record Reply(String id, String contents) {}