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
package org.yaoqiang.model;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.yaoqiang.model.util.XMLModelUtils;

/**
 * XMLModelCodec
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class XMLModelCodec {

	private Map<String, XMLElement> elementMap = new HashMap<String, XMLElement>();

	private boolean hasCollectionElement = false;

	private List<String> collectionElements;

	public XMLModelCodec() {
		this(Arrays.asList("sequence", "group", "choice", "all"));
	}

	public XMLModelCodec(boolean hasCollectionElement) {
		this.hasCollectionElement = hasCollectionElement;
	}

	public XMLModelCodec(List<String> collectionElements) {
		this.collectionElements = collectionElements;
	}

	public void setCollectionElements(List<String> collectionElements) {
		this.collectionElements = collectionElements;
	}

	protected void beforeEncodeComplexElement(Element parent, XMLElement el, String prefix) {
		if (el.toValue() != null && !el.toValue().trim().isEmpty()) {
			Node textNode = parent.getOwnerDocument().createTextNode(el.toValue());
			parent.appendChild(textNode);
		}
	}

	public Element encode(Document doc, XMLComplexElement el) {
		return encode(doc, el, "", true);
	}

	public Element encode(Document doc, XMLComplexElement el, String prefix) {
		return encode(doc, el, prefix, true);
	}

	public Element encode(Document doc, XMLComplexElement el, String prefix, boolean forFile) {
		if (prefix == null) {
			prefix = "";
		}
		if (!prefix.isEmpty()) {
			prefix += ":";
		}
		Element xml = doc.createElement(prefix + el.toName());
		doc.appendChild(xml);
		encodeComplexElement(xml, el, "", forFile);
		return xml;
	}

	public void encodeComplexElement(Element parent, XMLElement el, String prefix, boolean forFile) {
		beforeEncodeComplexElement(parent, el, prefix);
		Element node = null;
		for (XMLElement e : ((XMLComplexElement) el).toElements()) {
			if (e instanceof XMLComplexElement) {
				if (forFile && e.isEmpty()) {
					continue;
				}
				String _prefix = e.getPrefix() != null && !e.getPrefix().isEmpty() ? e.getPrefix() + ":" : prefix;
				node = parent.getOwnerDocument().createElement(_prefix + e.toName());
				parent.appendChild(node);
				encodeComplexElement(node, e, prefix, forFile);
			} else if (e instanceof XMLCollectionElement) {
				if (forFile && e.isEmpty()) {
					continue;
				}
				encodeCollectionElement(parent, e, prefix, forFile);
			} else if (e instanceof XMLComplexChoiceElement) {
				if (e.isEmpty()) {
					continue;
				}
				encodeComplexChoiceElement(parent, e, prefix, forFile);
			} else if (e instanceof XMLTextElement) {
				encodeText(parent, e, prefix);
			} else if (e instanceof XMLAttribute) {
				encodeAttribute(parent, e);
			} else if (e instanceof XMLExtensionElement) {
				if (forFile && e.isEmpty()) {
					continue;
				}
				String _prefix = e.getPrefix() != null && !e.getPrefix().isEmpty() ? e.getPrefix() + ":" : prefix;
				node = parent.getOwnerDocument().createElement(_prefix + e.toName());
				parent.appendChild(node);
				encodeExtensionElement(node, e, forFile);
			}
		}
	}

	protected void encodeComplexChoiceElement(Element parent, XMLElement el, String prefix, boolean forFile) {
		XMLElement choosen = ((XMLComplexChoiceElement) el).getChoosen();
		if (choosen != null) {
			if (choosen instanceof XMLComplexElement) {
				Element node = parent.getOwnerDocument().createElement(prefix + choosen.toName());
				parent.appendChild(node);
				encodeComplexElement(node, choosen, prefix, forFile);
			} else if (choosen instanceof XMLFactoryElement) {
				encodeFactoryElement(parent, choosen, prefix, forFile);
			} else if (choosen instanceof XMLTextElement) {
				encodeText(parent, choosen, prefix);
			}
		}
	}

	protected void encodeFactoryElement(Node parent, XMLElement el, String prefix, boolean forFile) {
		if (hasCollectionElement ? (collectionElements == null || !collectionElements.contains(el.toName()))
				: (collectionElements != null && collectionElements.contains(el.toName()))) {
			String _prefix = el.getPrefix() != null && !el.getPrefix().isEmpty() ? el.getPrefix() + ":" : prefix;
			Element child = parent.getOwnerDocument().createElement(_prefix + el.toName());
			parent.appendChild(child);
			parent = child;
		}
		Element node = null;
		for (XMLElement e : ((XMLFactoryElement) el).toElements()) {
			if (e instanceof XMLComplexElement) {
				if (e.isEmpty()) {
					continue;
				}
				String _prefix = e.getPrefix() != null && !e.getPrefix().isEmpty() ? e.getPrefix() + ":" : prefix;
				node = parent.getOwnerDocument().createElement(_prefix + e.toName());
				parent.appendChild(node);
				encodeComplexElement(node, e, prefix, forFile);
			} else if (e instanceof XMLFactoryElement) {
				encodeFactoryElement(parent, e, prefix, forFile);
			}
		}
	}

	protected void encodeCollectionElement(Element parent, XMLElement el, String prefix, boolean forFile) {
		if (hasCollectionElement ? (collectionElements == null || !collectionElements.contains(el.toName()))
				: (collectionElements != null && collectionElements.contains(el.toName()))) {
			String _prefix = el.getPrefix() != null && !el.getPrefix().isEmpty() ? el.getPrefix() + ":" : prefix;
			Element child = parent.getOwnerDocument().createElement(_prefix + el.toName());
			parent.appendChild(child);
			parent = child;
		}
		Element node = null;
		for (XMLElement e : ((XMLCollectionElement) el).toElements()) {
			if (e instanceof XMLComplexElement) {
				if (forFile && e.isEmpty()) {
					continue;
				}
				String _prefix = e.getPrefix() != null && !e.getPrefix().isEmpty() ? e.getPrefix() + ":" : prefix;
				node = parent.getOwnerDocument().createElement(_prefix + e.toName());
				parent.appendChild(node);
				encodeComplexElement(node, e, prefix, forFile);
			} else if (e instanceof XMLTextElement) {
				encodeText(parent, e, prefix);
			}
		}
	}

	public void encodeExtensionElement(Element parent, XMLElement el, boolean forFile) {
		Element node = null;
		for (XMLElement e : ((XMLExtensionElement) el).toElements()) {
			if (e instanceof XMLAttribute) {
				encodeAttribute(parent, e);
			} else if (e.toName().equals("#text")) {
				Node textNode = parent.getOwnerDocument().createTextNode(e.toValue());
				parent.appendChild(textNode);
			} else if (e.toName().equals("#cdata-section")) {
				Node textNode = parent.getOwnerDocument().createCDATASection(e.toValue());
				parent.appendChild(textNode);
			} else if (e.toName().equals("#comment")) {
				Node textNode = parent.getOwnerDocument().createComment(e.toValue());
				parent.appendChild(textNode);
			} else {
				String name = el.toName();
				int index = name.indexOf(":");
				if (index != -1) {
					name = name.substring(index + 1);
				}
				if (e.toName().equals(name) && ((XMLExtensionElement) el).getAttribute("xmlns") != null) {
					node = parent;
				} else {
					node = parent.getOwnerDocument().createElement(e.toName());
					parent.appendChild(node);
				}
				if (e instanceof XMLExtensionElement) {
					encodeExtensionElement(node, e, forFile);
				} else {
					encodeComplexElement(node, e, "", forFile);
				}
			}
		}
	}

	protected void encodeText(Element parent, XMLElement el, String prefix) {
		if (!el.isEmpty()) {
			Node textNode = parent.getOwnerDocument().createTextNode(el.toValue());
			Node node = parent.getOwnerDocument().createElement(prefix + el.toName());
			node.appendChild(textNode);
			parent.appendChild(node);
		}
	}

	protected void encodeAttribute(Element parent, XMLElement el) {
		if (!el.isEmpty() || el.toName().equalsIgnoreCase("id") && !el.toValue().trim().isEmpty()) {
			Attr node = parent.getOwnerDocument().createAttribute(el.toName());
			node.setValue(el.toValue().trim());
			parent.setAttributeNode(node);
		}
	}

	protected void beforeDecode(Node node, XMLComplexElement cel) {
		Node fc = node.getFirstChild();
		if (fc.getNodeType() == Node.CDATA_SECTION_NODE || fc.getNodeType() == Node.TEXT_NODE) {
			String value = fc.getNodeValue();
			if (value != null && !value.trim().isEmpty()) {
				cel.setValue(value);
			}
		}
	}

	public void decode(Node node, XMLComplexElement cel) {
		if (node == null || (!node.hasChildNodes() && !node.hasAttributes()))
			return;

		if (node.hasAttributes()) {
			NamedNodeMap attribs = node.getAttributes();
			for (int i = 0; i < attribs.getLength(); ++i) {
				Node attrib = attribs.item(i);
				XMLElement attr = cel.get(attrib.getNodeName());
				if (attr == null) {
					attr = new XMLAttribute(cel, attrib.getNodeName());
					cel.add(attr);
				}
				if (attr instanceof XMLAttribute) {
					decode(attrib, (XMLAttribute) attr);
				}
			}
		}

		if (node.hasChildNodes()) {
			beforeDecode(node, cel);
			for (XMLElement el : cel.getXMLElements()) {
				String elName = el.toName();
				if (el instanceof XMLComplexElement) {
					Node child = XMLModelUtils.getChildByName(node, elName);
					if (child != null) {
						decode(child, (XMLComplexElement) el);
					}
				} else if (el instanceof XMLFactoryElement) {
					if (hasCollectionElement ? (collectionElements == null || !collectionElements.contains(elName))
							: (collectionElements != null && collectionElements.contains(elName))) {
						decode(XMLModelUtils.getChildByName(node, elName), (XMLFactoryElement) el);
					} else {
						decode(node, (XMLFactoryElement) el);
					}
				} else if (el instanceof XMLCollectionElement) {
					if (hasCollectionElement ? (collectionElements == null || !collectionElements.contains(elName))
							: (collectionElements != null && collectionElements.contains(elName))) {
						decode(XMLModelUtils.getChildByName(node, elName), (XMLCollectionElement) el);
					} else {
						if (cel.getElementType() != null && !elName.equals(node.getLocalName())) {
							Node child = XMLModelUtils.getChildByName(node, elName);
							if (child == null) {
								continue;
							} else {
								node = child;
							}
						}
						decode(node, (XMLCollectionElement) el);
					}
				} else if (el instanceof XMLComplexChoiceElement) {
					decode(node, (XMLComplexChoiceElement) el);
				} else if (el instanceof XMLTextElement) {
					Node child = XMLModelUtils.getChildByName(node, elName);
					decode(child, (XMLTextElement) el);
				} else if (el instanceof XMLExtensionElement) {
					Node child = XMLModelUtils.getChildByName(node, elName);
					if (child != null) {
						decode(child, (XMLExtensionElement) el);
					}
				} else {
					Node child = XMLModelUtils.getChildByName(node, elName);
					decode(child, el);
				}
			}
		}
	}

	protected void decode(Node node, XMLComplexChoiceElement ccel) {
		for (XMLElement el : ccel.getChoices()) {
			String chname = el.toName();
			Node child = XMLModelUtils.getChildByName(node, chname);
			if (child != null) {
				if (el instanceof XMLComplexElement) {
					decode(child, (XMLComplexElement) el);
				} else if (el instanceof XMLFactoryElement) {
					decode(child, (XMLFactoryElement) el);
				} else if (el instanceof XMLTextElement) {
					decode(child, (XMLTextElement) el);
				}
				ccel.setChoosen(el);
				break;
			}
		}
	}

	protected void decode(Node node, XMLFactoryElement cel) {
		if (node == null || !node.hasChildNodes())
			return;

		XMLElement newOne = null;
		NodeList children = node.getChildNodes();
		int lng = children.getLength();
		for (int i = 0; i < lng; i++) {
			Node child = children.item(i);
			if (child.getLocalName() != null) {
				cel.setType(child.getLocalName());
				newOne = cel.generateNewElement();
				if (newOne != null) {
					if (newOne instanceof XMLComplexElement) {
						decode(child, (XMLComplexElement) newOne);
					} else if (newOne instanceof XMLFactoryElement) {
						if (hasCollectionElement ? (collectionElements == null || !collectionElements.contains(child.getLocalName()))
								: (collectionElements != null && collectionElements.contains(child.getLocalName()))) {
							decode(child, (XMLFactoryElement) newOne);
						} else {
							decode(node, (XMLFactoryElement) newOne);
						}
					}
					cel.add(newOne);
				}
			}
		}
	}

	protected void decode(Node node, XMLCollectionElement cel) {
		if (node == null)
			return;

		XMLElement newOne = null;
		String elName = cel.getElementName();

		XMLElement type = cel.getElementType();
		if (type != null) {
			node = node.getParentNode();
		}
		NodeList children = node.getChildNodes();
		int lng = children.getLength();
		for (int i = 0; i < lng; i++) {
			Node child = children.item(i);
			if (child.getLocalName() != null) {
				if (child.getLocalName().equals(elName)) {
					newOne = cel.generateNewElement();
					if (newOne instanceof XMLComplexElement) {
						decode(child, (XMLComplexElement) newOne);
					} else if (newOne instanceof XMLTextElement) {
						decode(child, (XMLTextElement) newOne);
					}
					cel.add(newOne);
				}
			}
		}
	}

	protected void decode(Node node, XMLExtensionElement cel) {
		decode(node, cel, false);
	}

	private void decode(Node node, XMLExtensionElement cel, boolean custom) {
		if (node == null || (!node.hasChildNodes() && !node.hasAttributes()))
			return;

		if (node.hasAttributes()) {
			NamedNodeMap attribs = node.getAttributes();
			for (int i = 0; i < attribs.getLength(); ++i) {
				Node attrib = attribs.item(i);
				XMLAttribute attr = new XMLAttribute(cel, attrib.getNodeName());
				cel.addAttribute(attr);
				decode(attrib, attr);
			}
		}

		if (node.hasChildNodes()) {
			if (custom) {
				XMLExtensionElement childElementContent = new XMLExtensionElement(cel, node.getLocalName());
				cel.addChildElement(childElementContent);
				cel = childElementContent;
			}
			NodeList children = node.getChildNodes();
			for (int i = 0; i < children.getLength(); ++i) {
				Node child = children.item(i);
				if (child.getNodeName() != null) {
					if (cel.toName().equals("yaoqiang:data")) {
						String content = child.getNodeValue();
						if (child.getNodeType() != Node.TEXT_NODE || content != null && content.trim().length() != 0) {
							decodeData(child, cel);
						}
					} else {
						XMLExtensionElement childElement = new XMLExtensionElement(cel, child.getNodeName());
						childElement.setNamespace(child.getNamespaceURI());
						if (child.getNodeType() == Node.CDATA_SECTION_NODE || child.getNodeType() == Node.TEXT_NODE
								|| child.getNodeType() == Node.COMMENT_NODE) {
							String content = child.getNodeValue();
							if (content != null && content.trim().length() != 0) {
								childElement = new XMLExtensionElement(cel, child.getNodeName(), content);
								cel.addChildElement(childElement);
							}
						} else {
							cel.addChildElement(childElement);
							boolean c = (child.getPrefix() != null && !"yaoqiang".equals(child.getPrefix()));
							decode(child, childElement, c);
						}
					}
				}
			}
		}
	}

	protected void decodeData(Node node, XMLExtensionElement cel) {
	}

	protected void decode(Node node, XMLTextElement el) {
		setTextFieldValue(node, el);
	}

	protected void decode(Node node, XMLElement el) {
		setFieldValue(node, el);
	}

	protected void decode(Node node, XMLAttribute el) {
		if (el != null) {
			if (el.toName().equals("id") && node.getNodeValue() != null && node.getNodeValue().length() != 0) {
				elementMap.put(node.getNodeValue(), el.getParent());
			}
			setFieldValue(node, el);
		}
	}

	protected void setTextFieldValue(Node node, XMLTextElement el) {
		if (node != null) {
			el.setValue(XMLModelUtils.getChildNodesContent(node));
		}
	}

	protected void setFieldValue(Node node, XMLElement el) {
		if (node != null) {
			String newVal = node.getNodeValue();
			if (newVal != null) {
				el.setValue(newVal);
			}
		}
	}

	public Map<String, XMLElement> getElementMap() {
		return elementMap;
	}

}
