
package org.example;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.Duration;

public class invalid {

    public static void main(String[] args) {

        // DATABASE DETAILS
        String url = "jdbc:mysql://localhost:3306/screenshotdatabase";
        String dbUser = "root";
        String dbPassword = "root";

        String username;
        String password;

        WebDriver driver = null;

        // STEP 1: CONNECT TO DATABASE
        try (
                Connection con = DriverManager.getConnection(
                        url, dbUser, dbPassword);

                PreparedStatement ps = con.prepareStatement(
                        "SELECT username, password FROM gitcredentials WHERE name = ?")
        ) {

            ps.setString(1, "thrinathreddy");

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    System.out.println("No record found!");
                    return;
                }

                username = rs.getString("username");
                password = rs.getString("password");

                System.out.println("Database connected successfully!");
                System.out.println("Username retrieved successfully!");
            }

        } catch (Exception e) {

            System.out.println("Database connection failed!");
            e.printStackTrace();
            return;
        }

        // STEP 2: OPEN CHROME
        try {

            driver = new ChromeDriver();

            driver.manage().window().maximize();

            // STEP 3: OPEN GITHUB
            driver.get("https://github.com/login");

            // STEP 4: ENTER DATABASE CREDENTIALS
            driver.findElement(By.id("login_field"))
                    .sendKeys(username);

            driver.findElement(By.id("password"))
                    .sendKeys(password);

            System.out.println("Credentials entered from database!");

            // STEP 5: CLICK SIGN IN
            driver.findElement(By.name("commit")).click();

            // STEP 6: WAIT FOR INVALID LOGIN ERROR
            WebDriverWait wait = new WebDriverWait(
                    driver, Duration.ofSeconds(15));

            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("[role='alert']")));

            System.out.println("Invalid login error detected!");

            // STEP 7: TAKE SCREENSHOT
            File source = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.FILE);

            // CREATE SCREENSHOT FOLDER
            Path folder = Path.of("Screenshots");

            Files.createDirectories(folder);

            // SAVE SCREENSHOT
            Files.copy(
                    source.toPath(),
                    folder.resolve("InvalidCredentials.png"),
                    StandardCopyOption.REPLACE_EXISTING
            );

            System.out.println("Screenshot saved successfully!");

        } catch (Exception e) {

            System.out.println("Selenium error occurred!");
            e.printStackTrace();

        } finally {

            if (driver != null) {
                driver.quit();
            }

            System.out.println("Program execution completed!");
        }
    }
}
