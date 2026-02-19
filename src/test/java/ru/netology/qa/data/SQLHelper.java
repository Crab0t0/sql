package ru.netology.qa.data;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class SQLHelper {
    private static final QueryRunner runner = new QueryRunner();

    private static Connection getConn() throws SQLException {
        var conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/app", "app", "pass");
        conn.setAutoCommit(true);
        return conn;
    }


    public static void cleanDatabase() {
        try (var conn = getConn()) {

            runner.execute(conn, "DELETE FROM card_transactions");
            runner.execute(conn, "DELETE FROM auth_codes");
            runner.execute(conn, "DELETE FROM cards");
            runner.execute(conn, "DELETE FROM users");

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка очистки!", e);
        }
    }


    public static void addUser(DataHelper.AuthInfo user) {
        var activeHash = getPassHash("vasya");

        var userSQL = "INSERT INTO users(id, login, password, status) VALUES (?, ?, ?, ?);";
        var userId = java.util.UUID.randomUUID().toString();

        try (var conn = getConn()) {
            runner.update(conn, userSQL, userId, user.getLogin(), activeHash, "active");
            Thread.sleep(1000);
        } catch (SQLException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }


    public static String getVerificationCode(String login) {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        var codeSQL = "SELECT code FROM auth_codes WHERE user_id = (SELECT id FROM users WHERE login = ?) ORDER BY created DESC LIMIT 1;";

        try (var conn = getConn()) {
            var code = runner.query(conn, codeSQL, new ScalarHandler<String>(), login);
            return code;
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось вытащить код из БД", e);
        }
    }

    public static String getPassHash(String login) {
        var hashSQL = "SELECT password FROM users WHERE login = ?;";
        try (var conn = getConn()) {
            return runner.query(conn, hashSQL, new ScalarHandler<String>(), login);
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось вытащить хеш из базы", e);
        }
    }


    public static String getUserStatus(String login) {
        var statusSQL = "SELECT status FROM users WHERE login = ?;";
        try (var conn = getConn()) {
            return runner.query(conn, statusSQL, new ScalarHandler<String>(), login);
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось получить статус пользователя", e);
        }
    }

}
