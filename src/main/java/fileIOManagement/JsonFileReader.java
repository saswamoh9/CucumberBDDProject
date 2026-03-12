package fileIOManagement;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Concrete strategy for reading JSON files (.json).
 * Uses Jackson ObjectMapper to parse JSON data.
 *
 * <p><b>Supported structures:</b></p>
 * <ul>
 *   <li><b>JSON Array of Objects:</b> Each object becomes a Map in the returned list.</li>
 *   <li><b>Single JSON Object:</b> Returned as a single-element list of key-value pairs.</li>
 * </ul>
 *
 * <p><b>Design Pattern:</b> Strategy Pattern (implements {@link FileReaderStrategy})</p>
 */
public class JsonFileReader implements FileReaderStrategy {

	private final ObjectMapper objectMapper = new ObjectMapper();

	/**
	 * Reads the JSON file and returns the data as a list of key-value maps.
	 *
	 * @param filePath path to the .json file
	 * @return list of maps representing the JSON structure
	 * @throws FileReadException if the file cannot be read or parsed
	 */
	@Override
	public List<Map<String, String>> readFile(String filePath) {
		List<Map<String, String>> data = new ArrayList<>();

		try {
			JsonNode rootNode = objectMapper.readTree(new File(filePath));

			if (rootNode.isArray()) {
				// JSON Array of Objects: [ {key:val}, {key:val}, ... ]
				for (JsonNode element : rootNode) {
					data.add(flattenJsonNode(element));
				}
			} else if (rootNode.isObject()) {
				// Single JSON Object: {key:val, key:val}
				data.add(flattenJsonNode(rootNode));
			}

		} catch (IOException e) {
			throw new FileReadException("Failed to read JSON file: " + filePath, e);
		}

		return data;
	}

	/**
	 * Reads a specific top-level key from the first JSON object or the root object.
	 *
	 * @param filePath path to the .json file
	 * @param key      the JSON key to look up
	 * @return the value as a String, or null if the key is not found
	 * @throws FileReadException if the file cannot be read or parsed
	 */
	@Override
	public String readValue(String filePath, String key) {
		try {
			JsonNode rootNode = objectMapper.readTree(new File(filePath));

			JsonNode targetNode;
			if (rootNode.isArray() && rootNode.size() > 0) {
				targetNode = rootNode.get(0);
			} else {
				targetNode = rootNode;
			}

			JsonNode valueNode = targetNode.get(key);
			if (valueNode != null) {
				return valueNode.isTextual() ? valueNode.asText() : valueNode.toString();
			}

		} catch (IOException e) {
			throw new FileReadException("Failed to read JSON file: " + filePath, e);
		}

		return null;
	}

	/**
	 * Flattens a JSON object node into a Map of String key-value pairs.
	 * Nested objects/arrays are serialized as their JSON string representation.
	 */
	private Map<String, String> flattenJsonNode(JsonNode node) {
		Map<String, String> map = new LinkedHashMap<>();
		Iterator<Map.Entry<String, JsonNode>> fields = node.fields();

		while (fields.hasNext()) {
			Map.Entry<String, JsonNode> entry = fields.next();
			JsonNode value = entry.getValue();
			if (value.isTextual()) {
				map.put(entry.getKey(), value.asText());
			} else {
				map.put(entry.getKey(), value.toString());
			}
		}

		return map;
	}
}
