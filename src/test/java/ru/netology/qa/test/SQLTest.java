package ru.netology.qa.test;

import org.junit.jupiter.api.*;
import ru.netology.qa.data.DataHelper;
import ru.netology.qa.data.SQLHelper;
import ru.netology.qa.page.LoginPage;

import static com.codeborne.selenide.Selenide.open;
import static ru.netology.qa.data.SQLHelper.cleanDatabase;

public class SQLTest {

    @BeforeEach
    void setup() {
        open("http://localhost:9999");
    }

    @AfterAll
    static void tearDownAll() {
        cleanDatabase();
    }

    @Test
    @DisplayName("Successful login / Успешный вход")
    void shouldLoginSuccessfully() {
        var loginPage = new LoginPage();
        var authInfo = DataHelper.getAuthInfo();
        SQLHelper.addUser(authInfo);

        var verificationPage = loginPage.validLogin(authInfo.getLogin(), authInfo.getPassword());
        var verificationCode = SQLHelper.getVerificationCode(authInfo.getLogin());

        verificationPage.validVerify(verificationCode);
    }

    @Test
    @DisplayName("Block after 3 attempts / Блокировка после 3 попыток")
    void shouldBlockUserAfterThreeInvalidPasswords() {
        var loginPage = new LoginPage();
        var authInfo = DataHelper.getAuthInfo();
        SQLHelper.addUser(authInfo);

        loginPage.noValidLogin(authInfo.getLogin(), "invalid-password");
        loginPage.verifyErrorNotification();
        loginPage.cleanFields();

        loginPage.noValidLogin(authInfo.getLogin(), "invalid-password");
        loginPage.verifyErrorNotification();
        loginPage.cleanFields();

        loginPage.noValidLogin(authInfo.getLogin(), "invalid-password");
        loginPage.verifyErrorNotification();

        var status = SQLHelper.getUserStatus(authInfo.getLogin());
        Assertions.assertEquals("blocked", status);
    }
}
