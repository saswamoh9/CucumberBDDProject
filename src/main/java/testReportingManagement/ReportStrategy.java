package testReportingManagement;

/**
 * Strategy interface for test reporting frameworks.
 * Each concrete implementation adapts a specific reporting library
 * (ExtentReports, Log4j, Allure) behind a unified API.
 *
 * <p><b>Design Pattern:</b> Strategy Pattern — allows interchangeable reporting
 * implementations that can be swapped at runtime without changing calling code.</p>
 *
 * <p><b>Usage:</b></p>
 * <pre>
 *   ReportStrategy report = ReportFactory.getStrategy(ReportType.EXTENT);
 *   report.initReport("Test Suite Report", "target/reports/");
 *   report.startTest("LoginTest", "Verify user login functionality");
 *   report.logStatus(ReportStatus.PASS, "Navigated to login page");
 *   report.attachScreenshot("path/to/screenshot.png", "Login Page");
 *   report.endTest();
 *   report.flushReport();
 * </pre>
 *
 * @see ExtentReportStrategy
 * @see Log4jReportStrategy
 * @see AllureReportStrategy
 */
public interface ReportStrategy {

	/**
	 * Initialises the reporting engine and sets up the output location.
	 *
	 * @param reportName     the display name of the report / test suite
	 * @param outputDirPath  directory where report artefacts will be written
	 * @throws ReportingException if initialisation fails
	 */
	void initReport(String reportName, String outputDirPath);

	/**
	 * Starts a new test entry in the report.
	 *
	 * @param testName    unique name for the test case
	 * @param description brief description of the test
	 * @throws ReportingException if the test cannot be started
	 */
	void startTest(String testName, String description);

	/**
	 * Logs a status message against the current test.
	 *
	 * @param status  the test status ({@link ReportStatus})
	 * @param message descriptive message for the log entry
	 * @throws ReportingException if logging fails
	 */
	void logStatus(ReportStatus status, String message);

	/**
	 * Logs a status message along with a {@link Throwable} (e.g. assertion error or exception).
	 *
	 * @param status    the test status ({@link ReportStatus})
	 * @param message   descriptive message for the log entry
	 * @param throwable the throwable to attach to the log entry
	 * @throws ReportingException if logging fails
	 */
	void logStatus(ReportStatus status, String message, Throwable throwable);

	/**
	 * Attaches a screenshot image to the current test entry.
	 *
	 * @param screenshotPath path to the screenshot image file
	 * @param title          caption / title for the screenshot
	 * @throws ReportingException if the screenshot cannot be attached
	 */
	void attachScreenshot(String screenshotPath, String title);

	/**
	 * Marks the current test as ended. Must be called after each test case completes.
	 */
	void endTest();

	/**
	 * Flushes all buffered report data and writes the final output.
	 * Must be called at the very end of the suite to generate the report files.
	 *
	 * @throws ReportingException if the report cannot be flushed
	 */
	void flushReport();
}
