-- Tạo bảng Product
CREATE TABLE IF NOT EXISTS Product
(
    Product_Id      SERIAL PRIMARY KEY,
    Product_Name    VARCHAR(100) NOT NULL UNIQUE,
    Product_Price   FLOAT        NOT NULL CHECK (Product_Price > 0),
    Product_Title   VARCHAR(200) NOT NULL,
    Product_Created DATE         NOT NULL,
    Product_Catalog VARCHAR(100) NOT NULL,
    Product_Status  BOOLEAN      NOT NULL DEFAULT TRUE
);

-- 1. Lấy tất cả sản phẩm
CREATE OR REPLACE FUNCTION get_all_products()
    RETURNS TABLE
            (
                Product_Id      INT,
                Product_Name    VARCHAR,
                Product_Price   FLOAT,
                Product_Title   VARCHAR,
                Product_Created DATE,
                Product_Catalog VARCHAR,
                Product_Status  BOOLEAN
            )
    LANGUAGE plpgsql
AS
$$
BEGIN
    RETURN QUERY
        SELECT p.Product_Id,
               p.Product_Name,
               p.Product_Price,
               p.Product_Title,
               p.Product_Created,
               p.Product_Catalog,
               p.Product_Status
        FROM Product p
        ORDER BY p.Product_Id;
END;
$$;

-- 2. Kiểm tra sự tồn tại của danh mục
CREATE OR REPLACE FUNCTION check_catalog_exists(p_catalog TEXT)
    RETURNS BOOLEAN
    LANGUAGE plpgsql AS
$$
BEGIN
    RETURN EXISTS (SELECT 1
                   FROM Product
                   WHERE Product_Catalog = p_catalog);
END;
$$;

-- 3. Thêm mới sản phẩm
CREATE OR REPLACE PROCEDURE add_product(
    p_name TEXT, p_price FLOAT, p_title TEXT,
    p_created DATE, p_catalog TEXT, p_status BOOLEAN
)
    LANGUAGE plpgsql AS
$$
BEGIN
    INSERT INTO Product(Product_Name, Product_Price, Product_Title,
                        Product_Created, Product_Catalog, Product_Status)
    VALUES (p_name, p_price, p_title, p_created, p_catalog, p_status);
END;
$$;

-- 4. Cập nhật sản phẩm
CREATE OR REPLACE PROCEDURE update_product(
    p_id INT, p_name TEXT, p_price FLOAT,
    p_title TEXT, p_created DATE, p_catalog TEXT, p_status BOOLEAN
)
    LANGUAGE plpgsql AS
$$
BEGIN
    UPDATE Product
    SET Product_Name    = p_name,
        Product_Price   = p_price,
        Product_Title   = p_title,
        Product_Created = p_created,
        Product_Catalog = p_catalog,
        Product_Status  = p_status
    WHERE Product_Id = p_id;
END;
$$;

-- 5. Xóa sản phẩm
CREATE OR REPLACE PROCEDURE delete_product(p_id INT)
    LANGUAGE plpgsql AS
$$
BEGIN
    DELETE FROM Product WHERE Product_Id = p_id;
END;
$$;

-- 6. Lấy sản phẩm theo ID
CREATE OR REPLACE FUNCTION get_product_by_id(p_id INT)
    RETURNS TABLE
            (
                Product_Id      INT,
                Product_Name    VARCHAR,
                Product_Price   FLOAT,
                Product_Title   VARCHAR,
                Product_Created DATE,
                Product_Catalog VARCHAR,
                Product_Status  BOOLEAN
            )
    LANGUAGE plpgsql
AS
$$
BEGIN
    RETURN QUERY
        SELECT p.Product_Id,
               p.Product_Name,
               p.Product_Price,
               p.Product_Title,
               p.Product_Created,
               p.Product_Catalog,
               p.Product_Status
        FROM Product p
        WHERE p.Product_Id = p_id;
END;
$$;

-- 7. Tìm kiếm theo tên (tương đối)
CREATE OR REPLACE FUNCTION search_product_by_name(p_name TEXT)
    RETURNS TABLE
            (
                Product_Id      INT,
                Product_Name    VARCHAR,
                Product_Price   FLOAT,
                Product_Title   VARCHAR,
                Product_Created DATE,
                Product_Catalog VARCHAR,
                Product_Status  BOOLEAN
            )
    LANGUAGE plpgsql
AS
$$
BEGIN
    RETURN QUERY
        SELECT p.Product_Id,
               p.Product_Name,
               p.Product_Price,
               p.Product_Title,
               p.Product_Created,
               p.Product_Catalog,
               p.Product_Status
        FROM Product p
        WHERE p.Product_Name ILIKE '%' || p_name || '%'
        ORDER BY p.Product_Id;
END;
$$;

-- 8. Thống kê số lượng theo danh mục
CREATE OR REPLACE FUNCTION statistics_by_catalog()
    RETURNS TABLE
            (
                catalog TEXT,
                total   BIGINT
            )
    LANGUAGE plpgsql
AS
$$
BEGIN
    RETURN QUERY
        SELECT p.Product_Catalog::TEXT, COUNT(*) AS total
        FROM Product p
        GROUP BY p.Product_Catalog
        ORDER BY total DESC;
END;
$$;