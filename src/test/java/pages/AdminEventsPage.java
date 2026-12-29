package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class AdminEventsPage {
    Page page;
    private static final String eventTitle = "#event-title-input";
    private static final String eventFormTextArea = "#admin-event-form textarea";
    private static final String categorySelect = "Category";
    private static final String cityLabel = "City";
    private static final String venueLabel = "Venue";
    private static final String eventDateAndTime = "Event Date & Time";
    private static final String priceLabel = "Price ($)";
    private static final String totalSeatsLabel = "Total Seats";

    public AdminEventsPage(Page page) {
        this.page = page;
    }

    public void goTo() {
        page.navigate("https://eventhub.rahulshettyacademy.com/admin/events");
    }

    public void createEvent(String title, String eventForm, String selectCategory, String city, String venue, String date, String price, String totalSeats) {

        page.locator(eventTitle).fill(title);
        page.locator(eventFormTextArea).fill(eventForm);
        page.getByLabel(categorySelect).selectOption(selectCategory);
        page.getByLabel(cityLabel).fill(city);
        page.getByLabel(venueLabel).fill(venue);
        page.getByLabel(eventDateAndTime).fill(date);
        page.getByLabel(priceLabel).fill(price);
        page.getByLabel(totalSeatsLabel).fill(totalSeats);

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("+ Add Event")).click(new Locator.ClickOptions().setTimeout(4000));
        assertThat(page.getByText("Event created!")).isVisible();

    }
}
