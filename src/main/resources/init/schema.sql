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

-- 종목별 조회수 테이블
CREATE TABLE stock_today_views (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stock_id UUID NOT NULL,
    view_count INT NOT NULL DEFAULT 0
);