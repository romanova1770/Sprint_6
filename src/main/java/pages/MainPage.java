package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class MainPage {
    private WebDriver driver;
    private final By orderButtonTop = By.xpath("//button[contains(@class, 'Button_Button') and text()='Заказать']");
    private final By orderButtonBottom = By.xpath("//button[contains(@class, 'Button_UltraBig') and text()='Заказать']");

    public MainPage(WebDriver driver) {
        this.driver = driver;
    }

    public void clickOrderButton(int buttonIndex) {
        if (buttonIndex == 0) {
            driver.findElement(orderButtonTop).click();
        } else {
            driver.findElement(orderButtonBottom).click();
        }
    }

    public String getAnswerText(int questionIndex) {
        String questionXpath = String.format("//div[@id='accordion__heading-%d']", questionIndex);
        String answerXpath = String.format("//div[@id='accordion__panel-%d']/p", questionIndex);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        driver.findElement(By.xpath(questionXpath)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(answerXpath)));
        return driver.findElement(By.xpath(answerXpath)).getText();
    }
}