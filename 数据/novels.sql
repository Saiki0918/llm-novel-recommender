/*
Navicat MySQL Data Transfer

Source Server         : ls
Source Server Version : 50556
Source Host           : localhost:3306
Source Database       : novels_db

Target Server Type    : MYSQL
Target Server Version : 50556
File Encoding         : 65001

Date: 2026-04-10 14:00:22
*/

SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for novels
-- ----------------------------
DROP TABLE IF EXISTS `novels`;
CREATE TABLE `novels` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `novel_id` bigint(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `author` varchar(100) DEFAULT NULL,
  `tags` text,
  `status` varchar(20) DEFAULT NULL,
  `summary` text,
  `intro_text` text,
  `word_count` bigint(20) DEFAULT NULL COMMENT '总字数（整数）',
  `total_click` bigint(20) DEFAULT NULL COMMENT '总点击（整数）',
  `total_recommend` bigint(20) DEFAULT NULL COMMENT '总推荐（整数）',
  `cover_path` varchar(255) DEFAULT NULL,
  `detail_url` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `novel_id` (`novel_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1001 DEFAULT CHARSET=utf8mb4;
