package browserManagement;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class ChromeDriverFactory implements BrowserManager{

	@Override
	public WebDriver createDriver() {
		return new ChromeDriver();
	}

}
