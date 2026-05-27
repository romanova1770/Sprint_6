package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import pages.MainPage;
import pages.OrderPage;

import java.time.Duration;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class git statusOrderTest {
    private WebDriver driver;
    private MainPage mainPage;
    private final String BASE_URL = "https://qa-scooter.education-services.ru/";

    @BeforeEach
    public void setUp() {
        String browser = System.getProperty("browser", "chrome").toLowerCase();
        switch (browser) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                driver = new FirefoxDriver();
                break;
            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                driver = new ChromeDriver();
                break;
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(4));
        driver.manage().window().maximize();
        driver.get(BASE_URL);
        mainPage = new MainPage(driver);
    }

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

    @ParameterizedTest(name = "Заказ через верхнюю кнопку: {0} {1}")
    @MethodSource("orderData")
    public void orderViaTopButton(String name, String surname, String address, String metro,
                                  String phone, String date, String rentalPeriod, String color, String comment) {
        mainPage.clickOrderButton(0);
        OrderPage orderPage = new OrderPage(driver);
        orderPage.fillFirstForm(name, surname, address, metro, phone);
        orderPage.fillSecondForm(date, rentalPeriod, color, comment);
        assertTrue(orderPage.isOrderSuccessDisplayed(), "Сообщение об успешном заказе не появилось");
    }

    @ParameterizedTest(name = "Заказ через нижнюю кнопку: {0} {1}")
    @MethodSource("orderData")
    public void orderViaBottomButton(String name, String surname, String address, String metro,
                                     String phone, String date, String rentalPeriod, String color, String comment) {
        mainPage.clickOrderButton(1);
        OrderPage orderPage = new OrderPage(driver);
        orderPage.fillFirstForm(name, surname, address, metro, phone);
        orderPage.fillSecondForm(date, rentalPeriod, color, comment);
        assertTrue(orderPage.isOrderSuccessDisplayed(), "Сообщение об успешном заказе не появилось");
    }
}