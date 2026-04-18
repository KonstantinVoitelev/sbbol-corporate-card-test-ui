package ru.voit.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class NewCardPage {

    private static final Duration TIMEOUT = Duration.ofSeconds(20);
    private static final Duration LONG_TIMEOUT = Duration.ofSeconds(30);

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final JavascriptExecutor js;

    private static final String BURGER_SELECTOR = "[data-test-id='togglePrimaryMenu']";

    private final By mainMenuNav = By.cssSelector("[data-test-id='MainMenu']");
    private final By businessCardsBtn = By.xpath("//button[normalize-space(.)='Бизнес-карты']");
    private final By newCardBtn = By.xpath(
        "//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']");
    private final By personalCardOption = By.xpath(
        "//*[normalize-space(text())='Персональная карта' or normalize-space(.)='Персональная карта']");

    // Step 1: "Выбрать" for standard СберБизнес Карта Мир (h3-based card option)
    private final By standardCardMirVybrat = By.xpath(
        "(//h3[contains(.,'Карта Мир') and not(contains(.,'Supreme')) and not(contains(.,'Кредитная'))]" +
        "/ancestor::div[@role='button']//button[.//span[.='Выбрать']])[1]"
    );

    // Step 3: "Выбрать" for virtual card (span-based card option, not h3)
    private final By virtualCardVybrat = By.xpath(
        "(//*[normalize-space(text())='Карта без пластикового носителя']" +
        "/ancestor::div[@role='button']//button[.//span[.='Выбрать']])[1]"
    );

    private final By daleeBtn = By.xpath("//button[normalize-space(.)='Далее']");
    private final By signBtn = By.xpath("//button[contains(.,'Подписать')]");
    private final By smsDigitFields = By.cssSelector("input.digit__PTrRW");
    private final By successIndicator = By.xpath(
        "//*[contains(text(),'успешно') or contains(text(),'выпущена') or "
        + "contains(text(),'оформлена') or contains(text(),'принято') or "
        + "contains(text(),'рассмотрени') or contains(text(),'Готово') or "
        + "contains(text(),'одобрен')]"
    );

    public NewCardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
        this.js = (JavascriptExecutor) driver;
    }

    // Waits until LightBox-mount-node has no skeleton placeholders
    private void waitForNoSkeleton() {
        new WebDriverWait(driver, LONG_TIMEOUT).until(d ->
            Boolean.FALSE.equals(((JavascriptExecutor) d).executeScript(
                "var lb = document.getElementById('LightBox-mount-node');" +
                "if(!lb) return true;" +
                "return !!lb.querySelector('[class*=\"skeleton\"]');"
            ))
        );
    }

    private void clickDalee() {
        js.executeScript("arguments[0].click();",
            new WebDriverWait(driver, TIMEOUT).until(
                ExpectedConditions.elementToBeClickable(daleeBtn)));
    }

    public void openSideMenu() {
        wait.until(d -> Boolean.TRUE.equals(
            ((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('" + BURGER_SELECTOR + "');")));
        js.executeScript("document.querySelector('" + BURGER_SELECTOR + "').click();");
        wait.until(ExpectedConditions.visibilityOfElementLocated(mainMenuNav));
    }

    public void clickBusinessCards() {
        wait.until(ExpectedConditions.elementToBeClickable(businessCardsBtn)).click();
        new WebDriverWait(driver, LONG_TIMEOUT)
            .until(d -> d.getCurrentUrl().contains("#/corporate-cards"));
        new WebDriverWait(driver, LONG_TIMEOUT)
            .until(ExpectedConditions.presenceOfElementLocated(newCardBtn));
    }

    public void clickNewCard() {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(newCardBtn));
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", el);
    }

    /**
     * Clicks "Персональная карта", waits for the card-type lightbox (step 1),
     * selects "СберБизнес Карта Мир", and clicks "Далее".
     * After this method returns, step 2 "Заполнение данных держателя" is visible
     * with "На своё имя" already selected.
     */
    public void selectPersonalCard() {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(personalCardOption));
        js.executeScript("arguments[0].click();", el);
        new WebDriverWait(driver, LONG_TIMEOUT).until(d -> d.getCurrentUrl().contains("lightbox"));
        waitForNoSkeleton();
        WebElement vybrat = wait.until(ExpectedConditions.elementToBeClickable(standardCardMirVybrat));
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", vybrat);
        clickDalee();
    }

    /**
     * Step 2: "На своё имя" is pre-selected; waits for skeleton then clicks "Далее".
     */
    public void selectForMyself() {
        waitForNoSkeleton();
        clickDalee();
    }

    /**
     * Step 3: Selects "Карта без пластикового носителя" and clicks "Далее".
     */
    public void selectVirtualCard() {
        waitForNoSkeleton();
        WebElement vybrat = wait.until(ExpectedConditions.elementToBeClickable(virtualCardVybrat));
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", vybrat);
        clickDalee();
    }

    /** Step 4: waits for page, then clicks "Подписать". */
    public void clickSignApplication() {
        waitForNoSkeleton();
        wait.until(ExpectedConditions.elementToBeClickable(signBtn)).click();
    }

    /** Enters SMS-code character by character into OTP digit fields. */
    public void enterSmsCode(String code) {
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(smsDigitFields, 0));
        List<WebElement> digits = driver.findElements(smsDigitFields);
        for (int i = 0; i < Math.min(digits.size(), code.length()); i++) {
            digits.get(i).sendKeys(String.valueOf(code.charAt(i)));
        }
    }

    /** Returns true if any success-indicator text appears after SMS submission. */
    public boolean isCardIssued() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(successIndicator));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Full issuance flow for a virtual personal card on behalf of the logged-in user.
     * Call after successful login and URL reaching #/main.
     */
    public void issueVirtualCardForMyself(String smsCode) {
        openSideMenu();
        clickBusinessCards();
        clickNewCard();
        selectPersonalCard();
        selectForMyself();
        selectVirtualCard();
        clickSignApplication();
        enterSmsCode(smsCode);
    }
}
