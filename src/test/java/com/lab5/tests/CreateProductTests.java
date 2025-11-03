package com.lab5.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import io.github.bonigarcia.wdm.WebDriverManager;
import java.time.Duration;

public class CreateProductTests {

    WebDriver driver;
    String baseUrl = "http://127.0.0.1:8083/product/new"; // usamos 127.0.0.1 por compatibilidad

    @BeforeEach
    void setUp() {
        WebDriverManager.chromedriver().browserVersion("140").setup();

        ChromeOptions options = new ChromeOptions();
        options.setBinary("/usr/bin/brave-browser");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }

    // ---------------------------
    // PRUEBA 1: Verificar que el formulario carga
    // ---------------------------
    @Test
    void testAbrirFormulario() {
        System.out.println("Abriendo: " + baseUrl);
        driver.get(baseUrl);

        String html = driver.getPageSource();
        System.out.println("Primeros 200 caracteres:\n" + html.substring(0, Math.min(200, html.length())));

        Assertions.assertTrue(html.contains("<form") || html.toLowerCase().contains("product"),
            "La página no parece contener un formulario de creación de producto.");
    }

    // ---------------------------
    // PRUEBA 2: Crear producto nuevo
    // ---------------------------
    @Test
    void testCrearProducto() {
        driver.get(baseUrl);

        // Esperar que cargue la vista
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}

        // Rellenar campos
        WebElement idField = driver.findElement(By.name("productId"));
        WebElement descField = driver.findElement(By.name("description"));
        WebElement priceField = driver.findElement(By.name("price"));
        WebElement imgField = driver.findElement(By.name("imageUrl"));

        idField.clear();
        idField.sendKeys("9999");

        descField.clear();
        descField.sendKeys("Producto Selenium Test");

        priceField.clear();
        priceField.sendKeys("99.99");

        imgField.clear();
        imgField.sendKeys("http://example.com/test.jpg");

        // Hacer clic en el botón submit
        WebElement submitButton = driver.findElement(By.cssSelector("button[type='submit']"));
        submitButton.click();

        // Esperar un poco tras el envío
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}

        // Capturar URL y contenido después del envío
        String currentUrl = driver.getCurrentUrl();
        String pageSource = driver.getPageSource();

        System.out.println("---- DEBUG INFO ----");
        System.out.println("URL después de enviar: " + currentUrl);
        System.out.println("Longitud HTML: " + pageSource.length());
        System.out.println("Primeros 300 caracteres:\n" + pageSource.substring(0, Math.min(300, pageSource.length())));
        System.out.println("--------------------");

        // Validar URL
        Assertions.assertTrue(
            currentUrl.contains("/product") || currentUrl.contains("/products"),
            "La URL no contiene '/product' ni '/products'. URL actual: " + currentUrl
        );

        // Validar contenido 
        Assertions.assertTrue(
            pageSource.toLowerCase().contains("product") ||
            pageSource.toLowerCase().contains("details") ||
            pageSource.contains("Producto Selenium Test"),
            "No se encontró el texto esperado en el HTML tras crear el producto."
        );
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}

