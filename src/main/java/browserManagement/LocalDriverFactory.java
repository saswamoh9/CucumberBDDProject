package browserManagement;

/**
 * Concrete Abstract Factory for LOCAL execution.
 * Returns local browser driver factories (ChromeDriver, FirefoxDriver).
 */
public class LocalDriverFactory implements DriverAbstractFactory {

	@Override
	public BrowserManager createChromeDriver() {
		return new ChromeDriverFactory();
	}

	@Override
	public BrowserManager createFirefoxDriver() {
		return new FirefoxDriverFactory();
	}
}
