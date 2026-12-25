---
paths:
  - "backend/**"
---

# 백엔드 기술 스택

- 백엔드: Java 21, Spring Boot 4.2, Spring Data JPA, Spring Security 7(JWT: JJWT 0.13, HS256), Gradle 9(Groovy DSL), Lombok, springdoc(Swagger)
  - Spring Boot 4는 3.x와 스타터 이름이 다르다(예: `spring-boot-starter-webmvc`, H2 콘솔은 `spring-boot-h2console` 모듈). 3.x 자료를 그대로 옮기지 말고 4.x 문서로 확인한다.
  - Lombok은 엔티티에서만 최소한으로 쓴다(`@Getter`, `@NoArgsConstructor(access = PROTECTED)`). `@Setter`, `@Data`는 쓰지 않는다. DTO는 record.
  - Spring Boot 4는 Jackson 3을 쓴다(`tools.jackson.databind`, 매퍼 빈은 `JsonMapper`). 어노테이션은 `com.fasterxml.jackson.annotation` 그대로다.
  - 현재 시각은 `LocalDateTime.now()` 대신 주입받은 `Clock`(`technod.zone`)으로 구한다.
- DB: 개발 H2, 운영 AWS RDS(MySQL 8, utf8mb4). 두 DB에서 모두 동작하는 타입만 쓴다(JSON 컬럼 대신 TEXT + `AttributeConverter`).
- AI 채점: Anthropic Java SDK(`com.anthropic:anthropic-java` 3.27)로 Claude Messages API 호출. 대체 모델(`fallbacksDefault()`)이 베타라 `client.async().beta().messages()`와 `com.anthropic.models.beta.messages`의 타입을 쓰고, 출력 형식과 effort는 `StructuredOutputConfig`에 함께 넣는다
- 학습 콘텐츠: 파일 앞부분 설정은 Jackson 3 YAML 모듈(`tools.jackson.dataformat:jackson-dataformat-yaml`, `YAMLMapper`, 버전은 Boot가 관리)로 읽는다. 본문 Markdown은 서버가 해석하지 않고 원문을 그대로 보낸다
