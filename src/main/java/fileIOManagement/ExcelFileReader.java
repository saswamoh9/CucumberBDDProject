package fileIOManagement;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Concrete strategy for reading Excel files (.xlsx / .xls).
 * Uses Apache POI to parse workbook data.
 *
 * <p>The first row is treated as the header row (column names).
 * Each subsequent row is returned as a Map of header → cell-value.</p>
 *
 * <p><b>Design Pattern:</b> Strategy Pattern (implements {@link FileReaderStrategy})</p>
 */
public class ExcelFileReader implements FileReaderStrategy {

	private final DataFormatter dataFormatter = new DataFormatter();

	/**
	 * Reads all rows from the first sheet of the Excel file.
	 *
	 * @param filePath path to the .xlsx or .xls file
	 * @return list of maps where each map represents a row (header → value)
	 * @throws FileReadException if the file cannot be read or parsed
	 */
	@Override
	public List<Map<String, String>> readFile(String filePath) {
		List<Map<String, String>> data = new ArrayList<>();

		try (FileInputStream fis = new FileInputStream(filePath);
				Workbook workbook = WorkbookFactory.create(fis)) {

			Sheet sheet = workbook.getSheetAt(0);
			Row headerRow = sheet.getRow(0);

			if (headerRow == null) {
				return data;
			}

			// Extract header names
			List<String> headers = new ArrayList<>();
			for (Cell cell : headerRow) {
				headers.add(dataFormatter.formatCellValue(cell).trim());
			}

			// Extract data rows
			for (int i = 1; i <= sheet.getLastRowNum(); i++) {
				Row row = sheet.getRow(i);
				if (row == null) continue;

				Map<String, String> rowMap = new LinkedHashMap<>();
				for (int j = 0; j < headers.size(); j++) {
					Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
					rowMap.put(headers.get(j), getCellValueAsString(cell));
				}
				data.add(rowMap);
			}

		} catch (IOException e) {
			throw new FileReadException("Failed to read Excel file: " + filePath, e);
		}

		return data;
	}

	/**
	 * Reads the value of the first data-row cell under the given column header.
	 *
	 * @param filePath path to the Excel file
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

	/**
	 * Converts a cell value to a String, handling numeric, boolean, formula, and blank types.
	 */
	private String getCellValueAsString(Cell cell) {
		if (cell == null) return "";

		if (cell.getCellType() == CellType.NUMERIC) {
			// Avoid scientific notation for whole numbers
			double numericValue = cell.getNumericCellValue();
			if (numericValue == Math.floor(numericValue) && !Double.isInfinite(numericValue)) {
				return String.valueOf((long) numericValue);
			}
			return String.valueOf(numericValue);
		}

		return dataFormatter.formatCellValue(cell).trim();
	}
}
