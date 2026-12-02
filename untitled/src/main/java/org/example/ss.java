
package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.edge.EdgeDriver;

public class ss {

    public static void main(String[] args) {

        // MySQL database details
        String url = "jdbc:mysql://localhost:3306/screenshotdatabase";
        String user = "root";
        String password = "root";

        // Retrieve both username and password
        String query =
                "SELECT username, password FROM gitcredentials WHERE name = ?";

        WebDriver driver = null;

        try (
                Connection con = DriverManager.getConnection(url, user, password);
                PreparedStatement ps = con.prepareStatement(query)
        ) {

            System.out.println("Database connected successfully!");

            ps.setString(1, "kowshireddy");

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String githubUsername = rs.getString("username");
                    String githubPassword = rs.getString("password");

                    System.out.println("Username: " + githubUsername);
                    System.out.println("Record found successfully!");

                    // Configure EdgeDriver
                    System.setProperty(
                            "webdriver.edge.driver",
                            "C:\\WebDriver\\msedgedriver.exe"
                    );

                    // Launch Microsoft Edge
                    driver = new EdgeDriver();
                    driver.manage().window().maximize();

                    // Open GitHub login page
                    driver.get("https://github.com/login");

                    System.out.println("GitHub login page opened!");

                    // Enter username
                    driver.findElement(By.id("login_field"))
                            .sendKeys(githubUsername);

                    System.out.println("Username entered successfully!");

                    // Enter password
                    driver.findElement(By.id("password"))
                            .sendKeys(githubPassword);

                    System.out.println("Password entered successfully!");

                    // Click Sign in
                    driver.findElement(
                            By.cssSelector("button[type='submit']")
                    ).click();

                    System.out.println("Login form submitted!");

                    // Wait briefly for the response page
                    Thread.sleep(5000);

                    // Take screenshot
                    File screenshot =
                            ((TakesScreenshot) driver)
                                    .getScreenshotAs(OutputType.FILE);

                    // Create Screenshots folder
                    Path folder = Path.of("Screenshots");
                    Files.createDirectories(folder);

                    // Save screenshot
                    Files.copy(
                            screenshot.toPath(),
                            folder.resolve("GitHubLogin.png"),
                            StandardCopyOption.REPLACE_EXISTING
                    );

                    System.out.println("Screenshot taken successfully!");
                    System.out.println(
                            "Screenshot saved: Screenshots/GitHubLogin.png"
                    );

                    System.out.println(
                            "If GitHub requests verification, complete it manually."
                    );

                    System.out.println("Press ENTER to close the browser.");
                    System.in.read();

                } else {
                    System.out.println("No matching record found!");
                }
            }

        } catch (Exception e) {

            System.out.println("Error occurred!");
            e.printStackTrace();

        } finally {

            if (driver != null) {
                driver.quit();
            }
        }
    }
}
