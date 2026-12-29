package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BasicTest {

    Playwright playwright;
    Browser browser;
    Page page;

    @BeforeMethod
    public void setUp() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
        page.navigate("https://eventhub.rahulshettyacademy.com/login");
        page.setDefaultTimeout(8000); //works only on locator level , not assertions
        PlaywrightAssertions.setDefaultAssertionTimeout(3000);
    }

    @Test(description = "Create Event, book and verify if tis booked")
    public void demo() throws InterruptedException {
        System.out.println(page.title());
        assertThat(page).hasTitle("EventHub — Discover & Book Events");

        page.getByPlaceholder("you@email.com").fill("prity@gmail.com");
        page.getByLabel("Password").fill("Pass@123");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →"))).isVisible();
        page.navigate("https://eventhub.rahulshettyacademy.com/admin/events");
//Actions default timeout is 30 secs
        //Assertion default timeout is 5 secs
        page.locator("#event-title-input").fill("QA Assembly");
        page.locator("#admin-event-form textarea").fill("QA Assembly Event 2026");
        page.getByLabel("Category").selectOption("Conference");
        page.getByLabel("City").fill("Mumbai");
        page.getByLabel("Venue").fill("JIO World Centre");
        page.getByLabel("Event Date & Time").fill("2026-10-31T15:00");
        page.getByLabel("Price ($)").fill("200");
        page.getByLabel("Total Seats").fill("400");

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("+ Add Event")).click(new Locator.ClickOptions().setTimeout(4000));
        assertThat(page.getByText("Event created!")).isVisible();

        page.locator("#nav-events").click();
        Locator eventCards = page.getByTestId("event-card");
        System.out.println("No. of Events " + eventCards.count());

        Locator targetEvent = eventCards.filter(new Locator.FilterOptions().setHasText("QA Assembly"));
        assertThat(targetEvent).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(4000));
        String totalSeats = targetEvent.getByText("seats").innerText();
        System.out.println("Before booking total seats " + totalSeats);

        int noOfSeatsBeforeBooking = Integer.parseInt(totalSeats.split(" ")[0]);
        System.out.println(noOfSeatsBeforeBooking);
        targetEvent.getByTestId("book-now-btn").click();

        page.getByLabel("Full Name").fill("Prity Pillai");
        page.getByPlaceholder("you@email.com").fill("pillai@gmail.com");
        page.getByLabel("Phone Number").fill("5456567678");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Confirm Booking")).click();

        assertThat(page.getByText("Your tickets are reserved.")).isVisible();
        String bookingRef = page.locator(".booking-ref").innerText();
        System.out.println("Booking Referrence is : " + bookingRef);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("View My Bookings")).click();

        Locator bookingId = page.locator("#booking-card");
        Locator bookingReferrence = bookingId.filter(new Locator.FilterOptions().setHasText(bookingRef));
        System.out.println("Confirmed Booking Referrence is : " + bookingReferrence);
        assertThat(bookingReferrence).isVisible();
//TO again go back to Event Page and confirm if the seats have been reduced after booking

        page.locator("#nav-events").click();
        page.waitForTimeout(1000);
        Locator eventCardsAfterBooking = page.getByTestId("event-card");
        System.out.println("No. of Events " + eventCards.count());

        Locator targetEventAfterBooking = eventCardsAfterBooking.filter(new Locator.FilterOptions().setHasText("QA Assembly"));
        assertThat(targetEventAfterBooking).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(4000));
        String totalSeatsAfterBooking = targetEventAfterBooking.getByText("seats").innerText();
        System.out.println("After booking number of seats are " + totalSeatsAfterBooking);

        int noOfSeatsAfterbooking = Integer.parseInt(totalSeatsAfterBooking.split(" ")[0]);
        System.out.println(noOfSeatsAfterbooking);
        Assert.assertTrue(noOfSeatsBeforeBooking > noOfSeatsAfterbooking);

    }

    @AfterMethod
    public void tearDown() {

    }
}
