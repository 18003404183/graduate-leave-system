# 研究生请假系统

基于 Java Web + Spring Boot 的研究生请假审批系统，包含学生端请假申请、请假记录、返校申请，以及审批端请假审批、返校审批、统计和状态查看等功能。

## 技术栈

- Java 17
- Spring Boot
- Spring MVC + Thymeleaf
- Spring Data JPA / Hibernate
- MySQL，默认也支持 H2 内存库快速演示

## 本地启动

使用默认 H2 内存库：

```powershell
.\mvnw.cmd spring-boot:run
```

使用 MySQL：

```powershell
$env:MYSQL_URL="jdbc:mysql://127.0.0.1:3306/graduate_leave_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
$env:MYSQL_USERNAME="leave_user"
$env:MYSQL_PASSWORD="leave_password"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql" "-Dspring-boot.run.arguments=--server.port=8081"
```

访问地址：

```text
http://localhost:8081/login
```

## 演示账号

```text
学生账号：2020090911004 / 123456
审批账号：admin / admin123
```

## 数据库

数据库名：

```text
graduate_leave_system
```

初始化脚本位于：

```text
database/mysql-init.sql
```

正式部署时请不要使用演示密码，建议改为环境变量、Spring Security、BCrypt 密码加密，并使用 Flyway 或 Liquibase 管理数据库表结构。

## 测试

```powershell
.\mvnw.cmd test
```
