package testReportingManagement;

/**
 * Enum representing supported test reporting frameworks.
 * Used by {@link ReportFactory} to create the appropriate {@link ReportStrategy}.
 */
public enum ReportType {
	/** ExtentReports with Spark HTML reporter */
	EXTENT,
	/** Log4j2 logging-based reporting */
	LOG4J,
	/** Allure reporting framework */
	ALLURE
}
