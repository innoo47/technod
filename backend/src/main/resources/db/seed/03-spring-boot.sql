-- Spring Boot 면접 질문. 작성 형식과 규칙은 docs/backend/seed-data.md를 따른다.

-- 01. IoC와 DI가 무엇인지 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-01',
'IoC와 DI가 무엇인지 설명해 주세요.',
'EASY',
'[필수 포인트]
1. IoC(제어의 역전)는 객체의 생성과 생명주기, 의존 관계 연결을 개발자 코드가 아니라 컨테이너가 맡는 것이다.
2. DI(의존성 주입)는 필요한 객체를 직접 만들지 않고 외부에서 넣어 받는 것이며, IoC를 구현하는 방법이다.
3. 구현체를 바꾸거나 테스트할 때 가짜 객체를 넣기 쉬워 객체 사이의 결합도가 낮아진다.

[가점 포인트]
- 스프링 컨테이너(ApplicationContext)가 빈을 만들고 연결하는 과정을 설명한다.
- 인터페이스에 의존하는 것(DIP)과 DI를 연결한다.

[흔한 오답]
- IoC와 DI를 완전히 같은 말이라고 설명한다.
- DI는 스프링이 있어야만 할 수 있다고 설명한다.',
'IoC는 객체를 만들고 연결하는 제어권이 개발자의 코드에서 컨테이너로 넘어가는 것이고, DI는 그것을 구현하는 방법으로 필요한 객체를 외부에서 넣어 주는 것입니다. 예를 들어 주문 서비스가 결제 기능을 쓴다고 하겠습니다. 주문 서비스 안에서 new CardPayment()로 직접 만들면, 결제 방식을 바꿀 때마다 주문 서비스 코드를 고쳐야 합니다. 대신 생성자로 Payment 인터페이스를 받으면, 어떤 구현체를 쓸지는 밖에서 정합니다. 스프링에서는 컨테이너가 이 객체들을 빈으로 만들고 필요한 곳에 넣어 줍니다. 그래서 주문 서비스는 결제가 카드인지 계좌 이체인지 몰라도 되고, 구현체를 바꿔도 코드를 고칠 필요가 없습니다. 테스트할 때도 실제 결제 대신 가짜 객체를 넣을 수 있습니다. DI 자체는 스프링 없이 생성자에 직접 넘겨도 할 수 있고, 스프링은 그 일을 자동으로 해 줍니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 02. Spring과 Spring Boot의 차이를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-02',
'Spring과 Spring Boot의 차이를 설명해 주세요.',
'EASY',
'[필수 포인트]
1. Spring은 DI, AOP, MVC 등을 제공하는 프레임워크이고, Spring Boot는 Spring을 쉽게 시작하고 실행하도록 돕는 도구다.
2. 스타터 의존성이 필요한 라이브러리를 서로 맞는 버전으로 한꺼번에 가져온다.
3. 자동 설정이 클래스패스와 설정값을 보고 필요한 빈을 등록해 준다.
4. 내장 톰캣이 있어 별도의 서버 설치 없이 jar로 실행할 수 있다.

[가점 포인트]
- @SpringBootApplication이 컴포넌트 스캔과 자동 설정을 포함한다는 것을 안다.
- 직접 빈을 등록하면 자동 설정 대신 그 빈이 쓰인다고 설명한다.
- application.yml과 프로필로 환경별 설정을 나눈다고 설명한다.

[흔한 오답]
- Spring Boot가 Spring을 대체하는 별개의 프레임워크라고 설명한다.',
'Spring은 DI와 AOP, 웹 MVC 같은 기능을 제공하는 프레임워크이고, Spring Boot는 그 Spring을 적은 설정으로 바로 쓸 수 있게 해 주는 도구입니다. 별개의 프레임워크가 아니라 Spring 위에서 동작합니다. 차이는 크게 세 가지입니다. 첫째, 스타터 의존성입니다. 웹 스타터 하나를 추가하면 MVC와 JSON 변환, 톰캣이 서로 맞는 버전으로 함께 들어옵니다. 둘째, 자동 설정입니다. 예를 들어 JPA 스타터와 DB 접속 정보만 있으면 DataSource와 EntityManagerFactory를 직접 등록하지 않아도 만들어 줍니다. 제가 같은 빈을 직접 등록하면 보통 그것이 우선합니다. 셋째, 내장 서버입니다. 예전에는 톰캣을 따로 설치하고 war 파일을 배포했지만, Spring Boot는 jar 하나를 실행하면 서버가 켜집니다. 덕분에 설정보다 기능 개발에 집중할 수 있고 배포도 간단해집니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 03. 스프링 빈(Bean)이 무엇이고, 등록하는 방법에는 무엇이 있는지 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-03',
'스프링 빈(Bean)이 무엇이고, 등록하는 방법에는 무엇이 있는지 설명해 주세요.',
'EASY',
'[필수 포인트]
1. 빈은 스프링 컨테이너가 생성하고 관리하는 객체다.
2. @Component와 그것을 포함한 @Service, @Repository, @Controller를 클래스에 붙이면 컴포넌트 스캔으로 등록된다.
3. @Configuration 클래스의 메서드에 @Bean을 붙이면 반환한 객체가 등록된다.
4. 직접 만든 클래스는 @Component를, 외부 라이브러리 클래스나 생성 과정이 복잡한 객체는 @Bean을 주로 쓴다.

[가점 포인트]
- 컴포넌트 스캔이 기본으로 메인 클래스의 패키지와 그 하위에서 이뤄진다는 것을 안다.
- 같은 타입의 빈이 여러 개일 때 @Primary나 @Qualifier로 고른다고 설명한다.

[흔한 오답]
- new로 만든 객체도 모두 스프링 빈이라고 설명한다.
- @Bean과 @Component가 붙이는 위치까지 똑같다고 설명한다.',
'빈은 스프링 컨테이너가 만들고 관리하는 객체입니다. 제가 new로 직접 만든 객체는 빈이 아니라서 의존성 주입이나 @Transactional 같은 기능을 받지 못합니다. 등록하는 방법은 크게 두 가지입니다. 첫째, 클래스에 @Component를 붙이는 방법입니다. @Service, @Repository, @Controller도 안에 @Component를 포함하고 있어, 컴포넌트 스캔이 찾아 자동으로 등록합니다. 둘째, @Configuration 클래스에서 객체를 만들어 반환하는 메서드에 @Bean을 붙이는 방법입니다. 저는 직접 작성한 서비스나 리포지토리에는 @Component 계열을 씁니다. 반면 외부 라이브러리의 클래스에는 어노테이션을 붙일 수 없으므로 @Bean을 씁니다. 예를 들어 비밀번호 암호화에 쓰는 BCryptPasswordEncoder는 설정 클래스에서 만들어 @Bean으로 등록합니다. 그러면 서비스에서는 PasswordEncoder 타입으로 주입받아 쓸 수 있습니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 04. 의존성 주입 방법 중 생성자 주입을 권장하는 이유를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-04',
'의존성 주입 방법 중 생성자 주입을 권장하는 이유를 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. 주입 방법에는 생성자 주입, 세터 주입, 필드 주입이 있다.
2. 생성자 주입은 필드를 final로 선언할 수 있어 객체가 만들어진 뒤 의존성이 바뀌지 않는다.
3. 필요한 의존성이 없으면 객체를 만들 수 없어 누락을 일찍 발견한다.
4. 스프링 없이도 생성자에 가짜 객체를 넣어 단위 테스트를 할 수 있다.

[가점 포인트]
- 순환 참조가 애플리케이션 시작 시점에 드러난다는 것을 안다.
- 생성자가 하나면 @Autowired를 생략할 수 있다는 것을 안다.
- 생성자 매개변수가 너무 많으면 클래스의 책임이 많다는 신호라고 설명한다.

[흔한 오답]
- 필드 주입은 스프링에서 동작하지 않는다고 설명한다.
- 생성자 주입을 쓰면 순환 참조가 자동으로 해결된다고 설명한다.',
'생성자 주입을 쓰면 의존성이 빠지거나 바뀌지 않는다는 것을 보장할 수 있기 때문입니다. 주입 방법에는 생성자, 세터, 필드 주입이 있습니다. 필드 주입은 코드가 짧지만 final을 쓸 수 없고, 어떤 의존성이 필요한지 밖에서 보이지 않습니다. 생성자 주입은 필드를 final로 선언할 수 있어서 한번 주입된 뒤에는 바뀌지 않고, 필요한 객체 없이는 만들 수도 없습니다. 테스트하기도 쉽습니다. 예를 들어 회원 서비스를 단위 테스트할 때 new MemberService(가짜 리포지토리)처럼 스프링을 띄우지 않고 바로 만들 수 있습니다. 필드 주입이라면 리플렉션이나 스프링의 도움이 필요합니다. 또 두 빈이 서로를 생성자로 요구하는 순환 참조가 있으면 서버를 켤 때 바로 오류가 나서 설계 문제를 일찍 알 수 있습니다. 세터 주입은 없어도 되는 선택적인 의존성에만 제한적으로 씁니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 05. 스프링 빈의 기본 스코프가 싱글톤인 이유와 주의할 점을 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-05',
'스프링 빈의 기본 스코프가 싱글톤인 이유와 주의할 점을 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. 싱글톤 스코프는 컨테이너가 빈을 하나만 만들어 여러 곳에서 공유하는 것이다.
2. 요청마다 객체를 새로 만들지 않아 생성 비용과 메모리를 아낀다.
3. 여러 요청 스레드가 같은 객체를 함께 쓰므로 값이 바뀌는 상태를 필드에 두면 안 된다.

[가점 포인트]
- 요청별 데이터는 지역 변수나 매개변수로 다룬다고 설명한다.
- 프로토타입, 요청 스코프 같은 다른 스코프를 안다.
- 디자인 패턴의 싱글톤과 컨테이너가 관리하는 싱글톤의 차이를 설명한다.

[흔한 오답]
- 싱글톤 빈은 스프링이 알아서 스레드 안전하게 만들어 준다고 설명한다.
- 요청이 올 때마다 서비스 객체가 새로 만들어진다고 설명한다.',
'싱글톤 스코프는 컨테이너 안에 빈을 하나만 만들어 공유하는 것입니다. 웹 서버는 많은 요청을 동시에 처리하는데, 요청마다 컨트롤러와 서비스, 리포지토리를 새로 만들면 생성 비용과 메모리가 낭비됩니다. 이런 객체는 대부분 기능만 있고 상태가 없어서 하나를 함께 써도 됩니다. 주의할 점은 바로 이 상태입니다. 여러 요청 스레드가 같은 객체를 쓰기 때문에, 바뀌는 값을 필드에 저장하면 서로 덮어쓰게 됩니다. 예를 들어 주문 서비스의 필드에 현재 주문 금액을 저장하면, A의 주문을 처리하는 도중에 B의 금액으로 바뀔 수 있습니다. 그래서 요청마다 다른 값은 지역 변수나 매개변수로 전달합니다. 지역 변수는 스레드마다 따로 가진 스택에 저장되므로 섞이지 않습니다. 필드에는 final로 선언한 다른 빈이나 바뀌지 않는 설정값만 둡니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 06. AOP가 무엇이고 어디에 사용하는지 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-06',
'AOP가 무엇이고 어디에 사용하는지 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. AOP는 여러 곳에 반복되는 공통 관심사를 핵심 로직에서 분리하는 프로그래밍 방식이다.
2. 로깅, 트랜잭션, 권한 검사, 실행 시간 측정 등에 쓴다.
3. 스프링 AOP는 프록시 객체가 실제 객체를 감싸 메서드 호출 전후에 공통 기능을 실행한다.

[가점 포인트]
- 어드바이스, 포인트컷, 애스펙트 용어를 설명한다.
- JDK 동적 프록시와 CGLIB의 차이를 안다.
- 같은 객체 안의 내부 호출에는 적용되지 않는다는 한계를 안다.

[흔한 오답]
- AOP가 OOP를 대체하는 방식이라고 설명한다.
- 스프링 AOP가 원본 클래스의 소스 코드를 고친다고 설명한다.',
'AOP는 여러 곳에 반복되는 공통 기능을 핵심 로직에서 떼어 내 한곳에서 관리하는 방식입니다. 예를 들어 모든 서비스 메서드의 실행 시간을 재고 싶다고 하겠습니다. 메서드마다 시작 시각과 종료 시각을 기록하는 코드를 넣으면 중복이 생기고, 정작 중요한 비즈니스 로직이 잘 보이지 않습니다. AOP를 쓰면 이 기능을 한 클래스에 작성하고, 어떤 메서드에 적용할지만 지정하면 됩니다. 스프링은 이것을 프록시로 구현합니다. 실제 객체 대신 그것을 감싼 프록시를 빈으로 등록하고, 호출이 들어오면 프록시가 공통 기능을 실행한 뒤 실제 메서드를 부릅니다. 가장 많이 쓰는 예가 @Transactional입니다. 메서드 앞에서 트랜잭션을 시작하고, 끝나면 커밋하거나 롤백하는 일을 프록시가 대신 합니다. 다만 프록시를 거쳐야 동작하므로 같은 클래스 안에서 직접 부르는 메서드에는 적용되지 않습니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 07. @Transactional의 동작 원리와, 같은 클래스 내부 호출에서 적용되지 않는 이유를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-07',
'@Transactional의 동작 원리와, 같은 클래스 내부 호출에서 적용되지 않는 이유를 설명해 주세요.',
'HARD',
'[필수 포인트]
1. 스프링이 빈을 프록시로 감싸고, 프록시가 메서드 실행 전에 트랜잭션을 시작한다.
2. 메서드가 정상적으로 끝나면 커밋하고, 예외가 나면 롤백한다.
3. 기본적으로 RuntimeException과 Error에는 롤백하고 Checked Exception에는 롤백하지 않는다.
4. 같은 클래스 안에서 부르면 프록시를 거치지 않고 실제 객체의 메서드를 바로 호출하므로 적용되지 않는다.

[가점 포인트]
- 메서드를 별도의 빈으로 분리해 해결한다고 설명한다.
- readOnly = true를 조회 메서드에 쓰는 이유를 안다.
- 전파 옵션 REQUIRED와 REQUIRES_NEW의 차이를 안다.
- 예외를 잡아서 삼키면 롤백되지 않는다는 것을 안다.

[흔한 오답]
- 어떤 예외가 나든 항상 롤백된다고 설명한다.
- private 메서드에 붙여도 똑같이 적용된다고 설명한다.',
'@Transactional은 프록시를 이용한 AOP로 동작합니다. 스프링은 실제 서비스 객체 대신 그것을 감싼 프록시를 빈으로 등록합니다. 컨트롤러가 메서드를 부르면 프록시가 먼저 트랜잭션을 시작하고 실제 메서드를 실행합니다. 정상적으로 끝나면 커밋하고, RuntimeException이나 Error가 나오면 롤백합니다. Checked Exception에는 기본으로 롤백하지 않아서 필요하면 rollbackFor를 지정합니다. 내부 호출이 문제가 되는 것도 프록시 때문입니다. 예를 들어 트랜잭션이 없는 order()가 같은 클래스의 @Transactional 메서드 saveOrder()를 부르면, 이 호출은 this.saveOrder()와 같습니다. 프록시가 아닌 실제 객체에서 바로 부르는 것이라 트랜잭션이 시작되지 않습니다. 해결하려면 saveOrder()를 다른 빈으로 옮겨 프록시를 거치게 하거나, 처음 호출되는 order()에 트랜잭션을 겁니다. 책임도 나눌 수 있어서 저는 빈을 분리하는 방법을 먼저 고려합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 08. 스프링 MVC에서 요청이 들어와 응답이 나가기까지의 과정을 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-08',
'스프링 MVC에서 요청이 들어와 응답이 나가기까지의 과정을 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. 모든 요청을 DispatcherServlet이 먼저 받는다.
2. HandlerMapping이 URL과 HTTP 메서드에 맞는 컨트롤러 메서드를 찾는다.
3. HandlerAdapter가 요청 값을 매개변수로 바꿔 컨트롤러 메서드를 실행한다.
4. REST API는 반환한 객체를 HttpMessageConverter가 JSON으로 바꾸고, 화면을 반환하면 ViewResolver가 뷰를 찾는다.

[가점 포인트]
- DispatcherServlet 앞에서 필터가, 컨트롤러 앞뒤에서 인터셉터가 동작한다고 설명한다.
- 한곳에서 요청을 받는 프런트 컨트롤러 패턴의 장점을 설명한다.
- @ExceptionHandler로 예외가 처리되는 위치를 안다.

[흔한 오답]
- 브라우저의 요청을 컨트롤러가 직접 받는다고 설명한다.
- @RestController의 응답도 ViewResolver가 처리한다고 설명한다.',
'스프링 MVC에서는 모든 요청을 DispatcherServlet이 먼저 받아 알맞은 곳으로 나눠 줍니다. 예를 들어 GET /api/members/1 요청이 왔다고 하겠습니다. DispatcherServlet은 HandlerMapping에게 이 URL과 메서드를 처리할 컨트롤러 메서드를 찾아 달라고 합니다. 찾으면 HandlerAdapter가 그 메서드를 실행하는데, 이때 URL의 1을 @PathVariable Long id로 바꾸거나 JSON 본문을 객체로 바꿔 넣어 줍니다. 컨트롤러는 서비스를 호출해 결과를 반환합니다. @RestController라면 HttpMessageConverter가 반환한 객체를 JSON으로 바꿔 응답 본문에 씁니다. @Controller에서 화면 이름을 반환했다면 ViewResolver가 해당 템플릿을 찾아 HTML을 만듭니다. 이렇게 한곳에서 요청을 받으면 매핑, 값 변환, 예외 처리 같은 공통 작업을 컨트롤러마다 반복하지 않아도 됩니다. 저는 컨트롤러에서 무엇을 처리할지만 작성하면 됩니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 09. @Controller와 @RestController의 차이를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-09',
'@Controller와 @RestController의 차이를 설명해 주세요.',
'EASY',
'[필수 포인트]
1. @Controller는 주로 화면(뷰)을 반환하며, 반환한 문자열을 뷰 이름으로 해석한다.
2. @RestController는 @Controller와 @ResponseBody를 합친 것이다.
3. @RestController는 반환한 객체를 JSON 같은 데이터로 바꿔 응답 본문에 담는다.

[가점 포인트]
- 객체를 JSON으로 바꾸는 HttpMessageConverter(Jackson)를 안다.
- ResponseEntity로 상태 코드와 헤더를 지정할 수 있다고 설명한다.
- 서버 렌더링과 React 같은 프런트엔드 분리 구조를 연결해 설명한다.

[흔한 오답]
- @Controller로는 JSON을 반환할 수 없다고 설명한다.
- @RestController에서 문자열을 반환하면 HTML 화면을 찾아 준다고 설명한다.',
'두 어노테이션의 차이는 반환값을 화면으로 볼지 데이터로 볼지입니다. @Controller에서 문자열을 반환하면 스프링은 그것을 뷰 이름으로 보고 템플릿을 찾아 HTML을 만듭니다. @RestController는 @Controller에 @ResponseBody를 합친 것으로, 반환한 객체를 JSON으로 바꿔 응답 본문에 그대로 담습니다. 예를 들어 "member"라는 문자열을 반환하면 @Controller는 member라는 화면을 찾고, @RestController는 member라는 글자를 응답으로 보냅니다. @Controller에서도 메서드에 @ResponseBody를 붙이면 데이터를 반환할 수 있습니다. 그래서 타임리프로 서버에서 화면을 만드는 프로젝트라면 @Controller를, React 같은 프런트엔드와 JSON을 주고받는 API 서버라면 @RestController를 씁니다. 상태 코드까지 정하고 싶으면 ResponseEntity를 반환해, 회원 가입에 성공했을 때 201을 보내는 식으로 쓸 수 있습니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 10. Controller, Service, Repository로 계층을 나누는 이유를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-10',
'Controller, Service, Repository로 계층을 나누는 이유를 설명해 주세요.',
'EASY',
'[필수 포인트]
1. Controller는 요청을 받아 값을 검증하고 응답을 돌려준다.
2. Service는 비즈니스 흐름과 트랜잭션을 담당한다.
3. Repository는 데이터베이스 접근을 담당한다.
4. 책임이 나뉘어 한 계층의 변경이 다른 계층에 적게 영향을 주고, 재사용과 테스트가 쉬워진다.

[가점 포인트]
- 의존 방향을 Controller에서 Service, Repository로 한쪽으로 유지한다고 설명한다.
- 비즈니스 규칙 일부를 엔티티(도메인)에 두는 방식을 안다.
- 단일 책임 원칙과 연결한다.

[흔한 오답]
- 계층을 나누면 실행 속도가 빨라진다고 설명한다.
- 비즈니스 로직을 Controller에 두는 것이 맞다고 설명한다.',
'역할별로 책임을 나눠 변경의 영향을 줄이기 위해서입니다. Controller는 HTTP 요청을 받아 값을 검증하고 응답을 만듭니다. Service는 비즈니스 흐름을 처리하고 트랜잭션의 범위를 정합니다. Repository는 DB에서 데이터를 읽고 씁니다. 회원 가입을 예로 들면, Controller는 이메일 형식이 맞는지 확인하고, Service는 이미 가입한 이메일인지 확인한 뒤 비밀번호를 암호화하고, Repository는 회원을 저장합니다. 이 코드를 모두 Controller에 넣으면 웹 요청 없이는 테스트하기 어렵고, 관리자 화면에서 같은 가입 기능이 필요할 때 다시 쓰기도 어렵습니다. 계층을 나누면 응답 형식이 바뀔 때는 Controller만, 조회 방식이 바뀔 때는 Repository만 고치면 됩니다. Service를 테스트할 때는 Repository를 가짜 객체로 바꿀 수도 있습니다. 의존 방향은 Controller에서 Service, Repository 순서로만 유지합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 11. 필터(Filter)와 인터셉터(Interceptor)의 차이를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-11',
'필터(Filter)와 인터셉터(Interceptor)의 차이를 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. 필터는 서블릿 기술로, DispatcherServlet에 요청이 도달하기 전과 응답이 나간 뒤에 동작한다.
2. 인터셉터는 스프링 MVC 기술로, DispatcherServlet과 컨트롤러 사이에서 동작한다.
3. 인터셉터는 어떤 컨트롤러 메서드가 실행될지 알 수 있고, 필터는 스프링 MVC와 관계없는 요청까지 처리할 수 있다.

[가점 포인트]
- Spring Security가 필터를 기반으로 동작한다는 것을 안다.
- 인터셉터의 preHandle, postHandle, afterCompletion을 설명한다.
- 필터에서 난 예외는 @RestControllerAdvice가 기본적으로 처리하지 못한다는 것을 안다.
- AOP와 비교한다.

[흔한 오답]
- 필터가 인터셉터보다 나중에 실행된다고 설명한다.
- 필터에서는 스프링 빈을 전혀 쓸 수 없다고 설명한다.',
'두 기능은 모두 요청의 앞뒤에서 공통 작업을 하지만 동작하는 위치가 다릅니다. 필터는 서블릿 기술이라 DispatcherServlet보다 앞에서 동작합니다. 인터셉터는 스프링 MVC의 기능이라 DispatcherServlet이 요청을 받은 뒤 컨트롤러를 부르기 전후에 동작합니다. 그래서 필터는 문자 인코딩, 인증처럼 스프링 MVC에 들어가기 전에 모든 요청에 적용할 작업에 알맞습니다. Spring Security도 필터로 동작하고, JWT를 검사하는 코드도 보통 필터에 둡니다. 인터셉터는 어떤 컨트롤러 메서드가 실행될지 알 수 있어서, 특정 어노테이션이 붙은 메서드의 권한을 확인하거나 컨트롤러의 처리 시간을 기록할 때 편리합니다. 예외 처리에도 차이가 있습니다. 인터셉터의 preHandle에서 난 예외는 @RestControllerAdvice로 처리할 수 있지만, 필터에서 난 예외는 그 바깥이라 필터에서 직접 응답을 만들어야 합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 12. 스프링에서 예외를 한곳에서 처리하는 방법과 그 장점을 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-12',
'스프링에서 예외를 한곳에서 처리하는 방법과 그 장점을 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. @RestControllerAdvice 클래스에 @ExceptionHandler 메서드를 두면 여러 컨트롤러의 예외를 한곳에서 처리할 수 있다.
2. 예외의 종류에 따라 알맞은 HTTP 상태 코드와 응답을 돌려준다.
3. 컨트롤러마다 try-catch를 반복하지 않아도 되고, 오류 응답의 형식이 통일된다.

[가점 포인트]
- 비즈니스 예외를 직접 정의하고 오류 코드를 enum으로 관리한다고 설명한다.
- 예상하지 못한 예외는 로그에 남기고 내부 정보를 응답에 노출하지 않는다고 설명한다.
- @Valid 검증 실패를 400으로 처리하는 방법을 안다.

[흔한 오답]
- 모든 예외를 200 응답에 메시지만 담아 보내는 것이 좋다고 설명한다.
- @ExceptionHandler가 필터에서 난 예외까지 모두 처리한다고 설명한다.',
'@RestControllerAdvice를 붙인 클래스에 @ExceptionHandler 메서드를 두면 컨트롤러에서 나온 예외를 한곳에서 처리할 수 있습니다. 예를 들어 없는 회원을 조회하면 서비스에서 MemberNotFoundException을 던집니다. 컨트롤러는 이 예외를 잡지 않고, 예외 처리 클래스가 받아 404 상태 코드와 오류 메시지를 담은 JSON으로 바꿉니다. 이렇게 하면 컨트롤러마다 try-catch를 반복하지 않아도 되고, 정상 흐름만 남아 코드가 읽기 쉬워집니다. 오류 응답의 형식도 통일되어 프런트엔드가 한 가지 방법으로 처리할 수 있습니다. 상태 코드는 원인에 맞춰, 입력값이 잘못되면 400, 데이터가 없으면 404, 서버 문제면 500으로 구분합니다. 예상하지 못한 예외는 자세한 내용을 로그에만 남기고 사용자에게는 일반적인 메시지를 보냅니다. 오류 내용을 그대로 보내면 테이블 이름 같은 내부 정보가 드러날 수 있기 때문입니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 13. API 응답에 엔티티 대신 DTO를 사용하는 이유를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-13',
'API 응답에 엔티티 대신 DTO를 사용하는 이유를 설명해 주세요.',
'EASY',
'[필수 포인트]
1. DTO는 계층이나 시스템 사이에서 데이터를 주고받기 위한 객체다.
2. 엔티티를 그대로 반환하면 비밀번호 같은 내부 정보가 노출될 수 있다.
3. 엔티티가 바뀌면 API 응답까지 함께 바뀌므로, DTO로 둘을 분리한다.

[가점 포인트]
- 화면마다 필요한 필드만 담을 수 있다고 설명한다.
- 양방향 연관관계의 순환 참조나 지연 로딩 문제를 안다.
- 요청 DTO에 @Valid로 입력값을 검증한다고 설명한다.
- record로 DTO를 만드는 방법을 안다.

[흔한 오답]
- DTO는 DB 테이블과 똑같은 구조여야 한다고 설명한다.
- 엔티티와 DTO는 이름만 다르고 역할이 같다고 설명한다.',
'내부 구조를 감추고, 엔티티의 변경이 API에 영향을 주지 않게 하기 위해서입니다. 엔티티는 DB 테이블과 연결된 객체이고, DTO는 데이터를 주고받기 위한 객체입니다. 예를 들어 회원 엔티티를 그대로 반환하면 암호화된 비밀번호까지 응답에 담길 수 있습니다. 또 엔티티의 name 필드를 nickname으로 바꾸면 API 응답의 이름도 바뀌어, 그 값을 쓰던 프런트엔드가 깨집니다. MemberResponse라는 DTO를 만들어 id와 닉네임만 담으면 이런 문제를 막을 수 있습니다. 연관관계가 있는 엔티티를 바로 JSON으로 바꾸면 서로를 계속 참조하거나, 필요 없는 쿼리가 나가는 문제도 생깁니다. 요청을 받을 때도 DTO를 씁니다. 회원 가입 요청에 필요한 값만 정의해 두면 사용자가 권한 같은 필드를 몰래 넣을 수 없고, @Valid로 형식도 검증할 수 있습니다. 변환 코드가 늘어나는 단점은 있지만 저는 분리하는 이점이 더 크다고 생각합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 14. JPA가 무엇이고, 사용했을 때의 장점과 단점을 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-14',
'JPA가 무엇이고, 사용했을 때의 장점과 단점을 설명해 주세요.',
'EASY',
'[필수 포인트]
1. JPA는 자바 객체와 관계형 DB의 테이블을 연결하는 ORM의 표준 명세이고, Hibernate가 대표적인 구현체다.
2. 기본적인 저장·조회 SQL을 직접 쓰지 않아도 되고, 객체 중심으로 개발할 수 있다.
3. 어떤 SQL이 나가는지 모르고 쓰면 성능 문제가 생길 수 있고, 배워야 할 내용이 많다.

[가점 포인트]
- Spring Data JPA가 JPA를 더 편하게 쓰게 하는 별도의 계층이라고 구분한다.
- 복잡한 통계나 동적 쿼리에는 JPQL, QueryDSL, MyBatis 등을 함께 쓴다고 설명한다.
- MyBatis와 비교한다.

[흔한 오답]
- JPA가 Hibernate 같은 하나의 라이브러리라고 설명한다.
- JPA를 쓰면 SQL을 몰라도 된다고 설명한다.',
'JPA는 자바 객체와 DB 테이블을 연결해 주는 ORM 기술의 표준 명세입니다. 실제로 동작하는 구현체로는 주로 Hibernate를 쓰고, Spring Data JPA는 그 위에서 리포지토리를 더 쉽게 만들게 해 줍니다. 가장 큰 장점은 반복되는 SQL을 직접 쓰지 않아도 된다는 것입니다. 예를 들어 회원에 전화번호 컬럼이 추가되면, SQL을 직접 쓰는 방식에서는 INSERT와 SELECT를 모두 고쳐야 하지만 JPA에서는 엔티티에 필드를 하나 추가하면 됩니다. 개발자는 테이블보다 객체를 중심으로 생각할 수 있습니다. 단점은 내부 동작을 모르고 쓰면 예상보다 많은 쿼리가 나갈 수 있다는 것입니다. 그래서 SQL을 몰라도 되는 것이 아니라, 로그로 실제 쿼리를 확인하며 써야 합니다. 복잡한 통계 조회는 JPA 메서드만으로 표현하기 어려워서 JPQL이나 네이티브 쿼리를 함께 쓰기도 합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 15. JPA의 영속성 컨텍스트가 무엇이고 어떤 이점이 있는지 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-15',
'JPA의 영속성 컨텍스트가 무엇이고 어떤 이점이 있는지 설명해 주세요.',
'HARD',
'[필수 포인트]
1. 영속성 컨텍스트는 엔티티를 보관하고 관리하는 공간이며, 보통 트랜잭션과 함께 시작하고 끝난다.
2. 1차 캐시가 있어 같은 트랜잭션에서 같은 엔티티를 다시 찾으면 DB 대신 보관한 객체를 돌려준다.
3. 변경 감지로 엔티티의 값을 바꾸면 따로 저장하지 않아도 UPDATE가 나간다.
4. 쓰기 지연으로 SQL을 모아 두었다가 플러시할 때 DB에 보낸다.

[가점 포인트]
- 같은 엔티티는 == 비교도 true인 동일성 보장을 안다.
- 비영속, 영속, 준영속, 삭제 상태를 설명한다.
- 플러시와 커밋의 차이를 안다.
- IDENTITY 전략에서는 저장할 때 바로 INSERT가 나간다는 것을 안다.

[흔한 오답]
- 1차 캐시가 모든 사용자 요청이 공유하는 캐시라고 설명한다.
- 트랜잭션 밖에서 값을 바꿔도 변경 감지가 동작한다고 설명한다.',
'영속성 컨텍스트는 JPA가 엔티티를 보관하고 관리하는 공간입니다. 스프링에서는 보통 트랜잭션이 시작될 때 만들어지고 끝날 때 사라집니다. 이점은 크게 세 가지입니다. 첫째, 1차 캐시입니다. 한 트랜잭션에서 id가 1인 회원을 두 번 조회하면 두 번째는 DB에 가지 않고 보관하던 객체를 돌려줍니다. 둘째, 변경 감지입니다. 예를 들어 닉네임을 바꿀 때 회원을 조회해 member.changeNickname()만 호출하면 됩니다. 처음 조회했을 때의 상태와 비교해 달라진 점이 있으면 커밋할 때 UPDATE를 보내므로 save()를 다시 부르지 않아도 됩니다. 셋째, 쓰기 지연입니다. SQL을 모아 두었다가 플러시할 때 보냅니다. 주의할 점은 이 기능이 영속성 컨텍스트가 관리하는 엔티티에만 적용된다는 것입니다. 트랜잭션이 끝나 분리된 준영속 상태의 엔티티는 값을 바꿔도 DB에 반영되지 않습니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 16. JPA의 N+1 문제가 무엇이고 어떻게 해결하는지 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-16',
'JPA의 N+1 문제가 무엇이고 어떻게 해결하는지 설명해 주세요.',
'HARD',
'[필수 포인트]
1. N+1 문제는 목록을 조회하는 쿼리 1번에, 연관된 데이터를 가져오는 쿼리가 행 수만큼 N번 더 나가는 것이다.
2. 조회한 엔티티의 연관 엔티티를 하나씩 따로 불러오기 때문에 생긴다.
3. 페치 조인이나 @EntityGraph로 연관 엔티티를 한 번에 조회해 해결한다.
4. 즉시 로딩으로 바꾸는 것은 해결책이 아니다.

[가점 포인트]
- 배치 사이즈 설정으로 IN 쿼리로 묶어 조회하는 방법을 안다.
- 컬렉션 페치 조인과 페이징을 함께 쓸 때의 문제를 안다.
- 필요한 값만 DTO로 바로 조회하는 방법을 말한다.
- 쿼리 로그로 발견한다고 설명한다.

[흔한 오답]
- 지연 로딩을 쓰면 N+1 문제가 생기지 않는다고 설명한다.
- N+1은 DB 인덱스가 없어서 생긴다고 설명한다.',
'N+1 문제는 목록을 한 번 조회했는데, 연관된 데이터를 가져오려고 쿼리가 N번 더 나가는 현상입니다. 예를 들어 게시글 100개를 조회하고 화면에 작성자 이름을 보여 준다고 하겠습니다. 게시글을 가져오는 쿼리 1번 뒤에, 게시글마다 작성자를 조회하면서 최대 100번의 쿼리가 더 나갑니다. 데이터가 적을 때는 모르고 지나가다가 많아지면 급격히 느려집니다. 즉시 로딩으로 바꿔도 JPQL로 목록을 조회하면 똑같이 추가 쿼리가 나가므로 해결되지 않습니다. 가장 기본적인 방법은 페치 조인입니다. select p from Post p join fetch p.author처럼 쓰면 게시글과 작성자를 한 번의 쿼리로 가져옵니다. @EntityGraph로도 비슷하게 할 수 있습니다. 게시글의 댓글처럼 컬렉션을 페이징과 함께 가져와야 하면 배치 사이즈를 설정해, 100번 나갈 쿼리를 IN 조건으로 묶습니다. 저는 연관관계를 지연 로딩으로 두고, 필요한 조회에만 페치 조인을 씁니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 17. 지연 로딩과 즉시 로딩의 차이를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-17',
'지연 로딩과 즉시 로딩의 차이를 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. 즉시 로딩은 엔티티를 조회할 때 연관된 엔티티도 함께 불러온다.
2. 지연 로딩은 연관 엔티티 자리에 프록시를 두고, 실제로 사용할 때 조회한다.
3. 즉시 로딩은 쓰지 않는 데이터까지 불러오고 예상하지 못한 쿼리를 만들 수 있어, 보통 지연 로딩을 기본으로 쓴다.

[가점 포인트]
- @ManyToOne과 @OneToOne은 기본이 즉시 로딩, @OneToMany와 @ManyToMany는 지연 로딩이라는 것을 안다.
- 트랜잭션이 끝난 뒤 프록시를 쓰면 LazyInitializationException이 난다고 설명한다.
- 함께 필요한 조회에는 페치 조인을 쓴다고 설명한다.

[흔한 오답]
- 지연 로딩은 모든 데이터를 천천히 불러오는 방식이라고 설명한다.
- 즉시 로딩이 쿼리가 적어 항상 유리하다고 설명한다.',
'두 방식은 연관된 엔티티를 언제 불러오는지가 다릅니다. 즉시 로딩은 주문을 조회할 때 회원도 바로 함께 불러옵니다. 지연 로딩은 주문만 불러오고 회원 자리에는 프록시라는 가짜 객체를 넣어 둡니다. 그리고 order.getMember().getName()처럼 실제로 값을 쓸 때 회원을 조회합니다. 저는 지연 로딩을 기본으로 씁니다. 주문 번호와 금액만 필요한 화면에서도 회원을 매번 불러오면 낭비이고, 연관관계가 늘수록 어떤 쿼리가 나갈지 예상하기 어렵기 때문입니다. @ManyToOne과 @OneToOne은 기본값이 즉시 로딩이라서 fetch = FetchType.LAZY를 직접 지정합니다. 지연 로딩에도 주의할 점이 있습니다. 트랜잭션이 끝나 영속성 컨텍스트가 닫힌 뒤에 프록시를 쓰면 LazyInitializationException이 납니다. 그래서 필요한 데이터는 서비스의 트랜잭션 안에서 DTO로 바꾸고, 회원이 꼭 필요한 조회에는 페치 조인을 씁니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 18. Spring Security에서 로그인한 사용자를 인증하는 과정을 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-18',
'Spring Security에서 로그인한 사용자를 인증하는 과정을 설명해 주세요.',
'HARD',
'[필수 포인트]
1. Spring Security는 여러 필터가 이어진 필터 체인으로, 컨트롤러에 도달하기 전에 요청을 검사한다.
2. 인증은 사용자가 누구인지 확인하는 것이고, 인가는 그 사용자에게 권한이 있는지 확인하는 것이다.
3. 로그인할 때 사용자 정보를 조회하고 PasswordEncoder로 입력한 비밀번호와 저장된 해시를 비교한다.
4. 인증에 성공하면 인증 정보를 SecurityContext에 담아 이후 처리에서 현재 사용자를 알 수 있게 한다.

[가점 포인트]
- AuthenticationManager, AuthenticationProvider, UserDetailsService의 역할을 설명한다.
- JWT 방식에서는 직접 만든 필터가 요청마다 토큰을 검증해 인증 정보를 넣는다고 설명한다.
- 401과 403의 차이를 안다.
- BCrypt처럼 솔트를 쓰는 단방향 해시를 설명한다.

[흔한 오답]
- 인증과 인가를 서로 바꿔 설명한다.
- 저장된 비밀번호를 복호화해 입력값과 비교한다고 설명한다.',
'Spring Security는 여러 개의 필터가 이어진 필터 체인으로 동작해서, 컨트롤러에 도달하기 전에 요청을 검사합니다. 먼저 인증과 인가를 구분해야 합니다. 인증은 누구인지 확인하는 것이고, 인가는 그 사람이 이 기능을 쓸 권한이 있는지 확인하는 것입니다. 아이디와 비밀번호로 로그인하면 필터가 값을 꺼내 AuthenticationManager에 넘깁니다. 그러면 UserDetailsService가 DB에서 회원을 찾고, PasswordEncoder가 입력한 비밀번호와 저장된 해시가 맞는지 확인합니다. 해시는 되돌릴 수 없으므로 복호화해서 비교하는 것이 아닙니다. 성공하면 인증 정보를 SecurityContext에 담고, 컨트롤러나 권한 검사에서 현재 사용자를 꺼내 쓸 수 있습니다. JWT를 쓴다면 요청마다 필터가 토큰을 검증하고 같은 방식으로 인증 정보를 넣습니다. 예를 들어 로그인하지 않고 마이페이지에 접근하면 401을, 일반 회원이 관리자 기능에 접근하면 403을 돌려줍니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 19. 세션 방식과 JWT 방식 인증의 차이를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-19',
'세션 방식과 JWT 방식 인증의 차이를 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. 세션 방식은 로그인 정보를 서버에 저장하고, 클라이언트는 세션 ID를 쿠키로 보낸다.
2. JWT 방식은 서명된 토큰에 사용자 정보를 담아 클라이언트가 보관하고, 서버는 서명을 검증한다.
3. 세션은 서버에서 바로 만료시킬 수 있지만, 서버가 여러 대면 세션을 공유해야 한다.
4. JWT는 서버에 상태를 저장하지 않아 확장하기 쉽지만, 발급한 토큰을 만료 전에 무효로 만들기 어렵다.

[가점 포인트]
- access 토큰은 짧게, refresh 토큰은 길게 두는 방식을 설명한다.
- JWT의 내용은 누구나 읽을 수 있어 민감한 정보를 담지 않는다고 설명한다.
- 토큰의 저장 위치에 따른 XSS, CSRF 위험을 안다.

[흔한 오답]
- JWT의 내용은 암호화되어 있어 볼 수 없다고 설명한다.
- JWT가 세션보다 항상 안전하다고 설명한다.',
'가장 큰 차이는 로그인 상태를 어디에 두는지입니다. 세션 방식은 서버가 로그인 정보를 저장하고, 클라이언트는 세션 ID만 쿠키로 보냅니다. JWT 방식은 회원 번호와 만료 시각 등을 담아 서명한 토큰을 클라이언트에 주고, 서버는 요청마다 서명과 만료 시각만 확인합니다. 세션은 서버에서 지우면 바로 로그아웃시킬 수 있습니다. 대신 서버가 여러 대면 어느 서버로 요청이 가도 알 수 있도록 Redis 같은 저장소로 세션을 공유해야 합니다. JWT는 서버에 상태가 없어 서버를 늘리기 쉽지만, 토큰이 탈취되면 만료될 때까지 막기 어렵습니다. 그래서 access 토큰은 1시간처럼 짧게 두고, 새로 발급받는 데 쓰는 refresh 토큰은 DB에 저장해 필요할 때 무효로 만듭니다. 또 JWT의 내용은 서명된 것이지 암호화된 것이 아니어서 누구나 읽을 수 있으므로, 비밀번호 같은 정보를 넣으면 안 됩니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 20. 단위 테스트와 통합 테스트의 차이를 스프링 부트와 연결해 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Spring Boot'),
'spring-boot-20',
'단위 테스트와 통합 테스트의 차이를 스프링 부트와 연결해 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. 단위 테스트는 클래스나 메서드 하나를 다른 부분과 분리해 빠르게 검증한다.
2. 통합 테스트는 여러 계층과 DB, 스프링 설정이 함께 제대로 동작하는지 검증한다.
3. 단위 테스트에서는 의존 객체를 Mock 같은 가짜 객체로 바꾸고, 통합 테스트는 @SpringBootTest로 스프링을 띄운다.
4. 단위 테스트를 많이 두고 통합 테스트는 중요한 흐름에 집중하는 식으로 함께 쓴다.

[가점 포인트]
- @WebMvcTest, @DataJpaTest 같은 슬라이스 테스트를 안다.
- given-when-then 구조로 테스트를 작성한다고 설명한다.
- 테스트가 있으면 리팩터링할 때 안전하다고 설명한다.

[흔한 오답]
- 모든 테스트에 @SpringBootTest를 붙이는 것이 가장 좋다고 설명한다.
- 단위 테스트가 통과하면 통합 테스트는 필요 없다고 설명한다.',
'단위 테스트는 한 부분만 떼어 내 검증하는 것이고, 통합 테스트는 여러 부분이 함께 동작하는지 검증하는 것입니다. 예를 들어 주문 서비스의 할인 계산을 확인할 때는 단위 테스트를 씁니다. 스프링을 띄우지 않고 서비스 객체를 직접 만들고, 리포지토리는 Mockito로 만든 가짜 객체를 넣습니다. 아주 빠르고, 실패하면 어디가 문제인지 바로 알 수 있습니다. 하지만 쿼리가 잘못됐거나 보안 설정이 빠진 문제는 찾지 못합니다. 그래서 주문 API를 호출해 DB에 저장되는 것까지 확인하는 통합 테스트도 필요합니다. 이때는 @SpringBootTest로 스프링 전체를 띄우기 때문에 느립니다. 그 중간으로 웹 계층만 띄우는 @WebMvcTest나 JPA 관련 부분만 띄우는 @DataJpaTest도 있습니다. 저는 규칙과 계산은 단위 테스트로 촘촘하게 확인하고, 로그인이나 주문 같은 중요한 흐름은 통합 테스트로 확인하겠습니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
