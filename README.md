# Spring : Api Versioning

## versionining 유형
### 서론

versioning에 대한 표준 또는 합의 사항은 없다

로이 필딩은 오히려 반대한다

### Versioning의 유형

- 쿼리 매개변수 사용 : `...?version=1.1`
- 경로 접두사를 사용 : `/api/v1/users/23`
- 사용자 정의 헤더 : `X-Api-version : 1`
- 사용자 정의 컨턴츠 유형과 같은 콘텐츠 협상 사용 : `application/umd.io-spring.v1,users+json`

### Spring boot 4 [application.properties](http://application.properties) 에서

- spring.mvc.apiversion.user
    - header
    - query-parameter
    - media-type-parameter
    - path-segment
- 기본적으로 버저닝은 시멘틱 버전 구문으로 분석된다

## 다른 예제 

출처 : https://github.com/rstoyanchev/springio25-versioning/tree/main

```java 

@SpringBootTest
@AutoConfigureMockMvc
public class ClientTests {

	@Test
	void getAccount(@Autowired WebTestClient webTestClient) {
		webTestClient.get().uri("/accounts/99")
				.apiVersion(1.1)
				.exchange()
				.expectStatus().isOk()
				.expectBody(Account.class).isEqualTo(new Account("99", "Checking"));
	}

	@TestConfiguration
	static class TestConfig implements WebTestClientBuilderCustomizer {

		@Override
		public void customize(WebTestClient.Builder builder) {
			builder.apiVersionInserter(ApiVersionInserter.useHeader("X-API-Version"));
		}
	}

}
```

```java 
@SpringBootTest
@AutoConfigureMockMvc
class ContextTests {

	@Test
	void getAccount(@Autowired MockMvcTester tester) {
		tester.get().uri("/accounts/99")
				.apiVersion(1.1)
				.assertThat()
				.hasStatusOk()
				.bodyJson().isEqualTo("{\"id\":\"99\",\"name\":\"Checking\"}");
	}

	@TestConfiguration
	static class TestConfig implements MockMvcBuilderCustomizer {

		@Override
		public void customize(ConfigurableMockMvcBuilder<?> builder) {
			builder.apiVersionInserter(ApiVersionInserter.useHeader("X-API-Version"))
					.alwaysDo(MockMvcResultHandlers.print());
		}
	}

}
```

```java 
@WebMvcTest(AccountController.class)
class SliceTests {

	@Test
	void getAccount(@Autowired MockMvcTester tester) {
		tester.get().uri("/accounts/99")
				.apiVersion(1.1)
				.assertThat()
				.hasStatusOk()
				.bodyJson().isEqualTo("{\"id\":\"99\",\"name\":\"Checking\"}");
	}

	@TestConfiguration
	static class TestConfig implements MockMvcBuilderCustomizer {

		@Override
		public void customize(ConfigurableMockMvcBuilder<?> builder) {
			builder.apiVersionInserter(ApiVersionInserter.useHeader("X-API-Version"))
					.alwaysDo(MockMvcResultHandlers.print());
		}
	}

}
```