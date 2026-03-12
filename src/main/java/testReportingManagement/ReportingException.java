package testReportingManagement;

/**
 * Custom exception thrown when a test reporting operation fails.
 * Wraps the underlying cause for easier debugging.
 */
public class ReportingException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ReportingException(String message) {
		super(message);
	}

	public ReportingException(String message, Throwable cause) {
		super(message, cause);
	}
}
