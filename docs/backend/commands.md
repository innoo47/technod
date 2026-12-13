---
paths:
  - "backend/**"
---

# 백엔드 명령어 (backend/)

| 목적 | 명령 |
|---|---|
| 빌드 + 테스트 + 커버리지 검사 | `./gradlew build` |
| 테스트만 | `./gradlew test` |
| 로컬 실행 (H2, 프로필 `local`이 기본) | `./gradlew bootRun` |
| 운영 프로필 실행 | `SPRING_PROFILES_ACTIVE=prod DB_URL=... DB_USERNAME=... DB_PASSWORD=... JWT_SECRET=... ./gradlew bootRun` |
| 커버리지 리포트 | `build/reports/jacoco/test/html/index.html` |

설정은 `application.yml`(공통, `technod.*` 결정값) / `application-local.yml`(H2, 콘솔 `/h2-console`) / `application-prod.yml`(RDS, 접속 정보는 환경 변수)로 나뉜다. 작업을 끝내면 `./gradlew build`가 통과하는지 확인한다.
