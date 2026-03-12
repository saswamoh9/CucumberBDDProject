package fileIOManagement;

import java.util.EnumMap;
import java.util.Map;

/**
 * Factory class that creates the appropriate {@link FileReaderStrategy} implementation
 * based on the requested {@link FileType}.
 *
 * <p><b>Design Patterns:</b></p>
 * <ul>
 *   <li><b>Factory Pattern</b> — encapsulates object creation logic and returns the correct reader.</li>
 *   <li><b>Strategy Pattern</b> — all readers implement a common interface for interchangeable usage.</li>
 * </ul>
 *
 * <p><b>Usage:</b></p>
 * <pre>
 *   // Get a reader for Excel files
 *   FileReaderStrategy reader = FileReaderFactory.getReader(FileType.EXCEL);
 *   List&lt;Map&lt;String, String&gt;&gt; data = reader.readFile("testdata/users.xlsx");
 *
 *   // Get a reader for JSON files
 *   FileReaderStrategy jsonReader = FileReaderFactory.getReader(FileType.JSON);
 *   String value = jsonReader.readValue("config/settings.json", "browser");
 * </pre>
 */
public class FileReaderFactory {

	/** Cache of reader instances — one per file type (flyweight). */
	private static final Map<FileType, FileReaderStrategy> readerCache = new EnumMap<>(FileType.class);

	// Private constructor to prevent instantiation
	private FileReaderFactory() {
		throw new UnsupportedOperationException("FileReaderFactory is a utility class and cannot be instantiated.");
	}

	/**
	 * Returns the appropriate {@link FileReaderStrategy} for the given file type.
	 * Reader instances are cached and reused (thread-safe for read-only usage).
	 *
	 * @param fileType the type of file to read (EXCEL, JSON, PROPERTIES, CSV, XML)
	 * @return a FileReaderStrategy implementation for the specified type
	 * @throws IllegalArgumentException if fileType is null or unsupported
	 */
	public static FileReaderStrategy getReader(FileType fileType) {
		if (fileType == null) {
			throw new IllegalArgumentException("FileType must not be null. Supported types: EXCEL, JSON, PROPERTIES, CSV, XML");
		}

		return readerCache.computeIfAbsent(fileType, FileReaderFactory::createReader);
	}

	/**
	 * Creates a new reader instance for the given file type.
	 *
	 * @param fileType the file type
	 * @return a new FileReaderStrategy instance
	 */
	private static FileReaderStrategy createReader(FileType fileType) {
		switch (fileType) {
		case EXCEL:
			return new ExcelFileReader();
		case JSON:
			return new JsonFileReader();
		case PROPERTIES:
			return new PropertiesFileReader();
		case CSV:
			return new CsvFileReader();
		case XML:
			return new XmlFileReader();
		default:
			throw new IllegalArgumentException("Unsupported FileType: " + fileType);
		}
	}
}
