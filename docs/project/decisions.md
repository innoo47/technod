# 도메인 규칙과 결정 사항

바뀔 수 있는 숫자는 코드에 박지 말고 `application.yml`의 `technod.*` 설정값으로 둔다.

| 항목 | 값 | 설정 |
|---|---|---|
| 스택 | Java, DB, Spring Boot, CS, OOP. WBS 9단계에서 HTML·CSS, JavaScript, React를 추가한다. 스택마다 면접 질문 20문항과 학습 콘텐츠를 둔다 | `stack` 테이블 |
| 학습 | 확인 문제를 모두 맞히면 본문 완료. 한번 완료하면 유지한다. 기초는 진도에 세지 않는다. AI를 쓰지 않는다 | `design/learning-design.md` |
| 학습 콘텐츠 반영 | 서버가 켜질 때 Markdown 파일을 검사해 DB에 반영한다. 오류가 하나라도 있거나, 글이 있는데 파일이 0개면 서버를 켜지 않는다 | `technod.learning.content-location`, `technod.learning.import-on-startup` |
| 오답 노트 | 질문별 **가장 최근** 풀이가 70점 미만인 질문. 다시 풀어 70점 이상이면 빠진다 | `technod.wrong-note.threshold=70` |
| 하루 채점 횟수 | 30회. 채점 **성공**만 센다. Asia/Seoul 자정 기준 | `technod.grading.daily-limit=30` |
| 답변 길이 | 1~3,000자 | DTO `@Size` |
| 닉네임 / 비밀번호 | 2~10자, 중복 허용 / 8자 이상·72바이트 이하(BCrypt 한계), BCrypt | DTO 검증, `Member.create` |
| 프로필 사진 | JPG·PNG·WEBP, 5MB 이하, 매직 넘버로 형식 확인. DB에는 URL이 아닌 저장소 키 저장 | `member.profile_image_key` |
| JWT | access 1시간(응답 본문, 프론트는 메모리에만 보관) / refresh 14일(HttpOnly·Secure·SameSite=Strict 쿠키, Path=`/api/auth`, DB에 SHA-256 해시로 저장, 재발급마다 교체, 이미 교체된 토큰이 오면 그 회원 토큰 전부 삭제, 만료된 행은 매일 새벽 4시 정리). 서명 키는 환경 변수 `JWT_SECRET` | `technod.jwt.*` |
| 시간대 | Asia/Seoul. 현재 시각은 주입받은 `Clock`으로 구한다 | `technod.zone` |
