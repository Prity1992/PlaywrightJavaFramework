package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class EventsPage {
    Page page;

    public EventsPage(Page page) {
        this.page = page;
    }

    public void goTo() {
        page.locator("#nav-events").click();
    }

    public Locator waitForEventsToLoad() {
        Locator eventCards = page.getByTestId("event-card");
        System.out.println("No. of Events " + eventCards.count());
        assertThat(eventCards.first()).isVisible();
        return eventCards;
    }

    public Locator findTargetEvent(String eventTitle) {
        Locator eventCards = waitForEventsToLoad();
        Locator targetEvent = eventCards.filter(new Locator.FilterOptions().setHasText(eventTitle));
        assertThat(targetEvent).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(4000));
        return targetEvent;

    }

    public int getSeatsCount(Locator targetEvent) {
        String totalSeats = targetEvent.getByText("seats").innerText();
        System.out.println("Before booking total seats " + totalSeats);
        int noOfSeatsBeforeBooking = Integer.parseInt(totalSeats.split(" ")[0]);
        System.out.println(noOfSeatsBeforeBooking);
        return noOfSeatsBeforeBooking;
    }

    public BookingFormPage proceedToBooking(Locator targetEvent) {
        targetEvent.getByTestId("book-now-btn").click();
        return new BookingFormPage(page);
    }
}
