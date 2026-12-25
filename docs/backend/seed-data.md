---
paths:
  - "backend/src/main/resources/db/seed/**"
  - "backend/src/test/java/com/technod/question/seed/**"
---

# 초기 데이터 규칙

- 위치: `backend/src/main/resources/db/seed/`. `00-stack.sql` 다음에 스택별 파일(`01-java.sql`, `02-db.sql`, `03-spring-boot.sql`, `04-cs.sql`, `05-oop.sql`)을 번호 순서로 실행한다.
- 로컬(H2)은 서버를 켤 때마다 자동으로 넣는다. 운영(MySQL)은 자동으로 넣지 않고 배포할 때 한 번만 직접 실행한다(WBS 7.1). 클라이언트 문자셋은 `utf8mb4`로 둔다.
- 테스트에서는 자동으로 넣지 않는다(`src/test/resources/config/application-local.yml`). SQL 자체는 `SeedDataTest`가 검증한다.
- H2와 MySQL에서 모두 동작하는 문법만 쓴다. 문자열 안에 백슬래시를 쓰지 않고(MySQL만 이스케이프로 해석), 작은따옴표는 `''`로, 줄바꿈은 실제 줄바꿈으로 적는다. 스택 ID는 숫자로 적지 않고 이름으로 찾는다.
- 스택마다 20문항, 난이도는 EASY 7 · MEDIUM 9 · HARD 4 정도로 둔다.
- 질문은 사용자가 배운 범위를 기본으로 한다. 배우지 않은 내용은 신입 면접에 자주 나오는 주제만 남기고, 심화 내용은 필수 포인트가 아니라 가점 포인트에 둔다.
- 채점 기준은 `[필수 포인트]`(번호 목록 3~5개), `[가점 포인트]`, `[흔한 오답]` 순서로 쓴다. 필수 포인트는 질문에서 실제로 물은 것만 넣는다.
- 모범 답안은 1분 안팎으로 말할 분량(300~600자)의 존댓말이다. 결론부터 말하고 예시를 하나 이상 넣으며, 필수 포인트를 모두 다룬다.
- Claude가 초안을 쓰고 사용자가 검수해 확정한다.
