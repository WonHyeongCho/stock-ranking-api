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

## 캐시 설계 전략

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

## 전략 요약

- 실시간성이 필요한 필드는 DB 조회 대신 **Memory Cache**를 사용
- 캐시의 정렬 기준은 `RankingValue` 인터페이스를 구현한 객체로 추상화
- 캐시는 `PageableRankingCache`를 상속받아 페이징 및 정렬 기능 추상화
- `ConcurrentHashMap`과 `ConcurrentSkipListMap`을 사용하여 동시성 및 정렬 유지
- 캐시에서 정렬된 종목 ID를 가져오고, 종목 정보는 DB에서 조회하여 조합
- 공통 응답 DTO 및 페이징 응답 구조 정의

---

## 작성자

- 조원형