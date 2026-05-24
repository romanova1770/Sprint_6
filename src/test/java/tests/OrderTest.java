package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderTest {
    private WebDriver driver;
    private final String BASE_URL = "https://qa-scooter.education-services.ru/";

    // Хром - для переключения браузеров скрыть открыть коммент
    @BeforeEach
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(4));
        driver.manage().window().maximize();
        driver.get(BASE_URL);
    }

    // Фаерфокс - для переключения браузеров скрыть открыть коммент
    /* @BeforeEach
    public void setUp() {
        WebDriverManager.firefoxdriver().setup();
        driver = new FirefoxDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(4));
        driver.manage().window().maximize();
        driver.get(BASE_URL);
    } */

    @AfterEach
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    private static Stream<Arguments> orderData() {
        return Stream.of(
                Arguments.of("Иван", "Петров", "ул. Ленина 1", "Сокольники", "89001234567",
                        "01.01.2025", "сутки", "black", "Позвонить за час"),
                Arguments.of("Мария", "Иванова", "пр. Мира 10", "Киевская", "89007654321",
                        "15.02.2025", "трое суток", "grey", "Домофон не работает")
        );
    }

    private void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @ParameterizedTest(name = "Заказ через верхнюю кнопку: {0} {1}")
    @MethodSource("orderData")
    public void orderViaTopButton(String name, String surname, String address, String metro,
                                  String phone, String date, String rentalPeriod, String color, String comment) {
        WebElement topButton = driver.findElement(By.xpath(".//button[@class='Button_Button__ra12g' and text()='Заказать']"));
        scrollToElement(topButton);
        topButton.click();
        fillOrderForm(name, surname, address, metro, phone, date, rentalPeriod, color, comment);
    }

    @ParameterizedTest(name = "Заказ через нижнюю кнопку: {0} {1}")
    @MethodSource("orderData")
    public void orderViaBottomButton(String name, String surname, String address, String metro,
                                     String phone, String date, String rentalPeriod, String color, String comment) {
        // ИСПРАВЛЕННЫЙ локатор - работает и в Chrome, и в Firefox
        WebElement bottomButton = driver.findElement(By.xpath(".//div[@class='Home_FinishButton__1_cWm']/button[text()='Заказать']"));
        scrollToElement(bottomButton);
        bottomButton.click();
        fillOrderForm(name, surname, address, metro, phone, date, rentalPeriod, color, comment);
    }

    private void fillOrderForm(String name, String surname, String address, String metro,
                               String phone, String date, String rentalPeriod, String color, String comment) {
        // Часть 1
        driver.findElement(By.xpath(".//input[@placeholder='* Имя']")).sendKeys(name);
        driver.findElement(By.xpath(".//input[@placeholder='* Фамилия']")).sendKeys(surname);
        driver.findElement(By.xpath(".//input[@placeholder='* Адрес: куда привезти заказ']")).sendKeys(address);
        driver.findElement(By.xpath(".//input[@placeholder='* Станция метро']")).sendKeys(metro);
        driver.findElement(By.xpath(".//input[@placeholder='* Станция метро']")).sendKeys(Keys.ARROW_DOWN, Keys.ENTER);
        driver.findElement(By.xpath(".//input[@placeholder='* Телефон: на него позвонит курьер']")).sendKeys(phone);
        driver.findElement(By.xpath(".//button[text()='Далее']")).click();

        // Часть 2
        driver.findElement(By.xpath(".//input[@placeholder='* Когда привезти самокат']")).sendKeys(date);
        driver.findElement(By.xpath(".//input[@placeholder='* Когда привезти самокат']")).sendKeys(Keys.ENTER);
        driver.findElement(By.xpath(".//div[contains(@class, 'Dropdown-control')]")).click();
        driver.findElement(By.xpath(String.format(".//div[contains(@class, 'Dropdown-option') and text()='%s']", rentalPeriod))).click();

        if (color.equalsIgnoreCase("black")) {
            driver.findElement(By.xpath(".//input[@id='black']")).click();
        } else {
            driver.findElement(By.xpath(".//input[@id='grey']")).click();
        }

        driver.findElement(By.xpath(".//input[@placeholder='Комментарий для курьера']")).sendKeys(comment);
        driver.findElement(By.xpath(".//button[@class='Button_Button__ra12g Button_Middle__1CSJM' and text()='Заказать']")).click();

        // Подтверждение
        new WebDriverWait(driver, Duration.ofSeconds(3))
                .until(ExpectedConditions.elementToBeClickable(By.xpath(".//button[text()='Да']")))
                .click();

        // Проверка
        boolean success = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(".//div[contains(@class, 'Order_ModalHeader') and text()='Заказ оформлен']")))
                .isDisplayed();
        assertTrue(success, "Сообщение об успешном заказе не появилось");
    }
}