package browserManagement;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

/**
 * Creates a Firefox WebDriver on a remote cloud/grid environment
 * (BrowserStack, Selenium Grid, LambdaTest, etc.)
 */
public class CloudFirefoxDriverFactory implements BrowserManager {

	private static final String GRID_URL = "https://hub-cloud.browserstack.com/wd/hub";
	// Replace with your BrowserStack / Grid credentials or read from config
	private static final String USERNAME = "YOUR_USERNAME";
	private static final String ACCESS_KEY = "YOUR_ACCESS_KEY";

	@Override
	public WebDriver createDriver() {
		FirefoxOptions options = new FirefoxOptions();

		Map<String, Object> bstackOptions = new HashMap<>();
		bstackOptions.put("os", "Windows");
		bstackOptions.put("osVersion", "11");
		bstackOptions.put("browserVersion", "latest");
		bstackOptions.put("userName", USERNAME);
		bstackOptions.put("accessKey", ACCESS_KEY);
		options.setCapability("bstack:options", bstackOptions);

		try {
			return new RemoteWebDriver(new URL(GRID_URL), options);
		} catch (MalformedURLException e) {
			throw new RuntimeException("Invalid Grid/Cloud URL: " + GRID_URL, e);
		}
	}
}
