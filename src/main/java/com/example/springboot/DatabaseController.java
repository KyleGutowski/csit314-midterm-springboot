package com.example.springboot;

import java.sql.DriverManager;
import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("mysql")
@RestController
public class DatabaseController {

    private final String url;
    private final String username;
    private final String password;

    public DatabaseController(
            @Value("${MYSQL_JDBC_URL}") String url,
            @Value("${MYSQL_USER}") String username,
            @Value("${MYSQL_PASSWORD}") String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    @GetMapping("/db-check")
    public String checkDatabase() throws SQLException {
        try (var connection = DriverManager.getConnection(url, username, password);
             var statement = connection.createStatement();
             var result = statement.executeQuery("SELECT DATABASE()")) {
            result.next();
            return "Connected to MySQL database: " + result.getString(1);
        }
    }
}