package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ComplexUIValidations {
    Playwright playwright;
    Browser browser;
    Page page;

    @BeforeMethod(alwaysRun = true)
    public void create() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
        page.setDefaultNavigationTimeout(8000);
        page.navigate("https://rahulshettyacademy.com/AutomationPractice/");
    }

    @Test(groups = "smoke")
    public void popUpValidations() {
        Locator hideUnhideTextbox = page.getByPlaceholder("Hide/Show Example");
        assertThat(hideUnhideTextbox).isVisible();
        Locator hideBtn = page.locator("#hide-textbox");
        hideBtn.click();
        assertThat(hideUnhideTextbox).isHidden();

        page.onDialog(dialog -> dialog.accept());
//        page.locator("#alertbtn").click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Alert")).click();
        page.waitForTimeout(5000);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Mouse Hover")).hover();
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Top")).click();

        FrameLocator frameLocator = page.frameLocator("#courses-iframe");
        frameLocator.getByRole(AriaRole.LINK, new FrameLocator.GetByRoleOptions().setName("Learning paths")).click();
        String textpostClick = frameLocator.locator(".inner-box h1").textContent();
        System.out.println(textpostClick);

    }

    @Test
    public void screenShot() {
        page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("screenshot.png")));
        Locator hideUnhideTextbox = page.getByPlaceholder("Hide/Show Example");
        hideUnhideTextbox.screenshot(new Locator.ScreenshotOptions().setPath(Paths.get("showContent.png")));
        Locator hideBtn = page.locator("#hide-textbox");
        hideBtn.click();
        page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("hideContent.png")));

    }
}
