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
package org.yaoqiang.model.bpmn;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.yaoqiang.model.XMLComplexChoiceElement;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.XMLFactoryElement;
import org.yaoqiang.model.XMLModelCodec;
import org.yaoqiang.model.XMLParsingErrors.ErrorMessage;
import org.yaoqiang.model.bpmn.elements.core.common.BPMNError;
import org.yaoqiang.model.bpmn.elements.core.common.Expression;
import org.yaoqiang.model.bpmn.elements.core.common.Expressions;
import org.yaoqiang.model.bpmn.elements.core.common.ItemDefinition;
import org.yaoqiang.model.bpmn.elements.core.common.Message;
import org.yaoqiang.model.bpmn.elements.core.foundation.Documentation;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.core.service.Interface;
import org.yaoqiang.model.bpmn.elements.events.EventDefinition;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceAssignmentExpression;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;
import org.yaoqiang.model.util.XMLModelUtils;

/**
 * BPMNModelCodec
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BPMNModelCodec extends XMLModelCodec {

	public BPMNModelCodec() {
		super(false);
	}

	public Element encode(Document doc, Definitions BPMNModel) {
		return encode(doc, BPMNModel, true);
	}

	public Element encode(Document doc, Definitions BPMNModel, boolean forFile) {
		Map<String, String> namespaces = BPMNModel.getNamespaces();
		String prefix = namespaces.get(BPMNModelConstants.BPMN_SEMANTIC_MODEL_NS);
		if (prefix == null) {
			prefix = "";
		} else if (prefix.length() != 0) {
			prefix += ":";
		}

		Element defs = doc.createElement(prefix + "definitions");
		doc.appendChild(defs);
		defs.setAttribute("id", BPMNModel.getId());
		defs.setAttribute("name", BPMNModel.getName());
		defs.setAttribute("targetNamespace", BPMNModel.getTargetNamespace());
		defs.setAttribute("expressionLanguage", BPMNModel.getExpressionLanguage());
		defs.setAttribute("typeLanguage", BPMNModel.getTypeLanguage());
		defs.setAttribute("exporter", BPMNModel.getExporter());
		defs.setAttribute("exporterVersion", BPMNModel.getExporterVersion());
		for (String location : namespaces.keySet()) {
			String name = namespaces.get(location);
			defs.setAttribute("xmlns:" + name, location);
		}
		if (prefix.length() == 0) {
			defs.setAttribute("xmlns", BPMNModelConstants.BPMN_SEMANTIC_MODEL_NS);
		}

		defs.setAttribute("xsi:schemaLocation", BPMNModelConstants.XSI_SCHEMA_LOCATION);

		encodeSemantic(defs, BPMNModel, prefix, forFile);

		return defs;
	}

	private void encodeSemantic(Element defs, Definitions BPMNModel, String prefix, boolean forFile) {
		Element node = null;
		List<XMLElement> importElements = BPMNModel.getImportList();
		for (XMLElement el : importElements) {
			if (el.isEmpty()) {
				continue;
			}
			node = defs.getOwnerDocument().createElement(prefix + el.toName());
			defs.appendChild(node);
			encodeComplexElement(node, el, prefix, forFile);
		}
		List<XMLElement> roots = new ArrayList<XMLElement>();
		List<XMLElement> messageElements = new ArrayList<XMLElement>();
		List<XMLElement> errorElements = new ArrayList<XMLElement>();
		List<XMLElement> interfaceElements = new ArrayList<XMLElement>();
		List<XMLElement> eventDefElements = new ArrayList<XMLElement>();
		List<XMLElement> rootElements = BPMNModel.getRootElementList();
		for (XMLElement root : rootElements) {
			if (root.isEmpty()) {
				continue;
			}
			if (root instanceof ItemDefinition) {
				node = defs.getOwnerDocument().createElement(prefix + root.toName());
				defs.appendChild(node);
				encodeComplexElement(node, root, prefix, forFile);
			} else if (root instanceof BPMNError) {
				errorElements.add(root);
				continue;
			} else if (root instanceof Message) {
				messageElements.add(root);
				continue;
			} else if (root instanceof Interface) {
				interfaceElements.add(root);
				continue;
			} else if (root instanceof EventDefinition) {
				eventDefElements.add(root);
				continue;
			} else {
				roots.add(root);
				continue;
			}
		}
		for (XMLElement error : errorElements) {
			node = defs.getOwnerDocument().createElement(prefix + error.toName());
			defs.appendChild(node);
			encodeComplexElement(node, error, prefix, forFile);
		}
		for (XMLElement message : messageElements) {
			node = defs.getOwnerDocument().createElement(prefix + message.toName());
			defs.appendChild(node);
			encodeComplexElement(node, message, prefix, forFile);
		}
		for (XMLElement _interface : interfaceElements) {
			node = defs.getOwnerDocument().createElement(prefix + _interface.toName());
			defs.appendChild(node);
			encodeComplexElement(node, _interface, prefix, forFile);
		}
		for (XMLElement eventDef : eventDefElements) {
			node = defs.getOwnerDocument().createElement(prefix + eventDef.toName());
			defs.appendChild(node);
			encodeComplexElement(node, eventDef, prefix, forFile);
		}
		for (XMLElement id : roots) {
			node = defs.getOwnerDocument().createElement(prefix + id.toName());
			defs.appendChild(node);
			encodeComplexElement(node, id, prefix, forFile);
		}
	}

	protected void beforeEncodeComplexElement(Element parent, XMLElement el, String prefix) {
		if (el.toValue() != null && el.toValue().length() > 0) {
			Node textNode = null;
			if (el instanceof Expression || el instanceof Documentation) {
				textNode = parent.getOwnerDocument().createCDATASection(el.toValue());
			} else {
				textNode = parent.getOwnerDocument().createTextNode(el.toValue());
			}
			parent.appendChild(textNode);
		}
	}

	protected void encodeComplexChoiceElement(Element parent, XMLElement el, String prefix, boolean forFile) {
		XMLElement choosen = ((XMLComplexChoiceElement) el).getChoosen();
		if (choosen != null) {
			if (choosen.toName().equals("parameterAssignment")) {
				encodeComplexElement(parent, choosen, prefix, forFile);
			} else if (choosen instanceof XMLComplexElement) {
				Element node = parent.getOwnerDocument().createElement(prefix + choosen.toName());
				parent.appendChild(node);
				encodeComplexElement(node, choosen, prefix, forFile);
			} else if (choosen instanceof XMLFactoryElement) {
				encodeFactoryElement(parent, choosen, prefix, forFile);
			}
		}
	}

	protected void encodeText(Element parent, XMLElement el, String prefix) {
		if (!el.isEmpty()) {
			Node textNode = null;
			Node node = parent.getOwnerDocument().createElement(prefix + el.toName());
			if (el.toName().equals("script")) {
				textNode = parent.getOwnerDocument().createCDATASection(el.toValue());
			} else {
				textNode = parent.getOwnerDocument().createTextNode(el.toValue());
			}
			node.appendChild(textNode);
			parent.appendChild(node);
		}
	}

	public Definitions decode(Object file) {
		Definitions definitions = new Definitions();
		Document doc = XMLModelUtils.parseXML(file, !(file instanceof InputStream), new BPMNModelEntityResolver(), new String[] { "BPMN20.xsd" },
				new ArrayList<ErrorMessage>());
		if (doc != null) {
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
				nss.put(n.getNodeValue(), nn.substring(6, nn.length()));
			}
		}
		decode(node, (XMLComplexElement) defs);
		BPMNModelUtils.refreshTypes(defs);
		BPMNModelUtils.fillAllFlowNodeSequenceFlowRefs(defs);
	}

	protected void beforeDecode(Node node, XMLComplexElement cel) {
		String value = XMLModelUtils.getChildNodesContent(node);
		if (cel instanceof Documentation || cel instanceof Expression || value.trim().length() > 0) {
			cel.setValue(value);
		}
	}

	protected void decode(Node node, XMLComplexChoiceElement ccel) {
		for (XMLElement el : ccel.getChoices()) {
			String chname = el.toName();
			if (chname.equals("parameterAssignment")) {
				decode(node, (XMLComplexElement) el);
			} else {
				Node child = XMLModelUtils.getChildByName(node, chname);
				if (child != null) {
					if (el instanceof ResourceAssignmentExpression || el instanceof Expressions) {
						if (el instanceof XMLComplexElement) {
							decode(child, (XMLComplexElement) el);
						} else {
							decode(node, (Expressions) el);
						}
					} else {
						decode(child, (XMLComplexElement) el);
					}
					ccel.setChoosen(el);
					break;
				}
			}
		}
	}

	protected void decodeData(Node node, XMLExtensionElement cel) {
		Definitions definitions = BPMNModelUtils.getDefinitions(cel);
		if (definitions.getImportedElements().isEmpty()) {
			definitions.initImportedElements("");
		}
		XMLElement dataElement = cel.getParent().getParent();
		if (dataElement instanceof ItemAwareElement) {
			XMLComplexElement structure = ((ItemAwareElement) dataElement).getStructure();
			if (structure != null) {
				XMLComplexElement data = XMLModelUtils.generateXmlFromSchema(structure, false, "m");
				decode(node, data);
				((ItemAwareElement) dataElement).setData(data);
			} else {
				if (node.getNodeType() == Node.TEXT_NODE) {
					String data = node.getNodeValue();
					if (data != null && data.trim().length() != 0) {
						((ItemAwareElement) dataElement).setData(data);
					}
				}
			}
		}
	}

}
