package testReportingManagement;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Utility class for capturing browser screenshots and saving them to disk.
 * Works with any Selenium {@link WebDriver} that implements {@link TakesScreenshot}.
 *
 * <p><b>Usage:</b></p>
 * <pre>
 *   String path = ScreenshotUtil.capture(driver, "target/screenshots/", "LoginPage");
 *   ReportManager.getInstance().attachScreenshot(path, "Login Page Screenshot");
 * </pre>
 */
public class ScreenshotUtil {

	private static final String DEFAULT_IMAGE_EXTENSION = ".png";
	private static final String TIMESTAMP_FORMAT = "yyyyMMdd_HHmmss_SSS";

	// Private constructor to prevent instantiation
	private ScreenshotUtil() {
		throw new UnsupportedOperationException("ScreenshotUtil is a utility class and cannot be instantiated.");
	}

	/**
	 * Captures a screenshot of the current browser window and saves it to disk.
	 *
	 * @param driver        the Selenium WebDriver instance
	 * @param outputDirPath directory where the screenshot will be saved
	 * @param screenshotName base name for the screenshot file (timestamp is appended)
	 * @return absolute path of the saved screenshot file
	 * @throws ReportingException if screenshot capture or file save fails
	 */
	public static String capture(WebDriver driver, String outputDirPath, String screenshotName) {
		if (driver == null) {
			throw new ReportingException("WebDriver must not be null for screenshot capture.");
		}

		try {
			// Ensure output directory exists
			File outputDir = new File(outputDirPath);
			if (!outputDir.exists()) {
				outputDir.mkdirs();
			}

			// Capture screenshot as a temporary file
			File sourceFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

			// Build a unique file name with timestamp
			String timestamp = new SimpleDateFormat(TIMESTAMP_FORMAT).format(new Date());
			String fileName = screenshotName + "_" + timestamp + DEFAULT_IMAGE_EXTENSION;
			File destinationFile = new File(outputDir, fileName);

			// Copy to destination
			FileUtils.copyFile(sourceFile, destinationFile);

			return destinationFile.getAbsolutePath();

		} catch (IOException e) {
			throw new ReportingException("Failed to save screenshot: " + screenshotName, e);
		} catch (ClassCastException e) {
			throw new ReportingException("WebDriver does not support screenshots (TakesScreenshot).", e);
		}
	}

	/**
	 * Captures a screenshot and returns it as a Base64-encoded string.
	 * Useful for embedding screenshots directly into HTML reports.
	 *
	 * @param driver the Selenium WebDriver instance
	 * @return Base64-encoded screenshot string
	 * @throws ReportingException if screenshot capture fails
	 */
	public static String captureAsBase64(WebDriver driver) {
		if (driver == null) {
			throw new ReportingException("WebDriver must not be null for screenshot capture.");
		}

		try {
			return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
		} catch (ClassCastException e) {
			throw new ReportingException("WebDriver does not support screenshots (TakesScreenshot).", e);
		}
	}
}
