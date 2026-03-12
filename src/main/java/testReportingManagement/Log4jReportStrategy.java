package testReportingManagement;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Concrete strategy for test reporting using Apache Log4j2.
 *
 * <p>Translates every reporting call into structured log statements.
 * This is ideal for CI/CD pipelines where console and file-based logging
 * is more practical than HTML reports.</p>
 *
 * <p><b>Design Pattern:</b> Strategy Pattern (implements {@link ReportStrategy})</p>
 *
 * <p><b>Prerequisite:</b> A valid {@code log4j2.xml} configuration file must be
 * on the classpath. If none is present, Log4j2 falls back to its default config.</p>
 */
public class Log4jReportStrategy implements ReportStrategy {

	private Logger logger;
	private final ThreadLocal<String> currentTestName = new ThreadLocal<>();

	/**
	 * Initialises the Log4j2 logger for the report.
	 *
	 * @param reportName    used as the logger name for traceability
	 * @param outputDirPath informational — Log4j2 output is controlled by log4j2.xml
	 */
	@Override
	public void initReport(String reportName, String outputDirPath) {
		logger = LogManager.getLogger(reportName);
		logger.info("=== Report initialised: {} | Output dir: {} ===", reportName, outputDirPath);
	}

	/**
	 * Logs the start of a new test case.
	 *
	 * @param testName    unique test name
	 * @param description brief description
	 */
	@Override
	public void startTest(String testName, String description) {
		ensureInitialised();
		currentTestName.set(testName);
		logger.info("────────────────────────────────────────");
		logger.info("▶ START TEST: {} — {}", testName, description);
		logger.info("────────────────────────────────────────");
	}

	/**
	 * Logs a status message for the current test.
	 *
	 * @param status  the test status
	 * @param message log message
	 */
	@Override
	public void logStatus(ReportStatus status, String message) {
		ensureInitialised();
		String testName = getTestName();
		switch (status) {
		case PASS:
			logger.info("[PASS] [{}] {}", testName, message);
			break;
		case FAIL:
			logger.error("[FAIL] [{}] {}", testName, message);
			break;
		case SKIP:
			logger.warn("[SKIP] [{}] {}", testName, message);
			break;
		case WARNING:
			logger.warn("[WARN] [{}] {}", testName, message);
			break;
		case INFO:
		default:
			logger.info("[INFO] [{}] {}", testName, message);
			break;
		}
	}

	/**
	 * Logs a status message along with a Throwable.
	 *
	 * @param status    the test status
	 * @param message   log message
	 * @param throwable the exception or error
	 */
	@Override
	public void logStatus(ReportStatus status, String message, Throwable throwable) {
		ensureInitialised();
		String testName = getTestName();
		switch (status) {
		case FAIL:
			logger.error("[FAIL] [{}] {} — Exception: {}", testName, message, throwable.getMessage(), throwable);
			break;
		case WARNING:
			logger.warn("[WARN] [{}] {} — Exception: {}", testName, message, throwable.getMessage(), throwable);
			break;
		default:
			logger.info("[{}] [{}] {} — Exception: {}", status, testName, message, throwable.getMessage(), throwable);
			break;
		}
	}

	/**
	 * Logs the screenshot path (Log4j cannot embed images, so the path is recorded).
	 *
	 * @param screenshotPath file path to the screenshot
	 * @param title          caption
	 */
	@Override
	public void attachScreenshot(String screenshotPath, String title) {
		ensureInitialised();
		logger.info("[SCREENSHOT] [{}] {} — {}", getTestName(), title, screenshotPath);
	}

	/**
	 * Logs the end of the current test case.
	 */
	@Override
	public void endTest() {
		ensureInitialised();
		logger.info("◼ END TEST: {}", getTestName());
		currentTestName.remove();
	}

	/**
	 * Logs that the report session is complete. No file flush is needed for Log4j.
	 */
	@Override
	public void flushReport() {
		if (logger != null) {
			logger.info("=== Report flushed ===");
		}
	}

	// ─── Private helpers ──────────────────────────────────────────────

	private void ensureInitialised() {
		if (logger == null) {
			throw new ReportingException("Log4j logger not initialised. Call initReport() first.");
		}
	}

	private String getTestName() {
		String name = currentTestName.get();
		return (name != null) ? name : "UNKNOWN_TEST";
	}
}
