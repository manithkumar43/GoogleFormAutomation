package demo.wrappers;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Wrappers {

    private static final int WAIT_TIME = 10;

    // -------- NAVIGATION --------
    public static void navigateToUrl(WebDriver driver, String url) {
        driver.get(url);

        Assert.assertTrue(
                driver.getCurrentUrl().contains("docs.google.com/forms"),
                "Not navigated to Google Form"
        );
    }

    // -------- FIND ELEMENT --------
    public static WebElement findElementWithRetry(
            WebDriver driver, By locator, int retries) {

        int attempts = 0;

        while (attempts < retries) {
            try {
                WebElement element = driver.findElement(locator);
                if (element.isDisplayed()) {
                    return element;
                }
            } catch (NoSuchElementException ignored) {}

            attempts++;
            sleep(1000);
        }

        Assert.fail("Element not found after retries: " + locator);
        return null;
    }

    // -------- SEND KEYS --------
    public static void advSend(WebElement element, String text) {
        Assert.assertTrue(element.isDisplayed(), "Element not visible");

        element.click();
        element.clear();
        element.sendKeys(text);

        System.out.println("Text Entered: " + text);
        
    }
    public static void addTime(WebDriver driver, String Hour, String min){
        WebElement hourElement = driver.findElement(By.xpath("//input[@aria-label='Hour']"));
        WebElement minElement = driver.findElement(By.xpath("//input[@aria-label='Minute']"));

        if(hourElement.isDisplayed()){
            hourElement.sendKeys(Hour);
            System.out.println("Entered Hour is "+Hour);
        }
         if(minElement.isDisplayed()){
            minElement.sendKeys(min);
            System.out.println("Entered Minute is "+min);
        }



    }

    // -------- RADIO BUTTON --------
    public static void selectRadioButton(
            WebDriver driver,
            List<WebElement> radios,
            String expectedLabel) {

        boolean selected = false;

        for (WebElement radio : radios) {
            String label = radio.getAttribute("aria-label");

            if (expectedLabel.equalsIgnoreCase(label)) {
                radio.click();

                waitForAriaChecked(driver, radio);
                System.out.println("Radio selected: " + label);
                selected = true;
                break;
            }
        }

        Assert.assertTrue(selected, "Radio option not found: " + expectedLabel);
    }

    // -------- CHECKBOX --------
    public static void selectMultipleCheckboxes(
            WebDriver driver,
            List<WebElement> checkboxes,
            List<String> labels) {

        for (WebElement checkbox : checkboxes) {
            String label = checkbox.getAttribute("aria-label");

            if (labels.contains(label)) {
                checkbox.click();
                waitForAriaChecked(driver, checkbox);
                System.out.println("Checkbox selected: " + label);
            }
        }
    }

    // -------- DROPDOWN --------
   public static void selectGoogleFormDropdownOption(
        WebDriver driver,
        String optionText) {

    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    // Wait until options are visible AFTER dropdown click
    List<WebElement> options = wait.until(
        ExpectedConditions.visibilityOfAllElementsLocatedBy(
            By.xpath("//div[@role='option']")
        )
    );

    for (WebElement option : options) {
        if (option.getText().trim().equalsIgnoreCase(optionText)) {
            option.click();
            System.out.println("Dropdown option clicked: " + optionText);
            return;
        }
    }

    Assert.fail("Dropdown option not found: " + optionText);
}


    // -------- DATE (N days ago) --------
    public static void selectDate(
            WebDriver driver,
            WebElement dateElement,
            int daysAgo) {

        LocalDate today = LocalDate.now().minusDays(daysAgo);
        String expectedDate = today.toString();
        System.out.println(today);
        String formattedDate = today.format(DateTimeFormatter.ofPattern("DD/MM/YYYY"));
                System.out.println("Last 6 days Date selected: " + formattedDate);

        
        dateElement.sendKeys(formattedDate);
        if(formattedDate.equalsIgnoreCase(expectedDate)){
            System.out.println("Date selected: " + formattedDate+","+expectedDate);
        }
        
    }


    public static void clickSubmit(WebDriver driver, By locator) throws InterruptedException{
    WebElement button = driver.findElement(locator);
        if(button.isEnabled()){
            button.click();
            Thread.sleep(WAIT_TIME);
            System.out.println("Submit button clicked");
            String currentUrl =driver.getCurrentUrl().toString();
            System.out.println(currentUrl);

        }else{
            System.out.println("Failed to click on Submit Button ");
        }
    }

    public static void verifyFormSubmitted(WebDriver driver) {

    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    By successMessage =
        By.xpath("//div[contains(text(),'Thanks for your response')]");

    WebElement success =
        wait.until(ExpectedConditions.visibilityOfElementLocated(successMessage));
        if (success.isDisplayed()) {
            System.out.println("SUccess message to display in console : "+success.getText());
        }

    Assert.assertTrue(
        success.isDisplayed(),
        "Form submission confirmation not displayed"
    );
}


    // -------- UTIL METHODS --------
    private static void waitForAriaChecked(WebDriver driver, WebElement element) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_TIME));
        wait.until((ExpectedCondition<Boolean>) d ->
                "true".equals(element.getAttribute("aria-checked"))
        );
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {}
    }
}
