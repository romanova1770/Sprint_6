package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class OrderPage {
    private WebDriver driver;

    // Локаторы первой формы
    private final By nameField = By.id("firstName");
    private final By surnameField = By.id("lastName");
    private final By addressField = By.id("address");
    private final By metroField = By.id("metro");
    private final By phoneField = By.id("phone");
    private final By nextButton = By.xpath(".//button[text()='Далее']");

    // Локаторы второй формы
    private final By dateField = By.id("date");
    private final By rentalPeriodDropdown = By.xpath(".//div[text()='Срок аренды']");
    private final By rentalPeriodOption = By.xpath(".//div[@class='Dropdown-option' and text()='{}']");
    private final By colorBlackCheckbox = By.id("colorBlack");
    private final By colorGreyCheckbox = By.id("colorGrey");
    private final By commentField = By.id("comment");
    private final By orderButton = By.xpath(".//button[contains(@class, 'Button_Button') and text()='Заказать']");
    private final By confirmButton = By.xpath(".//button[text()='Да']");

    public OrderPage(WebDriver driver) {
        this.driver = driver;
    }

    public void fillFirstForm(String name, String surname, String address, String metro, String phone) {
        driver.findElement(nameField).sendKeys(name);
        driver.findElement(surnameField).sendKeys(surname);
        driver.findElement(addressField).sendKeys(address);
        driver.findElement(metroField).sendKeys(metro);
        driver.findElement(phoneField).sendKeys(phone);
        driver.findElement(nextButton).click();
    }

    public void fillSecondForm(String date, String rentalPeriod, String color, String comment) {
        driver.findElement(dateField).sendKeys(date);
        driver.findElement(rentalPeriodDropdown).click();
        By periodOption = By.xpath(rentalPeriodOption.toString().replace("{}", rentalPeriod));
        driver.findElement(periodOption).click();
        if (color.equalsIgnoreCase("black")) {
            driver.findElement(colorBlackCheckbox).click();
        } else if (color.equalsIgnoreCase("grey")) {
            driver.findElement(colorGreyCheckbox).click();
        }
        driver.findElement(commentField).sendKeys(comment);
        driver.findElement(orderButton).click();
        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.elementToBeClickable(confirmButton)).click();
    }

    public boolean isOrderSuccessDisplayed() {
        By successMessage = By.xpath(".//div[text()='Заказ оформлен']");
        return new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(successMessage))
                .isDisplayed();
    }
}