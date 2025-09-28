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

@WebMvcTest(NoteController.class)
@Import(WebPathConfig.class)
public class Step2PathVersioningTest {

    @Autowired
    MockMvcTester mockMvc;

    @Test
    void basicVersioning() {
        mockMvc.get().uri("/note/v1/2025-10-01")
                .assertThat().apply(print())
                .hasStatusOk().bodyJson().extractingPath("$.contents")
                .isEqualTo("어느날 일기");
    }
}

@TestConfiguration
class WebPathConfig implements WebMvcConfigurer {
    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        configurer.usePathSegment(1);
    }
}

@RestController
class NoteController {
    @GetMapping(path = "/note/{v}/{day}", version="v1")
    public Note getNote(@PathVariable("day") String day) {
        return new Note(day, "어느날 일기");
    }
}

record Note(String day, String contents) {
}
