/**
 * Yaoqiang BPMN Editor
 * Copyright (C) 2009-2017 Shi Yaoqiang(shi_yaoqiang@yahoo.com), All rights reserved.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.yaoqiang.model.util;

import java.awt.GraphicsEnvironment;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.zip.GZIPInputStream;

import javax.swing.JOptionPane;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLConstants;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.XMLModelCodec;
import org.yaoqiang.model.XMLParsingErrors;
import org.yaoqiang.model.XMLParsingErrors.ErrorMessage;
import org.yaoqiang.model.elements.Import;
import org.yaoqiang.model.xsd.elements.Attribute;
import org.yaoqiang.model.xsd.elements.ComplexType;
import org.yaoqiang.model.xsd.elements.Element;
import org.yaoqiang.model.xsd.elements.Schema;

/**
 * XMLModelUtils
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class XMLModelUtils {

	// private static final SimpleDateFormat DF = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");

	public static boolean isBPMNFile(String importType) {
		if (importType.equals(Import.Type.BPMN)) {
			return true;
		}
		return false;
	}

	public static boolean isDMNFile(String importType) {
		if (importType.equals(Import.Type.DMN)) {
			return true;
		}
		return false;
	}

	public static boolean isXSDFile(String importType) {
		if (importType.equals(Import.Type.XML_SCHEMA)) {
			return true;
		}
		return false;
	}

	public static boolean isWSDL11File(String importType) {
		if (importType.equals(Import.Type.WSDL)) {
			return true;
		}
		return false;
	}

	public static boolean isWSDL20File(String importType) {
		if (importType.equals(Import.Type.WSDL20)) {
			return true;
		}
		return false;
	}

	public static boolean isExtensionSchema(XMLElement element) {
		if (element instanceof Schema) {
			XMLExtensionElement appInfo = ((Schema) element).getAppInfo();
			if (appInfo != null) {
				XMLExtensionElement extEl = appInfo.getChildElement("bpmnExtensionElements");
				if (extEl != null && Boolean.valueOf(extEl.toValue())) {
					return true;
				}
			}
		}
		return false;
	}

	public static String getAbsoluteFilePath(String parentPath, String location) {
		String filepath = location;
		if (location == null) {
			return "";
		}
		if (location.startsWith("http") || location.startsWith("ftp")) {
			return location;
		}
		File file = new File(location);
		if (file.exists() && file.isFile()) {
			return filepath;
		} else {
			if (parentPath != null) {
				filepath = parentPath + File.separator + location;
				file = new File(filepath);
				if (file.exists() && file.isFile()) {
					return filepath;
				}
			}
		}
		return filepath;
	}

	public static String getRelativeFilePath(File srcfile, String location) {
		String filepath = location;
		File newfile = new File(location);
		if (newfile.exists() && newfile.isFile()) {
			if (srcfile.exists()) {
				String path[] = srcfile.getAbsolutePath().split(File.separatorChar == '\\' ? "\\\\" : File.separator);
				String newpath[] = newfile.getAbsolutePath().split(File.separatorChar == '\\' ? "\\\\" : File.separator);
				int i = 0;
				for (i = 0; i < path.length && i < newpath.length; i++) {
					if (path[i].equals(newpath[i])) {
						continue;
					} else {
						break;
					}
				}
				if (i > 0) {
					int index = i;
					filepath = "";
					if ((path.length == newpath.length) && (i == newpath.length - 1)) {
						filepath = newfile.getName();
					} else if (path.length >= newpath.length) {
						for (; i < path.length - 1; i++) {
							filepath += ".." + File.separator;
						}
						for (i = index; i < newpath.length - 1; i++) {
							filepath += newpath[i] + File.separator;
						}
						filepath += newpath[i];
					} else if (path.length < newpath.length) {
						for (; i < newpath.length; i++) {
							filepath += File.separator + newpath[i];
						}
						for (i = index; i < path.length - 1; i++) {
							filepath = File.separator + ".." + filepath;
						}
						filepath = filepath.replaceFirst(File.separatorChar == '\\' ? "\\\\" : File.separator, "");
					}
				}
				if (filepath.isEmpty()) {
					filepath = location;
				}
			}
		}
		return filepath;
	}

	public static List<String> getXmlBuiltinTypes(String prefix) {
		List<String> types = new ArrayList<String>();
		for (String type : XMLConstants.XML_TYPES) {
			types.add(prefix + ":" + type);
		}
		return types;
	}

	public static Document parseXML(Object toParse, boolean isFile, EntityResolver resolver, String[] schemaSources, List<ErrorMessage> errorMessages) {

		Document document = null;

		try {
			DocumentBuilderFactory docBuilderFactory = DocumentBuilderFactory.newInstance();
			docBuilderFactory.setValidating(true);
			docBuilderFactory.setNamespaceAware(true);
			docBuilderFactory.setAttribute("http://java.sun.com/xml/jaxp/properties/schemaLanguage", "http://www.w3.org/2001/XMLSchema");
			docBuilderFactory.setAttribute("http://java.sun.com/xml/jaxp/properties/schemaSource", schemaSources);

			DocumentBuilder docBuilder = docBuilderFactory.newDocumentBuilder();
			XMLParsingErrors pErrors = new XMLParsingErrors();
			docBuilder.setErrorHandler(pErrors);
			docBuilder.setEntityResolver(resolver);
			if (isFile) {
				String filepath = toParse.toString();
				File f = new File(filepath);
				if (!f.exists()) {
					URL url = XMLModelUtils.class.getResource(filepath);
					if (url == null) {
						if (filepath.startsWith("http") || filepath.startsWith("ftp")) {
							url = new URL(filepath);
						}
					}
					if (url != null) {
						document = docBuilder.parse(url.openStream());
					} else {
						document = docBuilder.parse(new InputSource(new StringReader(toParse.toString())));
					}
				} else {
					if (filepath.endsWith(".gz")) {
						document = docBuilder.parse(new GZIPInputStream(new FileInputStream(f)));
					} else {
						document = docBuilder.parse(new FileInputStream(f));
					}
				}
			} else {
				if (toParse instanceof String) {
					document = docBuilder.parse(new InputSource(new StringReader(toParse.toString())));
				} else if (toParse instanceof InputStream) {
					document = docBuilder.parse((InputStream) toParse);
				}
			}
			errorMessages.addAll(pErrors.getErrorMessages());
		} catch (ParserConfigurationException e) {
			e.printStackTrace();
		} catch (SAXException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}

		return document;
	}

	public static Document parseGzipFile(String filename) throws IOException {
		GZIPInputStream in = new GZIPInputStream(new FileInputStream(filename));
		return parseXml(in);
	}

	public static Schema parseSchema(String location) {
		Schema schema = new Schema();
		Document document = parseXml(location);
		XMLModelCodec codec = new XMLModelCodec();
		if (document != null) {
			String prefix = document.getDocumentElement().getPrefix();
			if (prefix != null) {
				schema.setPrefix(prefix);
			}
			codec.decode(document.getDocumentElement(), schema);
		}
		return schema;
	}

	public static Document parseXml(String location) {
		Document document = null;
		if (location.startsWith("http") || location.startsWith("ftp")) {
			try {
				URLConnection connection = new URL(location).openConnection();
				String encodedAuthorization = System.getProperty("http.encodedAuthorization");
				if (encodedAuthorization != null) {
					connection.setRequestProperty("Authorization", encodedAuthorization);
				}
				document = parseXml(connection.getInputStream());
			} catch (MalformedURLException e) {
				e.printStackTrace();
			} catch (IOException e) {
				e.printStackTrace();
			}
		} else {
			try {
				document = parseXml(new FileInputStream(location));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return document;
	}

	public static Document parseXml(InputStream in) {
		try {
			DocumentBuilderFactory docBuilderFactory = DocumentBuilderFactory.newInstance();
			docBuilderFactory.setNamespaceAware(true);
			DocumentBuilder docBuilder = docBuilderFactory.newDocumentBuilder();

			return docBuilder.parse(in);
		} catch (Exception e) {
			e.printStackTrace();
			if (!GraphicsEnvironment.isHeadless()) {
				JOptionPane.showMessageDialog(null, "Not a valid XML file!", "Error", JOptionPane.ERROR_MESSAGE);
			}
		}

		return null;
	}

	public static String getXml(Node node) {
		try {
			Transformer tf = TransformerFactory.newInstance().newTransformer();
			tf.setOutputProperty(OutputKeys.ENCODING, System.getProperty("file.encoding"));
			tf.setOutputProperty(OutputKeys.STANDALONE, "yes");
			tf.setOutputProperty(OutputKeys.INDENT, "yes");
			tf.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");

			StreamResult dest = new StreamResult(new StringWriter());
			tf.transform(new DOMSource(node), dest);

			return dest.getWriter().toString();
		} catch (Exception e) {
			// ignore
		}

		return "";
	}

	public static String getXmlPropertyEditor(XMLElement el) {
		String name = "";
		if (el instanceof Element) {
			name = ((Element) el).getName();
		} else if (el instanceof Attribute) {
			name = ((Attribute) el).getName();
		}
		ComplexType ctype = getParentComplexType(el);
		if (ctype != null) {
			return ctype.getPropertyEditor(name);
		}
		return "";
	}

	public static Document createDocument() {
		Document result = null;

		try {
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setNamespaceAware(true);
			DocumentBuilder parser = factory.newDocumentBuilder();

			result = parser.newDocument();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}

		return result;
	}

	public static XMLComplexElement generateXmlFromSchema(XMLComplexElement element) {
		return generateXmlFromSchema(element, false, false, null);
	}

	public static XMLComplexElement generateXmlFromSchema(XMLComplexElement element, String prefix) {
		return generateXmlFromSchema(element, false, false, prefix);
	}

	public static XMLComplexElement generateXmlFromSchema(XMLComplexElement element, boolean add, String prefix) {
		return generateXmlFromSchema(element, add, false, prefix);
	}

	public static XMLComplexElement generateXmlFromSchema(XMLComplexElement element, boolean add, boolean display, String prefix) {
		if (element == null) {
			return null;
		}
		XMLComplexElement xml = (XMLComplexElement) generateXmlFromSchemaElement(null, element, add, display);
		String ns = null;
		if (element instanceof Element) {
			ns = ((Element) element).getNamespace();
		} else if (element instanceof ComplexType) {
			ns = ((ComplexType) element).getNamespace();
		} else {
			ns = element.get("xmlns").toValue();
		}
		if (ns != null) {
			xml.add(new XMLAttribute(xml, (prefix == null || prefix.isEmpty()) ? "xmlns" : "xmlns:" + prefix, ns));
		}
		return xml;
	}

	private static XMLElement generateXmlFromSchemaElement(final XMLComplexElement parentElement, final XMLComplexElement el, final boolean add,
			final boolean display) {
		XMLElement xml = null;
		final ComplexType complexType = getSchemaComplexType(el);
		final String elName = el.get("name") == null ? null : el.get("name").toValue();
		final String childName = elName == null ? (complexType == null ? el.toName() : complexType.getName()) : elName;
		boolean isCollection = (el instanceof Element) ? ((Element) el).isCollectionElement() : false;

		if (isCollection) {
			xml = new XMLCollectionElement(parentElement, elName) {
				private static final long serialVersionUID = -8228585667834071676L;

				public XMLElement generateNewElement() {
					return new XMLComplexElement(null, childName) {
						private static final long serialVersionUID = 3690207426415951697L;

						@Override
						protected void fillStructure() {
							if (complexType != null) {
								for (Element el : complexType.getElements()) {
									add(generateXmlFromSchemaElement(this, el, add, display));
								}
								for (Attribute attr : complexType.getAttributes()) {
									add(generateXmlFromSchemaElement(this, attr, add, display));
								}
							} else {
								if (getSchema(el) == null) {
									for (XMLElement child : el.getXMLElements()) {
										add(generateXmlFromSchemaElement(el, (XMLComplexElement) child, add, display));
									}
								}
							}
						}

						public XMLElement getElementType() {
							return el;
						}

						public boolean isEmpty() {
							return display ? false : super.isEmpty();
						}

						public boolean isRequired() {
							XMLElement minOccursEl = el.get("minOccurs");
							if (minOccursEl != null) {
								if (parentElement == null || parentElement.isRequired()) {
									return !"0".equals(minOccursEl.toValue());
								} else {
									return false;
								}
							} else {
								return (parentElement == null || parentElement.isRequired());
							}
						}

					};
				}

				public XMLElement getElementType() {
					return el;
				}

				public String getElementName() {
					return childName;
				}

				public boolean isEmpty() {
					return display ? false : super.isEmpty();
				}

				public boolean isRequired() {
					XMLElement minOccursEl = el.get("minOccurs");
					if (minOccursEl != null) {
						if (parentElement == null || parentElement.isRequired()) {
							return !"0".equals(minOccursEl.toValue());
						} else {
							return false;
						}
					} else {
						return (parentElement == null || parentElement.isRequired());
					}
				}

			};
			if (add) {
				((XMLCollectionElement) xml).add(((XMLCollectionElement) xml).generateNewElement());
			}
		} else {
			if (el instanceof Attribute) {
				xml = new XMLAttribute(parentElement, elName, display ? "?" : "") {
					private static final long serialVersionUID = 4852561971624777834L;

					public boolean isEmpty() {
						XMLElement typeEl = el.get("type");
						if (typeEl != null) {
							if (typeEl.toValue().endsWith("ID")) {
								return true;
							}
						}
						return display ? false : super.isEmpty();
					}
				};
				xml.setElementType(el);
				XMLElement useEl = el.get("use");
				if (useEl != null) {
					xml.setRequired(!"optional".equals(useEl.toValue()));
					if ("required".equals(useEl.toValue())) {
						XMLElement typeEl = el.get("type");
						if (typeEl != null) {
							if (typeEl.toValue().endsWith("ID")) {
								xml.setValue("_" + System.currentTimeMillis() + new Random().nextInt(10000));
							}
						}
					}
				} else {
					xml.setRequired(true);
				}
			} else {
				xml = new XMLComplexElement(parentElement, elName) {
					private static final long serialVersionUID = -2263234495251239176L;

					protected void fillStructure() {
						if (complexType != null) {
							for (Element el : complexType.getElements()) {
								add(generateXmlFromSchemaElement(this, el, add, display));
							}
							for (Attribute attr : complexType.getAttributes()) {
								add(generateXmlFromSchemaElement(this, attr, add, display));
							}
						} else {
							if (getSchema(el) == null) {
								for (XMLElement child : el.getXMLElements()) {
									add(generateXmlFromSchemaElement(el, (XMLComplexElement) child, add, display));
								}
							}
						}
					}

					public XMLElement getElementType() {
						return el;
					}

					public boolean isEmpty() {
						return display ? false : super.isEmpty();
					}

					public boolean isRequired() {
						XMLElement minOccursEl = el.get("minOccurs");
						if (minOccursEl != null) {
							if (parentElement == null || parentElement.isRequired()) {
								return !"0".equals(minOccursEl.toValue());
							} else {
								return false;
							}
						} else {
							return (parentElement == null || parentElement.isRequired());
						}
					}
				};
				XMLElement typeEl = el.get("type");
				if (typeEl != null) {
					if (typeEl.toValue().endsWith("ID")) {
						xml.setValue("_" + System.currentTimeMillis());
					}
					// if (typeEl.toValue().endsWith("boolean")) {
					// xml.setValue("false");
					// } else if (typeEl.toValue().endsWith("integer")) {
					// xml.setValue("0");
					// } else if (typeEl.toValue().endsWith("double")) {
					// xml.setValue("0.0");
					// } else if (typeEl.toValue().endsWith("date")) {
					// xml.setValue(DF.format(new Date()));
					// }
				}
			}

			XMLElement defaultEl = el.get("default");
			if (defaultEl != null) {
				xml.setValue(defaultEl.toValue());
			}

		}

		return xml;
	}

	public static boolean isValidSchema(Schema schema) {
		if (schema == null) {
			return false;
		}
		for (ComplexType type : schema.getComplexTypeList()) {
			if (!isValidSchemaComplexType(new HashSet<ComplexType>(), type)) {
				return false;
			}
		}
		return true;
	}

	public static boolean isValidSchemaComplexType(Set<ComplexType> types, ComplexType complexType) {
		if (complexType == null) {
			return true;
		}
		if (types.contains(complexType)) {
			return false;
		}
		types.add(complexType);
		for (Element el : complexType.getElements()) {
			ComplexType type = getSchemaComplexType(el);
			if (!isValidSchemaComplexType(new HashSet<ComplexType>(types), type)) {
				return false;
			}
		}
		return true;
	}

	public static ComplexType getParentComplexType(XMLElement el) {
		if (el == null)
			return null;
		while (!(el instanceof ComplexType)) {
			el = el.getParent();
			if (el == null)
				break;
		}
		return (ComplexType) el;
	}

	public static ComplexType getSchemaComplexType(XMLElement el) {
		if (el instanceof ComplexType) {
			return (ComplexType) el;
		}
		ComplexType complexType = null;
		String type = "";
		if (el instanceof Element) {
			type = ((Element) el).getType();
		}
		if (type.isEmpty()) {
			if (el instanceof Element) {
				complexType = ((Element) el).getComplexType();
			}
		} else {
			Schema schema = getSchema(el);
			complexType = schema.getComplexType(type);
		}
		return complexType;
	}

	public static Schema getSchema(XMLElement el) {
		if (el == null)
			return null;
		while (!(el instanceof Schema)) {
			el = el.getParent();
			if (el == null)
				break;
		}
		return (Schema) el;
	}

	public static Node getChildByName(Node parent, String childName) {
		NodeList children = parent.getChildNodes();
		for (int i = 0; i < children.getLength(); ++i) {
			Node child = children.item(i);
			if (child.getLocalName() != null && child.getLocalName().equals(childName)) {
				return child;
			}
		}
		return null;
	}

	public static String getChildNodesContent(Node node) {
		String txt = "";
		if (node != null) {
			if (node.hasChildNodes()) {
				Node textNode = node.getFirstChild();
				NodeList children = node.getChildNodes();
				int lng = children.getLength();
				if (lng > 1) {
					for (int i = 0; i < lng; i++) {
						Node child = children.item(i);
						if (child.getNodeType() == Node.CDATA_SECTION_NODE) {
							textNode = child;
							break;
						}
					}
				}

				if (textNode.getNodeType() == Node.CDATA_SECTION_NODE || textNode.getNodeType() == Node.TEXT_NODE) {
					return textNode.getNodeValue();
				}
				txt = XMLModelUtils.getContent(node, true);
				try {
					String fcnc = XMLModelUtils.getContent(textNode, true);
					String closedTag = "</" + node.getNodeName() + ">";
					if (fcnc.trim().length() > 0) {
						fcnc = fcnc.trim();
					}

					int i1, i2;
					i1 = txt.lastIndexOf(fcnc);
					i2 = txt.lastIndexOf(closedTag);
					txt = txt.substring(i1, i2).trim();
					if (txt.startsWith("<![CDATA[") && txt.endsWith("]]>")) {
						txt = txt.substring(9, txt.lastIndexOf("]]>"));
					}
				} catch (Exception ex) {
					NodeList nl = node.getChildNodes();
					txt = "";
					try {
						for (int i = 0; i < nl.getLength(); i++) {
							Node sn = nl.item(i);
							if (sn instanceof org.w3c.dom.Element) {
								txt += XMLModelUtils.getContent(sn, true);
							} else {
								String nv = sn.getNodeValue();
								// trim only the begining of the string
								if (i > 0) {
									txt += nv.substring(1);
								} else if (i == 0 && nv.trim().length() == 0) {
									continue;
								} else {
									txt += nv;
								}
							}
						}
					} catch (Exception ex2) {
					}
				}
			}
		}
		return txt;
	}

	public static String getContent(Node node, boolean omitXMLDeclaration) {
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();

			// Use a Transformer for output
			TransformerFactory tFactory = TransformerFactory.newInstance();
			Transformer transformer = tFactory.newTransformer();
			transformer.setOutputProperty("indent", "yes");
			transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
			transformer.setOutputProperty("encoding", "UTF-8");
			if (omitXMLDeclaration) {
				transformer.setOutputProperty("omit-xml-declaration", "yes");
			}

			DOMSource source = new DOMSource(node);
			StreamResult result = new StreamResult(baos);
			transformer.transform(source, result);

			String cont = baos.toString("UTF8");

			baos.close();
			return cont;
		} catch (Exception ex) {
			return "";
		}
	}

	public static void main(String[] args) {
		XMLModelCodec codec = new XMLModelCodec();
		Document doc = XMLModelUtils.createDocument();
		Schema schema = XMLModelUtils.parseSchema("examples.xsd");
		codec.encode(doc, schema);
		System.out.println(XMLModelUtils.getXml(doc));
		// XMLComplexElement newXml = XMLModelUtils.generateXmlFromSchema(schema.getComplexType("cart"), true, true,
		// "m");
		// doc = XMLModelUtils.createDocument();
		// codec.encode(doc, newXml, "m");
		// System.out.println(XMLModelUtils.getXml(doc));
	}
}
