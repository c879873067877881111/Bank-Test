-- Schema

CREATE TABLE IF NOT EXISTS "user" (
    user_id     VARCHAR(10)  PRIMARY KEY,
    user_name   VARCHAR(50)  NOT NULL,
    email       VARCHAR(100) NOT NULL,
    account     VARCHAR(30)  NOT NULL
);

CREATE TABLE IF NOT EXISTS product (
    no            BIGSERIAL      PRIMARY KEY,
    product_name  VARCHAR(100)   NOT NULL,
    price         DECIMAL(18, 4) NOT NULL,
    fee_rate      DECIMAL(5, 4)  NOT NULL
);

CREATE TABLE IF NOT EXISTS like_list (
    sn                BIGSERIAL      PRIMARY KEY,
    user_id           VARCHAR(10)    NOT NULL REFERENCES "user"(user_id),
    product_no        BIGINT         NOT NULL REFERENCES product(no) ON DELETE CASCADE,
    purchase_quantity INT            NOT NULL CHECK (purchase_quantity > 0),
    total_fee         DECIMAL(18, 4) NOT NULL,
    total_amount      DECIMAL(18, 4) NOT NULL,
    is_deleted        BOOLEAN        NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMP      NOT NULL DEFAULT NOW(),
    deleted_at        TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_like_list_user_id ON like_list(user_id);
CREATE INDEX IF NOT EXISTS idx_like_list_product_no ON like_list(product_no);
CREATE INDEX IF NOT EXISTS idx_like_list_is_deleted ON like_list(is_deleted);

-- Stored Procedures

CREATE OR REPLACE FUNCTION sp_insert_like(
    p_user_id           VARCHAR,
    p_product_name      VARCHAR,
    p_price             DECIMAL(18, 4),
    p_fee_rate          DECIMAL(5, 4),
    p_purchase_quantity INT
) RETURNS TABLE(sn BIGINT, product_no BIGINT) AS $$
DECLARE
    v_product_no BIGINT;
    v_sn         BIGINT;
    v_total_fee  DECIMAL(18, 4);
    v_total_amt  DECIMAL(18, 4);
BEGIN
    SELECT no INTO v_product_no
    FROM product
    WHERE product_name = p_product_name
      AND price = p_price
      AND fee_rate = p_fee_rate;

    IF NOT FOUND THEN
        INSERT INTO product (product_name, price, fee_rate)
        VALUES (p_product_name, p_price, p_fee_rate)
        RETURNING no INTO v_product_no;
    END IF;

    v_total_amt := p_price * p_purchase_quantity;
    v_total_fee := v_total_amt * p_fee_rate;

    INSERT INTO like_list (user_id, product_no, purchase_quantity, total_fee, total_amount)
    VALUES (p_user_id, v_product_no, p_purchase_quantity, v_total_fee, v_total_amt)
    RETURNING like_list.sn INTO v_sn;

    RETURN QUERY SELECT v_sn, v_product_no;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION sp_get_likes_by_user(
    p_user_id VARCHAR
) RETURNS TABLE(
    sn                BIGINT,
    product_no        BIGINT,
    product_name      VARCHAR,
    price             DECIMAL(18, 4),
    fee_rate          DECIMAL(5, 4),
    purchase_quantity INT,
    total_fee         DECIMAL(18, 4),
    total_amount      DECIMAL(18, 4),
    account           VARCHAR,
    email             VARCHAR
) AS $$
BEGIN
    RETURN QUERY
    SELECT
        ll.sn,
        ll.product_no,
        p.product_name,
        p.price,
        p.fee_rate,
        ll.purchase_quantity,
        ll.total_fee,
        ll.total_amount,
        u.account,
        u.email
    FROM like_list ll
    JOIN product p ON p.no = ll.product_no
    JOIN "user" u ON u.user_id = ll.user_id
    WHERE ll.user_id = p_user_id
      AND ll.is_deleted = FALSE
    ORDER BY ll.sn DESC;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION sp_delete_like(
    p_sn BIGINT
) RETURNS VOID AS $$
DECLARE
    v_product_no BIGINT;
    v_ref_count  INT;
BEGIN
    SELECT product_no INTO v_product_no
    FROM like_list WHERE sn = p_sn AND is_deleted = FALSE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Like not found: %', p_sn;
    END IF;

    UPDATE like_list
    SET is_deleted = TRUE,
        deleted_at = NOW()
    WHERE sn = p_sn;

    SELECT COUNT(*) INTO v_ref_count
    FROM like_list
    WHERE product_no = v_product_no AND is_deleted = FALSE;

    IF v_ref_count = 0 THEN
        DELETE FROM product WHERE no = v_product_no;
    END IF;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION sp_update_like(
    p_sn                BIGINT,
    p_product_name      VARCHAR,
    p_price             DECIMAL(18, 4),
    p_fee_rate          DECIMAL(5, 4),
    p_purchase_quantity INT
) RETURNS VOID AS $$
DECLARE
    v_product_no BIGINT;
    v_total_fee  DECIMAL(18, 4);
    v_total_amt  DECIMAL(18, 4);
BEGIN
    SELECT product_no INTO v_product_no
    FROM like_list WHERE sn = p_sn AND is_deleted = FALSE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Like not found: %', p_sn;
    END IF;

    UPDATE product
    SET product_name = p_product_name,
        price        = p_price,
        fee_rate     = p_fee_rate
    WHERE no = v_product_no;

    v_total_amt := p_price * p_purchase_quantity;
    v_total_fee := v_total_amt * p_fee_rate;

    UPDATE like_list
    SET purchase_quantity = p_purchase_quantity,
        total_fee         = v_total_fee,
        total_amount      = v_total_amt
    WHERE sn = p_sn;
END;
$$ LANGUAGE plpgsql;

-- Seed Data

INSERT INTO "user" (user_id, user_name, email, account)
VALUES ('A123456789', '王大明', 'test@email.com', '11123452');

INSERT INTO product (product_name, price, fee_rate)
VALUES ('測試基金', 10000.0000, 0.0500);

INSERT INTO like_list (user_id, product_no, purchase_quantity, total_fee, total_amount)
VALUES ('A123456789', 1, 2, 1000.0000, 20000.0000);
