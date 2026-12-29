package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;
import pages.*;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class FrameworkBuildTest extends TestBase {


    private static final Logger log = LoggerFactory.getLogger(FrameworkBuildTest.class);

    @Test(groups = {"framework"}, description = "Create Event, book and verify if tis booked")
    public void demo() throws InterruptedException {
        String titleOfEvent = "QA Assembly";
        LoginPage loginPage = new LoginPage(page, qa_URL);
        DashboardPage dashboardPage = loginPage.loginToApplication();
//        Dashboard dashboard = new Dashboard(page);
        dashboardPage.waitForEventsToLoad();

        AdminEventsPage adminEventsPage = new AdminEventsPage(page);
        adminEventsPage.goTo();
        page.waitForTimeout(6000);
        adminEventsPage.createEvent("QA Assembly Event 2026",
                "QA Assembly Event 2026",
                "Conference",
                "Mumbai",
                "JIO World Centre",
                "2028-10-31T15:00",
                "200",
                "400");

//Actions default timeout is 30 secs
        //Assertion default timeout is 5 secs

        EventsPage eventsPage = new EventsPage(page);
        eventsPage.goTo();
//        eventsPage.findTargetEvent(titleOfEvent);
//        int noOfSeatsBeforeBooking = eventsPage.getSeatsCount(titleOfEvent);
//        BookingFormPage bookingFormPage = eventsPage.proceedToBooking(titleOfEvent);

//Otimise above code further

        Locator targetEvent = eventsPage.findTargetEvent(titleOfEvent);
        int noOfSeatsBeforeBooking = eventsPage.getSeatsCount(targetEvent);
        BookingFormPage bookingFormPage = eventsPage.proceedToBooking(targetEvent);
        bookingFormPage.fillAndConfirm(
                "Prity Pillai",
                "pillai@gmail.com",
                "5456567678");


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
//        System.out.println("No. of Events " + eventCards.count());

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
