package browserManagement;

/**
 * Refactored to use the Abstract Factory Pattern.
 * Now supports both LOCAL and CLOUD (BrowserStack/Grid) execution.
 *
 * Usage:
 *   BrowserManager browser = BrowserFactory.getBrowserDriver(ExecutionType.LOCAL, BrowserType.CHROME);
 *   WebDriver driver = browser.createDriver();
 */
public class BrowserFactory {

	/**
	 * Returns the appropriate BrowserManager based on execution environment and browser type.
	 *
	 * @param executionType LOCAL or CLOUD
	 * @param browserType   CHROME, FIREFOX, etc.
	 * @return BrowserManager that can create the requested WebDriver
	 */
	public static BrowserManager getBrowserDriver(ExecutionType executionType, BrowserType browserType) {
		if (executionType == null) {
			throw new IllegalArgumentException("Provide proper ExecutionType (LOCAL or CLOUD)");
		}
		if (browserType == null) {
			throw new IllegalArgumentException("Provide proper BrowserType");
		}

		// Step 1: Get the correct Abstract Factory (Local or Cloud)
		DriverAbstractFactory driverFactory = DriverFactoryProvider.getDriverFactory(executionType);

		// Step 2: Use the Abstract Factory to create the browser-specific driver
		switch (browserType) {
		case CHROME:
			return driverFactory.createChromeDriver();
		case FIREFOX:
			return driverFactory.createFirefoxDriver();
		default:
			throw new IllegalArgumentException("Unsupported BrowserType: " + browserType);
		}
	}
}
