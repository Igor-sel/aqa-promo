package org.aqa.promo;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.aqa.promo.config.ConfigProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.openqa.selenium.chrome.ChromeOptions;

public abstract class BaseUiTest extends BaseApiTest {

    @BeforeAll
    static void setUpUi() {
        ConfigProvider config = ConfigProvider.getInstance();
        Configuration.baseUrl = config.getUiBaseUrl();
        Configuration.browser = config.getBrowser();
        Configuration.browserSize = config.getBrowserSize();
        Configuration.timeout = config.getTimeout();
        Configuration.pageLoadStrategy = "eager";
        Configuration.headless = config.isHeadless();

        SelenideLogger.addListener("AllureSelenide", new AllureSelenide()
                .screenshots(true)
                .savePageSource(true));
    }

    @AfterEach
    void tearDownUi() {
        Selenide.closeWebDriver();
    }
}
