# 조선업 SCM 웹 애플리케이션

발주, 납품, 재고와 탄소배출 정보를 관리하는 데이터베이스 수업 프로젝트입니다. 2025년 부산대학교 데이터베이스 과목의 요구사항을 바탕으로 김재형이 개인 프로젝트로 설계하고 구현했습니다.

## 설계와 구현

과제에서 제시한 업무를 테이블과 관계로 옮기면서 어떤 정보를 별도로 저장하고 어떤 정보를 참조할지 고민했습니다. 같은 데이터를 불필요하게 중복 저장하지 않도록 부품과 공급업체, 창고와 부품의 관계를 교차 테이블로 표현했습니다. 발주 당시 단가는 이후의 단가 변경과 구분해 발주 항목에 보존했습니다.

ER 모델은 dbdiagram.io로 작성했으며, Cursor와 Figma MCP를 활용해 웹 애플리케이션을 개발했습니다.

## 주요 기능

- 발주서, 발주 항목, 초기 납품 기록과 재고 갱신을 하나의 트랜잭션으로 처리합니다.
- 공급업체 취급 부품과 최소 주문 수량을 검증하고 예외 발생 시 롤백합니다.
- 프로젝트별 비용, 주요 공급업체와 탄소배출량을 집계합니다.
- 공급업체 ESG 등급과 지연 납품 비율로 검색하고 최근 발주 내역을 조회합니다.
- 선택 요구사항이었던 사용자 및 권한을 포함해 소속별 조회 범위와 금액 표시를 제한합니다.

과제의 업무 시나리오와 시연 데이터를 바탕으로 발주부터 납품, 재고 반영까지의 흐름을 구현했습니다.

## 기술

Java 21, Spring Boot 4.0.0, Spring JDBC / JdbcTemplate, PostgreSQL, Thymeleaf.

## 로컬 실행 준비

1. Java 21과 PostgreSQL을 준비합니다.
2. 비어 있는 전용 DB `scm_demo`를 생성합니다.
3. `src/main/resources/init.sql`을 해당 DB에서 한 번 실행합니다. 이 파일은 테이블과 시연 데이터를 만들며 **TRUNCATE를 포함하므로 기존 데이터가 있는 DB에서 실행하면 안 됩니다.** 일부 제약조건 생성문은 재실행을 전제로 하지 않습니다.
4. 아래 환경변수를 설정한 뒤 실행합니다.

```sh
export DB_URL='jdbc:postgresql://localhost:5432/scm_demo'
export DB_USERNAME='your_local_db_user'
export DB_PASSWORD='your_local_db_password'
./gradlew bootRun
```

시연 계정 이메일은 `init.sql`의 `"User"` INSERT문에서 볼 수 있습니다. 공개본의 예제 이메일은 `example.com` 주소로 교체했습니다. 시연 계정의 이메일로 로그인해 소속별 화면을 볼 수 있습니다.

## 코드 안내

| 경로 | 내용 |
| --- | --- |
| `src/main/java/com/dbtest/scm/Order` | 발주, 검증 및 트랜잭션 |
| `src/main/java/com/dbtest/scm/DashBoard` | 비용과 탄소배출 집계 |
| `src/main/java/com/dbtest/scm/Supplier` | 공급업체 검색과 지연 납품 조회 |
| `src/main/resources/init.sql` | DB 스키마와 시연 데이터 |
| `src/main/resources/templates` | 화면 템플릿 |

## 공개본 정리

제출 ZIP에서 소스와 Gradle 실행 파일을 보존하고 IDE 설정, 캐시와 빌드 결과물을 제외했습니다. DB 접속정보는 환경변수로 교체했습니다. 사용자 권한은 과제의 선택 요소를 구현한 것으로 독자적으로 제안한 요구사항과 구분합니다.

당시 제출본의 업무 로직과 프로젝트 구조를 보존했습니다.

