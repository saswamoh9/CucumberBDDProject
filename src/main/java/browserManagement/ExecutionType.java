package browserManagement;

/**
 * Enum to define the execution environment.
 * LOCAL  - Runs tests on the local machine using local browser drivers.
 * CLOUD  - Runs tests on a remote grid (BrowserStack / Selenium Grid / LambdaTest etc.)
 */
public enum ExecutionType {
	LOCAL,
	CLOUD
}
