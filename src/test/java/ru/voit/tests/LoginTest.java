package ru.voit.tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.voit.pages.LoginPage;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginTest extends BaseTest {

    private static final String USERNAME = "vektor1";
    private static final String PASSWORD = "123456";
    private static final String SMS_CODE = "11111";

    @Test
    @DisplayName("Успешный вход с валидными учётными данными и SMS-кодом")
    void successfulLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(USERNAME, PASSWORD, SMS_CODE);
        assertTrue(loginPage.isLoggedIn(), "После входа должна открыться страница корпоративных карт");
    }
}
