package browserManagement;

/**
 * Concrete Abstract Factory for CLOUD execution.
 * Returns remote/cloud browser driver factories (BrowserStack, Selenium Grid, etc.)
 */
public class CloudDriverFactory implements DriverAbstractFactory {

	@Override
	public BrowserManager createChromeDriver() {
		return new CloudChromeDriverFactory();
	}

	@Override
	public BrowserManager createFirefoxDriver() {
		return new CloudFirefoxDriverFactory();
	}
}
