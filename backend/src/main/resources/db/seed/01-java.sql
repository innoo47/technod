-- Java 면접 질문. 작성 형식과 규칙은 docs/backend/seed-data.md를 따른다.

-- 01. JVM의 메모리 구조를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-01',
'JVM의 메모리 구조를 설명해 주세요.',
'EASY',
'[필수 포인트]
1. 힙은 객체와 배열이 저장되는 공간이며 모든 스레드가 공유하고 GC의 대상이다.
2. 스택은 스레드마다 하나씩 있고, 메서드를 호출할 때마다 지역 변수와 매개변수를 담은 프레임이 쌓였다가 끝나면 사라진다.
3. 메서드 영역은 클래스 정보, 상수 풀, static 변수처럼 클래스 단위의 데이터를 담고 모든 스레드가 공유한다.

[가점 포인트]
- PC 레지스터와 네이티브 메서드 스택까지 설명한다.
- Java 8부터 PermGen 대신 네이티브 메모리를 쓰는 Metaspace에 클래스 메타데이터를 둔다는 것을 안다.
- StackOverflowError와 OutOfMemoryError가 어느 영역에서 나는지 연결한다.

[흔한 오답]
- 힙도 스레드마다 따로 있다고 설명한다.
- 지역 변수가 가리키는 객체까지 스택에 저장된다고 설명한다.',
'JVM 메모리는 크게 모든 스레드가 공유하는 힙과 메서드 영역, 그리고 스레드마다 따로 가지는 스택으로 나뉩니다. 힙에는 new로 만든 객체와 배열이 저장되고, 더 이상 참조되지 않는 객체는 GC가 정리합니다. 메서드 영역에는 클래스 정보와 상수 풀, static 변수처럼 클래스 단위의 데이터가 있습니다. 스택에는 메서드를 호출할 때마다 프레임이 쌓이고, 그 안에 지역 변수와 매개변수가 저장됩니다. 예를 들어 메서드 안에서 User user = new User()를 실행하면 참조 변수 user는 스택에, 실제 User 객체는 힙에 있습니다. 그래서 재귀 호출이 너무 깊어지면 StackOverflowError가, 객체가 계속 쌓이면 힙에서 OutOfMemoryError가 발생합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 02. ==와 equals()의 차이를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-02',
'==와 equals()의 차이를 설명해 주세요.',
'EASY',
'[필수 포인트]
1. 기본형에 ==를 쓰면 값을 비교하고, 참조형에 쓰면 같은 객체를 가리키는지 비교한다.
2. equals()는 객체의 논리적 동등성을 비교하기 위한 메서드다.
3. Object의 equals()는 ==와 똑같이 동작하므로, 내용으로 비교하려면 재정의해야 한다.

[가점 포인트]
- 문자열 리터럴이 상수 풀을 공유해 ==가 true가 될 수 있다는 것을 설명한다.
- Integer 캐시(-128~127) 때문에 ==의 결과가 달라지는 예를 든다.
- null에 안전한 Objects.equals()를 안다.

[흔한 오답]
- equals()는 재정의하지 않아도 항상 내용을 비교한다고 설명한다.',
'==는 기본형이면 값을, 참조형이면 두 변수가 같은 객체를 가리키는지를 비교합니다. equals()는 두 객체가 논리적으로 같은지를 비교하는 메서드입니다. 다만 Object에 정의된 equals()는 ==와 똑같이 참조를 비교하기 때문에, 내용으로 비교하려면 클래스에서 재정의해야 합니다. String은 이미 재정의되어 있어서 new String("a")로 만든 두 객체를 ==로 비교하면 false지만 equals()로 비교하면 true입니다. 문자열 리터럴끼리는 상수 풀의 같은 객체를 쓰기 때문에 ==도 true가 나올 수 있는데, 여기에 기대면 버그가 생기기 쉽습니다. 그래서 객체의 내용을 비교할 때는 항상 equals()를 쓰고, null일 수 있으면 Objects.equals()를 씁니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 03. equals()를 재정의할 때 hashCode()도 함께 재정의해야 하는 이유는 무엇인가요?
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-03',
'equals()를 재정의할 때 hashCode()도 함께 재정의해야 하는 이유는 무엇인가요?',
'MEDIUM',
'[필수 포인트]
1. equals()로 같은 두 객체는 hashCode()도 같아야 한다는 규약이 있다.
2. HashMap, HashSet 같은 해시 기반 컬렉션은 hashCode()로 버킷을 찾은 다음 equals()로 비교한다.
3. hashCode()를 재정의하지 않으면 내용이 같은 객체도 다른 버킷에 들어가 조회에 실패하거나 중복 저장될 수 있다.

[가점 포인트]
- hashCode()가 같아도 equals()는 다를 수 있다(해시 충돌)는 것을 설명한다.
- 키로 쓰는 객체는 불변으로 만드는 것이 안전한 이유를 안다.
- record나 Objects.hash()를 쓰는 방법을 안다.

[흔한 오답]
- hashCode()가 같으면 반드시 같은 객체라고 설명한다.
- hashCode()를 재정의하지 않으면 컴파일 오류가 난다고 설명한다.',
'equals()로 같다고 판단되는 두 객체는 hashCode()도 같아야 한다는 규약이 있고, 해시 기반 컬렉션이 이 규약을 전제로 동작하기 때문입니다. HashMap이나 HashSet은 먼저 hashCode()로 버킷을 찾고, 그 안에서 equals()로 같은 키인지 확인합니다. 예를 들어 이메일이 같으면 같은 회원으로 보도록 equals()만 재정의했다면, 이메일이 같은 두 객체의 해시값은 서로 다를 수 있습니다. 그러면 HashSet에 둘 다 저장되거나, HashMap에 넣은 값을 같은 이메일의 새 객체로 찾지 못합니다. 반대로 해시값이 같다고 꼭 같은 객체인 것은 아니고, 이런 충돌은 equals()로 구분합니다. 그래서 두 메서드는 같은 필드를 기준으로 함께 재정의하고, 단순한 값 객체라면 둘 다 자동으로 만들어 주는 record를 쓰기도 합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 04. String, StringBuilder, StringBuffer의 차이를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-04',
'String, StringBuilder, StringBuffer의 차이를 설명해 주세요.',
'EASY',
'[필수 포인트]
1. String은 불변이라서 문자열을 바꾸면 새 객체가 만들어진다.
2. StringBuilder와 StringBuffer는 가변이라서 내부 버퍼를 수정한다.
3. StringBuffer는 메서드가 동기화되어 스레드 안전하고, StringBuilder는 동기화가 없어 단일 스레드에서 더 빠르다.

[가점 포인트]
- 반복문 안의 + 연산이 비효율적인 이유를 설명한다.
- String이 불변이어서 얻는 장점(상수 풀 공유, 스레드 안전, 해시값 캐싱)을 안다.

[흔한 오답]
- StringBuilder가 스레드 안전하다고 반대로 설명한다.
- 모든 + 연산이 항상 느리므로 쓰면 안 된다고 설명한다.',
'가장 큰 차이는 불변인지 가변인지입니다. String은 불변이라서 문자열을 이어 붙이면 기존 객체가 바뀌지 않고 새 객체가 만들어집니다. StringBuilder와 StringBuffer는 내부 버퍼를 직접 수정하는 가변 객체라서 문자열을 자주 바꿀 때 유리합니다. 둘의 차이는 동기화입니다. StringBuffer는 메서드가 synchronized라서 여러 스레드가 함께 써도 안전하지만, StringBuilder는 동기화가 없는 대신 더 빠릅니다. 예를 들어 반복문에서 문자열을 수천 번 이어 붙일 때 String에 +를 쓰면 매번 새 객체가 생기므로 StringBuilder가 적합합니다. 반면 한두 번 이어 붙이는 정도는 읽기 쉬운 +로 충분하고, 버퍼를 여러 스레드가 공유하는 드문 경우에만 StringBuffer를 고려합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 05. 오버로딩과 오버라이딩의 차이를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-05',
'오버로딩과 오버라이딩의 차이를 설명해 주세요.',
'EASY',
'[필수 포인트]
1. 오버로딩은 이름은 같고 매개변수의 개수나 타입이 다른 메서드를 여러 개 정의하는 것이다.
2. 오버라이딩은 상속받은 메서드를 하위 클래스에서 같은 시그니처로 재정의하는 것이다.
3. 오버로딩은 컴파일 시점에, 오버라이딩은 실행 시점에 실제 객체의 타입에 따라 호출할 메서드가 정해진다.

[가점 포인트]
- @Override를 붙이는 이유를 설명한다.
- 오버라이딩할 때 접근 제어자를 더 좁힐 수 없다는 등의 규칙을 안다.
- 오버라이딩을 다형성과 연결해 설명한다.

[흔한 오답]
- 반환 타입만 달라도 오버로딩이 된다고 설명한다.
- static 메서드도 오버라이딩된다고 설명한다.',
'오버로딩은 같은 이름의 메서드를 매개변수만 다르게 여러 개 만드는 것이고, 오버라이딩은 상속받은 메서드를 하위 클래스에서 다시 정의하는 것입니다. 오버로딩의 예는 println()입니다. int를 넘기든 String을 넘기든 이름은 같지만 서로 다른 메서드이고, 어느 것을 호출할지는 컴파일할 때 정해집니다. 이때 매개변수가 달라야 하며, 반환 타입만 다르면 컴파일 오류가 납니다. 오버라이딩은 Animal의 sound()를 Dog가 재정의하는 경우입니다. Animal 타입 변수로 호출해도 실행 시점에 실제 객체인 Dog의 메서드가 실행되고, 이것이 다형성의 바탕이 됩니다. 오버라이딩할 때는 @Override를 붙여 시그니처를 잘못 적은 실수를 컴파일러가 잡게 합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 06. 추상 클래스와 인터페이스의 차이를 설명하고, 각각 언제 쓰는지 말해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-06',
'추상 클래스와 인터페이스의 차이를 설명하고, 각각 언제 쓰는지 말해 주세요.',
'MEDIUM',
'[필수 포인트]
1. 추상 클래스는 하나만 상속할 수 있고, 인터페이스는 여러 개를 구현할 수 있다.
2. 추상 클래스는 인스턴스 필드와 생성자로 상태를 가질 수 있지만, 인터페이스는 상수만 가질 수 있다.
3. 추상 클래스는 밀접하게 관련된 클래스들이 공통 상태와 구현을 공유할 때 쓴다.
4. 인터페이스는 서로 관련이 없는 클래스에도 같은 역할(기능)을 약속할 때 쓴다.

[가점 포인트]
- Java 8부터 인터페이스에 default, static 메서드를 둘 수 있다는 것을 안다.
- 템플릿 메서드 패턴이나 DIP 같은 실제 활용을 예로 든다.

[흔한 오답]
- 인터페이스에는 구현이 있는 메서드를 절대 둘 수 없다고 설명한다.
- 둘은 문법만 다르고 용도는 같다고 설명한다.',
'추상 클래스는 공통 상태와 구현을 물려주기 위한 것이고, 인터페이스는 할 수 있는 역할을 약속하기 위한 것입니다. 추상 클래스는 인스턴스 필드와 생성자를 가질 수 있지만 하나만 상속할 수 있습니다. 인터페이스는 상수 외의 상태를 가질 수 없는 대신 여러 개를 구현할 수 있습니다. Java 8부터 default 메서드가 생겨 인터페이스에도 구현을 둘 수 있지만, 인스턴스 상태를 가질 수 없다는 차이는 그대로입니다. 예를 들어 여러 엔티티가 생성 시각과 수정 시각 필드를 공유한다면 추상 클래스가 맞습니다. 반대로 카드 결제와 계좌 이체처럼 내부 구현은 다르지만 pay()라는 같은 역할을 해야 한다면 인터페이스가 맞습니다. 저는 구현을 바꾸기 쉬운 인터페이스를 먼저 고려하고, 공유할 상태가 있을 때 추상 클래스를 씁니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 07. ArrayList와 LinkedList의 차이를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-07',
'ArrayList와 LinkedList의 차이를 설명해 주세요.',
'EASY',
'[필수 포인트]
1. ArrayList는 내부 배열에, LinkedList는 앞뒤 노드를 참조로 연결한 이중 연결 리스트에 데이터를 저장한다.
2. 인덱스로 조회할 때 ArrayList는 O(1), LinkedList는 노드를 따라가야 해서 O(n)이다.
3. 중간에 삽입·삭제할 때 ArrayList는 뒤의 원소를 옮겨야 하고, LinkedList는 연결만 바꾸면 되지만 그 위치를 찾는 데 O(n)이 걸린다.

[가점 포인트]
- ArrayList의 용량이 차면 더 큰 배열로 복사한다는 것을 안다.
- 메모리 지역성 때문에 실무에서는 대부분 ArrayList가 빠르다는 것을 설명한다.
- 큐나 스택 용도로는 ArrayDeque가 낫다는 것을 안다.

[흔한 오답]
- LinkedList의 중간 삽입이 위치 탐색까지 포함해 항상 O(1)이라고 설명한다.',
'두 클래스 모두 List를 구현하지만 내부 구조가 다릅니다. ArrayList는 연속된 배열에 저장하고, LinkedList는 각 노드가 앞뒤 노드를 참조하는 이중 연결 리스트입니다. 그래서 인덱스로 조회할 때 ArrayList는 바로 접근해 O(1)이지만, LinkedList는 노드를 차례로 따라가야 해서 O(n)입니다. 중간에 삽입하거나 삭제할 때 ArrayList는 뒤의 원소를 모두 옮겨야 합니다. LinkedList는 연결만 바꾸면 되지만, 그 위치까지 찾아가는 데 O(n)이 걸립니다. 예를 들어 게시글 목록처럼 순서대로 읽는 일이 많으면 ArrayList가 적합합니다. 배열은 메모리에 붙어 있어 캐시 효율도 좋기 때문에 저는 기본으로 ArrayList를 쓰고, 양 끝에서 넣고 빼는 큐가 필요하면 LinkedList보다 ArrayDeque를 씁니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 08. HashMap의 내부 동작 원리를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-08',
'HashMap의 내부 동작 원리를 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. 키의 hashCode()로 해시값을 구해 배열에서 저장할 버킷의 위치를 정한다.
2. 서로 다른 키가 같은 버킷에 들어가는 충돌이 나면 연결 리스트로 이어서 저장하고, equals()로 키를 구분한다.
3. Java 8부터 한 버킷에 노드가 많아지면 레드-블랙 트리로 바꿔 최악의 조회를 O(log n)으로 줄인다.
4. 저장된 개수가 용량 × 부하율(기본 0.75)을 넘으면 배열을 두 배로 늘리고 다시 배치한다.

[가점 포인트]
- 트리로 바뀌는 조건(노드 8개 이상, 배열 크기 64 이상)을 안다.
- 배열 크기를 2의 거듭제곱으로 두는 이유를 안다.
- 예상 크기를 알면 초기 용량을 지정해 리사이징을 줄일 수 있다고 설명한다.

[흔한 오답]
- 충돌이 나면 기존 값을 덮어쓴다고 설명한다.
- 조회가 어떤 경우에도 O(1)이라고 설명한다.',
'HashMap은 배열과 해시 함수를 이용해 키로 값을 평균 O(1)에 찾는 자료구조입니다. 값을 넣으면 키의 hashCode()로 배열의 어느 버킷에 저장할지 정합니다. 서로 다른 키가 같은 버킷에 들어가는 충돌이 생기면 연결 리스트로 이어서 저장하고, 조회할 때 equals()로 원하는 키를 찾습니다. 한 버킷에 노드가 많이 몰리면 느려지기 때문에, Java 8부터는 노드가 8개 이상이고 배열 크기가 64 이상이면 레드-블랙 트리로 바꿔 최악의 경우에도 O(log n)에 찾습니다. 또 저장된 개수가 용량의 75%를 넘으면 배열을 두 배로 늘리고 다시 배치합니다. 이 비용이 크기 때문에, 예를 들어 데이터 1만 건을 넣을 것을 미리 안다면 초기 용량을 넉넉히 지정하는 것이 좋습니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 09. HashMap과 ConcurrentHashMap의 차이를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-09',
'HashMap과 ConcurrentHashMap의 차이를 설명해 주세요.',
'HARD',
'[필수 포인트]
1. HashMap은 동기화되지 않아 여러 스레드가 동시에 쓰면 데이터가 유실되거나 구조가 깨질 수 있다.
2. ConcurrentHashMap은 스레드 안전하며, 맵 전체가 아닌 일부(버킷)에만 락을 걸어 동시에 쓸 수 있다.
3. Java 8 이후 ConcurrentHashMap은 빈 버킷에는 CAS로, 이미 노드가 있는 버킷에는 첫 노드에 synchronized를 걸어 쓴다.

[가점 포인트]
- Collections.synchronizedMap이나 Hashtable과 비교해 성능 차이를 설명한다.
- null 키와 값을 허용하지 않는 이유를 안다.
- get 후 put처럼 나뉜 연산은 원자적이지 않아 computeIfAbsent나 merge를 써야 한다고 설명한다.

[흔한 오답]
- ConcurrentHashMap이 읽을 때도 항상 락을 건다고 설명한다.
- ConcurrentHashMap만 쓰면 여러 연산을 묶어도 안전하다고 설명한다.',
'가장 큰 차이는 스레드 안전성입니다. HashMap은 동기화가 없어서 여러 스레드가 동시에 쓰면 데이터가 유실될 수 있습니다. ConcurrentHashMap은 스레드 안전하면서도 맵 전체를 잠그지 않아 성능이 좋습니다. Java 8 이후에는 빈 버킷에 넣을 때 CAS를 쓰고, 이미 노드가 있으면 그 버킷의 첫 노드에만 락을 겁니다. 그래서 서로 다른 버킷에는 동시에 쓸 수 있고, 읽기는 보통 락 없이 처리됩니다. 메서드마다 맵 전체를 잠그는 Hashtable보다 유리한 이유입니다. 다만 값을 읽고 1을 더해 다시 넣는 것처럼 여러 연산을 묶으면 그 사이에 다른 스레드가 끼어들 수 있습니다. 예를 들어 여러 요청이 함께 올리는 조회수라면 merge() 같은 원자적 메서드를 쓰고, 한 스레드만 쓰는 지역 변수라면 HashMap으로 충분합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 10. Checked Exception과 Unchecked Exception의 차이를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-10',
'Checked Exception과 Unchecked Exception의 차이를 설명해 주세요.',
'EASY',
'[필수 포인트]
1. Checked Exception은 Exception을 상속하면서 RuntimeException은 상속하지 않는 예외이고, Unchecked Exception은 RuntimeException(과 Error) 계열이다.
2. Checked Exception은 try-catch로 처리하거나 throws로 선언하지 않으면 컴파일 오류가 난다.
3. Unchecked Exception은 처리를 강제하지 않으며, 주로 프로그래밍 오류나 복구하기 어려운 상황에 쓴다.

[가점 포인트]
- 스프링의 @Transactional이 기본으로 Unchecked Exception과 Error에만 롤백한다는 것을 안다.
- Checked Exception을 원인으로 담아 Unchecked Exception으로 바꿔 던지는 방식을 설명한다.
- 각각의 예(IOException, NullPointerException 등)를 든다.

[흔한 오답]
- Checked Exception은 컴파일할 때 발생하는 예외라고 설명한다.',
'두 예외의 차이는 컴파일러가 처리를 강제하는지입니다. Checked Exception은 IOException처럼 RuntimeException을 상속하지 않는 예외로, try-catch로 잡거나 throws로 선언하지 않으면 컴파일되지 않습니다. Unchecked Exception은 NullPointerException이나 IllegalArgumentException처럼 RuntimeException을 상속한 예외로, 처리를 강제하지 않습니다. 둘 다 실제로 발생하는 시점은 실행 중입니다. 저는 호출한 쪽이 복구할 수 있는 상황이 아니라면 Unchecked Exception을 씁니다. 예를 들어 없는 회원을 조회했을 때는 RuntimeException을 상속한 예외를 던지고, 한곳에서 404 응답으로 바꿉니다. 또 스프링의 @Transactional은 기본적으로 Unchecked Exception과 Error에만 롤백하기 때문에, Checked Exception에도 롤백하려면 rollbackFor를 지정해야 합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 11. 가비지 컬렉션(GC)의 동작 원리를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-11',
'가비지 컬렉션(GC)의 동작 원리를 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. GC는 GC 루트에서 참조를 따라가 도달할 수 없는 객체를 찾아 힙 메모리를 회수한다.
2. 대부분의 객체는 금방 죽는다는 가정에 따라 힙을 Young 영역과 Old 영역으로 나눈다.
3. 새 객체는 Young 영역에 생기고, Minor GC에서 여러 번 살아남으면 Old 영역으로 옮겨진다.
4. GC 중에는 애플리케이션 스레드가 멈추는 Stop-The-World가 생길 수 있다.

[가점 포인트]
- Eden과 Survivor 영역의 역할을 설명한다.
- G1이나 ZGC 같은 수집기의 특징을 안다.
- GC가 있어도 static 컬렉션 등이 참조를 붙잡고 있으면 메모리 누수가 생긴다고 설명한다.

[흔한 오답]
- System.gc()를 호출하면 GC가 반드시 바로 실행된다고 설명한다.
- 참조 횟수만 세서 회수한다고 설명한다.',
'GC는 더 이상 쓰지 않는 객체를 찾아 힙 메모리를 자동으로 회수하는 기능입니다. 스택의 지역 변수나 static 변수 같은 GC 루트에서 참조를 따라가 보고, 도달할 수 없는 객체를 회수합니다. 대부분의 객체는 금방 쓸모없어지기 때문에, 힙을 Young 영역과 Old 영역으로 나눠 효율을 높입니다. 새 객체는 Young 영역에 만들어지고, 이 영역만 정리하는 Minor GC에서 여러 번 살아남으면 Old 영역으로 옮겨집니다. GC 중에는 애플리케이션이 멈추는 Stop-The-World가 생길 수 있어서, G1이나 ZGC는 이 시간을 줄이는 데 초점을 둡니다. 다만 GC가 있어도 메모리 누수는 생깁니다. 예를 들어 static Map에 캐시를 계속 쌓기만 하면 참조가 남아 있어 회수되지 않으므로, 크기 제한이나 만료 시간을 둬야 합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 12. 제네릭을 사용하는 이유를 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-12',
'제네릭을 사용하는 이유를 설명해 주세요.',
'EASY',
'[필수 포인트]
1. 제네릭은 클래스나 메서드가 다룰 타입을 사용할 때 정하게 해 준다.
2. 잘못된 타입을 넣는 실수를 컴파일 시점에 잡아 준다.
3. 꺼낼 때 직접 형변환하지 않아도 되고, 하나의 코드를 여러 타입에 재사용할 수 있다.

[가점 포인트]
- extends로 타입 매개변수의 범위를 제한하는 방법을 안다.
- 와일드카드(?, extends, super)를 언제 쓰는지 설명한다.
- 실행 시점에는 타입 인자 정보가 지워진다는 것(타입 소거)을 안다.

[흔한 오답]
- 제네릭에 int 같은 기본형을 그대로 쓸 수 있다고 설명한다.
- List<Object> 변수에 List<String>을 대입할 수 있다고 설명한다.',
'제네릭을 쓰는 가장 큰 이유는 타입 오류를 실행 중이 아니라 컴파일 시점에 잡기 위해서입니다. 제네릭은 클래스나 메서드가 다룰 타입을 미리 고정하지 않고 사용할 때 정하는 기능입니다. 제네릭 없이 List를 쓰면 아무 객체나 담을 수 있어서, 문자열인 줄 알고 꺼내 형변환하다가 실행 중에 ClassCastException이 날 수 있습니다. List<String>으로 선언하면 숫자를 넣는 순간 컴파일 오류가 나고, 꺼낼 때 형변환도 필요 없습니다. 또 하나의 코드를 여러 타입에 재사용할 수 있습니다. 예를 들어 응답을 감싸는 ApiResponse<T>를 한 번 만들어 두면 회원 정보에도 주문 정보에도 쓸 수 있습니다. 필요하면 T extends Number처럼 범위를 제한해 숫자 타입만 받게 할 수도 있습니다. 다만 기본형은 쓸 수 없어서 int 대신 Integer를 써야 합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 13. final 키워드를 변수, 메서드, 클래스에 붙였을 때의 의미를 각각 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-13',
'final 키워드를 변수, 메서드, 클래스에 붙였을 때의 의미를 각각 설명해 주세요.',
'EASY',
'[필수 포인트]
1. final 변수는 한 번만 값을 할당할 수 있다.
2. final 메서드는 하위 클래스에서 오버라이딩할 수 없다.
3. final 클래스는 상속할 수 없다.
4. 참조형 변수에 붙이면 다른 객체로 바꿀 수 없을 뿐, 객체 내부의 상태는 바뀔 수 있다.

[가점 포인트]
- String이 final 클래스인 이유를 불변성과 연결한다.
- 생성자 주입에서 필드를 final로 두는 이유를 설명한다.
- 불변 객체를 만드는 조건을 안다.

[흔한 오답]
- final 참조 변수가 가리키는 객체는 내용도 바꿀 수 없다고 설명한다.',
'final은 더 이상 바꿀 수 없다는 뜻이고, 붙이는 위치에 따라 막는 대상이 다릅니다. 변수에 붙이면 값을 한 번만 할당할 수 있고, 메서드에 붙이면 하위 클래스가 오버라이딩할 수 없으며, 클래스에 붙이면 상속할 수 없습니다. 주의할 점은 참조형 변수입니다. final List<String> names로 선언하면 names에 다른 리스트를 대입할 수는 없지만, names.add()로 원소를 추가할 수는 있습니다. 즉 final이 객체 자체를 불변으로 만들어 주지는 않습니다. 실제로는 스프링에서 생성자 주입을 쓸 때 의존성 필드를 final로 선언합니다. 그러면 객체가 만들어진 뒤에 의존성이 바뀌지 않고, 초기화를 빠뜨리면 컴파일 오류로 바로 알 수 있습니다. String도 final 클래스라서 하위 클래스가 불변성을 깨뜨릴 수 없습니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 14. 스트림(Stream) API의 특징과 사용할 때 주의할 점을 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-14',
'스트림(Stream) API의 특징과 사용할 때 주의할 점을 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. 데이터를 어떻게 반복할지보다 무엇을 할지를 선언적으로 표현하며, 원본 데이터를 바꾸지 않는다.
2. 중간 연산은 지연되고, 최종 연산이 호출될 때 실제로 실행된다.
3. 스트림은 한 번만 쓸 수 있어서 최종 연산 뒤에 다시 쓰면 예외가 난다.
4. 람다 안에서 외부 상태를 바꾸는 부수 효과를 피해야 한다.

[가점 포인트]
- 병렬 스트림이 항상 빠르지 않은 이유(공용 ForkJoinPool, 분할 비용)를 설명한다.
- 단순한 반복은 for문이 더 읽기 쉽거나 빠를 수 있다고 설명한다.
- IntStream 같은 기본형 스트림으로 박싱 비용을 줄이는 것을 안다.

[흔한 오답]
- 스트림이 for문보다 항상 빠르다고 설명한다.
- filter나 map을 호출하는 즉시 실행된다고 설명한다.',
'스트림은 컬렉션 같은 데이터를 어떻게 반복할지가 아니라 무엇을 할지로 표현하는 API입니다. 예를 들어 주문 목록에서 결제된 주문의 금액 합계를 구할 때, filter로 거르고 mapToInt로 금액을 꺼내 sum으로 더하면 의도가 바로 드러납니다. filter나 map 같은 중간 연산은 바로 실행되지 않고, sum이나 toList 같은 최종 연산을 호출할 때 한꺼번에 실행됩니다. 주의할 점은 세 가지입니다. 첫째, 스트림은 한 번 쓰면 다시 쓸 수 없습니다. 둘째, 람다 안에서 외부 변수나 컬렉션을 수정하면 이해하기 어렵고 병렬 처리에서 문제가 생깁니다. 셋째, 항상 빠른 것은 아닙니다. 병렬 스트림도 데이터가 적거나 I/O 작업이면 오히려 느릴 수 있어서, 저는 읽기 쉬운지를 먼저 보고 성능이 중요하면 측정한 뒤 정합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 15. Optional을 사용하는 이유와 올바른 사용법을 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-15',
'Optional을 사용하는 이유와 올바른 사용법을 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. Optional은 값이 없을 수 있다는 것을 반환 타입으로 드러내, 호출하는 쪽이 없는 경우를 처리하게 한다.
2. orElseThrow, orElseGet, map 등으로 처리하고, 확인 없이 get()을 부르지 않는다.
3. 주로 메서드의 반환 타입으로 쓰고, 필드나 매개변수에는 쓰지 않는 것이 좋다.

[가점 포인트]
- orElse는 값이 있어도 인자를 항상 평가하고 orElseGet은 필요할 때만 실행한다는 차이를 안다.
- 컬렉션은 Optional로 감싸지 않고 빈 컬렉션을 반환한다고 설명한다.
- of와 ofNullable의 차이를 안다.

[흔한 오답]
- Optional을 쓰면 NullPointerException이 절대 나지 않는다고 설명한다.
- 모든 필드와 매개변수를 Optional로 감싸야 한다고 설명한다.',
'Optional은 결과가 없을 수 있다는 것을 반환 타입으로 알려 주기 위해 씁니다. 메서드가 그냥 null을 반환하면 호출하는 쪽이 확인을 잊어 NullPointerException이 나기 쉽습니다. Optional을 반환하면 값이 없는 경우를 생각하게 됩니다. 예를 들어 회원을 조회할 때 memberRepository.findById(id).orElseThrow(...)처럼 쓰면, 없을 때 어떤 예외를 던질지가 한 줄에 드러납니다. 쓸 때는 확인 없이 get()을 부르지 않고 orElseThrow나 map 같은 메서드로 처리합니다. 기본값을 만드는 비용이 크면 orElse 대신 orElseGet을 씁니다. orElse의 인자는 값이 있어도 항상 실행되기 때문입니다. 또 Optional은 반환 타입으로 쓰려고 만든 것이라 필드나 매개변수에는 쓰지 않고, 목록을 반환할 때는 Optional 대신 빈 리스트를 반환합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 16. 프로세스와 비교해 자바의 스레드를 설명하고, 스레드를 직접 만드는 대신 스레드 풀을 쓰는 이유를 말해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-16',
'프로세스와 비교해 자바의 스레드를 설명하고, 스레드를 직접 만드는 대신 스레드 풀을 쓰는 이유를 말해 주세요.',
'HARD',
'[필수 포인트]
1. 같은 프로세스의 스레드들은 힙과 메서드 영역을 공유하고, 스택은 스레드마다 따로 가진다.
2. 스레드를 요청마다 새로 만들면 생성 비용이 들고, 수가 제한되지 않아 메모리 부족이나 과도한 컨텍스트 스위칭이 생길 수 있다.
3. 스레드 풀은 미리 만든 스레드를 재사용하고 동시에 실행되는 수를 제한하며, 남는 작업은 큐에서 기다리게 한다.

[가점 포인트]
- ExecutorService나 ThreadPoolExecutor의 코어 크기, 최대 크기, 큐의 관계를 설명한다.
- newFixedThreadPool의 큐 크기 제한이 없어 생기는 위험을 안다.
- Java 21의 가상 스레드는 풀링하지 않고 작업마다 만들어 쓴다는 것을 안다.

[흔한 오답]
- 스레드가 힙까지 각자 따로 가진다고 설명한다.
- 스레드 풀의 크기는 클수록 항상 좋다고 설명한다.',
'프로세스는 독립된 메모리를 가진 실행 단위이고, 스레드는 그 안에서 실제로 작업을 실행하는 흐름입니다. 자바의 스레드들은 힙을 공유하고 스택만 따로 가지기 때문에 데이터를 나누기 쉽지만, 공유 데이터에는 동기화가 필요합니다. 스레드를 필요할 때마다 새로 만들면 생성 비용이 들고, 요청이 몰리면 수가 계속 늘어 메모리가 부족해질 수 있습니다. 스레드 풀은 스레드를 미리 만들어 재사용하고 동시에 실행되는 수를 제한합니다. 톰캣도 이렇게 요청을 처리해서, 남는 스레드가 없으면 요청이 큐에서 기다립니다. 풀은 크다고 좋은 것이 아니라서, CPU 작업이면 코어 수에 가깝게, I/O 대기가 많으면 더 크게 잡고 측정하며 조정합니다. Java 21의 가상 스레드는 매우 가벼워서 풀에 담지 않고 작업마다 만들어 씁니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 17. synchronized가 필요한 이유와 동작 방식을 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-17',
'synchronized가 필요한 이유와 동작 방식을 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. 여러 스레드가 공유 데이터를 동시에 바꾸면 실행 순서에 따라 결과가 틀어지는 경쟁 상태가 생길 수 있다.
2. synchronized는 한 번에 한 스레드만 임계 영역에 들어가게 한다.
3. 스레드는 객체의 락을 얻어야 들어갈 수 있고, 같은 락을 쓰는 다른 스레드는 락이 풀릴 때까지 기다린다.
4. 기다리는 비용이 있으므로 꼭 필요한 부분에만 적용한다.

[가점 포인트]
- count++가 읽기, 더하기, 쓰기로 나뉘어 안전하지 않은 이유를 설명한다.
- 메서드에 붙일 때와 블록으로 쓸 때의 차이, 어떤 객체의 락을 쓰는지 안다.
- volatile이나 AtomicInteger 같은 다른 방법을 안다.

[흔한 오답]
- synchronized를 붙이면 여러 스레드가 동시에 실행되어 빨라진다고 설명한다.
- 서로 다른 객체를 락으로 써도 같은 데이터가 보호된다고 설명한다.',
'synchronized는 여러 스레드가 같은 데이터를 동시에 바꿔 결과가 틀어지는 것을 막기 위해 씁니다. 예를 들어 잔액이 1만 원인 계좌에서 두 스레드가 동시에 1만 원씩 출금한다고 하겠습니다. 둘 다 잔액이 충분하다고 확인한 뒤 출금하면 잔액이 마이너스가 될 수 있습니다. 이렇게 실행 순서에 따라 결과가 달라지는 것을 경쟁 상태라고 합니다. 출금 메서드에 synchronized를 붙이면 한 번에 한 스레드만 실행할 수 있습니다. 먼저 들어온 스레드가 계좌 객체의 락을 얻고, 다른 스레드는 그 락이 풀릴 때까지 기다립니다. 그래서 잔액 확인과 차감이 하나의 작업처럼 처리됩니다. 다만 기다리는 시간만큼 느려지므로, 메서드 전체보다 공유 데이터를 다루는 부분만 synchronized 블록으로 감싸는 것이 좋습니다. 이때 같은 데이터를 다루는 코드는 모두 같은 객체를 락으로 써야 합니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 18. 데드락이 무엇인지, 어떻게 예방할 수 있는지 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-18',
'데드락이 무엇인지, 어떻게 예방할 수 있는지 설명해 주세요.',
'HARD',
'[필수 포인트]
1. 데드락은 둘 이상의 스레드가 서로가 가진 락을 기다리며 영원히 진행하지 못하는 상태다.
2. 상호 배제, 점유 대기, 비선점, 순환 대기의 네 조건이 모두 성립할 때 생긴다.
3. 네 조건 중 하나를 깨면 예방할 수 있으며, 대표적으로 모든 스레드가 같은 순서로 락을 얻게 해 순환 대기를 막는다.

[가점 포인트]
- ReentrantLock의 tryLock으로 제한 시간 동안만 락을 기다리는 방법을 안다.
- 스레드 덤프(jstack)로 데드락을 찾는 방법을 안다.
- DB 트랜잭션의 데드락과 연결해 설명한다.

[흔한 오답]
- synchronized를 더 많이 쓰면 데드락이 해결된다고 설명한다.
- 데드락이 나면 JVM이 자동으로 풀어 준다고 설명한다.',
'데드락은 두 개 이상의 스레드가 서로 상대가 가진 락을 기다리면서 영원히 멈춰 있는 상태입니다. 예를 들어 A 계좌에서 B 계좌로, 동시에 B에서 A로 이체한다고 하겠습니다. 첫 번째 스레드는 A를 잠그고 B를 기다리고, 두 번째 스레드는 B를 잠그고 A를 기다리면 둘 다 더 진행하지 못합니다. 데드락은 네 가지 조건이 모두 성립할 때 생깁니다. 락을 한 스레드만 가질 수 있고(상호 배제), 락을 가진 채 다른 락을 기다리고(점유 대기), 남의 락을 빼앗을 수 없고(비선점), 서로 꼬리를 물고 기다리는(순환 대기) 것입니다. 그래서 하나만 깨도 예방할 수 있습니다. 가장 흔한 방법은 락을 얻는 순서를 통일하는 것입니다. 이체할 때 항상 계좌 번호가 작은 쪽부터 잠그면 순환 대기가 생기지 않습니다. 한 번에 여러 락을 잡지 않도록 잠그는 범위를 줄이는 것도 도움이 됩니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 19. static 키워드의 의미와 사용할 때 주의할 점을 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-19',
'static 키워드의 의미와 사용할 때 주의할 점을 설명해 주세요.',
'MEDIUM',
'[필수 포인트]
1. static 멤버는 객체가 아니라 클래스에 속하며, 객체를 만들지 않고 클래스 이름으로 사용할 수 있다.
2. static 변수는 하나만 만들어져 모든 객체가 공유한다.
3. static 메서드에서는 인스턴스 변수나 인스턴스 메서드를 직접 사용할 수 없다.
4. 값이 바뀌는 static 변수는 여러 곳에서 함께 수정할 수 있어 버그나 동시성 문제가 생기기 쉽다.

[가점 포인트]
- static 변수가 참조하는 객체는 오래 남아 메모리 누수로 이어질 수 있다고 설명한다.
- static final 상수, 유틸리티 메서드, 정적 팩토리 메서드 같은 적절한 사용 예를 든다.
- static 메서드는 오버라이딩되지 않는다는 것을 안다.

[흔한 오답]
- static 변수가 객체마다 따로 만들어진다고 설명한다.
- static을 붙이면 값을 바꿀 수 없다고 설명한다(final과 혼동).',
'static은 멤버가 객체가 아니라 클래스에 속한다는 뜻입니다. 그래서 객체를 만들지 않고 Math.max()처럼 클래스 이름으로 바로 쓸 수 있습니다. static 변수는 클래스당 하나만 만들어져 모든 객체가 공유하고, 인스턴스 변수는 객체마다 따로 만들어집니다. static 메서드는 특정 객체 없이 호출되기 때문에 인스턴스 변수나 this를 직접 쓸 수 없습니다. 주의할 점은 값이 바뀌는 static 변수입니다. 예를 들어 웹 서버에서 로그인한 회원을 static 변수에 저장하면, 여러 사용자의 요청이 같은 변수를 덮어써서 다른 사람의 정보가 보일 수 있습니다. 또 static 변수가 참조하는 객체는 프로그램이 끝날 때까지 남기 쉬워서 데이터를 계속 쌓으면 메모리 문제가 생깁니다. 그래서 저는 바뀌지 않는 상수나, 상태가 없는 유틸리티 메서드에 주로 static을 씁니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 20. 리플렉션이 무엇이고 어디에 쓰이는지, 단점은 무엇인지 설명해 주세요.
INSERT INTO question (stack_id, code, content, difficulty, grading_criteria, model_answer, active, created_at, updated_at) VALUES (
(SELECT id FROM stack WHERE name = 'Java'),
'java-20',
'리플렉션이 무엇이고 어디에 쓰이는지, 단점은 무엇인지 설명해 주세요.',
'HARD',
'[필수 포인트]
1. 리플렉션은 실행 중에 클래스의 필드, 메서드, 생성자 정보를 조회하고 다룰 수 있게 하는 기능이다.
2. 스프링의 의존성 주입, JPA의 엔티티 생성, JSON 변환처럼 어떤 클래스를 다룰지 미리 알 수 없는 프레임워크에서 쓰인다.
3. 컴파일 시점에 타입을 검사하지 못해 오류가 실행 중에 드러난다.
4. 직접 호출보다 느릴 수 있고, private에 접근할 수 있어 캡슐화를 깨뜨린다.

[가점 포인트]
- JPA 엔티티에 기본 생성자가 필요한 이유를 연결한다.
- 어노테이션 처리에 리플렉션이 쓰인다는 것을 설명한다.
- 모듈 시스템이 리플렉션 접근을 제한할 수 있다는 것을 안다.

[흔한 오답]
- 리플렉션으로 컴파일 전의 소스 코드를 읽는다고 설명한다.
- 일반 비즈니스 코드에서도 자주 쓰는 것이 좋다고 설명한다.',
'리플렉션은 실행 중에 클래스의 정보를 조회하고, 객체를 만들거나 메서드를 호출할 수 있게 하는 기능입니다. 컴파일할 때 어떤 클래스를 다룰지 모르는 프레임워크에서 주로 씁니다. 예를 들어 스프링은 제가 만든 클래스를 미리 알 수 없지만, 실행 중에 @Service 같은 어노테이션을 확인하고 생성자를 호출해 빈을 만듭니다. JPA도 조회 결과로 엔티티를 만들 때 리플렉션으로 기본 생성자를 호출하기 때문에 엔티티에 기본 생성자가 필요합니다. 단점은 세 가지입니다. 메서드 이름을 문자열로 다루면 오타가 있어도 컴파일러가 잡지 못하고, 직접 호출보다 느릴 수 있으며, private 멤버에도 접근할 수 있어 캡슐화가 깨집니다. 그래서 프레임워크나 공통 라이브러리에서는 유용하지만, 일반 비즈니스 코드에서는 인터페이스와 다형성으로 해결하는 것이 좋습니다.',
TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
