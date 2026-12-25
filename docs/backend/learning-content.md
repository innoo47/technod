---
paths:
  - "backend/src/main/resources/content/**"
---

# 학습 콘텐츠 작성 규칙

- 위치: `backend/src/main/resources/content/{스택}/{slug}.md`. 폴더 이름은 `java`, `db`, `spring-boot`, `cs`, `oop`, `html-css`, `javascript`, `react`를 쓴다(스택 이름과 다르면 오류).
- 파일 이름이 주소(slug)다. 영어 소문자·숫자·하이픈만 쓰고, 스택이 달라도 겹치면 안 된다. `summary`, `progress`는 쓸 수 없다. 회원의 진도가 slug에 묶여 있으므로 공개한 뒤에는 바꾸지 않는다.
- 맨 앞의 설정(YAML)
  - 공통: `stack`(`stack` 테이블의 이름), `type`(`MAIN` 본문 / `BASIC` 기초), `title`(100자), `summary`(200자)
  - 본문에만: `unit`(단원), `order`(스택 안에서 겹치지 않는 순서. 같은 단원의 글은 이어져야 한다), `basics`(기초 slug), `questions`(면접 질문 코드, 없으면 생략), `quizzes`(2~3개)
  - 확인 문제: `question`, `options`(2개 이상), `answer`(1부터 세는 번호), `correct`(맞았을 때 설명), `hint`(정답을 직접 말하지 않는다), `basic`(추천 기초). 문장은 500자까지
  - 쉼표나 콜론이 든 문장은 따옴표로 감싼다.
- 본문의 `[단어](basic:slug)` 링크와 확인 문제의 `basic`은 그 본문의 `basics`에 있는 것만 쓴다. 그래서 본문마다 기초가 하나 이상 필요하다.
- 표준 Markdown(제목, 표, 코드)만 쓰고 HTML은 쓰지 않는다.
- 본문은 원리 → 코드 → 헷갈리기 쉬운 점 순서로 쓴다. 기초는 한 화면에 들어오는 길이로 쓰고 다른 기초로 연결하지 않는다.
- 파일을 지우면 글이 숨겨진다(진도는 남는다). 형식 오류는 `LearningContentTest`가 빌드에서 거른다.
- Claude가 초안을 쓰고 사용자가 검수해 확정한다.
