package ru.voit.tests;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.voit.pages.LoginPage;

import java.time.Duration;
import java.util.List;

class PageInspectTest extends BaseTest {

    private static final String USERNAME = "vektor1";
    private static final String PASSWORD = "123456";
    private static final String SMS_CODE = "11111";

    private void login() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(USERNAME, PASSWORD, SMS_CODE);
        new WebDriverWait(driver, Duration.ofSeconds(20))
                .until(d -> d.getCurrentUrl().contains("#/main"));
    }

    private void printAllClickable(String label) {
        System.out.println("\n========== " + label + " ==========");
        System.out.println("URL: " + driver.getCurrentUrl());

        List<WebElement> inputs = driver.findElements(By.cssSelector("input:not([type='hidden'])"));
        for (WebElement el : inputs) {
            System.out.printf("INPUT  id='%s' type='%s' placeholder='%s' class='%s'%n",
                    el.getAttribute("id"), el.getAttribute("type"),
                    el.getAttribute("placeholder"), el.getAttribute("class"));
        }

        List<WebElement> buttons = driver.findElements(By.cssSelector("button, a[role='button'], [role='menuitem'], [role='option']"));
        for (WebElement el : buttons) {
            String text = el.getText().replace("\n", " ").trim();
            if (!text.isEmpty()) {
                System.out.printf("BUTTON tag='%s' text='%s' class='%s'%n",
                        el.getTagName(), text, el.getAttribute("class"));
            }
        }

        List<WebElement> links = driver.findElements(By.cssSelector("a[href], [class*='menu'], [class*='sidebar'], [class*='nav']"));
        for (WebElement el : links) {
            String text = el.getText().replace("\n", " ").trim();
            if (!text.isEmpty()) {
                System.out.printf("LINK   tag='%s' text='%s' class='%s' href='%s'%n",
                        el.getTagName(), text.substring(0, Math.min(80, text.length())),
                        el.getAttribute("class"), el.getAttribute("href"));
            }
        }

        System.out.println("\nBODY TEXT (2000):");
        String body = driver.findElement(By.tagName("body")).getText();
        System.out.println(body.substring(0, Math.min(2000, body.length())));
    }

    @Test
    void step2_inspectAfterBurgerClick() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Ждём появления hamburger-кнопки через WebDriverWait (до 15 секунд)
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> {
            Object result = ((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            );
            return Boolean.TRUE.equals(result);
        });
        System.out.println("Hamburger found!");

        // Перечислим все data-test-id на странице
        String testIds = (String) js.executeScript(
            "return Array.from(document.querySelectorAll('[data-test-id]'))" +
            ".map(el => el.getAttribute('data-test-id') + ' | tag=' + el.tagName + ' | class=' + el.className)" +
            ".join('\\n');"
        );
        System.out.println("\n=== ALL data-test-id ===\n" + testIds);

        // Кликаем по hamburger через JS
        js.executeScript(
            "document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();"
        );
        Thread.sleep(2000);

        // Все data-test-id после открытия меню
        String testIdsAfter = (String) js.executeScript(
            "return Array.from(document.querySelectorAll('[data-test-id]'))" +
            ".map(el => el.getAttribute('data-test-id') + ' | tag=' + el.tagName + ' | visible=' + (el.offsetParent !== null))" +
            ".join('\\n');"
        );
        System.out.println("\n=== data-test-id AFTER BURGER CLICK ===\n" + testIdsAfter);

        printAllClickable("AFTER BURGER CLICK");

        String fullBody = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nFULL BODY TEXT:\n" + fullBody.substring(0, Math.min(8000, fullBody.length())));
    }

    private static final String CORPORATE_CARDS_URL =
        "https://efs-sbbol-ift-web.testsbi.sberbank.ru:9443/ic/ufs/host/index.html" +
        "#/main?router=/corporate-cards/router/eyJuYW1lc3BhY2UiOiJjb3Jwb3JhdGUtY2FyZHMiLCJhY3Rpb24iOiJvcGVuLWNvcnBvcmF0ZS1jYXJkcy1wYWdlIiwicGFyYW1ldGVycyI6e319";

    @Test
    void step19_fullFlowToSignStep() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Navigation to lightbox
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> d.getCurrentUrl().contains("#/corporate-cards"));
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")));
        WebElement newCardEl = driver.findElement(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']"));
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", newCardEl);
        WebElement personalCardEl = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='Персональная карта' or normalize-space(.)='Персональная карта']")));
        js.executeScript("arguments[0].click();", personalCardEl);
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> d.getCurrentUrl().contains("lightbox"));

        // === STEP 1: Select card type ===
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
            Boolean.FALSE.equals(((JavascriptExecutor) d).executeScript(
                "var lb=document.getElementById('LightBox-mount-node'); return lb?!!lb.querySelector('[class*=\"skeleton\"]'):true;"
            ))
        );
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();",
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.elementToBeClickable(By.xpath(
                "(//h3[contains(.,'Карта Мир') and not(contains(.,'Supreme')) and not(contains(.,'Кредитная'))]" +
                "/ancestor::div[@role='button']//button[.//span[.='Выбрать']])[1]"
            ))));
        js.executeScript("arguments[0].click();",
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space(.)='Далее']"))));
        System.out.println("Step 1 done.");

        // === STEP 2: Holder data (pre-filled, На своё имя already selected) ===
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
            Boolean.FALSE.equals(((JavascriptExecutor) d).executeScript(
                "var lb=document.getElementById('LightBox-mount-node'); return lb?!!lb.querySelector('[class*=\"skeleton\"]'):true;"
            ))
        );
        js.executeScript("arguments[0].click();",
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space(.)='Далее']"))));
        System.out.println("Step 2 done.");

        // === STEP 3: Card parameters - select virtual card ===
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
            Boolean.FALSE.equals(((JavascriptExecutor) d).executeScript(
                "var lb=document.getElementById('LightBox-mount-node'); return lb?!!lb.querySelector('[class*=\"skeleton\"]'):true;"
            ))
        );
        System.out.println("Step 3 loaded.");

        // Inspect step 3 structure
        String lb3Html = (String) js.executeScript(
            "var lb=document.getElementById('LightBox-mount-node');" +
            "var body=lb?lb.querySelector('[class*=\"body__\"]'):null;" +
            "return body?body.innerHTML.substring(0,8000):'NOT FOUND';"
        );
        System.out.println("\n=== Step 3 body HTML ===\n" + lb3Html);

        // Search for Выбрать elements in step 3
        String step3Vybrat = (String) js.executeScript(
            "var lb=document.getElementById('LightBox-mount-node');" +
            "if(!lb) return 'LB NOT FOUND';" +
            "var all=lb.querySelectorAll('*'); var results=[];" +
            "for(var i=0; i<all.length; i++) {" +
            "  var el=all[i]; var tc=(el.textContent||'').trim();" +
            "  if(tc==='Выбрать' || tc==='без пластикового носителя' || tc==='Виртуальная') {" +
            "    results.push('EXACT: tag='+el.tagName+' class='+el.className.substring(0,60)+' parent='+el.parentElement?.tagName+'.'+el.parentElement?.className.substring(0,40));" +
            "  }" +
            "}" +
            "return results.join('\\n')||'NOTHING';"
        );
        System.out.println("\n=== Step 3 Выбрать elements ===\n" + step3Vybrat);

        // Try to find and click virtual card
        List<WebElement> vybratyBtns3 = driver.findElements(By.xpath("//*[normalize-space(text())='Выбрать']"));
        System.out.println("All 'Выбрать' elements in step 3: " + vybratyBtns3.size());
        for (WebElement btn : vybratyBtns3) {
            System.out.println("  tag=" + btn.getTagName() + " class=" + btn.getAttribute("class"));
        }

        // Find "без пластикового носителя" text element and navigate to its "Выбрать" button
        // Try via JS: find all elements with "без пластикового носителя", get their ancestor with role=button, find Выбрать button
        Boolean clicked = (Boolean) js.executeScript(
            "var lb=document.getElementById('LightBox-mount-node');" +
            "if(!lb) return false;" +
            "var all=lb.querySelectorAll('*');" +
            "for(var i=0; i<all.length; i++) {" +
            "  var tc=(all[i].textContent||'').trim();" +
            "  if(tc.includes('без пластикового носителя') && all[i].children.length===0) {" +
            "    var ancestor=all[i].closest('[role=\"button\"]') || all[i].parentElement;" +
            "    var buttons=ancestor?ancestor.querySelectorAll('button'):null;" +
            "    if(buttons) {" +
            "      for(var j=0; j<buttons.length; j++) {" +
            "        if((buttons[j].textContent||'').trim()==='Выбрать') { buttons[j].click(); return true; }" +
            "      }" +
            "    }" +
            "  }" +
            "}" +
            "return false;"
        );
        System.out.println("Clicked virtual card via JS: " + clicked);

        if (!Boolean.TRUE.equals(clicked)) {
            System.out.println("JS click failed, trying XPath alternatives...");
            // Try different XPath patterns
            String[] xpaths = {
                "//*[contains(.,'без пластикового носителя')]/following-sibling::button[normalize-space(.)='Выбрать']",
                "//div[@role='button'][.//*[contains(.,'без пластикового носителя')]]//button[normalize-space(.)='Выбрать']",
                "(//button[.//span[.='Выбрать']])[2]"
            };
            for (String xpath : xpaths) {
                List<WebElement> els = driver.findElements(By.xpath(xpath));
                System.out.println("XPath '" + xpath.substring(0, Math.min(60, xpath.length())) + "' found: " + els.size());
                if (!els.isEmpty()) {
                    js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", els.get(0));
                    System.out.println("Clicked via: " + xpath);
                    break;
                }
            }
        }
        Thread.sleep(1000);
        js.executeScript("arguments[0].click();",
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space(.)='Далее']"))));
        System.out.println("Step 3 done.");

        // === STEP 4: Sign and issue ===
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
            Boolean.FALSE.equals(((JavascriptExecutor) d).executeScript(
                "var lb=document.getElementById('LightBox-mount-node'); return lb?!!lb.querySelector('[class*=\"skeleton\"]'):true;"
            ))
        );
        System.out.println("Step 4 loaded.");

        String body = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nBODY TAIL:\n" + body.substring(Math.max(0, body.length() - 4000)));

        // LightBox HTML step 4
        String lbHtml = (String) js.executeScript(
            "var lb=document.getElementById('LightBox-mount-node');" +
            "return lb?lb.innerHTML:'NOT FOUND';"
        );
        System.out.println("\n=== LightBox HTML step 4 ===\n" + lbHtml);
    }

    @Test
    void step18_clickNaSvoeName_inspectStep3() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Navigation to lightbox (same as before)
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> d.getCurrentUrl().contains("#/corporate-cards"));
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")));
        WebElement newCardEl = driver.findElement(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']"));
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", newCardEl);
        WebElement personalCardEl = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='Персональная карта' or normalize-space(.)='Персональная карта']")));
        js.executeScript("arguments[0].click();", personalCardEl);
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> d.getCurrentUrl().contains("lightbox"));

        // Step 1: wait for skeleton, click Выбрать, click Далее
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
            Boolean.FALSE.equals(((JavascriptExecutor) d).executeScript(
                "var lb = document.getElementById('LightBox-mount-node'); if(!lb) return true; return !!lb.querySelector('[class*=\"skeleton\"]');"
            ))
        );
        WebElement vybratyBtn = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.elementToBeClickable(By.xpath(
                "(//h3[contains(.,'Карта Мир') and not(contains(.,'Supreme')) and not(contains(.,'Кредитная'))]" +
                "/ancestor::div[@role='button']//button[.//span[.='Выбрать']])[1]"
            )));
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", vybratyBtn);
        js.executeScript("arguments[0].click();",
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space(.)='Далее']"))));
        System.out.println("Step 1 done, clicked Далее.");

        // Step 2: wait for skeleton, print HTML body section, then click "На своё имя" + Далее
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
            Boolean.FALSE.equals(((JavascriptExecutor) d).executeScript(
                "var lb = document.getElementById('LightBox-mount-node'); if(!lb) return true; return !!lb.querySelector('[class*=\"skeleton\"]');"
            ))
        );
        System.out.println("Step 2 loaded.");

        // Print step 2 lightbox body section HTML
        String lbBodyHtml = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "if(!lb) return 'NOT FOUND';" +
            "var body = lb.querySelector('[class*=\"body__\"]');" +
            "return body ? body.innerHTML.substring(0, 8000) : lb.innerHTML.substring(3000, 11000);"
        );
        System.out.println("\n=== Step 2 body HTML ===\n" + lbBodyHtml);

        // Try to click "На своё имя" - find the clickable parent
        By nasvoeimyaXpath = By.xpath("//*[normalize-space(text())='На своё имя' or normalize-space(text())='На свое имя']");
        List<WebElement> options = driver.findElements(nasvoeimyaXpath);
        System.out.println("\nFound 'На своё имя' elements: " + options.size());
        for (WebElement opt : options) {
            System.out.println("  tag=" + opt.getTagName() + " class=" + opt.getAttribute("class") + " visible=" + opt.isDisplayed());
        }

        if (!options.isEmpty()) {
            WebElement spanEl = options.get(0);
            // Try clicking the span itself and if that fails, click its parent
            try {
                js.executeScript("arguments[0].closest('[role=\"option\"],[role=\"radio\"],[role=\"button\"],[class*=\"tab\"],[class*=\"option\"],[class*=\"radio\"],[class*=\"tile\"]') ?.click() || arguments[0].parentElement?.click();", spanEl);
                System.out.println("Clicked parent of 'На своё имя'");
            } catch (Exception e) {
                System.out.println("Parent click failed, trying direct: " + e.getMessage());
                js.executeScript("arguments[0].click();", spanEl);
            }
        }
        Thread.sleep(1000);

        // Click Далее
        WebElement daleeBtn = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space(.)='Далее']")));
        js.executeScript("arguments[0].click();", daleeBtn);
        System.out.println("Clicked Далее (step 2 → step 3).");

        // Wait for step 3 to load
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
            Boolean.FALSE.equals(((JavascriptExecutor) d).executeScript(
                "var lb = document.getElementById('LightBox-mount-node'); if(!lb) return true; return !!lb.querySelector('[class*=\"skeleton\"]');"
            ))
        );
        System.out.println("Step 3 loaded.");

        String body = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nBODY TAIL:\n" + body.substring(Math.max(0, body.length() - 4000)));

        String lbHtml3 = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "return lb ? lb.innerHTML : 'NOT FOUND';"
        );
        System.out.println("\n=== LightBox HTML step 3 ===\n" + lbHtml3);
    }

    @Test
    void step17_inspectStep2Content() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Full navigation to lightbox
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> d.getCurrentUrl().contains("#/corporate-cards"));
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")));
        WebElement newCardEl = driver.findElement(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']"));
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", newCardEl);
        WebElement personalCardEl = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='Персональная карта' or normalize-space(.)='Персональная карта']")));
        js.executeScript("arguments[0].click();", personalCardEl);
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> d.getCurrentUrl().contains("lightbox"));

        // Wait for step 1 skeleton to disappear
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
            Boolean.FALSE.equals(((JavascriptExecutor) d).executeScript(
                "var lb = document.getElementById('LightBox-mount-node');" +
                "if(!lb) return true;" +
                "return !!lb.querySelector('[class*=\"skeleton\"]');"
            ))
        );

        // Click "Выбрать" for standard "СберБизнес Карта Мир"
        WebElement vybratyBtn = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.elementToBeClickable(By.xpath(
                "(//h3[contains(.,'Карта Мир') and not(contains(.,'Supreme')) and not(contains(.,'Кредитная'))]" +
                "/ancestor::div[@role='button']//button[.//span[.='Выбрать']])[1]"
            )));
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", vybratyBtn);

        // Click "Далее"
        WebElement daleeBtn = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space(.)='Далее']")));
        js.executeScript("arguments[0].click();", daleeBtn);
        System.out.println("Clicked Далее. Waiting for step 2 to load...");

        // Wait for step 2 skeleton to disappear
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
            Boolean.FALSE.equals(((JavascriptExecutor) d).executeScript(
                "var lb = document.getElementById('LightBox-mount-node');" +
                "if(!lb) return true;" +
                "return !!lb.querySelector('[class*=\"skeleton\"]');"
            ))
        );
        System.out.println("Step 2 loaded.");

        // Print full lightbox HTML
        String lbHtml = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "return lb ? lb.innerHTML : 'NOT FOUND';"
        );
        System.out.println("\n=== LightBox HTML step 2 (full, " + (lbHtml != null ? lbHtml.length() : 0) + " chars) ===\n" + lbHtml);

        // Search for step 2 options
        String kwSearch = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "if(!lb) return 'LB NOT FOUND';" +
            "var all = lb.querySelectorAll('*');" +
            "var results = [];" +
            "var keywords = ['На свое имя', 'На своё имя', 'Другой сотрудник', 'Сотрудник', 'держатель', 'Вы', 'Карта'];" +
            "for(var i=0; i<all.length; i++) {" +
            "  var el = all[i]; var tc = (el.textContent||'').trim();" +
            "  if(el.children.length === 0 && tc.length > 0 && tc.length < 100) {" +
            "    keywords.forEach(kw => { if(tc.includes(kw)) results.push(el.tagName + ' class=' + el.className.substring(0,50) + ' | ' + tc); });" +
            "  }" +
            "}" +
            "return results.slice(0,30).join('\\n') || 'NOTHING';"
        );
        System.out.println("\n=== Step 2 keywords ===\n" + kwSearch);

        String body = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nBODY (last 3000):\n" + body.substring(Math.max(0, body.length() - 3000)));
    }

    @Test
    void step16_clickDalee_inspectStep2() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Navigate to lightbox
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> d.getCurrentUrl().contains("#/corporate-cards"));
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")));
        WebElement newCardEl = driver.findElement(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']"));
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", newCardEl);
        WebElement personalCardEl = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='Персональная карта' or normalize-space(.)='Персональная карта']")));
        js.executeScript("arguments[0].click();", personalCardEl);
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> d.getCurrentUrl().contains("lightbox"));

        // Wait for skeleton to disappear
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
            Boolean.FALSE.equals(((JavascriptExecutor) d).executeScript(
                "var lb = document.getElementById('LightBox-mount-node');" +
                "if(!lb) return true;" +
                "return !!lb.querySelector('[class*=\"skeleton\"]');"
            ))
        );

        // Click "Выбрать" for standard "СберБизнес Карта Мир"
        By vybratyForStandardCard = By.xpath(
            "(//h3[contains(.,'Карта Мир') and not(contains(.,'Supreme')) and not(contains(.,'Кредитная'))]" +
            "/ancestor::div[@role='button']//button[.//span[.='Выбрать']])[1]"
        );
        WebElement vybratyBtn = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.elementToBeClickable(vybratyForStandardCard));
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", vybratyBtn);

        // Click "Далее" to advance to step 2
        By dalee = By.xpath("//button[normalize-space(.)='Далее']");
        WebElement daleeBtn = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.elementToBeClickable(dalee));
        js.executeScript("arguments[0].click();", daleeBtn);
        System.out.println("Clicked Далее. Waiting for step 2...");
        Thread.sleep(3000);

        System.out.println("URL: " + driver.getCurrentUrl());
        String body = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nBODY TAIL (5000):\n" + body.substring(Math.max(0, body.length() - 5000)));

        // LightBox full innerHTML
        String lbHtml = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "return lb ? lb.innerHTML : 'NOT FOUND';"
        );
        System.out.println("\n=== LightBox HTML step 2 FULL ===\n" + lbHtml);
    }

    @Test
    void step15_clickVybratAndInspectStep2() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Navigate to lightbox (same nav path as before)
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> d.getCurrentUrl().contains("#/corporate-cards"));
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")));
        WebElement newCardEl = driver.findElement(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']"));
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", newCardEl);
        WebElement personalCardEl = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='Персональная карта' or normalize-space(.)='Персональная карта']")));
        js.executeScript("arguments[0].click();", personalCardEl);
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> d.getCurrentUrl().contains("lightbox"));

        // Wait for skeleton to disappear
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
            Boolean.FALSE.equals(((JavascriptExecutor) d).executeScript(
                "var lb = document.getElementById('LightBox-mount-node');" +
                "if(!lb) return true;" +
                "return !!lb.querySelector('[class*=\"skeleton\"]');"
            ))
        );
        System.out.println("Skeleton gone. Clicking Выбрать for СберБизнес Карта Мир...");

        // Click "Выбрать" for standard "СберБизнес Карта Мир" (not Supreme, not Credit)
        By vybratyForStandardCard = By.xpath(
            "(//h3[contains(.,'Карта Мир') and not(contains(.,'Supreme')) and not(contains(.,'Кредитная'))]" +
            "/ancestor::div[@role='button']//button[.//span[.='Выбрать']])[1]"
        );
        WebElement vybratyBtn = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.elementToBeClickable(vybratyForStandardCard));
        js.executeScript("arguments[0].scrollIntoView(true);", vybratyBtn);
        js.executeScript("arguments[0].click();", vybratyBtn);

        System.out.println("Clicked Выбрать. Waiting for step 2...");
        Thread.sleep(3000);

        System.out.println("URL: " + driver.getCurrentUrl());

        // Print full body text to see step 2 content
        String body = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nFULL BODY (" + body.length() + "):\n" + body.substring(Math.max(0, body.length() - 5000)));

        // LightBox innerHTML after click
        String lbHtml = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "return lb ? lb.innerHTML.substring(0, 10000) : 'NOT FOUND';"
        );
        System.out.println("\n=== LightBox HTML step 2 ===\n" + lbHtml);

        // Search for step 2 keywords
        String kwSearch = (String) js.executeScript(
            "var keywords = ['На свое имя', 'На своё имя', 'Держатель', 'держатель', 'Имя', 'имя', 'Сотрудник', 'Заполнение'];" +
            "var results = [];" +
            "keywords.forEach(kw => {" +
            "  document.querySelectorAll('*').forEach(el => {" +
            "    var tc = (el.textContent||'').trim();" +
            "    if(el.children.length === 0 && tc.includes(kw) && tc.length < 100) {" +
            "      results.push('[' + kw + '] ' + el.tagName + ' class=' + el.className.substring(0,50) + ' | ' + tc.substring(0,80));" +
            "    }" +
            "  });" +
            "});" +
            "return results.length ? results.slice(0,20).join('\\n') : 'NOTHING';"
        );
        System.out.println("\n=== Keywords step 2 ===\n" + kwSearch);
    }

    @Test
    void step14_waitForSkeletonAndClickVybrat() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Navigate to lightbox
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> d.getCurrentUrl().contains("#/corporate-cards"));
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")));

        WebElement newCardEl = driver.findElement(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']"));
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", newCardEl);
        WebElement personalCardEl = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='Персональная карта' or normalize-space(.)='Персональная карта']")));
        js.executeScript("arguments[0].click();", personalCardEl);
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> d.getCurrentUrl().contains("lightbox"));

        // Wait for skeleton to disappear (up to 30 seconds)
        System.out.println("Waiting for skeleton to disappear...");
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
            Boolean.FALSE.equals(((JavascriptExecutor) d).executeScript(
                "var lb = document.getElementById('LightBox-mount-node');" +
                "if(!lb) return true;" +
                "return !!lb.querySelector('[class*=\"skeleton\"]');"
            ))
        );
        System.out.println("Skeleton gone! Time to find Выбрать buttons.");

        // Print innerHTML after skeleton gone
        String lbHtml = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "return lb ? lb.innerHTML.substring(0, 10000) : 'NOT FOUND';"
        );
        System.out.println("\n=== LightBox innerHTML after skeleton ===\n" + lbHtml);

        // Find all elements with text "Выбрать"
        String vybratySearch = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "if(!lb) return 'LB NOT FOUND';" +
            "var all = lb.querySelectorAll('*');" +
            "var results = [];" +
            "for(var i=0; i<all.length; i++) {" +
            "  var el = all[i];" +
            "  var tc = (el.textContent||'').trim();" +
            "  if(tc === 'Выбрать') {" +
            "    results.push('EXACT: tag=' + el.tagName + ' class=' + el.className.substring(0,80) + ' role=' + el.getAttribute('role'));" +
            "  }" +
            "}" +
            "return results.length ? results.join('\\n') : 'NOTHING';"
        );
        System.out.println("\n=== Выбрать elements after skeleton ===\n" + vybratySearch);

        // Try Selenium XPath
        List<WebElement> vybratyBtns = driver.findElements(By.xpath("//*[normalize-space(text())='Выбрать']"));
        System.out.println("\nSelenium XPath '//*[normalize-space(text())=Выбрать]' count: " + vybratyBtns.size());
        for (WebElement btn : vybratyBtns) {
            System.out.println("  tag=" + btn.getTagName() + " class=" + btn.getAttribute("class") + " visible=" + btn.isDisplayed());
        }

        // Full body text tail
        String body = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nBODY TAIL:\n" + body.substring(Math.max(0, body.length() - 3000)));
    }

    @Test
    void step13_findVybratyElement() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Navigate to lightbox (same as step12)
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> d.getCurrentUrl().contains("#/corporate-cards"));
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")));

        WebElement newCardEl = driver.findElement(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']"));
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", newCardEl);
        WebElement personalCardEl = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='Персональная карта' or normalize-space(.)='Персональная карта']")));
        js.executeScript("arguments[0].click();", personalCardEl);
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> d.getCurrentUrl().contains("lightbox"));
        Thread.sleep(4000);

        // 1. Check iframes inside LightBox
        String iframeCheck = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "if(!lb) return 'LB NOT FOUND';" +
            "var iframes = lb.querySelectorAll('iframe');" +
            "return 'LB found, iframes=' + iframes.length + ', innerHTML.len=' + lb.innerHTML.length;"
        );
        System.out.println("LB check: " + iframeCheck);

        // 2. Print FULL LightBox innerHTML
        String fullLbHtml = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "if(!lb) return 'NOT FOUND';" +
            "return lb.innerHTML;"
        );
        System.out.println("\n=== FULL LightBox innerHTML (" + (fullLbHtml != null ? fullLbHtml.length() : 0) + " chars) ===\n" + fullLbHtml);

        // 3. Search by textContent (not innerText) for "Выбрать"
        String textContentSearch = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "if(!lb) return 'LB NOT FOUND';" +
            "var all = lb.querySelectorAll('*');" +
            "var results = [];" +
            "for(var i=0; i<all.length; i++) {" +
            "  var el = all[i];" +
            "  var tc = (el.textContent||'').trim();" +
            "  if(tc === 'Выбрать') {" +
            "    results.push('EXACT: tag=' + el.tagName + ' class=' + el.className.substring(0,60) + ' role=' + el.getAttribute('role'));" +
            "  } else if(tc.includes('Выбрать') && el.children.length === 0) {" +
            "    results.push('LEAF: tag=' + el.tagName + ' class=' + el.className.substring(0,60) + ' tc=' + tc.substring(0,80));" +
            "  }" +
            "}" +
            "return results.length ? results.join('\\n') : 'NOTHING with textContent';"
        );
        System.out.println("\n=== textContent search for Выбрать ===\n" + textContentSearch);

        // 4. Check shadow roots at any level inside LightBox
        String shadowCheck = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "if(!lb) return 'LB NOT FOUND';" +
            "var all = lb.querySelectorAll('*');" +
            "var shadows = [];" +
            "for(var i=0; i<all.length; i++) {" +
            "  if(all[i].shadowRoot) shadows.push(all[i].tagName + '.' + all[i].className.substring(0,40));" +
            "}" +
            "return 'Shadow roots: ' + shadows.length + ' | ' + shadows.join(', ');"
        );
        System.out.println("\n" + shadowCheck);

        // 5. Count ALL elements in LightBox by tag
        String tagCounts = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "if(!lb) return 'LB NOT FOUND';" +
            "var all = lb.querySelectorAll('*');" +
            "var counts = {};" +
            "for(var i=0; i<all.length; i++) { var t = all[i].tagName; counts[t] = (counts[t]||0)+1; }" +
            "return JSON.stringify(counts);"
        );
        System.out.println("\nLightBox element tag counts: " + tagCounts);

        // 6. Print all DIV/SPAN/A elements with onClick or role=button
        String clickables = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "if(!lb) return 'LB NOT FOUND';" +
            "var all = lb.querySelectorAll('div[role=\"button\"], span[role=\"button\"], a, [onclick], [class*=\"btn\"], [class*=\"button\"]');" +
            "var results = [];" +
            "for(var i=0; i<all.length; i++) {" +
            "  var el = all[i];" +
            "  var tc = (el.textContent||'').trim().substring(0,60);" +
            "  if(tc) results.push(el.tagName + '[' + (el.getAttribute('role')||'') + '] class=' + el.className.substring(0,50) + ' | ' + tc);" +
            "}" +
            "return results.slice(0,30).join('\\n') || 'NONE';"
        );
        System.out.println("\n=== Clickable elements in LightBox ===\n" + clickables);
    }

    @Test
    void step12_inspectAfterCardTypeSelect() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Меню → Бизнес-карты → "Новая карта" → "Персональная карта"
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> d.getCurrentUrl().contains("#/corporate-cards"));
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")));

        WebElement newCardEl = driver.findElement(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']"));
        js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", newCardEl);
        WebElement personalCardEl = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='Персональная карта' or normalize-space(.)='Персональная карта']")));
        js.executeScript("arguments[0].click();", personalCardEl);
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> d.getCurrentUrl().contains("lightbox"));
        Thread.sleep(3000);

        // innerHTML LightBox-mount-node
        String lbHtml = (String) js.executeScript(
            "var lb = document.getElementById('LightBox-mount-node');" +
            "if(!lb) return 'NOT FOUND';" +
            "return lb.innerHTML.substring(0, 5000);"
        );
        System.out.println("LightBox-mount-node innerHTML:\n" + lbHtml);

        // Ищем "Выбрать" в ПОЛНОМ документе через tree walker
        String treeSearch = (String) js.executeScript(
            "var results = [];" +
            "var walker = document.createTreeWalker(document.body, NodeFilter.SHOW_ELEMENT);" +
            "var node;" +
            "while(node = walker.nextNode()) {" +
            "  var t = node.tagName + ': ' + (node.innerText||'').trim();" +
            "  if(t.includes('Выбрать')) results.push(t.substring(0,100) + ' | class=' + (node.className||'').substring(0,40));" +
            "}" +
            "return results.slice(0,20).join('\\n');"
        );
        System.out.println("\nTree walk 'Выбрать':\n" + treeSearch);

        Thread.sleep(3000);

        System.out.println("URL: " + driver.getCurrentUrl());

        String fullBody = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nBODY TAIL:\n" + fullBody.substring(Math.max(0, fullBody.length() - 3000)));
    }

    @Test
    void step11_inspectLightboxContent() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Меню → Бизнес-карты
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> d.getCurrentUrl().contains("#/corporate-cards"));
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")));

        // Кликаем "Новая карта"
        WebElement newCardEl = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")
            ));
        js.executeScript("arguments[0].scrollIntoView(true);", newCardEl);
        js.executeScript("arguments[0].click();", newCardEl);

        // Ждём появления "Персональная карта" и кликаем
        WebElement personalCardEl = new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='Персональная карта' or normalize-space(.)='Персональная карта']")
            ));
        js.executeScript("arguments[0].scrollIntoView(true);", personalCardEl);
        js.executeScript("arguments[0].click();", personalCardEl);

        // Ждём лайтбокса и его содержимого
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> d.getCurrentUrl().contains("lightbox"));
        Thread.sleep(5000);

        System.out.println("URL: " + driver.getCurrentUrl());

        // Ищем ключевые слова в лайтбоксе
        String searches = (String) js.executeScript(
            "var keywords = ['На свое имя', 'На своё имя', 'без пластика', 'Пластик', 'виртуальная', 'Виртуальная', 'носитель', 'Носитель', 'Тип', 'тип'];" +
            "var results = [];" +
            "keywords.forEach(kw => {" +
            "  document.querySelectorAll('*').forEach(el => {" +
            "    var t = (el.innerText || el.textContent || '').trim();" +
            "    if(el.children.length === 0 && t.includes(kw)) {" +
            "      results.push('[' + kw + '] ' + el.tagName + ' class=' + el.className.substring(0,60) + ' | ' + t.substring(0,60));" +
            "    }" +
            "  });" +
            "});" +
            "return results.length ? results.join('\\n') : 'NOTHING';"
        );
        System.out.println("\n=== Keywords in lightbox ===\n" + searches);

        // Полный body text
        String fullBody = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nFULL BODY (" + fullBody.length() + "):\n" + fullBody.substring(Math.max(0, fullBody.length() - 2000)));

        // innerHTML лайтбокса
        String lightboxHtml = (String) js.executeScript(
            "var lb = document.querySelector('[class*=\"lightbox\"], [class*=\"overlay\"], [class*=\"modal\"], [role=\"dialog\"]');" +
            "return lb ? lb.innerHTML.substring(0, 5000) : 'NOT FOUND';"
        );
        System.out.println("\n=== Lightbox HTML ===\n" + lightboxHtml);
    }

    @Test
    void step10_inspectLightbox() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Меню → Бизнес-карты
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(30))
            .until(d -> d.getCurrentUrl().contains("#/corporate-cards"));
        new WebDriverWait(driver, Duration.ofSeconds(30))
            .until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")
            ));

        // Новая карта → Персональная карта
        driver.findElement(By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")).click();
        Thread.sleep(1000);
        driver.findElement(By.xpath("//*[contains(text(),'Персональная карта')]")).click();

        // Ждём открытия лайтбокса
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(d -> d.getCurrentUrl().contains("lightbox"));
        Thread.sleep(2000);

        System.out.println("URL: " + driver.getCurrentUrl());

        // Полный body text
        String fullBody = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nFULL BODY (" + fullBody.length() + " chars):");
        // Выводим хвост (там должен быть лайтбокс)
        System.out.println(fullBody.substring(Math.max(0, fullBody.length() - 3000)));

        // data-test-id нового контента
        String testIds = (String) js.executeScript(
            "return Array.from(document.querySelectorAll('[data-test-id]'))" +
            ".filter(el => !el.closest('[data-test-id=\"MainMenu\"]'))" +
            ".filter(el => !el.closest('[data-test-id=\"RemainsWidget\"]'))" +
            ".map(el => el.getAttribute('data-test-id') + ' | ' + (el.innerText||'').substring(0,80))" +
            ".join('\\n');"
        );
        System.out.println("\n=== data-test-id (excl. menu & header) ===\n" + testIds);
    }

    @Test
    void step9_inspectAfterPersonalCardClick() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Открываем меню → Бизнес-карты
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(30))
            .until(d -> d.getCurrentUrl().contains("#/corporate-cards"));
        new WebDriverWait(driver, Duration.ofSeconds(30))
            .until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")
            ));

        // Кликаем "Новая карта"
        driver.findElement(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")
        ).click();
        Thread.sleep(1500);

        // Кликаем "Персональная карта"
        driver.findElement(By.xpath("//*[contains(text(),'Персональная карта')]")).click();
        Thread.sleep(3000);

        System.out.println("URL after 'Персональная карта': " + driver.getCurrentUrl());

        String fullBody = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nBODY TEXT:\n" + fullBody.substring(0, Math.min(5000, fullBody.length())));

        String testIds = (String) js.executeScript(
            "return Array.from(document.querySelectorAll('[data-test-id]'))" +
            ".map(el => el.getAttribute('data-test-id') + ' | ' + (el.innerText||'').substring(0,80))" +
            ".join('\\n');"
        );
        System.out.println("\n=== data-test-id ===\n" + testIds);
    }

    @Test
    void step8_inspectAfterNewCardClick() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Открываем меню
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));

        // Кликаем "Бизнес-карты"
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();

        // Ждём загрузки corporate-cards страницы (URL + кнопка "Новая карта")
        new WebDriverWait(driver, Duration.ofSeconds(30))
            .until(d -> d.getCurrentUrl().contains("#/corporate-cards"));
        new WebDriverWait(driver, Duration.ofSeconds(30))
            .until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")
            ));

        System.out.println("Business cards page loaded. URL: " + driver.getCurrentUrl());

        // Кликаем "Новая карта"
        driver.findElement(
            By.xpath("//button[contains(.,'Новая карта')] | //*[normalize-space(text())='Новая карта']")
        ).click();
        Thread.sleep(3000);

        System.out.println("After 'Новая карта' click. URL: " + driver.getCurrentUrl());

        String fullBody = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nBODY TEXT:\n" + fullBody.substring(0, Math.min(5000, fullBody.length())));

        String testIds = (String) js.executeScript(
            "return Array.from(document.querySelectorAll('[data-test-id]'))" +
            ".map(el => el.getAttribute('data-test-id') + ' | ' + (el.innerText||'').substring(0,60))" +
            ".join('\\n');"
        );
        System.out.println("\n=== data-test-id ===\n" + testIds);
    }

    @Test
    void step7_longWaitCorporateCards() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Ждём hamburger и кликаем — открываем меню
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(d -> d.getCurrentUrl().contains("corporate-cards"));

        // Ждём 15 секунд загрузки micro-frontend
        Thread.sleep(15000);

        System.out.println("URL: " + driver.getCurrentUrl());

        // Ищем любые элементы с нужными текстами
        String searches = (String) js.executeScript(
            "var keywords = ['Новая карта', 'бизнес-карт', 'Нет карт', 'Список', 'выпуск', 'Персональная'];" +
            "var results = [];" +
            "keywords.forEach(kw => {" +
            "  document.querySelectorAll('*').forEach(el => {" +
            "    var t = (el.innerText || el.textContent || '').trim();" +
            "    if(el.children.length === 0 && t.includes(kw)) {" +
            "      results.push('[' + kw + '] ' + el.tagName + ' class=' + el.className.substring(0,60) + ' text=' + t.substring(0,60));" +
            "    }" +
            "  });" +
            "});" +
            "return results.length ? results.join('\\n') : 'NOTHING FOUND';"
        );
        System.out.println("\n=== Keyword search ===\n" + searches);

        // Полный body text (20000 chars)
        String fullBody = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nFULL BODY (" + fullBody.length() + " chars):\n" + fullBody.substring(0, Math.min(15000, fullBody.length())));
    }

    @Test
    void step6_deepInspectCorporateCards() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Открываем меню и кликаем "Бизнес-карты"
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(d -> d.getCurrentUrl().contains("corporate-cards"));

        // Ждём загрузки модуля — micro-frontend может грузиться долго
        Thread.sleep(8000);

        // Ищем "Новая карта" или "карт" везде в DOM через JS (включая скрытые элементы)
        String newCardSearch = (String) js.executeScript(
            "var results = [];" +
            "document.querySelectorAll('*').forEach(el => {" +
            "  var t = el.innerText || el.textContent || '';" +
            "  if(el.children.length === 0 && t.includes('Новая карта')) {" +
            "    results.push(el.tagName + ' class=' + el.className.substring(0,80) + ' | text=' + t.substring(0,80));" +
            "  }" +
            "});" +
            "return results.length ? results.join('\\n') : 'NOT FOUND';"
        );
        System.out.println("\n=== 'Новая карта' in DOM ===\n" + newCardSearch);

        // Ищем контейнер корпоративных карт
        String contentArea = (String) js.executeScript(
            "var el = document.querySelector('[class*=\"corporate\"], [class*=\"card\"], [data-fpi-name]');" +
            "return el ? el.outerHTML.substring(0, 3000) : 'NOT FOUND';"
        );
        System.out.println("\n=== Content area ===\n" + contentArea);

        // innerHTML области контента (после хедера)
        String mainContent = (String) js.executeScript(
            "var host = document.getElementById('sbbol-react-ui-host');" +
            "var html = host ? host.innerHTML : '';" +
            "return html.substring(10000, 25000);"
        );
        System.out.println("\nREACT ROOT innerHTML [10000-25000]:\n" + mainContent);
    }

    @Test
    void step5_inspectNewCardButton() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Открываем боковое меню
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));

        // Кликаем "Бизнес-карты"
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(d -> d.getCurrentUrl().contains("corporate-cards"));

        // Закрываем меню через Escape
        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        Thread.sleep(1500);

        System.out.println("URL: " + driver.getCurrentUrl());

        String fullBody = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nBODY TEXT:\n" + fullBody.substring(0, Math.min(5000, fullBody.length())));

        // Все data-test-id
        String testIds = (String) js.executeScript(
            "return Array.from(document.querySelectorAll('[data-test-id]'))" +
            ".map(el => el.getAttribute('data-test-id') + ' | ' + (el.innerText||'').substring(0,60))" +
            ".join('\\n');"
        );
        System.out.println("\n=== data-test-id ===\n" + testIds);
    }

    @Test
    void step4_inspectBusinessCardsPage() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Ждём hamburger и открываем меню
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));

        // Кликаем "Бизнес-карты"
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();

        // Ждём смены URL на /corporate-cards
        new WebDriverWait(driver, Duration.ofSeconds(15))
            .until(d -> d.getCurrentUrl().contains("corporate-cards"));

        // Закрываем меню повторным кликом по hamburger
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");
        Thread.sleep(2000);

        System.out.println("URL after business cards: " + driver.getCurrentUrl());

        // Все data-test-id на странице бизнес-карт
        String testIds = (String) js.executeScript(
            "return Array.from(document.querySelectorAll('[data-test-id]'))" +
            ".map(el => el.getAttribute('data-test-id') + ' | tag=' + el.tagName + ' | text=' + (el.innerText||'').substring(0,80))" +
            ".join('\\n');"
        );
        System.out.println("\n=== data-test-id on business cards page ===\n" + testIds);

        String fullBody = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nBODY TEXT:\n" + fullBody.substring(0, Math.min(5000, fullBody.length())));
    }

    @Test
    void step3_inspectAfterBusinessCardsClick() throws Exception {
        login();

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Ждём hamburger и кликаем
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
            Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !!document.querySelector('[data-test-id=\"togglePrimaryMenu\"]');"
            ))
        );
        js.executeScript("document.querySelector('[data-test-id=\"togglePrimaryMenu\"]').click();");

        // Ждём появления MainMenu
        new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='MainMenu']")));

        // Кликаем "Бизнес-карты"
        driver.findElement(By.xpath("//button[normalize-space(.)='Бизнес-карты']")).click();
        Thread.sleep(3000);

        printAllClickable("AFTER BUSINESS CARDS CLICK");

        String fullBody = driver.findElement(By.tagName("body")).getText();
        System.out.println("\nFULL BODY TEXT:\n" + fullBody.substring(0, Math.min(5000, fullBody.length())));

        // Все data-test-id
        String testIds = (String) js.executeScript(
            "return Array.from(document.querySelectorAll('[data-test-id]'))" +
            ".map(el => el.getAttribute('data-test-id') + ' | tag=' + el.tagName + ' | text=' + el.innerText?.substring(0,50))" +
            ".join('\\n');"
        );
        System.out.println("\n=== data-test-id after business cards click ===\n" + testIds);
    }

    @Test
    void step1_inspectMainPage() throws Exception {
        login();
        Thread.sleep(3000);

        // Проверяем iframes
        List<WebElement> iframes = driver.findElements(By.tagName("iframe"));
        System.out.println("IFRAMES count: " + iframes.size());
        for (WebElement iframe : iframes) {
            System.out.printf("iframe id='%s' name='%s' src='%s' class='%s'%n",
                    iframe.getAttribute("id"), iframe.getAttribute("name"),
                    iframe.getAttribute("src"), iframe.getAttribute("class"));
        }

        // Ждём дольше — возможно страница ещё грузится
        Thread.sleep(5000);

        // innerHTML корневого div
        String innerHTML = (String) ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("return document.getElementById('sbbol-react-ui-host').innerHTML");
        System.out.println("\nREACT ROOT innerHTML (5000 chars):");
        if (innerHTML != null) System.out.println(innerHTML.substring(0, Math.min(5000, innerHTML.length())));
        else System.out.println("NULL - root not found");

        printAllClickable("MAIN PAGE AFTER LOGIN");
    }
}
