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
package org.yaoqiang.model.dmn;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Map;

import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLComplexChoiceElement;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLFactoryElement;
import org.yaoqiang.model.XMLModelCodec;
import org.yaoqiang.model.XMLParsingErrors.ErrorMessage;
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.dmn.elements.Definitions;
import org.yaoqiang.model.util.XMLModelUtils;

public class DMNModelCodec extends XMLModelCodec {

	public DMNModelCodec() {
		super(false);
	}

	public Element encode(Document doc, Definitions DMNModel) {
		Map<String, String> namespaces = DMNModel.getNamespaces();
		String prefix = namespaces.get(DMNModelConstants.DMN_MODEL_NS);
		if (prefix == null) {
			prefix = "";
		} else if (prefix.length() != 0) {
			prefix += ":";
		}

		Element defs = doc.createElement(prefix + "definitions");
		doc.appendChild(defs);
		for (String location : namespaces.keySet()) {
			String name = namespaces.get(location);
			defs.setAttribute("xmlns:" + name, location);
		}
		if (prefix.length() == 0) {
			defs.setAttribute("xmlns", DMNModelConstants.DMN_MODEL_NS);
		}
		encodeComplexElement(defs, DMNModel, prefix, true);
		return defs;
	}

	protected void encodeAttribute(Element parent, XMLElement el) {
		if (!el.isEmpty() && !el.toName().startsWith("xmlns:")) {
			Attr node = parent.getOwnerDocument().createAttribute(el.toName());
			node.setValue(el.toValue().trim());
			parent.setAttributeNode(node);
		}
	}

	protected void encodeComplexChoiceElement(Element parent, XMLElement el, String prefix, boolean forFile) {
		XMLElement choosen = ((XMLComplexChoiceElement) el).getChoosen();
		if (choosen != null) {
			if (choosen.toName().equals("allowedValuesType")) {
				encodeComplexElement(parent, choosen, prefix, forFile);
			} else if (choosen instanceof XMLComplexElement) {
				Element node = parent.getOwnerDocument().createElement(prefix + choosen.toName());
				parent.appendChild(node);
				encodeComplexElement(node, choosen, prefix, forFile);
			} else if (choosen instanceof XMLFactoryElement) {
				encodeFactoryElement(parent, choosen, prefix, forFile);
			} else if (choosen instanceof XMLCollectionElement) {
				encodeCollectionElement(parent, choosen, prefix, forFile);
			} else if (choosen instanceof XMLTextElement) {
				encodeText(parent, choosen, prefix);
			}
		}
	}

	protected void encodeText(Element parent, XMLElement el, String prefix) {
		if (!el.isEmpty()) {
			Node textNode = null;
			Node node = parent.getOwnerDocument().createElement(prefix + el.toName());
			if (el.toName().equals("text")) {
				textNode = parent.getOwnerDocument().createCDATASection(el.toValue());
			} else {
				textNode = parent.getOwnerDocument().createTextNode(el.toValue());
			}
			node.appendChild(textNode);
			parent.appendChild(node);
		}
	}

	public Definitions decode(Object file) {
		return decode(file, null);
	}

	public Definitions decode(Object file, Definitions definitions) {
		Document doc = XMLModelUtils.parseXML(file, !(file instanceof InputStream), new DMNModelEntityResolver(), new String[] { "DMN.xsd" },
				new ArrayList<ErrorMessage>());
		if (doc != null) {
			if (definitions == null) {
				definitions = new Definitions();
			}
			decode(doc.getDocumentElement(), definitions);
		}
		return definitions;
	}

	public void decode(Element node, Definitions defs) {
		NamedNodeMap attribs = node.getAttributes();
		Map<String, String> nss = defs.getNamespaces();
		for (int i = 0; i < attribs.getLength(); i++) {
			Node n = attribs.item(i);
			String nn = n.getNodeName();
			if (nn.startsWith("xmlns:")) {
				if (nn.equals("xmlns:tns")) {
					nss.remove(defs.getNamespace());
				}
				nss.put(n.getNodeValue(), nn.substring(6, nn.length()));
			}
		}
		decode(node, (XMLComplexElement) defs);
	}

	protected void decode(Node node, XMLComplexChoiceElement ccel) {
		for (XMLElement el : ccel.getChoices()) {
			String chname = el.toName();
			if (chname.equals("allowedValuesType")) {
				decode(node, (XMLComplexElement) el);
				ccel.setChoosen(el);
			} else if (el instanceof XMLCollectionElement) {
				Node child = XMLModelUtils.getChildByName(node, ((XMLCollectionElement) el).getElementName());
				if (child != null) {
					decode(node, (XMLCollectionElement) el);
					ccel.setChoosen(el);
					break;
				}
			} else {
				Node child = XMLModelUtils.getChildByName(node, chname);
				if (child != null) {
					if (el instanceof XMLComplexElement) {
						decode(child, (XMLComplexElement) el);
					} else if (el instanceof XMLTextElement) {
						decode(child, (XMLTextElement) el);
					}
					ccel.setChoosen(el);
					break;
				}
			}
		}
	}

}
