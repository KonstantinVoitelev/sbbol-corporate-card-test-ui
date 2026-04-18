package ru.voit.tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.voit.pages.LoginPage;
import ru.voit.pages.NewCardPage;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Выпуск новой бизнес-карты")
class NewCardIssuanceTest extends BaseTest {

    private static final String USERNAME = "vektor1";
    private static final String PASSWORD = "123456";
    private static final String SMS_CODE  = "11111";

    private void loginAndWaitForMain() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(USERNAME, PASSWORD, SMS_CODE);
        new WebDriverWait(driver, Duration.ofSeconds(20))
                .until(ExpectedConditions.urlContains("#/main"));
    }

    @Test
    @DisplayName("Выпуск виртуальной персональной карты на своё имя с подписью по SMS")
    void issueVirtualPersonalCardForMyself() {
        loginAndWaitForMain();

        NewCardPage newCardPage = new NewCardPage(driver);
        newCardPage.issueVirtualCardForMyself(SMS_CODE);

        assertTrue(
                newCardPage.isCardIssued(),
                "После ввода SMS-кода должна появиться страница с подтверждением выпуска карты"
        );
    }

    @Test
    @DisplayName("Навигация: бизнес-карты → новая карта (проверка открытия формы)")
    void navigationToNewCardForm() {
        loginAndWaitForMain();

        NewCardPage newCardPage = new NewCardPage(driver);
        newCardPage.openSideMenu();
        newCardPage.clickBusinessCards();
        newCardPage.clickNewCard();
        newCardPage.selectPersonalCard();

        By forMyselfLocator = By.xpath("//*[contains(text(),'На свое имя') or contains(text(),'На своё имя')]");
        boolean forMyselfVisible = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(forMyselfLocator)) != null;
        assertTrue(forMyselfVisible,
                "После выбора 'Персональная карта' должна быть опция 'На свое имя'"
        );
    }

    @Test
    @DisplayName("Пошаговый сценарий: каждый шаг проверяется отдельно")
    void stepByStepCardIssuance() {
        loginAndWaitForMain();

        NewCardPage newCardPage = new NewCardPage(driver);

        // Шаг 1: открыть боковое меню и перейти в раздел бизнес-карт
        newCardPage.openSideMenu();
        newCardPage.clickBusinessCards();

        // Шаг 2: нажать "Новая карта"
        newCardPage.clickNewCard();

        // Шаг 3: выбрать "Персональная карта"
        newCardPage.selectPersonalCard();

        // Шаг 4: выбрать "На свое имя"
        newCardPage.selectForMyself();

        // Шаг 5: выбрать "Карта без пластикового носителя"
        newCardPage.selectVirtualCard();

        // Шаг 6: подписать заявление
        newCardPage.clickSignApplication();

        // Шаг 7: ввести SMS-код
        newCardPage.enterSmsCode(SMS_CODE);

        assertTrue(
                newCardPage.isCardIssued(),
                "Карта должна быть успешно выпущена после ввода SMS-кода"
        );
    }
}
