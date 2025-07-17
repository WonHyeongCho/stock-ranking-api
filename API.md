## API 컨트롤러 설명
### 1. StockController
**경로**:
**용도**: 주식 랭킹 조회를 위한 메인 API `/v1/stocks`
#### 엔드포인트
- **GET /v1/stocks/top**
    - **기능**: 태그별 상위 주식 목록 조회
    - **파라미터**: (쿼리 파라미터) `StockTopRequest`
    - **응답**: (페이징 처리된 주식 목록) `PageResponse<StockTopResponse>`
    - **설명**: 특정 태그나 조건에 따른 상위 주식들을 페이징 형태로 반환하는 핵심 기능

### 2. StockTestController
**경로**:
**용도**: 테스트 및 관리를 위한 보조 API `/v1/test/stocks`
#### 엔드포인트
- **GET /v1/test/stocks**
    - **기능**: 모든 주식 데이터 조회
    - **응답**: (전체 주식 목록) `List<StockDto>`

- **PUT /v1/test/stocks/{code}/view**
    - **기능**: 특정 주식의 조회수 업데이트
    - **파라미터**: 주식 코드, 조회수 값

- **PUT /v1/test/stocks/{code}/volume**
    - **기능**: 특정 주식의 거래량 업데이트
    - **파라미터**: 주식 코드, 거래량 값

- **PUT /v1/test/stocks/{code}/price**
    - **기능**: 특정 주식의 가격 정보 업데이트
    - **파라미터**: 주식 코드, 현재가, 전일가

- **POST /v1/test/stocks/randomize**
    - **기능**: 모든 주식 데이터를 랜덤값으로 초기화

- **POST /v1/test/stocks/reset**
    - **기능**: 캐시 데이터 리셋
