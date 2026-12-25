---
stack: Java
type: MAIN
unit: 스레드
order: 1
title: synchronized와 volatile
summary: 값이 왜 틀어지고, 두 키워드가 무엇을 막는지 알아봐요.
basics: [thread]
questions: [java-17]
quizzes:
  - question: volatile만으로 충분한 경우는?
    options: [여러 스레드가 count++를 할 때, 한쪽만 쓰고 다른 쪽은 읽기만 할 때]
    answer: 2
    correct: 최신 값을 보는 것으로 충분해요.
    hint: 여러 단계인 작업은 volatile로 묶을 수 없어요.
    basic: thread
  - question: synchronized가 막는 것은?
    options: [두 스레드가 같은 락의 코드를 동시에 실행하는 것, 스레드를 만드는 것]
    answer: 1
    correct: 한 번에 한 스레드만 들어갈 수 있어요.
    hint: 락을 떠올려 보세요.
    basic: thread
---
## 원리

두 [스레드](basic:thread)가 같은 값을 바꾸면 결과가 틀어질 수 있어요.
