package browserManagement;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

public class FirefoxDriverFactory implements BrowserManager{

	@Override
	public WebDriver createDriver() {
		return new FirefoxDriver();
	}

}
