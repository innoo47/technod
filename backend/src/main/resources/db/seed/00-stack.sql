-- 면접 스택. 화면 순서는 display_order를 따른다.
INSERT INTO stack (name, description, display_order, created_at, updated_at) VALUES
('Java', '컬렉션, JVM, 예외 처리, 동시성', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('DB', '인덱스, 트랜잭션, 정규화, 실행 계획', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Spring Boot', 'IoC/DI, AOP, JPA, Spring Security', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('CS', '운영체제, 네트워크, 자료구조', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('OOP', 'SOLID, 다형성, 디자인 패턴', 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
