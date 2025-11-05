package mytests.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

class CreateProductTests {
    private WebDriver driver;
    private WebDriverWait wait;

    private final String baseUrl = "http://localhost:8083";

    @BeforeEach
    void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }
    private void fillForm(String productId, String description, String price, String imageUrl) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("productId")));
        driver.findElement(By.name("productId")).clear();
        driver.findElement(By.name("productId")).sendKeys(productId);
        driver.findElement(By.name("description")).clear();
        driver.findElement(By.name("description")).sendKeys(description);
        driver.findElement(By.name("price")).clear();
        driver.findElement(By.name("price")).sendKeys(price);
        driver.findElement(By.name("imageUrl")).clear();
        driver.findElement(By.name("imageUrl")).sendKeys(imageUrl);
    }

    private void submitForm() {
        driver.findElement(By.cssSelector("button[type='submit']")).click();
    }

    @Test
    void createProductSuccessfully() {
        driver.get(baseUrl + "/product/new");
        fillForm("P001", "Laptop HP", "1500", "https://img.com/hp.png");
        submitForm();
        Assertions.assertTrue(driver.getPageSource().contains("P001") ||
                driver.getCurrentUrl().contains("/product/"));
    }

    @Test
    void duplicateProductIdShowsError() {
        // Crear producto inicial
        driver.get(baseUrl + "/product/new");
        fillForm("P006", "Original", "100", "https://img.com/o.png");
        submitForm();
        // Intentar crear otro con mismo ID
        driver.get(baseUrl + "/product/new");
        fillForm("P006", "Duplicado", "150", "https://img.com/d.png");
        submitForm();
        Assertions.assertTrue(driver.getPageSource().toLowerCase().contains("exists") ||
                driver.getPageSource().toLowerCase().contains("error"));
    }

    @Test
    void negativePriceShowsError() {
        driver.get(baseUrl + "/product/new");
        fillForm("P004", "Mouse", "-50", "https://img.com/mouse.png");
        submitForm();
        Assertions.assertTrue(driver.getPageSource().toLowerCase().contains("error") ||
                driver.getPageSource().toLowerCase().contains("invalid"));
    }

    @AfterEach
    void teardown() {
        if (driver != null) driver.quit();
    }
}
