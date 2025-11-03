package com.lab5.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import io.github.bonigarcia.wdm.WebDriverManager;

import java.time.Duration;

public class EditProductTests {

    WebDriver driver;
    String baseUrl = "http://127.0.0.1:8083/products"; // lista de productos

    @BeforeEach
    void setUp() {
        WebDriverManager.chromedriver().browserVersion("140").setup();

        ChromeOptions options = new ChromeOptions();
        options.setBinary("/usr/bin/brave-browser");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--no-first-run");
        options.addArguments("--no-default-browser-check");
        options.addArguments("--new-window");
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }

    @Test
    void testEditarProducto() {
        driver.get(baseUrl);

        // Esperar un poco
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}

        // Buscar el enlace "Edit" del primer producto (ajusta el texto si en tu HTML es distinto)
        WebElement editLink = driver.findElement(By.linkText("Edit"));
        editLink.click();

        // Esperar que cargue el formulario de edición
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}

        // Modificar descripción
        WebElement descField = driver.findElement(By.name("description"));
        descField.clear();
        descField.sendKeys("Producto editado con Selenium");

        // Enviar formulario
        WebElement submitButton = driver.findElement(By.cssSelector("button[type='submit']"));
        submitButton.click();

        // Esperar redirección
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}

        // Verificar resultado
        String currentUrl = driver.getCurrentUrl();
        String pageSource = driver.getPageSource();

        System.out.println("URL después de editar: " + currentUrl);
        Assertions.assertTrue(currentUrl.contains("/product") || currentUrl.contains("/products"));
        Assertions.assertTrue(pageSource.contains("Producto editado") || pageSource.contains("Product Details"));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
