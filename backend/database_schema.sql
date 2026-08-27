-- Tube Task Complete Database Schema (Syntax Verified)
-- Optimized for User App & Admin App Integration

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

-- 1. Users Table
CREATE TABLE IF NOT EXISTS `users` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `mobile` varchar(20) NOT NULL,
  `password` varchar(255) NOT NULL,
  `refer_code" varchar(20) NOT NULL,
  `member_id` varchar(20) NOT NULL,
  `device_id` varchar(255) NOT NULL,
  `image` longtext DEFAULT NULL,
  `location` varchar(100) DEFAULT NULL,
  `language` varchar(50) DEFAULT 'en',
  `balance` decimal(10,2) DEFAULT '0.00',
  `fcm_token` text DEFAULT NULL,
  `status` enum('active', 'banned') DEFAULT 'active',
  `is_admin` tinyint(1) DEFAULT '0',
  `is_verified` tinyint(1) DEFAULT '0',
  `ban_reason` text DEFAULT NULL,
  `last_active` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `rating` decimal(2,1) DEFAULT '5.0',
  `total_reviews` int(11) DEFAULT '0',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `device_id` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Subscribe Tasks Table
CREATE TABLE IF NOT EXISTS `tasks` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `short_description` text DEFAULT NULL,
  `image` text DEFAULT NULL,
  `reward` decimal(10,2) NOT NULL,
  `channel_name` varchar(255) DEFAULT NULL,
  `channel_link` text DEFAULT NULL,
  `instructions` text DEFAULT NULL,
  `tutorial_video_link` text DEFAULT NULL,
  `steps_json` text DEFAULT NULL,
  `screenshots_json` text DEFAULT NULL,
  `require_secret_code` tinyint(1) DEFAULT '0',
  `secret_code` varchar(100) DEFAULT NULL,
  `time_estimate` varchar(50) DEFAULT '~ 30 Sec',
  `subscriber_count` varchar(50) DEFAULT '0',
  `difficulty` varchar(50) DEFAULT 'Easy',
  `status` enum('active', 'inactive') DEFAULT 'active',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. YouTube View Tasks Table
CREATE TABLE IF NOT EXISTS `view_tasks` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `short_description` text DEFAULT NULL,
  `image` text DEFAULT NULL,
  `reward` decimal(10,2) NOT NULL,
  `video_title` text NOT NULL,
  `video_link` text NOT NULL,
  `instructions` text DEFAULT NULL,
  `tutorial_video_link` text DEFAULT NULL,
  `steps_json` text DEFAULT NULL,
  `screenshots_json` text DEFAULT NULL,
  `require_secret_code` tinyint(1) DEFAULT '1',
  `secret_code` varchar(100) DEFAULT NULL,
  `time_estimate` varchar(50) DEFAULT '~ 60 Sec',
  `difficulty` varchar(50) DEFAULT 'Easy',
  `status` enum('active', 'inactive') DEFAULT 'active',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Task Submissions Table
CREATE TABLE IF NOT EXISTS `task_submissions` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `task_id` int(11) DEFAULT NULL,
  `view_task_id` int(11) DEFAULT NULL,
  `screenshot` longtext NOT NULL,
  `secret_code_submitted` varchar(100) DEFAULT NULL,
  `status` enum('pending', 'approved', 'rejected') DEFAULT 'pending',
  `submitted_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  `processed_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. Buy/Sell Table (Listings)
CREATE TABLE IF NOT EXISTS `buy_sell_listings` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `seller_id` int(11) NOT NULL,
  `sku` varchar(50) NOT NULL,
  `title` varchar(255) NOT NULL,
  `description` text NOT NULL,
  `thumbnail` text DEFAULT NULL,
  `screenshots_json` text DEFAULT NULL,
  `price` decimal(10,2) NOT NULL,
  `category` enum('YouTube', 'Facebook', 'Instagram') NOT NULL,
  `subscribers` varchar(50) DEFAULT '0',
  `views_count` varchar(50) DEFAULT '0',
  `videos_count` varchar(50) DEFAULT '0',
  `likes_count` varchar(50) DEFAULT '0',
  `account_age` varchar(50) DEFAULT 'N/A',
  `is_monetized` tinyint(1) DEFAULT '0',
  `link` text DEFAULT NULL,
  `saved_count` int(11) DEFAULT '0',
  `status` enum('available', 'sold') DEFAULT 'available',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `sku` (`sku`),
  FOREIGN KEY (`seller_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. Bids Table
CREATE TABLE IF NOT EXISTS `bids` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `listing_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `amount` decimal(10,2) NOT NULL,
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`listing_id`) REFERENCES `buy_sell_listings`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. One-to-One Messages Table
CREATE TABLE IF NOT EXISTS `messages` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `sender_id` int(11) NOT NULL,
  `receiver_id` int(11) NOT NULL,
  `message` text NOT NULL,
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`sender_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`receiver_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. Group Chats Table (Deal Confirmation)
CREATE TABLE IF NOT EXISTS `group_chats` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `listing_id` int(11) NOT NULL,
  `seller_id` int(11) NOT NULL,
  `buyer_id` int(11) NOT NULL,
  `status" enum('active', 'closed') DEFAULT 'active',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`listing_id`) REFERENCES `buy_sell_listings`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`seller_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`buyer_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9. Group Messages Table
CREATE TABLE IF NOT EXISTS `group_messages` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `group_id` int(11) NOT NULL,
  `sender_id` int(11) NOT NULL,
  `message` text NOT NULL,
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`group_id`) REFERENCES `group_chats`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`sender_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 10. Withdrawals Table
CREATE TABLE IF NOT EXISTS `withdrawals` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `amount` decimal(10,2) NOT NULL,
  `method` varchar(50) NOT NULL,
  `account_number` varchar(50) NOT NULL,
  `status` enum('pending', 'approved', 'rejected') DEFAULT 'pending',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 11. App Settings Table
CREATE TABLE IF NOT EXISTS `settings` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `marquee_text` text NOT NULL,
  `usd_to_bdt_rate` decimal(10,2) DEFAULT '115.00',
  `min_withdraw_usd` decimal(10,2) DEFAULT '1.00',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 12. Sliders Table
CREATE TABLE IF NOT EXISTS `sliders` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `image_url` text NOT NULL,
  `title` varchar(255) NOT NULL,
  `description` text DEFAULT NULL,
  `btn_text` varchar(100) DEFAULT 'Start Now',
  `action_url` text DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 13. Notifications Table
CREATE TABLE IF NOT EXISTS `notifications` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) DEFAULT NULL,
  `title` varchar(255) NOT NULL,
  `message" text NOT NULL,
  `image` text DEFAULT NULL,
  `link` text DEFAULT NULL,
  `is_read` tinyint(1) DEFAULT '0',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Initial Settings
INSERT INTO `settings` (`id`, `marquee_text`, `usd_to_bdt_rate`, `min_withdraw_usd`) VALUES (1, 'Welcome to Tube Task! Complete tasks to earn rewards.', 115.00, 1.00);

COMMIT;
