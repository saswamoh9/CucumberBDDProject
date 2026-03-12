package fileIOManagement;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * Concrete strategy for reading XML files (.xml).
 * Uses the built-in Java DOM (Document Object Model) parser.
 *
 * <p>Expects a structure where the root element contains repeating child elements.
 * Each child element's sub-elements are treated as key-value pairs.</p>
 *
 * <p><b>Example XML:</b></p>
 * <pre>{@code
 *   <users>
 *     <user>
 *       <name>John</name>
 *       <email>john@example.com</email>
 *     </user>
 *   </users>
 * }</pre>
 *
 * <p><b>Design Pattern:</b> Strategy Pattern (implements {@link FileReaderStrategy})</p>
 */
public class XmlFileReader implements FileReaderStrategy {

	/**
	 * Reads all child elements of the XML root and returns each as a key-value map.
	 *
	 * @param filePath path to the .xml file
	 * @return list of maps where each map represents one child element's sub-elements
	 * @throws FileReadException if the file cannot be read or parsed
	 */
	@Override
	public List<Map<String, String>> readFile(String filePath) {
		List<Map<String, String>> data = new ArrayList<>();

		try {
			Document document = parseXmlDocument(filePath);
			Element root = document.getDocumentElement();
			root.normalize();

			// Iterate over direct children of the root element
			NodeList childNodes = root.getChildNodes();

			for (int i = 0; i < childNodes.getLength(); i++) {
				Node childNode = childNodes.item(i);

				if (childNode.getNodeType() == Node.ELEMENT_NODE) {
					Element element = (Element) childNode;
					Map<String, String> rowMap = new LinkedHashMap<>();

					// Extract sub-elements as key-value pairs
					NodeList subElements = element.getChildNodes();
					for (int j = 0; j < subElements.getLength(); j++) {
						Node subNode = subElements.item(j);
						if (subNode.getNodeType() == Node.ELEMENT_NODE) {
							rowMap.put(subNode.getNodeName(), subNode.getTextContent().trim());
						}
					}

					if (!rowMap.isEmpty()) {
						data.add(rowMap);
					}
				}
			}

		} catch (ParserConfigurationException | SAXException | IOException e) {
			throw new FileReadException("Failed to read XML file: " + filePath, e);
		}

		return data;
	}

	/**
	 * Reads the text content of the first occurrence of an element with the given tag name.
	 *
	 * @param filePath path to the .xml file
	 * @param key      the XML tag name to search for
	 * @return the text content of the first matching element, or null if not found
	 * @throws FileReadException if the file cannot be read or parsed
	 */
	@Override
	public String readValue(String filePath, String key) {
		try {
			Document document = parseXmlDocument(filePath);
			document.getDocumentElement().normalize();

			NodeList nodeList = document.getElementsByTagName(key);
			if (nodeList.getLength() > 0) {
				return nodeList.item(0).getTextContent().trim();
			}

		} catch (ParserConfigurationException | SAXException | IOException e) {
			throw new FileReadException("Failed to read XML file: " + filePath, e);
		}

		return null;
	}

	/**
	 * Parses the XML file and returns the DOM Document.
	 */
	private Document parseXmlDocument(String filePath)
			throws ParserConfigurationException, SAXException, IOException {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		DocumentBuilder builder = factory.newDocumentBuilder();
		return builder.parse(new File(filePath));
	}
}
