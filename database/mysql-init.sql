CREATE DATABASE IF NOT EXISTS graduate_leave_system
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'leave_user'@'localhost' IDENTIFIED BY 'leave_password';
GRANT ALL PRIVILEGES ON graduate_leave_system.* TO 'leave_user'@'localhost';
FLUSH PRIVILEGES;
