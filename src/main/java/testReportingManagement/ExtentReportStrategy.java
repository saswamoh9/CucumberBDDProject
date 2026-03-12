package testReportingManagement;

import java.io.File;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

/**
 * Concrete strategy for generating HTML test reports using ExtentReports 5 (Spark reporter).
 *
 * <p>Produces a rich, interactive HTML report with pass/fail/skip status,
 * screenshots, and exception details.</p>
 *
 * <p><b>Design Pattern:</b> Strategy Pattern (implements {@link ReportStrategy})</p>
 *
 * <p><b>Thread safety:</b> Uses {@link ThreadLocal} to isolate ExtentTest instances
 * across parallel test threads.</p>
 */
public class ExtentReportStrategy implements ReportStrategy {

	private ExtentReports extentReports;
	private final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

	/**
	 * Initialises ExtentReports with a SparkReporter targeting the given output directory.
	 *
	 * @param reportName    title shown in the HTML report header
	 * @param outputDirPath directory where the report HTML file will be created
	 */
	@Override
	public void initReport(String reportName, String outputDirPath) {
		try {
			File outputDir = new File(outputDirPath);
			if (!outputDir.exists()) {
				outputDir.mkdirs();
			}

			String reportFilePath = outputDirPath + File.separator + "ExtentReport.html";

			ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportFilePath);
			sparkReporter.config().setDocumentTitle(reportName);
			sparkReporter.config().setReportName(reportName);
			sparkReporter.config().setTheme(Theme.STANDARD);
			sparkReporter.config().setEncoding("UTF-8");

			extentReports = new ExtentReports();
			extentReports.attachReporter(sparkReporter);
			extentReports.setSystemInfo("OS", System.getProperty("os.name"));
			extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));

		} catch (Exception e) {
			throw new ReportingException("Failed to initialise ExtentReports: " + e.getMessage(), e);
		}
	}

	/**
	 * Creates a new test node in the Extent report.
	 *
	 * @param testName    unique name for the test case
	 * @param description brief description of the test
	 */
	@Override
	public void startTest(String testName, String description) {
		if (extentReports == null) {
			throw new ReportingException("ExtentReports not initialised. Call initReport() first.");
		}
		ExtentTest test = extentReports.createTest(testName, description);
		extentTest.set(test);
	}

	/**
	 * Logs a status message on the current ExtentTest node.
	 *
	 * @param status  the test status
	 * @param message descriptive log message
	 */
	@Override
	public void logStatus(ReportStatus status, String message) {
		ExtentTest test = getCurrentTest();
		test.log(mapStatus(status), message);
	}

	/**
	 * Logs a status message with an attached Throwable on the current ExtentTest node.
	 *
	 * @param status    the test status
	 * @param message   descriptive log message
	 * @param throwable the throwable to include
	 */
	@Override
	public void logStatus(ReportStatus status, String message, Throwable throwable) {
		ExtentTest test = getCurrentTest();
		test.log(mapStatus(status), message);
		test.log(mapStatus(status), throwable);
	}

	/**
	 * Attaches a screenshot to the current ExtentTest node.
	 *
	 * @param screenshotPath file path to the screenshot image
	 * @param title          caption for the screenshot
	 */
	@Override
	public void attachScreenshot(String screenshotPath, String title) {
		ExtentTest test = getCurrentTest();
		try {
			test.info(title, MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
		} catch (Exception e) {
			throw new ReportingException("Failed to attach screenshot: " + screenshotPath, e);
		}
	}

	/**
	 * Marks the current test as ended by removing the thread-local ExtentTest reference.
	 */
	@Override
	public void endTest() {
		extentTest.remove();
	}

	/**
	 * Flushes all buffered data and writes the HTML report file.
	 */
	@Override
	public void flushReport() {
		if (extentReports != null) {
			extentReports.flush();
		}
	}

	// ─── Private helpers ──────────────────────────────────────────────

	/**
	 * Returns the ExtentTest for the current thread.
	 *
	 * @throws ReportingException if no test has been started on this thread
	 */
	private ExtentTest getCurrentTest() {
		ExtentTest test = extentTest.get();
		if (test == null) {
			throw new ReportingException("No test started on current thread. Call startTest() first.");
		}
		return test;
	}

	/**
	 * Maps the framework-agnostic {@link ReportStatus} to ExtentReports' {@link Status}.
	 */
	private Status mapStatus(ReportStatus status) {
		switch (status) {
		case PASS:
			return Status.PASS;
		case FAIL:
			return Status.FAIL;
		case SKIP:
			return Status.SKIP;
		case WARNING:
			return Status.WARNING;
		case INFO:
		default:
			return Status.INFO;
		}
	}
}
