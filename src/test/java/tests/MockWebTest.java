package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class MockWebTest {
    Playwright playwright;
    Browser browser;
    Page page;

    @BeforeMethod
    public void setUp() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
        page.navigate("https://eventhub.rahulshettyacademy.com/login");
    }

    @Test(description = "Create 6 events even if there are more events already present")
    public void eventTest() {
        page.getByPlaceholder("you@email.com").fill("prity@gmail.com");
        page.getByLabel("password").fill("Pass@123");
        page.locator("#login-btn").click();

        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →"))).isVisible();

        //Step 1 : Mock test
        page.route("**/api/events**", route -> route.fulfill
                (new Route.FulfillOptions().setPath(Paths.get("src/test/resources/events_6.json"))));

        page.navigate("https://eventhub.rahulshettyacademy.com/events");
        page.waitForTimeout(8000);

        Locator eventCards = page.locator("#event-card");
        assertThat(eventCards.first()).isVisible();

        Assert.assertEquals(eventCards.count(), 6);
        Locator bannerText = page.locator(".mx-1");
        page.waitForTimeout(3000);
        assertThat(bannerText.first()).isVisible();

    }

    //route.resume
    @Test(description = "Modifies the request")

    public void routeResume() {
        page.getByPlaceholder("you@email.com").fill("prity@gmail.com");
        page.getByLabel("password").fill("Pass@123");
        page.locator("#login-btn").click();

        page.getByTestId("nav-bookings").click();

        page.route("**/api/bookings**", route -> route.resume
                (new Route.ResumeOptions().setUrl("https://api.eventhub.rahulshettyacademy.com/api/bookings/83616")));
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("View Details")).click();
        page.waitForTimeout(8000);
        assertThat(page.getByText("Booking not found")).isVisible();

    }

    @AfterMethod
    public void tearDown() {

    }
}
