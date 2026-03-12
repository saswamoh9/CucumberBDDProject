package browserManagement;

/**
 * Abstract Factory interface.
 * Each concrete factory (Local, Cloud) knows how to create
 * browser-specific drivers for its execution environment.
 */
public interface DriverAbstractFactory {

	BrowserManager createChromeDriver();

	BrowserManager createFirefoxDriver();
}
