-- 创建数据库
CREATE DATABASE IF NOT EXISTS debate DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE debate;

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    avatar VARCHAR(255),
    level INT DEFAULT 1,
    level_name VARCHAR(20) DEFAULT '思辨新手',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 辩题表
CREATE TABLE IF NOT EXISTS topic (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    difficulty ENUM('easy', 'medium', 'hard') DEFAULT 'medium',
    category VARCHAR(50),
    is_hot BOOLEAN DEFAULT FALSE,
    is_daily_challenge BOOLEAN DEFAULT FALSE,
    participant_count INT DEFAULT 0,
    opinion_count INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 观点表
CREATE TABLE IF NOT EXISTS opinion (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    topic_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    stance ENUM('support', 'oppose') NOT NULL,
    content TEXT NOT NULL,
    like_count INT DEFAULT 0,
    reply_count INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (topic_id) REFERENCES topic(id),
    FOREIGN KEY (user_id) REFERENCES user(id)
);

-- 回复表
CREATE TABLE IF NOT EXISTS reply (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    opinion_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    like_count INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (opinion_id) REFERENCES opinion(id),
    FOREIGN KEY (user_id) REFERENCES user(id)
);
