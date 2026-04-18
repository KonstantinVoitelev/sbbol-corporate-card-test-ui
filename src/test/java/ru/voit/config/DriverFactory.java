package ru.voit.config;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class DriverFactory {

    public static WebDriver createChromeDriver() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        // Принимаем самоподписанные сертификаты (тестовый стенд)
        options.setAcceptInsecureCerts(true);
        options.addArguments("--start-maximized");

        return new ChromeDriver(options);
    }
}
