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
package org.yaoqiang.bpmn.editor.panels.bpmn.ext;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.fife.ui.rtextarea.RTextScrollPane;
import org.w3c.dom.Document;
import org.yaoqiang.asaf.panel.ComboItem;
import org.yaoqiang.asaf.panel.ComboPanel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.XMLModelCodec;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.util.XMLModelUtils;
import org.yaoqiang.model.wsdl.elements.Definitions;
import org.yaoqiang.model.xsd.elements.ComplexType;
import org.yaoqiang.model.xsd.elements.Element;
import org.yaoqiang.model.xsd.elements.Schema;

import com.l2fprod.common.propertysheet.Property;

/**
 * MessagePanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ExtensionElementPanel extends XMLPanel {

	private static final long serialVersionUID = -1359603703750087786L;

	protected XMLTextPanel namePanel;

	protected ComboPanel structureRefPanel;

	private ExtensionPanel extensionTablePanel = new ExtensionPanel();

	private RTextScrollPane extensionXmlPanel = createXMLTab();;

	public ExtensionElementPanel(PanelContainer pc, final XMLExtensionElement owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		if (owner.getAttribute("name") == null) {
			owner.addAttribute(new XMLAttribute(owner, "name", "Extension"));
		}

		namePanel = new XMLTextPanel(pc, owner.getAttribute("name"), 50);

		structureRefPanel = new ComboPanel(pc, owner, "type",
				new ArrayList<String>(BPMNModelUtils.getDefinitions(owner).getExtTypes("bpmn:" + owner.getParent().getParent().toName())), 50, false, false,
				true);
		String selected = owner.toName();
		XMLElement ns = owner.getAttribute("xmlns");
		if (ns != null) {
			selected = BPMNModelUtils.getDefinitions(owner).getNamespacePrefix(ns.toValue()) + ":" + selected;
		}
		structureRefPanel.setSelectedItem(new ComboItem(selected));
		structureRefPanel.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String name = structureRefPanel.getSelectedItem().toString();
				String prefix = "";
				int index = name.indexOf(":");
				if (index != -1) {
					prefix = name.substring(0, index);
					name = name.substring(index + 1);
					owner.removeAttribute("xmlns");
					owner.addAttribute(new XMLAttribute(owner, "xmlns", BPMNModelUtils.getDefinitions(owner).getNamespace(prefix)));
				}
				owner.setElementName(name);
				owner.removeChildElement();
				initExtensionContent(prefix, owner);
			}
		});
		JPanel topPanel = new JPanel();
		topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.X_AXIS));

		topPanel.add(new XMLTextPanel(pc, owner.getAttribute("id"), 50, false));
		topPanel.add(namePanel);
		topPanel.add(structureRefPanel);

		add(topPanel, BorderLayout.NORTH);

		JTabbedPane extensionPanel = new JTabbedPane(JTabbedPane.BOTTOM);

		JPanel tablePanel = new JPanel();
		tablePanel.setLayout(new BorderLayout());
		tablePanel.setPreferredSize(new Dimension(300, 200));
		tablePanel.add(extensionTablePanel);

		JPanel xmlPanel = new JPanel();
		xmlPanel.setLayout(new BorderLayout());
		xmlPanel.setPreferredSize(new Dimension(300, 200));
		xmlPanel.add(extensionXmlPanel);

		extensionPanel.add("Table", tablePanel);
		extensionPanel.add("XML", xmlPanel);

		add(extensionPanel, BorderLayout.CENTER);
		String prefix = "";
		if (structureRefPanel.getSelectedItem() != null) {
			String name = structureRefPanel.getSelectedItem().toString();
			int index = name.indexOf(":");
			if (index != -1) {
				prefix = name.substring(0, index);
				name = name.substring(index + 1);
				owner.removeAttribute("xmlns");
				owner.addAttribute(new XMLAttribute(owner, "xmlns", BPMNModelUtils.getDefinitions(owner).getNamespace(prefix)));
			}
			owner.setElementName(name);
		}
		initExtensionContent(prefix, owner);
		extensionTablePanel.addSheetPropertyChangeListener(listener);
	}

	private RTextScrollPane createXMLTab() {
		RSyntaxTextArea xmlPane = new RSyntaxTextArea();
		xmlPane.setEditable(false);
		xmlPane.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_XML);
		xmlPane.setCodeFoldingEnabled(true);
		RTextScrollPane xmlsp = new RTextScrollPane(xmlPane);
		xmlsp.setFoldIndicatorEnabled(true);
		return xmlsp;
	}

	private void initExtensionContent(String prefix, XMLExtensionElement owner) {
		extensionTablePanel.fillData(null);
		XMLComplexElement structure = getStructure(prefix, owner);
		if (structure != null) {
			XMLComplexElement dataXml = XMLModelUtils.generateXmlFromSchema(structure, true, null);
			dataXml.remove("xmlns");

			XMLElement childXml = owner.getChildElement();
			if (childXml != null) {
				String dataString = null;
				if (childXml instanceof XMLComplexElement) {
					Document doc = XMLModelUtils.createDocument();
					new XMLModelCodec().encode(doc, (XMLComplexElement) childXml);
					dataString = XMLModelUtils.getXml(doc);
				} else if (childXml instanceof XMLExtensionElement) {
					org.w3c.dom.Element xml = XMLModelUtils.createDocument().createElement(childXml.toName());
					new XMLModelCodec().encodeExtensionElement(xml, childXml, true);
					dataString = XMLModelUtils.getXml(xml);
				}
				new XMLModelCodec().decode(XMLModelUtils.parseXml(new ByteArrayInputStream(dataString.getBytes())).getDocumentElement(), dataXml);
			}

			if (owner.getChildElement() != null) {
				owner.removeChildElement();
			}
			owner.addElement(dataXml);

			extensionTablePanel.fillData(dataXml);

			Document doc = XMLModelUtils.createDocument();
			new XMLModelCodec().encode(doc, dataXml);
			extensionXmlPanel.getTextArea().setText(XMLModelUtils.getXml(doc));
		}
	}

	private XMLComplexElement getStructure(String prefix, XMLExtensionElement owner) {
		String typeName = owner.toName();
		org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions definitions = BPMNModelUtils.getDefinitions(owner);
		for (XMLElement el : definitions.getImportedElement(prefix)) {
			if (el instanceof Definitions) {
				Element structure = ((Definitions) el).getSchemaElement(typeName);
				if (structure != null) {
					return structure;
				}
				org.yaoqiang.model.wsdl.elements.Message message = ((Definitions) el).getMessage(typeName);
				if (message != null) {
					return message.getStructure();
				}
			} else if (el instanceof Schema) {
				ComplexType structure = ((Schema) el).getComplexType(typeName);
				if (structure != null) {
					structure.setNamespace(((Schema) el).getTargetNamespace());
					return structure;
				}
			}
		}
		return null;
	}

	private PropertyChangeListener listener = new PropertyChangeListener() {
		public void propertyChange(PropertyChangeEvent evt) {
			Property prop = (Property) evt.getSource();
			prop.writeToObject(null);

			Document doc = extensionTablePanel.getXMLDocument();
			if (doc != null) {
				extensionXmlPanel.getTextArea().setText(XMLModelUtils.getXml(doc));
			} else {
				extensionXmlPanel.getTextArea().setText("");
			}

			panelContainer.setModified(true);
		}
	};

	public void saveObjects() {
		namePanel.saveObjects();
		XMLExtensionElement extEl = (XMLExtensionElement) owner;
		XMLComplexElement dataXml = extensionTablePanel.getData();
		if (dataXml != null) {
			if (extEl.getChildElement() != null) {
				extEl.removeChildElement();
			}
			extEl.addElement(dataXml);
		}
		super.saveObjects();
	}

}
