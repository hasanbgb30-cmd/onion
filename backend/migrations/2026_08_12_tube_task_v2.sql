-- TubeTask Final Master Migration
-- Author: Coding Agent
-- Date: 2026-08-12

-- 1. Modify users table for Google Authentication
ALTER TABLE `users`
ADD COLUMN `google_id` VARCHAR(255) NULL UNIQUE AFTER `password`,
ADD COLUMN `google_email` VARCHAR(100) NULL AFTER `google_id`,
ADD COLUMN `google_avatar` TEXT NULL AFTER `google_email`,
ADD COLUMN `auth_provider` ENUM('email', 'google') DEFAULT 'email' AFTER `google_avatar`;

-- 2. Modify tasks table for YouTube Verification
ALTER TABLE `tasks`
ADD COLUMN `youtube_channel_id` VARCHAR(255) NULL AFTER `channel_link`,
ADD COLUMN `verification_method` TINYINT DEFAULT 0 AFTER `youtube_channel_id`;
-- Note: verification_method: 0=Screenshot, 1=API, 2=Both

-- 3. Create table for YouTube OAuth Connections
CREATE TABLE IF NOT EXISTS `user_youtube_connections` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `user_id` INT(11) NOT NULL,
  `youtube_channel_id` VARCHAR(255) DEFAULT NULL,
  `youtube_channel_title` VARCHAR(255) DEFAULT NULL,
  `access_token_encrypted` TEXT NOT NULL,
  `refresh_token_encrypted` TEXT DEFAULT NULL,
  `expires_at` TIMESTAMP NULL DEFAULT NULL,
  `status` ENUM('connected', 'disconnected', 'expired', 'revoked') DEFAULT 'connected',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id_unique` (`user_id`),
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Create table for tracking YouTube Task Verifications (The link between API check and Submission)
CREATE TABLE IF NOT EXISTS `user_youtube_task_verifications` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `user_id` INT(11) NOT NULL,
  `task_id` INT(11) NOT NULL,
  `youtube_channel_id` VARCHAR(255) NOT NULL,
  `status` ENUM('pending', 'subscribed', 'unsubscribed', 'invalid') DEFAULT 'pending',
  `reward_granted` TINYINT(1) DEFAULT 0,
  `subscribed_at` TIMESTAMP NULL DEFAULT NULL,
  `last_verified_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `unsubscribed_at` TIMESTAMP NULL DEFAULT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_task_unique` (`user_id`, `task_id`),
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`task_id`) REFERENCES `tasks`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
