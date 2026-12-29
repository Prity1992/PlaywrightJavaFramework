package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BookingsPage {

    private final Page page;

    public BookingsPage(Page page) {
        this.page = page;
    }

    public void goTo() {
        page.getByTestId("nav-bookings").click();
    }

    public String getFirstBookingReference() {
        Locator firstBooking = page.getByTestId("booking-card").first();
        assertThat(firstBooking).isVisible();
        return firstBooking.locator(".booking-ref").innerText().trim();
    }

    public void viewFirstBookingDetails() {
        page.getByTestId("booking-card").first()
                .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("View Details"))
                .click();
    }

    public void cancelCurrentBooking() {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Cancel Booking")).click();
    }

    public void confirmCancellation() {
        Locator confirmationDialog = page.getByRole(AriaRole.DIALOG,
                new Page.GetByRoleOptions().setName("Cancel this booking?"));
        assertThat(confirmationDialog).isVisible();
        confirmationDialog.getByTestId("confirm-dialog-yes").click();
    }

    public void assertBookingIsAbsent(String bookingReference) {
        Locator booking = page.getByTestId("booking-card")
                .filter(new Locator.FilterOptions().setHasText(bookingReference));
        assertThat(booking).hasCount(0);
    }
}

