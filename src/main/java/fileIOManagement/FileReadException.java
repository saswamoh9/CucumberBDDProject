package fileIOManagement;

/**
 * Custom exception thrown when a file reading operation fails.
 * Wraps the underlying cause for easier debugging.
 */
public class FileReadException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public FileReadException(String message) {
		super(message);
	}

	public FileReadException(String message, Throwable cause) {
		super(message, cause);
	}
}
