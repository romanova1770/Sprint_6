package pages;
import org.openqa.selenium.JavascriptExecutor; import org.openqa.selenium.WebElement;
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

    private void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void clickOrderButton(int buttonIndex) {
        WebElement button;
        if (buttonIndex == 0) {
            button = driver.findElement(orderButtonTop);
        } else {
            button = driver.findElement(orderButtonBottom);
        }
        scrollToElement(button);
        button.click();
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