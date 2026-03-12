package testReportingManagement;

/**
 * Enum representing test execution statuses used across all reporting strategies.
 * Provides a unified status model independent of the underlying reporting library.
 */
public enum ReportStatus {
	/** Test step or test case passed successfully */
	PASS,
	/** Test step or test case failed */
	FAIL,
	/** Test step or test case was skipped */
	SKIP,
	/** Informational log entry */
	INFO,
	/** Warning log entry — non-fatal issue */
	WARNING
}
