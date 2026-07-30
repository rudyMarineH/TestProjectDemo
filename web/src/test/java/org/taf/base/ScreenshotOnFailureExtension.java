package org.taf.base;

import com.microsoft.playwright.Page;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Takes a full-page screenshot on test failure.
 *
 * Uses TestExecutionExceptionHandler (not TestWatcher) so the screenshot is captured
 * DURING the test — before @AfterEach closes the browser context.
 * TestWatcher.testFailed() fires after @AfterEach, at which point the page is already closed.
 */
public class ScreenshotOnFailureExtension implements TestExecutionExceptionHandler {

    @Override
    public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
        context.getTestInstance()
                .filter(instance -> instance instanceof BaseWebTest)
                .map(instance -> ((BaseWebTest) instance).page)
                .ifPresent(page -> saveScreenshot(page, context.getDisplayName()));
        throw throwable; // re-throw so the test still fails
    }

    private void saveScreenshot(Page page, String testName) {
        try {
            String safeName = testName.replaceAll("[^a-zA-Z0-9_-]", "_");
            Path dir = Paths.get("target", "screenshots");
            Files.createDirectories(dir);
            Path file = dir.resolve(safeName + ".png");
            page.screenshot(new Page.ScreenshotOptions().setPath(file).setFullPage(true));
            System.out.println("[Screenshot] " + file.toAbsolutePath());
        } catch (Exception e) {
            System.err.println("[Screenshot] failed to capture: " + e.getMessage());
        }
    }
}
