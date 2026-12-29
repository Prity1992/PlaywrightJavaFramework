package tests;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.BookingsPage;
import pages.DashboardPage;
import pages.LoginPage;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BookingCancellationTest extends TestBase {

    @Test(groups = "mcp", description = "Cancel the first booking and verify it is removed")
    public void cancelFirstBooking() {
        LoginPage loginPage = new LoginPage(page, qa_URL);
        DashboardPage dashboardPage = loginPage.loginToApplication();
        dashboardPage.waitForEventsToLoad();

        BookingsPage bookingsPage = new BookingsPage(page);
        bookingsPage.goTo();
        assertThat(page.getByRole(AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("My Bookings"))).isVisible();

        String bookingReference = bookingsPage.getFirstBookingReference();
        bookingsPage.viewFirstBookingDetails();
        Assert.assertTrue(page.url().matches(".*/bookings/\\d+$"),
                "Expected the booking details URL to contain its numeric booking ID");
        assertThat(page.getByText(bookingReference)).isVisible();

        bookingsPage.cancelCurrentBooking();
        bookingsPage.confirmCancellation();

        Assert.assertTrue(page.url().matches(".*/bookings/?$"),
                "Expected to return to the bookings list after cancellation");
        bookingsPage.assertBookingIsAbsent(bookingReference);
    }
}
