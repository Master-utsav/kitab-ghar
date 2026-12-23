-- =============================================================================
-- Kitab Ghar — Complete Backend MySQL Schema
-- Covers all 4 database-backed microservices:
--   1. user-service    -> kitab_ghar_user    (users, otp)
--   2. mail-service    -> kitab_ghar_mail    (mail_logs)
--   3. book-service    -> kitab_ghar_book    (books)
--   4. payment-service -> kitab_ghar_payment (payments)
-- =============================================================================

-- =============================================================================
-- 1. USER SERVICE DATABASE (kitab_ghar_user)
-- =============================================================================
CREATE DATABASE IF NOT EXISTS kitab_ghar_user
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE kitab_ghar_user;

CREATE TABLE IF NOT EXISTS users (
  user_id           BIGINT        NOT NULL AUTO_INCREMENT,
  username          VARCHAR(100)  NOT NULL,
  email             VARCHAR(150)  NOT NULL,
  password          VARCHAR(60)   NULL,
  role              VARCHAR(20)   NOT NULL DEFAULT 'USER',
  auth_provider     VARCHAR(20)   NOT NULL DEFAULT 'LOCAL',
  is_email_verified BOOLEAN       NOT NULL DEFAULT FALSE,
  is_deleted        BOOLEAN       NOT NULL DEFAULT FALSE,
  created_at        DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (user_id),
  UNIQUE KEY uk_users_email (email),
  KEY idx_users_username (username),
  KEY idx_users_role (role),
  KEY idx_users_is_deleted (is_deleted),
  CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'USER')),
  CONSTRAINT chk_users_auth_provider CHECK (auth_provider IN ('LOCAL', 'GOOGLE', 'GITHUB'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS otp (
  otp_id         BIGINT       NOT NULL AUTO_INCREMENT,
  otp            VARCHAR(6)   NOT NULL,
  user_id        BIGINT       NOT NULL,
  is_otp_expired BOOLEAN      NOT NULL DEFAULT FALSE,
  created_at     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  expires_at     DATETIME(6)  NOT NULL,
  PRIMARY KEY (otp_id),
  KEY idx_otp_user_id (user_id),
  KEY idx_otp_expired (is_otp_expired),
  CONSTRAINT fk_otp_user
    FOREIGN KEY (user_id) REFERENCES users (user_id)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- =============================================================================
-- 2. MAIL SERVICE DATABASE (kitab_ghar_mail)
-- =============================================================================
CREATE DATABASE IF NOT EXISTS kitab_ghar_mail
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE kitab_ghar_mail;

CREATE TABLE IF NOT EXISTS mail_logs (
  mail_log_id   BIGINT         NOT NULL AUTO_INCREMENT,
  recipient     VARCHAR(255)   NOT NULL,
  subject       VARCHAR(255)   NOT NULL,
  mail_type     VARCHAR(40)    NOT NULL,
  status        VARCHAR(20)    NOT NULL,
  error_message VARCHAR(1000)  NULL,
  sent_at       DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (mail_log_id),
  KEY idx_mail_logs_recipient (recipient),
  KEY idx_mail_logs_type (mail_type),
  KEY idx_mail_logs_status (status),
  CONSTRAINT chk_mail_logs_type CHECK (mail_type IN ('OTP', 'WELCOME', 'NEW_BOOK_NOTIFICATION')),
  CONSTRAINT chk_mail_logs_status CHECK (status IN ('SENT', 'FAILED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- =============================================================================
-- 3. BOOK SERVICE DATABASE (kitab_ghar_book)
-- =============================================================================
CREATE DATABASE IF NOT EXISTS kitab_ghar_book
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE kitab_ghar_book;

CREATE TABLE IF NOT EXISTS books (
  book_id         BIGINT         NOT NULL AUTO_INCREMENT,
  title           VARCHAR(200)   NOT NULL,
  author          VARCHAR(150)   NOT NULL,
  isbn            VARCHAR(32)    NOT NULL,
  description     VARCHAR(2000)  NULL,
  category        VARCHAR(100)   NULL,
  price           DECIMAL(10,2)  NOT NULL,
  stock_quantity  INT            NOT NULL DEFAULT 0,
  cover_image_url VARCHAR(500)   NULL,
  is_deleted      BOOLEAN        NOT NULL DEFAULT FALSE,
  created_at      DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at      DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (book_id),
  UNIQUE KEY uk_books_isbn (isbn),
  KEY idx_books_title (title),
  KEY idx_books_category (category),
  KEY idx_books_is_deleted (is_deleted),
  CONSTRAINT chk_books_price CHECK (price > 0),
  CONSTRAINT chk_books_stock CHECK (stock_quantity >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- =============================================================================
-- 4. PAYMENT SERVICE DATABASE (kitab_ghar_payment)
-- =============================================================================
CREATE DATABASE IF NOT EXISTS kitab_ghar_payment
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE kitab_ghar_payment;

CREATE TABLE IF NOT EXISTS payments (
  payment_id            BIGINT         NOT NULL AUTO_INCREMENT,
  order_id              VARCHAR(64)    NOT NULL,
  user_id               BIGINT         NOT NULL,
  book_id               BIGINT         NULL,
  amount                DECIMAL(10,2)  NOT NULL,
  currency              VARCHAR(10)    NOT NULL DEFAULT 'INR',
  payment_method        VARCHAR(30)    NOT NULL,
  status                VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
  transaction_reference VARCHAR(64)    NOT NULL,
  created_at            DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at            DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (payment_id),
  UNIQUE KEY uk_payments_txn_ref (transaction_reference),
  KEY idx_payments_order_id (order_id),
  KEY idx_payments_user_id (user_id),
  KEY idx_payments_status (status),
  CONSTRAINT chk_payments_amount CHECK (amount > 0),
  CONSTRAINT chk_payments_method CHECK (payment_method IN ('CARD', 'UPI', 'NET_BANKING', 'WALLET', 'COD')),
  CONSTRAINT chk_payments_status CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'REFUNDED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
