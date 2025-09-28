package com.ohhoonim.demo_versioning.api;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@WebMvcTest(PostController.class)
@Import({ WebQueryConfig.class })
public class Step1QueryVersioningTest {

    @Autowired
    MockMvcTester mockMvc;

    @Test
    void basicVersioning() {
        mockMvc.get().uri("/post/abc?version=1.1")
                // .apiVersionInserter(ApiVersionInserter.builder()
                //         .useQueryParam("version").build())
                // .apiVersion("1.1")
                .assertThat().apply(print())
                .hasStatusOk().bodyJson().extractingPath("$.contents")
                .isEqualTo("그냥 아무내용");
    }
}

@TestConfiguration
class WebQueryConfig implements WebMvcConfigurer {
    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        configurer.useQueryParam("version");
    }
}

@RestController
class PostController {
    @GetMapping(path = "/post/{title}", version = "1.1")
    public Post getPost(@PathVariable("title") String title) {
        return new Post(title, "그냥 아무내용");
    }

    record Post(String title, String contents) {
    }
}
