package fileIOManagement;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Concrete strategy for reading Java Properties files (.properties).
 * Uses {@link java.util.Properties} for parsing.
 *
 * <p>All key-value pairs are returned as a single-element list containing one map.</p>
 *
 * <p><b>Design Pattern:</b> Strategy Pattern (implements {@link FileReaderStrategy})</p>
 */
public class PropertiesFileReader implements FileReaderStrategy {

	/**
	 * Reads all key-value pairs from a .properties file.
	 *
	 * @param filePath path to the .properties file
	 * @return single-element list with a map of all properties (key → value)
	 * @throws FileReadException if the file cannot be read
	 */
	@Override
	public List<Map<String, String>> readFile(String filePath) {
		List<Map<String, String>> data = new ArrayList<>();
		Properties properties = new Properties();

		try (FileInputStream fis = new FileInputStream(filePath)) {
			properties.load(fis);

			Map<String, String> propertiesMap = new LinkedHashMap<>();
			Enumeration<?> keys = properties.propertyNames();

			while (keys.hasMoreElements()) {
				String key = (String) keys.nextElement();
				propertiesMap.put(key, properties.getProperty(key));
			}

			data.add(propertiesMap);

		} catch (IOException e) {
			throw new FileReadException("Failed to read Properties file: " + filePath, e);
		}

		return data;
	}

	/**
	 * Reads a specific property value by key.
	 *
	 * @param filePath path to the .properties file
	 * @param key      the property key to look up
	 * @return the property value, or null if the key is not found
	 * @throws FileReadException if the file cannot be read
	 */
	@Override
	public String readValue(String filePath, String key) {
		Properties properties = new Properties();

		try (FileInputStream fis = new FileInputStream(filePath)) {
			properties.load(fis);
			return properties.getProperty(key);

		} catch (IOException e) {
			throw new FileReadException("Failed to read Properties file: " + filePath, e);
		}
	}
}
