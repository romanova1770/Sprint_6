package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class OrderPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // Локаторы первой формы (взяты из работающего теста)
    private final By nameField = By.xpath(".//input[@placeholder='* Имя']");
    private final By surnameField = By.xpath(".//input[@placeholder='* Фамилия']");
    private final By addressField = By.xpath(".//input[@placeholder='* Адрес: куда привезти заказ']");
    private final By metroField = By.xpath(".//input[@placeholder='* Станция метро']");
    private final By phoneField = By.xpath(".//input[@placeholder='* Телефон: на него позвонит курьер']");
    private final By nextButton = By.xpath(".//button[text()='Далее']");

    // Локаторы второй формы
    private final By dateField = By.xpath(".//input[@placeholder='* Когда привезти самокат']");
    private final By rentalPeriodDropdown = By.xpath(".//div[contains(@class, 'Dropdown-control')]");
    private final By colorBlackCheckbox = By.id("black");
    private final By colorGreyCheckbox = By.id("grey");
    private final By commentField = By.xpath(".//input[@placeholder='Комментарий для курьера']");
    private final By orderButton = By.xpath(".//button[@class='Button_Button__ra12g Button_Middle__1CSJM' and text()='Заказать']");
    private final By confirmButton = By.xpath(".//button[text()='Да']");

    public OrderPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    public void fillFirstForm(String name, String surname, String address, String metro, String phone) {
        driver.findElement(nameField).sendKeys(name);
        driver.findElement(surnameField).sendKeys(surname);
        driver.findElement(addressField).sendKeys(address);

        // Выбор станции метро (как в исходном тесте)
        WebElement metroInput = driver.findElement(metroField);
        metroInput.sendKeys(metro);
        metroInput.sendKeys(Keys.ARROW_DOWN, Keys.ENTER);

        driver.findElement(phoneField).sendKeys(phone);
        driver.findElement(nextButton).click();
    }

    public void fillSecondForm(String date, String rentalPeriod, String color, String comment) {
        // Поле даты
        WebElement dateInput = driver.findElement(dateField);
        dateInput.sendKeys(date);
        dateInput.sendKeys(Keys.ENTER);

        // Выпадающий список "Срок аренды"
        driver.findElement(rentalPeriodDropdown).click();
        By periodOption = By.xpath(String.format(".//div[contains(@class, 'Dropdown-option') and text()='%s']", rentalPeriod));
        wait.until(ExpectedConditions.elementToBeClickable(periodOption)).click();

        // Цвет самоката
        if (color.equalsIgnoreCase("black")) {
            driver.findElement(colorBlackCheckbox).click();
        } else if (color.equalsIgnoreCase("grey")) {
            driver.findElement(colorGreyCheckbox).click();
        }

        // Комментарий
        driver.findElement(commentField).sendKeys(comment);

        // Кнопка "Заказать"
        driver.findElement(orderButton).click();

        // Подтверждение заказа
        wait.until(ExpectedConditions.elementToBeClickable(confirmButton)).click();
    }

    public boolean isOrderSuccessDisplayed() {
        By successMessage = By.xpath(".//div[contains(@class, 'Order_ModalHeader') and text()='Заказ оформлен']");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMessage)).isDisplayed();
    }
}