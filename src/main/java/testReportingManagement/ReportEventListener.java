package testReportingManagement;

/**
 * Observer interface for receiving test reporting lifecycle events.
 *
 * <p><b>Design Pattern:</b> Observer Pattern — allows external components (e.g. dashboards,
 * notification services, custom loggers) to react to test events without modifying
 * the core reporting logic.</p>
 *
 * <p>Register listeners with {@link ReportManager#addListener(ReportEventListener)}.</p>
 *
 * <p><b>Usage:</b></p>
 * <pre>
 *   ReportManager.getInstance().addListener(new ReportEventListener() {
 *       {@literal @}Override
 *       public void onTestStart(String testName) {
 *           System.out.println("Test started: " + testName);
 *       }
 *       // ... other callbacks
 *   });
 * </pre>
 */
public interface ReportEventListener {

	/**
	 * Called when a new test case is started.
	 *
	 * @param testName the name of the test
	 */
	void onTestStart(String testName);

	/**
	 * Called when a status entry is logged for a test.
	 *
	 * @param testName the name of the current test
	 * @param status   the reported status
	 * @param message  the log message
	 */
	void onStatusLogged(String testName, ReportStatus status, String message);

	/**
	 * Called when a test case is ended.
	 *
	 * @param testName the name of the test that ended
	 */
	void onTestEnd(String testName);

	/**
	 * Called when the entire report is flushed / finalised.
	 */
	void onReportFlushed();
}
