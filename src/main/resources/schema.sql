-- ------------------------------
-- テーブル削除（依存関係に注意）
-- ------------------------------
DROP TABLE IF EXISTS favorites;
DROP TABLE IF EXISTS review;
DROP TABLE IF EXISTS reservations;

DROP TABLE IF EXISTS restaurant;

DROP TABLE IF EXISTS verification_tokens;

DROP TABLE IF EXISTS member_roles;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS member;

DROP TABLE IF EXISTS category;

-- ------------------------------
-- 1. ロールテーブル（階層対応）
-- ------------------------------
CREATE TABLE IF NOT EXISTS roles (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,        -- e.g., 'admin', 'member', 'free', 'paid'
    parent_id INT,                           -- 親ロールID（NULLならルート）
    FOREIGN KEY (parent_id) REFERENCES roles(id) ON DELETE SET NULL
);

-- ------------------------------
-- 2. 会員テーブル（member）
-- ------------------------------
CREATE TABLE IF NOT EXISTS member (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    furigana VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);


-- ------------------------------
-- 3. 会員-ロール中間テーブル
-- ------------------------------
CREATE TABLE IF NOT EXISTS member_roles (
    member_id INT NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (member_id, role_id),
    FOREIGN KEY (member_id) REFERENCES member(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- ------------------------------
-- 4. カテゴリテーブル
-- ------------------------------
CREATE TABLE IF NOT EXISTS category (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ------------------------------
-- 5. 店舗テーブル（restaurant）
-- ------------------------------
CREATE TABLE IF NOT EXISTS restaurant (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,

    name VARCHAR(100) NOT NULL,
    image VARCHAR(255),
    description TEXT,
    business_hours VARCHAR(100),
    price_range VARCHAR(50),
    postal_code VARCHAR(10),
    address VARCHAR(255),
    phone_number VARCHAR(20),
    regular_holiday VARCHAR(50),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (category_id) REFERENCES category(id)
);

-- ------------------------------
-- 6. 予約テーブル
-- ------------------------------
CREATE TABLE IF NOT EXISTS reservations (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    restaurant_id INT NOT NULL,
    member_id INT NOT NULL,
    reservation_datetime DATETIME NOT NULL,
    number_of_people INT NOT NULL,
    amount INT NOT NULL,

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (restaurant_id) REFERENCES restaurant(id),
    FOREIGN KEY (member_id) REFERENCES member(id)
);

-- ------------------------------
-- 7. レビューテーブル
-- ------------------------------
CREATE TABLE IF NOT EXISTS review (
    id INT PRIMARY KEY AUTO_INCREMENT,
    restaurant_id INT NOT NULL,
    member_id INT NOT NULL,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    content TEXT,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (restaurant_id) REFERENCES restaurant(id),
    FOREIGN KEY (member_id) REFERENCES member(id)
);

-- ------------------------------
-- 8. お気に入りテーブル
-- ------------------------------
CREATE TABLE IF NOT EXISTS favorites (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL,
    restaurant_id INT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    UNIQUE (member_id, restaurant_id),

    FOREIGN KEY (member_id) REFERENCES member(id) ON DELETE CASCADE,
    FOREIGN KEY (restaurant_id) REFERENCES restaurant(id) ON DELETE CASCADE
);

-- ------------------------------
-- 9. メール認証トークンテーブル
-- ------------------------------
CREATE TABLE IF NOT EXISTS verification_tokens (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL UNIQUE,
    token VARCHAR(255) NOT NULL,

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (member_id) REFERENCES member(id)
);
