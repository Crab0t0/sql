package ru.netology.qa.page;

import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.Keys;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

public class LoginPage {
    private final SelenideElement loginField = $("[data-test-id='login'] input");
    private final SelenideElement passwordField = $("[data-test-id='password'] input");
    private final SelenideElement loginButton = $("[data-test-id='action-login']");
    private final SelenideElement errorNotification = $("[data-test-id='error-notification']");

    public void auth(String login, String password) {
        loginField.click();
        loginField.sendKeys(Keys.SHIFT, Keys.HOME, Keys.DELETE);
        loginField.setValue(login);

        passwordField.click();
        passwordField.sendKeys(Keys.SHIFT, Keys.HOME, Keys.DELETE);
        passwordField.setValue(password);
        loginButton.click();
    }

    public VerificationPage validLogin(String login, String password) {
      auth(login, password);
        return new VerificationPage();
    }

    public void noValidLogin(String login, String password){
        auth(login, password);
    }



    public void verifyErrorNotification() {
        $("[data-test-id='error-notification']").shouldBe(visible);
        $("[data-test-id='error-notification'] .notification__content")
                .shouldHave(text("Ошибка! Неверно указан логин или пароль"));
    }
}
