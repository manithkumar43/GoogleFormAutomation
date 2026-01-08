package demo;

import demo.wrappers.Wrappers;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.sql.Wrapper;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;

public class TestCases {

    ChromeDriver driver;

    String url =
            "https://docs.google.com/forms/d/e/1FAIpQLSep9LTMntH5YqIXa5nkiPKSs283kdwitBBhXWyZdAS-e4CxBQ/viewform";

    // -------- LOCATORS --------
    By nameInput =
            By.xpath("//div[text()='Your answer']/preceding-sibling::input");

    By careerTextarea =
            By.xpath("//textarea[@aria-label='Your answer']");

    By radioButtons =
            By.xpath("//div[@role='radiogroup']//div[@role='radio']");

    By checkboxItems =
            By.xpath("//div[@role='listitem']//div[@role='checkbox']");

    By genderDropdown =
            By.xpath("//span[text()='Choose']/ancestor::div[@role='option']");

    By dateInput =
            By.xpath("//input[@type='date']");

    By submitButton= By.xpath("//span[text()='Submit']");

    // -------- TEST CASE --------
    @Test
    public void testCase01() throws InterruptedException {

        Wrappers.navigateToUrl(driver, url);

        Assert.assertTrue(
                driver.getTitle().contains("Google Forms"),
                "Not navigated to Google Form"
        );

        // Name
        WebElement name =
                Wrappers.findElementWithRetry(driver, nameInput, 3);
        name.sendKeys("Crio Learner");

        // Career
        String careerText =
                "I want to be the best QA Engineer " + Instant.now().toEpochMilli();
        WebElement career =
                Wrappers.findElementWithRetry(driver, careerTextarea, 3);
        career.sendKeys(careerText);

        // Radio
        List<WebElement> radios = driver.findElements(radioButtons);
        Wrappers.selectRadioButton(driver, radios, "3 - 5");

        // Checkbox
        List<WebElement> checkboxes = driver.findElements(checkboxItems);
        Wrappers.selectMultipleCheckboxes(
                driver,
                checkboxes,
                Arrays.asList("Java", "Selenium", "TestNG")
        );

        // Dropdown
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement dropdown = wait.until(
                ExpectedConditions.elementToBeClickable(genderDropdown)
        );
        dropdown.click();

        Wrappers.selectGoogleFormDropdownOption(driver, "Mr");


        // Date
        WebElement date =
                Wrappers.findElementWithRetry(driver, dateInput, 3);
        Wrappers.selectDate(driver,date, 7);

        Assert.assertFalse(
                date.getAttribute("value").isEmpty(),
                "Date was not populated"
        );

        Wrappers.addTime(driver,"7", "30");
       Wrappers.clickSubmit(driver, submitButton);
       Thread.sleep(10000);
       Wrappers.verifyFormSubmitted(driver);
    }

    // -------- SETUP --------
    @BeforeTest
    public void startBrowser() {

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);

        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(
                ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY,
                "build/chromedriver.log"
        );

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
    }

    // -------- TEARDOWN --------
    @AfterTest
    public void endTest() {
        driver.quit();
    }
}
