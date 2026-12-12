CREATE TABLE deal (
    id               UUID PRIMARY KEY,
    source           VARCHAR(50)    NOT NULL,
    external_id      VARCHAR(100)   NOT NULL,
    title            VARCHAR(500)   NOT NULL,
    image_url        VARCHAR(1000),
    affiliate_url    VARCHAR(2000)  NOT NULL,
    category         VARCHAR(100),
    original_price   NUMERIC(12, 2) NOT NULL,
    deal_price       NUMERIC(12, 2) NOT NULL,
    currency         VARCHAR(3)     NOT NULL,
    discount_percent INT            NOT NULL,
    detected_at      TIMESTAMPTZ    NOT NULL,
    updated_at       TIMESTAMPTZ    NOT NULL,
    version          BIGINT         NOT NULL DEFAULT 0,
    CONSTRAINT uk_deal_source_external UNIQUE (source, external_id)
);

CREATE INDEX idx_deal_discount ON deal (discount_percent DESC);
CREATE INDEX idx_deal_category ON deal (lower(category));
