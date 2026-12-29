package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class BookingFormPage {
    Page page;

    private static final String fullNameLabel = "Full Name";
    private static final String emailIDLabel = "you@email.com";
    private static final String phoneNumberLabel = "Phone Number";

    public BookingFormPage(Page page) {
        this.page = page;
    }

    public void fillAndConfirm(String fullName, String emailID, String phoneNumber) {

        page.getByLabel(fullNameLabel).fill(fullName);
        page.getByPlaceholder(emailIDLabel).fill(emailID);
        page.getByLabel(phoneNumberLabel).fill(phoneNumber);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Confirm Booking")).click();
    }
}
