package ui;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class OrderAppUITest {

    // Replace this value with your actual university student number.
    private static final String STUDENT_ID = "REPLACE_WITH_YOUR_STUDENT_ID";

    @Test
    public void userCanPlaceOrderSuccessfully() {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                    .setHeadless(true)
            );

            Page page = browser.newPage();

            page.navigate("http://localhost:8080");

            page.getByLabel("Customer ID").fill("C-1");
            page.getByLabel("Quantity").fill("2");
            page.getByLabel("Unit price").fill("60");

            page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Place order")
            ).click();

            assertThat(page.locator("#result")).containsText("PAID");
            assertThat(page.locator("#result")).containsText("108");

            browser.close();
        }
    }

    @Test
    public void userSeesErrorWhenQuantityIsInvalid() {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                    .setHeadless(true)
            );

            Page page = browser.newPage();

            page.navigate("http://localhost:8080");

            page.getByLabel("Customer ID").fill("C-1");
            page.getByLabel("Quantity").fill("0");
            page.getByLabel("Unit price").fill("20");

            page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Place order")
            ).click();

            assertThat(page.locator("#result"))
                .containsText("Request rejected: Quantity must be positive");

            browser.close();
        }
    }
}
