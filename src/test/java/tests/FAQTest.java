package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class FAQTest {
    private WebDriver driver;
    private final String BASE_URL = "https://qa-scooter.education-services.ru/";

    @BeforeEach
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(4));
        driver.manage().window().maximize();
        driver.get(BASE_URL);
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    private void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @ParameterizedTest(name = "Вопрос {0} → проверка ответа")
    @CsvSource({
            "0, Сутки — 400 рублей",
            "1, один заказ — один самокат",
            "2, Отсчёт времени аренды начинается с момента",
            "3, начиная с завтрашнего дня",
            "4, позвонить в поддержку",
            "5, полной зарядкой",
            "6, пока самокат не привезли",
            "7, обязательно"
    })
    public void faqItemOpensCorrectAnswer(int index, String expectedSubstring) {
        // Локатор кнопки вопроса. Если id начинаются с 1, используйте index+1. Если с 0 — index.
        // Попробуйте сначала index (без +1), если не работает — замените на index+1.
        By questionButtonLocator = By.xpath(String.format(".//div[@id='accordion__heading-%d']", index));
        WebElement questionButton = driver.findElement(questionButtonLocator);
        scrollToElement(questionButton);
        new WebDriverWait(driver, Duration.ofSeconds(3)).until(ExpectedConditions.elementToBeClickable(questionButton)).click();

        // Локатор панели ответа (аналогично)
        By answerPanelLocator = By.xpath(String.format(".//div[@id='accordion__panel-%d']", index));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
        wait.until(ExpectedConditions.visibilityOfElementLocated(answerPanelLocator));
        String actualText = driver.findElement(answerPanelLocator).getText();

        assertTrue(actualText.contains(expectedSubstring),
                String.format("Ответ на вопрос %d не содержит ожидаемый фрагмент '%s'. Получено: %s",
                        index + 1, expectedSubstring, actualText));
    }
}