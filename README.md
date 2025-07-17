# 주식 랭킹 API 과제

## 프로젝트 개요

본 프로젝트는 주식 종목에 대한 실시간 랭킹 API를 구현하였습니다.  
인기 종목, 상승/하락 종목, 거래량 기준 종목을 태그별로 조회할 수 있도록 설계하였습니다.  
실시간 데이터를 효율적으로 처리하기 위해 메모리 기반 랭킹 캐시를 도입하였습니다.

---

## 기술 스택

- Kotlin (JDK 21)
- Spring Boot 3.5.3
- Spring Data JPA + H2 (in-memory DB)
- Gradle (Kotlin DSL)
- SLF4J + Logback
- JUnit5

---

## 프로젝트 설계 전략 요약

### 1. **캐시 아키텍처 및 동시성 처리**
- 정렬에 기준이 되는 데이터는 실시간으로 빠르게 변화하여 캐시 사용
- **이중 자료구조 설계**: (빠른 키 접근)과 (자동 정렬)을 조합하여 정렬, 대용량 트래픽에도 성능 보장 `ConcurrentHashMap``ConcurrentSkipListMap`
- **읽기-쓰기 락 분리**: 을 사용하여 읽기 성능 최적화 및 데이터 무결성 보장 `ReentrantReadWriteLock`
- **동시성 안전성**: 여러 스레드에서 동시에 랭킹 업데이트 및 조회 시에도 안전한 동작 보장
### 2. **추상화 계층 구조를 통한 타입 안정성과 확장성 고려**
- **RankingCache 인터페이스**: 공통 캐시 동작(update, getValue, getPage, reset) 정의
- **RankingValue 인터페이스**: 다양한 정렬 기준을 통합하는 추상화 레이어
- **PageableRankingCache 추상 클래스**: 페이징 로직과 정렬 기능을 템플릿으로 구현
- **구체적 캐시 구현체**: , , `StockViewRankingCache``StockVolumeRankingCache``StockChangeRateRankingCache`
### 3. **성능 최적화 전략**
- **하이브리드 데이터 접근**: 랭킹 정보는 메모리 캐시에서, 기본 정보는 DB에서 조회하여 메모리 효율성과 성능 균형 유지
### 4. **도메인 중심 설계**
- **도메인 서비스 분리**: 에서 비즈니스 로직 처리 `StockRankingService`
- **인프라 서비스 분리**: 에서 DB 접근 로직 처리 `StockService`
- **명확한 책임 분리**: 각 레이어가 단일 책임을 가지도록 설계
- 공통 응답 DTO 및 페이징 응답 구조 정의, 팩토리 메서드 등 사용하여 계층과 책임 분리

---

## 실행 방법

1. 프로젝트 클론 및 빌드

```bash
git clone https://github.com/your-org/stock-top-api.git
cd stock-top-api
./gradlew clean build
```

2. 애플리케이션 실행

```bash
./gradlew bootRun
```

3. 기본 포트: `http://localhost:8080`

---

## 프로젝트 구조
```
StockTopApi
├── cache/                    # 캐시 계층
│   ├── core/                 # 캐시 추상화 인터페이스
│   └── data/                 # 캐시 데이터 모델
├── controller/               # 프레젠테이션 계층
├── domain/                   # 도메인 계층 (비즈니스 로직)
├── dto/                      # 데이터 전송 객체
│   └── common/               # 공통 DTO
├── entity/                   # 영속성 계층 (JPA 엔티티)
├── enum/                     # 열거형 클래스
├── exception/                # 예외 처리
├── init/                     # 초기화 관련
├── repository/               # 데이터 접근 계층
├── service/                  # 인프라 계층 (DB 접근)
├── test/                     # 테스트 관련
└── util/                     # 유틸리티
```

--- 

## 데이터 초기화

- `resources/init/stocks.csv` 파일에 주식 기본 정보가 존재합니다.
- `StockInitializer` 클래스를 통해 CSV 파일을 읽어 초기 데이터를 로드합니다.
- `resources/init/schema.sql` 파일을 통해 H2 데이터베이스 스키마가 생성됩니다.
- 테이블 구조는 다음과 같습니다.

```sql
-- 종목 기본 정보 테이블
CREATE TABLE stocks (
    id UUID PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL
);

-- 종목 거래 이력 테이블
CREATE TABLE stock_daily_infos (
   id BIGINT PRIMARY KEY AUTO_INCREMENT,
   stock_id UUID NOT NULL,
   trade_date DATE NOT NULL,
   price INT NOT NULL,
   volume BIGINT NOT NULL,
   CONSTRAINT uq_stock_trade_date UNIQUE (stock_id, trade_date)
);
```

---

## 빠른 조회를 위한 캐시

- **조회수**, **거래량**, **등락률**은 실시간으로 자주 갱신되는 값이므로 DB 쓰기 병목을 피하기 위해 **메모리 캐시**에 저장합니다.
- 캐시는 다음과 같이 구현되어 있습니다:

| 캐시 이름 | 정렬 기준        | 저장 타입                                       |
|-----------|--------------|---------------------------------------------|
| `StockViewRankingCache` | 조회수 (Int)    | Map<String, StockView>                      |
| `StockVolumeRankingCache` | 거래량 (Int)    | Map<String, StockVolume>                    |
| `StockChangeRateRankingCache` | 등락률 (Double) | Map<String, StockCurrentPrice> (현재가, 전일가 포함) |

- 각 캐시는 `RankingCache`를 구현한 `PageableRankingCache`를 상속받습니다.
- `PageableRankingCache`는 페이징 및 정렬 기능을 제공하며, `RankingValue` 인터페이스를 통해 정렬 기준을 추상화합니다.
- `ConcurrentHashMap` + `ConcurrentSkipListMap` 기반으로 구현하여 효율적으로 데이터 정렬을 유지하였고 `RentrantReadWriteLock을` 사용하여 동시성 문제를 해결하였습니다.

---

## API 명세

### [GET] `/v1/stocks/top`

특정 태그에 따른 종목 랭킹을 조회합니다.

#### Query Parameters

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| `tag` | string | Y | `POPULAR`, `RISING`, `FALLING`, `VOLUME` |
| `page` | int | N | 기본 1 |
| `size` | int | N | 기본 10 |
| `order` | string | N | `ASC`, `DESC` (기본: DESC) |

#### 응답 예시

요청 URL: `GET /v1/stocks/top?tag=VOLUME&size=3&page=1&order=DESC`

```json
{
  "page": 1,
  "size": 3,
  "total": 120,
  "totalPages": 40,
  "content": [
    {
      "id": "827ef2cc-ee5f-4f16-ae6c-1bd3d9d718bd",
      "name": "삼성물산",
      "code": "28260",
      "currentPrice": 120500.0,
      "changeRate": "1.01",
      "volume": 9932438,
      "viewCount": 7724
    },
    {
      "id": "6cbd02f2-779f-4727-93c8-5cbd2c02e339",
      "name": "우리금융지주",
      "code": "316140",
      "currentPrice": 12200.0,
      "changeRate": "-4.76",
      "volume": 9865417,
      "viewCount": 5930
    },
    {
      "id": "c27a043d-e1ca-438f-88bc-5c82fddf96b4",
      "name": "삼성전자",
      "code": "5930",
      "currentPrice": 61500.0,
      "changeRate": "-0.99",
      "volume": 9757604,
      "viewCount": 9419
    }
  ]
}
```
### 에러 응답 예시

```json
{
  "errorCode": "STOCK_NOT_FOUND",
  "errorMessage": "요청한 주식을 찾을 수 없습니다."
}
```

테스트 API에 대한 설명은 API.md 파일을 참조 부탁드립니다.

---