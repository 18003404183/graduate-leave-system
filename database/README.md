# Database Setup

The application uses H2 by default for quick local demos. Use the `mysql` profile when you want persistent MySQL data.

## MySQL

1. Create the database and user:

```sql
SOURCE database/mysql-init.sql;
```

Or run the file from PowerShell:

```powershell
mysql -u root -p < database/mysql-init.sql
```

2. Start the application with MySQL:

```powershell
$env:MYSQL_USERNAME="leave_user"
$env:MYSQL_PASSWORD="leave_password"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

To use another database URL:

```powershell
$env:MYSQL_URL="jdbc:mysql://localhost:3306/graduate_leave_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
```

If port 8080 is already in use:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql" "-Dspring-boot.run.arguments=--server.port=8081"
```

Hibernate will create or update tables automatically with `spring.jpa.hibernate.ddl-auto=update`.
