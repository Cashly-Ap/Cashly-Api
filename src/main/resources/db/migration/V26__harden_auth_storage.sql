-- Harden authentication storage.
-- Refresh tokens are now persisted as SHA-256 hashes instead of raw values.
UPDATE `refresh_tokens`
SET `token` = LOWER(SHA2(`token`, 256))
WHERE CHAR_LENGTH(`token`) <> 64;

-- Login throttling / account lockout state.
CREATE TABLE `auth_login_attempts` (
  `attempt_key` varchar(320) NOT NULL,
  `failures` int NOT NULL DEFAULT '0',
  `locked_until` timestamp(6) NULL DEFAULT NULL,
  `updated_at` timestamp(6) NOT NULL,
  PRIMARY KEY (`attempt_key`),
  KEY `idx_auth_login_attempts_locked_until` (`locked_until`),
  KEY `idx_auth_login_attempts_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
