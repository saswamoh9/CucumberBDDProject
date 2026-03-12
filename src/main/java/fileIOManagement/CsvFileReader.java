package fileIOManagement;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;

/**
 * Concrete strategy for reading CSV files (.csv).
 * Uses OpenCSV library for robust CSV parsing.
 *
 * <p>The first row is treated as the header row (column names).
 * Each subsequent row is returned as a Map of header → cell-value.</p>
 *
 * <p><b>Design Pattern:</b> Strategy Pattern (implements {@link FileReaderStrategy})</p>
 */
public class CsvFileReader implements FileReaderStrategy {

	/**
	 * Reads all rows from the CSV file.
	 *
	 * @param filePath path to the .csv file
	 * @return list of maps where each map represents a row (header → value)
	 * @throws FileReadException if the file cannot be read or parsed
	 */
	@Override
	public List<Map<String, String>> readFile(String filePath) {
		List<Map<String, String>> data = new ArrayList<>();

		try (CSVReader csvReader = new CSVReader(new FileReader(filePath))) {
			List<String[]> allRows = csvReader.readAll();

			if (allRows.isEmpty()) {
				return data;
			}

			// First row is the header
			String[] headers = allRows.get(0);

			// Remaining rows are data
			for (int i = 1; i < allRows.size(); i++) {
				String[] row = allRows.get(i);
				Map<String, String> rowMap = new LinkedHashMap<>();

				for (int j = 0; j < headers.length; j++) {
					String value = (j < row.length) ? row[j].trim() : "";
					rowMap.put(headers[j].trim(), value);
				}

				data.add(rowMap);
			}

		} catch (IOException | CsvException e) {
			throw new FileReadException("Failed to read CSV file: " + filePath, e);
		}

		return data;
	}

	/**
	 * Reads the value of the first data-row cell under the given column header.
	 *
	 * @param filePath path to the .csv file
	 * @param key      the column header name
	 * @return the cell value as a String, or null if the header is not found
	 * @throws FileReadException if the file cannot be read or parsed
	 */
	@Override
	public String readValue(String filePath, String key) {
		List<Map<String, String>> data = readFile(filePath);
		if (!data.isEmpty() && data.get(0).containsKey(key)) {
			return data.get(0).get(key);
		}
		return null;
	}
}
