package com.exam.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

@Component
@Order(1)
public class DatabaseSchemaInitializer implements CommandLineRunner {
    private final DataSource dataSource;

    public DatabaseSchemaInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) throws Exception {
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            createTables(statement);
            addColumnIfMissing(connection, statement, "sys_user", "phone", "phone VARCHAR(20) NULL AFTER real_name");
            addColumnIfMissing(connection, statement, "sys_user", "email", "email VARCHAR(120) NULL AFTER phone");
            addColumnIfMissing(connection, statement, "exam", "pass_score", "pass_score INT NOT NULL DEFAULT 0 AFTER total_score");
            addColumnIfMissing(connection, statement, "exam", "makeup_of_exam_id", "makeup_of_exam_id BIGINT NULL AFTER pass_score");
            addColumnIfMissing(connection, statement, "exam_record", "review_json", "review_json JSON NULL AFTER answers_json");
            addColumnIfMissing(connection, statement, "exam_record", "fail_flag", "fail_flag TINYINT NOT NULL DEFAULT 0 AFTER review_json");
            addColumnIfMissing(connection, statement, "question", "category", "category VARCHAR(64) NULL AFTER type");
            addColumnIfMissing(connection, statement, "question", "category", "category VARCHAR(64) NULL AFTER type");
        }
    }

    private void createTables(Statement statement) throws Exception {
        statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS sys_user (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  username VARCHAR(64) NOT NULL UNIQUE,
                  password VARCHAR(120) NOT NULL,
                  real_name VARCHAR(64) NOT NULL,
                  phone VARCHAR(20) NULL,
                  email VARCHAR(120) NULL,
                  role VARCHAR(32) NOT NULL,
                  enabled TINYINT NOT NULL DEFAULT 1,
                  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """);
        statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS question_category (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  name VARCHAR(64) NOT NULL UNIQUE,
                  description VARCHAR(255) NULL,
                  sort_no INT NOT NULL DEFAULT 0,
                  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """);
        statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS question (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  type VARCHAR(32) NOT NULL,
                  category VARCHAR(64) NULL,
                  content TEXT NOT NULL,
                  options_json JSON NOT NULL,
                  answer VARCHAR(255) NOT NULL,
                  score INT NOT NULL DEFAULT 0,
                  analysis TEXT NULL,
                  created_by BIGINT NULL,
                  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  INDEX idx_question_created_by (created_by),
                  INDEX idx_question_category (category)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """);
        statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS exam (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  title VARCHAR(120) NOT NULL,
                  description TEXT NULL,
                  duration_minutes INT NOT NULL,
                  total_score INT NOT NULL DEFAULT 0,
                  pass_score INT NOT NULL DEFAULT 0,
                  makeup_of_exam_id BIGINT NULL,
                  start_time DATETIME NULL,
                  end_time DATETIME NULL,
                  status TINYINT NOT NULL DEFAULT 0,
                  created_by BIGINT NULL,
                  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  INDEX idx_exam_status_time (status, start_time, end_time)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """);
        statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS exam_question (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  exam_id BIGINT NOT NULL,
                  question_id BIGINT NOT NULL,
                  sort_no INT NOT NULL DEFAULT 1,
                  UNIQUE KEY uk_exam_question (exam_id, question_id),
                  INDEX idx_exam_question_exam (exam_id, sort_no)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """);
        statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS exam_record (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  exam_id BIGINT NOT NULL,
                  user_id BIGINT NOT NULL,
                  start_time DATETIME NOT NULL,
                  submit_time DATETIME NULL,
                  score INT NOT NULL DEFAULT 0,
                  answers_json JSON NULL,
                  review_json JSON NULL,
                  fail_flag TINYINT NOT NULL DEFAULT 0,
                  status VARCHAR(32) NOT NULL,
                  INDEX idx_record_user_exam (user_id, exam_id),
                  INDEX idx_record_exam_status (exam_id, status)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """);
        statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS site_message (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  user_id BIGINT NOT NULL,
                  title VARCHAR(160) NOT NULL,
                  content TEXT NOT NULL,
                  read_flag TINYINT NOT NULL DEFAULT 0,
                  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  INDEX idx_message_user_read (user_id, read_flag, created_at)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """);
    }

    private void addColumnIfMissing(Connection connection, Statement statement, String tableName, String columnName, String definition)
            throws Exception {
        String database = connection.getCatalog();
        try (ResultSet resultSet = connection.getMetaData().getColumns(database, null, tableName, columnName)) {
            if (!resultSet.next()) {
                statement.executeUpdate("ALTER TABLE " + tableName + " ADD COLUMN " + definition);
            }
        }
    }
}
