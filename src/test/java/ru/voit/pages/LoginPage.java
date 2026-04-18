package ru.voit.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class LoginPage {

    private static final String URL =
            "https://efs-sbbol-ift-web.testsbi.sberbank.ru:9443/ic/ufs/host/index.html";

    private static final Duration TIMEOUT = Duration.ofSeconds(20);

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameField  = By.id("inputLogin");
    private final By passwordField  = By.id("inputPassword");
    private final By loginButton    = By.cssSelector("button[type='submit']");
    private final By smsDigitFields = By.cssSelector("input.digit__PTrRW");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    public void open() {
        driver.get(URL);
    }

    public void enterUsername(String username) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField)).sendKeys(username);
    }

    public void enterPassword(String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(passwordField)).sendKeys(password);
    }

    public void clickLogin() {
        wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
    }

    public void enterSmsCode(String code) {
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(smsDigitFields, 0));
        List<WebElement> digits = driver.findElements(smsDigitFields);
        for (int i = 0; i < digits.size(); i++) {
            digits.get(i).sendKeys(String.valueOf(code.charAt(i)));
        }
    }

    public boolean isLoggedIn() {
        try {
            wait.until(ExpectedConditions.urlContains("#/main"));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void login(String username, String password, String smsCode) {
        open();
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        enterSmsCode(smsCode);
    }
}
