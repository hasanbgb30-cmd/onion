-- TubeTask Master Migration
-- Preserves existing data, adds YouTube subscription tracking

-- 1. Ensure tasks table has target channel ID
ALTER TABLE `tasks`
ADD COLUMN `youtube_channel_id` VARCHAR(255) NULL AFTER `channel_link`,
ADD COLUMN `verification_method` TINYINT DEFAULT 0 AFTER `youtube_channel_id`;
-- verification_method: 0=Screenshot, 1=API, 2=Both

-- 2. YouTube OAuth Connections Table
CREATE TABLE IF NOT EXISTS `user_youtube_connections` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `user_id` INT(11) NOT NULL,
  `youtube_channel_id` VARCHAR(255) DEFAULT NULL,
  `youtube_channel_title` VARCHAR(255) DEFAULT NULL,
  `access_token_encrypted` TEXT NOT NULL,
  `refresh_token_encrypted` TEXT DEFAULT NULL,
  `expires_at` TIMESTAMP NULL DEFAULT NULL,
  `status` ENUM('connected', 'disconnected', 'revoked', 'expired') DEFAULT 'connected',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id_unique` (`user_id`),
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. YouTube Task Subscriptions Tracking Table
CREATE TABLE IF NOT EXISTS `user_youtube_task_subscriptions` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `user_id` INT(11) NOT NULL,
  `task_id` INT(11) NOT NULL,
  `youtube_channel_id` VARCHAR(255) NOT NULL,
  `status` ENUM('pending', 'subscribed', 'unsubscribed', 'invalid') DEFAULT 'pending',
  `reward_granted` TINYINT(1) DEFAULT 0,
  `subscribed_at` TIMESTAMP NULL DEFAULT NULL,
  `unsubscribed_at` TIMESTAMP NULL DEFAULT NULL,
  `last_verified_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_task_unique` (`user_id`, `task_id`),
  INDEX (`status`),
  INDEX (`youtube_channel_id`),
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`task_id`) REFERENCES `tasks`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
