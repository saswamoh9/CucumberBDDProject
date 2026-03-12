package testReportingManagement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Singleton manager that orchestrates test reporting across one or more
 * {@link ReportStrategy} implementations simultaneously and notifies
 * registered {@link ReportEventListener} observers on every lifecycle event.
 *
 * <p><b>Design Patterns:</b></p>
 * <ul>
 *   <li><b>Singleton</b> — ensures a single, global point of access to the reporting engine.</li>
 *   <li><b>Observer</b> — broadcasts test events to all registered listeners.</li>
 *   <li><b>Composite-like delegation</b> — delegates every call to all active strategies.</li>
 * </ul>
 *
 * <p><b>Usage:</b></p>
 * <pre>
 *   ReportManager manager = ReportManager.getInstance();
 *
 *   // Add one or more strategies
 *   manager.addStrategy(ReportFactory.getStrategy(ReportType.EXTENT));
 *   manager.addStrategy(ReportFactory.getStrategy(ReportType.LOG4J));
 *
 *   // Optionally register observers
 *   manager.addListener(myCustomListener);
 *
 *   // Lifecycle
 *   manager.initReports("Regression Suite", "target/reports/");
 *   manager.startTest("LoginTest", "Validates user login");
 *   manager.logStatus(ReportStatus.PASS, "Login succeeded");
 *   manager.endTest();
 *   manager.flushReports();
 * </pre>
 *
 * <p><b>Thread safety:</b> The current test name is stored in a {@link ThreadLocal}
 * so parallel tests can operate independently.</p>
 */
public class ReportManager {

	// ─── Singleton (Bill Pugh Holder idiom) ───────────────────────────

	private ReportManager() {
		// private constructor to enforce singleton
	}

	/**
	 * Static inner helper class for lazy, thread-safe singleton initialisation.
	 */
	private static class Holder {
		private static final ReportManager INSTANCE = new ReportManager();
	}

	/**
	 * Returns the single {@link ReportManager} instance.
	 *
	 * @return the ReportManager singleton
	 */
	public static ReportManager getInstance() {
		return Holder.INSTANCE;
	}

	// ─── State ────────────────────────────────────────────────────────

	private final List<ReportStrategy> strategies = Collections.synchronizedList(new ArrayList<>());
	private final List<ReportEventListener> listeners = Collections.synchronizedList(new ArrayList<>());
	private final ThreadLocal<String> currentTestName = new ThreadLocal<>();

	// ─── Strategy management ──────────────────────────────────────────

	/**
	 * Registers a reporting strategy. Multiple strategies can be active simultaneously.
	 *
	 * @param strategy the ReportStrategy to add
	 */
	public void addStrategy(ReportStrategy strategy) {
		if (strategy == null) {
			throw new IllegalArgumentException("ReportStrategy must not be null.");
		}
		strategies.add(strategy);
	}

	/**
	 * Removes a previously registered strategy.
	 *
	 * @param strategy the ReportStrategy to remove
	 */
	public void removeStrategy(ReportStrategy strategy) {
		strategies.remove(strategy);
	}

	/**
	 * Removes all registered strategies.
	 */
	public void clearStrategies() {
		strategies.clear();
	}

	// ─── Observer management ──────────────────────────────────────────

	/**
	 * Registers an event listener to receive test lifecycle notifications.
	 *
	 * @param listener the ReportEventListener to add
	 */
	public void addListener(ReportEventListener listener) {
		if (listener == null) {
			throw new IllegalArgumentException("ReportEventListener must not be null.");
		}
		listeners.add(listener);
	}

	/**
	 * Removes a previously registered listener.
	 *
	 * @param listener the ReportEventListener to remove
	 */
	public void removeListener(ReportEventListener listener) {
		listeners.remove(listener);
	}

	/**
	 * Removes all registered listeners.
	 */
	public void clearListeners() {
		listeners.clear();
	}

	// ─── Reporting lifecycle (delegates to all strategies) ────────────

	/**
	 * Initialises all registered strategies.
	 *
	 * @param reportName    the display name for the report suite
	 * @param outputDirPath directory for report artefacts
	 */
	public void initReports(String reportName, String outputDirPath) {
		for (ReportStrategy strategy : strategies) {
			strategy.initReport(reportName, outputDirPath);
		}
	}

	/**
	 * Starts a new test on all strategies and notifies listeners.
	 *
	 * @param testName    unique name for the test case
	 * @param description brief description
	 */
	public void startTest(String testName, String description) {
		currentTestName.set(testName);
		for (ReportStrategy strategy : strategies) {
			strategy.startTest(testName, description);
		}
		notifyTestStart(testName);
	}

	/**
	 * Logs a status message on all strategies and notifies listeners.
	 *
	 * @param status  the test status
	 * @param message descriptive message
	 */
	public void logStatus(ReportStatus status, String message) {
		for (ReportStrategy strategy : strategies) {
			strategy.logStatus(status, message);
		}
		notifyStatusLogged(getTestName(), status, message);
	}

	/**
	 * Logs a status message with a Throwable on all strategies and notifies listeners.
	 *
	 * @param status    the test status
	 * @param message   descriptive message
	 * @param throwable the exception or error
	 */
	public void logStatus(ReportStatus status, String message, Throwable throwable) {
		for (ReportStrategy strategy : strategies) {
			strategy.logStatus(status, message, throwable);
		}
		notifyStatusLogged(getTestName(), status, message);
	}

	/**
	 * Attaches a screenshot on all strategies.
	 *
	 * @param screenshotPath file path to the screenshot
	 * @param title          caption
	 */
	public void attachScreenshot(String screenshotPath, String title) {
		for (ReportStrategy strategy : strategies) {
			strategy.attachScreenshot(screenshotPath, title);
		}
	}

	/**
	 * Ends the current test on all strategies and notifies listeners.
	 */
	public void endTest() {
		String testName = getTestName();
		for (ReportStrategy strategy : strategies) {
			strategy.endTest();
		}
		notifyTestEnd(testName);
		currentTestName.remove();
	}

	/**
	 * Flushes all strategies and notifies listeners.
	 */
	public void flushReports() {
		for (ReportStrategy strategy : strategies) {
			strategy.flushReport();
		}
		notifyReportFlushed();
	}

	// ─── Observer notification helpers ────────────────────────────────

	private void notifyTestStart(String testName) {
		for (ReportEventListener listener : listeners) {
			listener.onTestStart(testName);
		}
	}

	private void notifyStatusLogged(String testName, ReportStatus status, String message) {
		for (ReportEventListener listener : listeners) {
			listener.onStatusLogged(testName, status, message);
		}
	}

	private void notifyTestEnd(String testName) {
		for (ReportEventListener listener : listeners) {
			listener.onTestEnd(testName);
		}
	}

	private void notifyReportFlushed() {
		for (ReportEventListener listener : listeners) {
			listener.onReportFlushed();
		}
	}

	private String getTestName() {
		String name = currentTestName.get();
		return (name != null) ? name : "UNKNOWN_TEST";
	}
}
