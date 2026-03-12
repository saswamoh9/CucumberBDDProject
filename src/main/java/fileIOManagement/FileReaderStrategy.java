package fileIOManagement;

import java.util.List;
import java.util.Map;

/**
 * Strategy interface for reading different file formats.
 * Each concrete implementation handles a specific file type (Excel, JSON, CSV, etc.).
 *
 * <p><b>Design Pattern:</b> Strategy Pattern — allows interchangeable file reading algorithms.</p>
 *
 * <p><b>Usage:</b></p>
 * <pre>
 *   FileReaderStrategy reader = FileReaderFactory.getReader(FileType.EXCEL);
 *   List&lt;Map&lt;String, String&gt;&gt; data = reader.readFile("path/to/file.xlsx");
 *   String value = reader.readValue("path/to/file.xlsx", "keyOrHeader");
 * </pre>
 */
public interface FileReaderStrategy {

	/**
	 * Reads the entire file and returns the data as a list of key-value maps.
	 * Each map represents a row/record with column-header (or key) mapped to its value.
	 *
	 * @param filePath absolute or relative path to the file
	 * @return list of maps, where each map is one row/record of data
	 * @throws FileReadException if the file cannot be read or parsed
	 */
	List<Map<String, String>> readFile(String filePath);

	/**
	 * Reads a specific value from the file by key/column name.
	 *
	 * @param filePath absolute or relative path to the file
	 * @param key      the key, property name, or column header to look up
	 * @return the value associated with the key, or null if not found
	 * @throws FileReadException if the file cannot be read or parsed
	 */
	String readValue(String filePath, String key);
}
