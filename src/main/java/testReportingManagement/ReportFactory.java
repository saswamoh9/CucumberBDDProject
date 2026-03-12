package testReportingManagement;

import java.util.EnumMap;
import java.util.Map;

/**
 * Factory class that creates the appropriate {@link ReportStrategy} implementation
 * based on the requested {@link ReportType}.
 *
 * <p><b>Design Patterns:</b></p>
 * <ul>
 *   <li><b>Factory Pattern</b> — encapsulates creation logic for reporting strategies.</li>
 *   <li><b>Flyweight</b> — caches strategy instances to avoid redundant object creation.</li>
 * </ul>
 *
 * <p><b>Usage:</b></p>
 * <pre>
 *   ReportStrategy strategy = ReportFactory.getStrategy(ReportType.EXTENT);
 *   strategy.initReport("Smoke Tests", "target/reports/");
 * </pre>
 */
public class ReportFactory {

	/** Cache of strategy instances — one per report type. */
	private static final Map<ReportType, ReportStrategy> strategyCache = new EnumMap<>(ReportType.class);

	// Private constructor to prevent instantiation
	private ReportFactory() {
		throw new UnsupportedOperationException("ReportFactory is a utility class and cannot be instantiated.");
	}

	/**
	 * Returns the appropriate {@link ReportStrategy} for the given report type.
	 * Strategy instances are cached and reused.
	 *
	 * @param reportType the type of report (EXTENT, LOG4J, ALLURE)
	 * @return a ReportStrategy implementation for the specified type
	 * @throws IllegalArgumentException if reportType is null or unsupported
	 */
	public static ReportStrategy getStrategy(ReportType reportType) {
		if (reportType == null) {
			throw new IllegalArgumentException(
					"ReportType must not be null. Supported types: EXTENT, LOG4J, ALLURE");
		}

		return strategyCache.computeIfAbsent(reportType, ReportFactory::createStrategy);
	}

	/**
	 * Creates a new strategy instance for the given report type.
	 *
	 * @param reportType the report type
	 * @return a new ReportStrategy instance
	 */
	private static ReportStrategy createStrategy(ReportType reportType) {
		switch (reportType) {
		case EXTENT:
			return new ExtentReportStrategy();
		case LOG4J:
			return new Log4jReportStrategy();
		case ALLURE:
			return new AllureReportStrategy();
		default:
			throw new IllegalArgumentException("Unsupported ReportType: " + reportType);
		}
	}
}
