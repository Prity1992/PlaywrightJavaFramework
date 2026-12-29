package tests;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.*;
import utils.DataProviderUtil;

import java.io.IOException;
import java.util.HashMap;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class FrameworkBuildDataDrivenTest extends TestBase {

    @DataProvider(name = "eventBookingData")
    public Object[][] eventBookingData() throws IOException {
        return DataProviderUtil.getJSONDataToMap("/src/test/resources/eventBookingData.json");

    }

    private static final Logger log = LoggerFactory.getLogger(FrameworkBuildDataDrivenTest.class);

    @Test(groups = "smoke", dataProvider = "eventBookingData", description = "Create Event, book and verify if tis booked")
    public void demo(HashMap<String, String> data) throws InterruptedException {
        String titleOfEvent = "QA Assembly";
        LoginPage loginPage = new LoginPage(page, qa_URL);
        DashboardPage dashboardPage = loginPage.loginToApplication();
//        Dashboard dashboard = new Dashboard(page);
        dashboardPage.waitForEventsToLoad();

        AdminEventsPage adminEventsPage = new AdminEventsPage(page);
        adminEventsPage.goTo();
        page.waitForTimeout(6000);
        adminEventsPage.createEvent(data.get("titlePrefix"),
                data.get("description"),
                data.get("category"),
                data.get("city"),
                data.get("venue"),
                data.get("date"),
                data.get("price"),
                data.get("seats"));

//Actions default timeout is 30 secs
        //Assertion default timeout is 5 secs

        EventsPage eventsPage = new EventsPage(page);
        eventsPage.goTo();
//        eventsPage.findTargetEvent(titleOfEvent);
//        int noOfSeatsBeforeBooking = eventsPage.getSeatsCount(titleOfEvent);
//        BookingFormPage bookingFormPage = eventsPage.proceedToBooking(titleOfEvent);

//Otimise above code further

        Locator targetEvent = eventsPage.findTargetEvent(data.get("titlePrefix"));
        int noOfSeatsBeforeBooking = eventsPage.getSeatsCount(targetEvent);
        BookingFormPage bookingFormPage = eventsPage.proceedToBooking(targetEvent);
        bookingFormPage.fillAndConfirm(
                data.get("fullName"),
                data.get("emailID"),
                data.get("phoneNumber"));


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

        Locator targetEventAfterBooking = eventCardsAfterBooking.filter(new Locator.FilterOptions().setHasText(data.get("titlePrefix")));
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
