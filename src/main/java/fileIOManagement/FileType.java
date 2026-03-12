package fileIOManagement;

/**
 * Enum representing supported file types for reading operations.
 * Used by FileReaderFactory to determine the appropriate reader strategy.
 */
public enum FileType {
	EXCEL,
	JSON,
	PROPERTIES,
	CSV,
	XML
}
