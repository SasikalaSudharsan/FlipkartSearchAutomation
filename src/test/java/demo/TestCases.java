package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;

    /*
     * TODO: Write your tests here with testng @Test annotation.
     * Follow `testCase01` `testCase02`... format or what is provided in
     * instructions
     */
    @Test()
    public void testCase01() throws InterruptedException {
        driver.get("https://www.flipkart.com/");
        WebElement searchBox = driver.findElement(By.xpath("//input[@class='Pke_EE']"));
        Wrappers.clickOnElement(driver, searchBox);
        Wrappers.enterText(searchBox, "Washing Machine");

        Thread.sleep(4000);
        List<WebElement> sortOptions = driver.findElements(By.xpath("//div[@class='sHCOk2']/div"));
        for (WebElement sortOption : sortOptions) {
            String text = sortOption.getText();
            if (text.equals("Popularity")) {
                Wrappers.clickOnElement(driver, sortOption);
                int count = 0;
                // Get all the star ratings and print number of items whose star ratings are less than or equal to 4.0
                List<WebElement> starRatings = driver.findElements(
                        By.xpath("//span[contains(@id,'productRating')]//div[contains(@class,'XQDdHH')]"));
                for (WebElement starRating : starRatings) {
                    String starRatingText = starRating.getText().trim();
                    double rating = Double.parseDouble(starRatingText);
                    if (rating <= 4.0) {
                        count++;
                    }
                }
                System.out.println("Number of items with ratings <=4.0 are : " + count);
            }
        }
        WebElement homePage = driver.findElement(By.xpath("//img[@title='Flipkart']"));
        Wrappers.clickOnElement(driver, homePage);
        Wrappers.waitForVisibility(driver, By.xpath("//input[@class='Pke_EE']"), 4);
    }

    @Test()
    public void testCase02() throws InterruptedException {
        WebElement searchBox = driver.findElement(By.xpath("//input[@class='Pke_EE']"));
        Wrappers.clickOnElement(driver, searchBox);
        Wrappers.enterText(searchBox, "iPhone");
        Thread.sleep(4000);

        // Get all the discounts of iphone and print the title whose discounts are more
        // than 17%
        boolean flag = false;
        List<WebElement> discounts = driver.findElements(By.xpath("//div[@class='UkUFwK']/span"));
        for (WebElement discount : discounts) {
            String discountText = discount.getText().trim();
            String number = discountText.replaceAll("[^0-9]", "");
            int discountNumber = Integer.parseInt(number);
            if (discountNumber > 17) {
                flag = true;
                WebElement titleElement = discount.findElement(By.xpath("./preceding::div[@class='KzDlHZ']"));
                String title = titleElement.getText();
                System.out.println("Title : " + title + " witn Discount : " + discountNumber + "%");
            }
        }
        if (!flag) {
            System.out.println("No items have discount greater than 17%");
        }
        WebElement homePage = driver.findElement(By.xpath("//img[@title='Flipkart']"));
        Wrappers.clickOnElement(driver, homePage);
    }

    @Test()
    public void testCase03() throws InterruptedException {
        WebElement searchBox = driver.findElement(By.xpath("//input[@class='Pke_EE']"));
        Wrappers.clickOnElement(driver, searchBox);
        Wrappers.enterText(searchBox, "Coffee Mug");
        Thread.sleep(4000);

        List<WebElement> customerRatings = driver.findElements(By.xpath("//div[contains(@title,' & above')]"));
        for (WebElement customerRating : customerRatings) {
            if (customerRating.getText().equals("4★ & above")) {
                customerRating.click();
            }
        }
        Thread.sleep(4000);
        List<WebElement> products = driver.findElements(By.xpath("//div[@class='slAVV4']"));
        List<Map<String, Object>> productList = new ArrayList<>();
        for (WebElement product : products) {
            WebElement review = product.findElement(By.xpath(".//span[@class='Wphh3N']"));
            String reviewText = review.getText().trim();
            String count = reviewText.replaceAll("[^0-9]", "");
            int reviewCount = Integer.parseInt(count);
            WebElement titleElement = product.findElement(By.xpath(".//a[@class='wjcEIp']"));
            String title = titleElement.getText().trim();
            WebElement imageUrlElement = product.findElement(By.xpath(".//a[@class='VJA3rP']"));
            String imageUrl = imageUrlElement.getAttribute("href");

            Map<String, Object> productData = new HashMap<>();
            productData.put("reviewCount", reviewCount);
            productData.put("title", title);
            productData.put("imageUrl", imageUrl);

            productList.add(productData);
        }

        // Sorting the review count in desc order
        productList.sort((a, b) -> (Integer) b.get("reviewCount") - (Integer) a.get("reviewCount"));

        // Print the title and image url of the first 5 highest customer reviews
        for (int i = 0; i < Math.min(5, productList.size()); i++) {
            Map<String, Object> product = productList.get(i);
            System.out.println((i + 1) + " . Title : " + product.get("title") + "with the imageUrl : "
                    + product.get("imageUrl") + " with " + product.get("reviewCount") + " customers reviews");
        }

    }

    /*
     * Do not change the provided methods unless necessary, they will help in
     * automation and assessment
     */
    @BeforeTest
    public void startBrowser() {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
    }

    @AfterTest
    public void endTest() {
        driver.close();
        driver.quit();

    }
}