package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginPage {
    Page page;
    String qa_URL;

    //private= no class can modify its value, static = same memory allocation, final= constant
    private static final String email_placeholder = "you@email.com";
    private static final String password_label = "Password";

    public LoginPage(Page page, String base_url) {
        this.page = page;
        this.qa_URL = base_url;

    }

    public DashboardPage loginToApplication() {
        page.navigate(qa_URL);
        page.setDefaultTimeout(8000); //works only on locator level , not assertions
        PlaywrightAssertions.setDefaultAssertionTimeout(3000);

        System.out.println(page.title());
        assertThat(page).hasTitle("EventHub — Discover & Book Events");

        page.getByPlaceholder(email_placeholder).fill("prity@gmail.com");
        page.getByLabel(password_label).fill("Pass@123");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
//if you are sure that after login page, dashboard page is fetched

        DashboardPage dashboardPage = new DashboardPage(page);
        return dashboardPage;
    }
}
