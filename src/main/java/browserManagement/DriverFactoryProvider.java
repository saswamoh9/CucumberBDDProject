package browserManagement;

/**
 * Provider that returns the correct Abstract Factory (Local or Cloud)
 * based on the ExecutionType.
 * 
 * This is the entry point for the Abstract Factory Pattern.
 * 
 * Usage:
 *   DriverAbstractFactory factory = DriverFactoryProvider.getDriverFactory(ExecutionType.LOCAL);
 *   BrowserManager browser = factory.createChromeDriver();
 *   WebDriver driver = browser.createDriver();
 */
public class DriverFactoryProvider {

	public static DriverAbstractFactory getDriverFactory(ExecutionType executionType) {
		if (executionType == null) {
			throw new IllegalArgumentException("ExecutionType cannot be null");
		}
		switch (executionType) {
		case LOCAL:
			return new LocalDriverFactory();
		case CLOUD:
			return new CloudDriverFactory();
		default:
			throw new IllegalArgumentException("Unsupported ExecutionType: " + executionType);
		}
	}
}
