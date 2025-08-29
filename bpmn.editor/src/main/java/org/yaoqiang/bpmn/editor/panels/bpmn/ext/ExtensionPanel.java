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
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import org.w3c.dom.Document;
import org.yaoqiang.bpmn.editor.panels.XMLPropertyEditor;
import org.yaoqiang.bpmn.editor.panels.data.XMLPropertyEditorFactory;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLModelCodec;
import org.yaoqiang.model.util.XMLModelUtils;
import org.yaoqiang.model.xsd.elements.Attribute;
import org.yaoqiang.model.xsd.elements.Element;
import org.yaoqiang.model.xsd.elements.Schema;
import org.yaoqiang.model.xsd.elements.SimpleType;

import com.l2fprod.common.propertysheet.DefaultProperty;
import com.l2fprod.common.propertysheet.Property;
import com.l2fprod.common.propertysheet.PropertyEditorRegistry;
import com.l2fprod.common.propertysheet.PropertySheetPanel;

public class ExtensionPanel extends JPanel {

	private static final long serialVersionUID = -7099785354464828305L;

	private PropertySheetPanel sheet;

	private List<XMLProperty> customProperties = new ArrayList<XMLProperty>();

	private PropertyEditorRegistry registry;

	private XMLComplexElement data;

	public ExtensionPanel() {
		setLayout(new BorderLayout());
		sheet = new PropertySheetPanel(new ExtensionTable());
		sheet.getTable().setWantsExtraIndent(true);
		sheet.setToolBarVisible(false);
		sheet.setDescriptionVisible(false);
		registry = (PropertyEditorRegistry) sheet.getEditorFactory();

		add(sheet);
	}

	public void addSheetPropertyChangeListener(PropertyChangeListener listener) {
		sheet.addPropertySheetChangeListener(listener);
	}

	public void removeSheetPropertyChangeListener(PropertyChangeListener listener) {
		sheet.removePropertyChangeListener(listener);
	}

	public void fillData(XMLComplexElement data) {
		this.data = data;
		List<Property> properties = new ArrayList<Property>();
		properties.addAll(addProperties(null, "", data));
		sheet.setProperties(properties.toArray(new Property[properties.size()]));
		for (Property p : sheet.getProperties()) {
			p.readFromObject(data);
		}
	}

	public List<Property> addProperties(DefaultProperty parent, String category, XMLElement data) {
		List<Property> properties = new ArrayList<Property>();
		if (data == null) {
			return properties;
		}
		boolean isCollection = false;
		List<XMLElement> children = new ArrayList<XMLElement>();
		if (data instanceof XMLComplexElement) {
			children = ((XMLComplexElement) data).getXMLElements();
			children.addAll(((XMLComplexElement) data).getXMLAttributes());
		} else if (data instanceof XMLCollectionElement) {
			isCollection = true;
			children = ((XMLCollectionElement) data).getSortedXMLElements();
		}

		XMLElement elementType = data.getElementType();

		if (children.isEmpty() && (data instanceof XMLComplexElement || data instanceof XMLAttribute)) {
			if (parent != null || data.isEmpty()) {
				Class<?> type = String.class;
				String typeString = "";
				if (elementType != null && (elementType instanceof Element || elementType instanceof Attribute)) {
					Schema schema = XMLModelUtils.getSchema(elementType);
					typeString = ((XMLComplexElement) elementType).get("type").toValue();
					SimpleType simpleType = schema.getSimpleType(typeString);
					if (simpleType != null) {
						typeString = simpleType.getRestriction().getBase();
					}
				}
				String value = data.toValue();
				if (typeString.endsWith("boolean") || "false".equals(value) || "true".equals(value)) {
					type = Boolean.class;
				} else {
					if (value != null) {
						try {
							Integer.parseInt(value);
							type = Integer.class;
						} catch (NumberFormatException e) {
							type = null;
						}
						if (type == null) {
							try {
								Double.parseDouble(value);
								type = Double.class;
							} catch (NumberFormatException e) {
								type = null;
							}
						}
					}
					if (type == null) {
						type = String.class;
					}
				}
				List<String> values = null;
				boolean isCustomEditor = false;

				if (elementType != null && (elementType instanceof Element || elementType instanceof Attribute)) {
					String t = ((XMLComplexElement) elementType).get("type").toValue();
					if (t.endsWith("date")) {
						type = DatePropertyEditor.class;
					} else if ((t.endsWith("dayTimeDuration") || t.endsWith("yearMonthDuration"))) {
						type = DurationPropertyEditor.class;
					} else {
						String editor = XMLModelUtils.getXmlPropertyEditor(elementType);
						XMLPropertyEditor propertyEditor = XMLPropertyEditorFactory.getEditor(editor);
						if (propertyEditor != null) {
							values = propertyEditor.getAvailableValues(data);
							type = SelectionEditor.class;
							isCustomEditor = true;
						} else {
							Schema schema = XMLModelUtils.getSchema(elementType);
							SimpleType simpleType = schema.getSimpleType(t);
							if (simpleType != null) {
								values = simpleType.getRestriction().getEnumerationValues();
								type = SelectionEditor.class;
							}
						}
					}
				}

				XMLProperty property = new XMLProperty(data, category, type);
				if (type == SelectionEditor.class) {
					registry.registerEditor(property, new SelectionEditor(values));
					if (isCustomEditor) {
						customProperties.add(property);
					}
				} else if (type == DatePropertyEditor.class) {
					registry.registerEditor(property, new DatePropertyEditor());
				} else if (type == DurationPropertyEditor.class) {
					String t = "";
					if (elementType instanceof Element) {
						t = ((Element) elementType).getType();
					} else if (elementType instanceof Attribute) {
						t = ((Attribute) elementType).getType();
					}
					registry.registerEditor(property, new DurationPropertyEditor(t));
				}
				if (parent == null) {
					properties.add(property);
				} else {
					parent.addSubProperty(property);
				}
			} else {
				DefaultProperty property = new ReadOnlyXMLProperty(data, category);
				properties.add(property);
			}
		} else {
			DefaultProperty property = null;
			if (data.toName().isEmpty()) {
				property = parent;
			} else {
				property = new ReadOnlyXMLProperty(data, category);
				if (!isCollection) {
					if (parent != null) {
						parent.addSubProperty(property);
					} else {
						properties.add(property);
					}
				}
			}
			for (XMLElement child : children) {
				properties.addAll(addProperties(isCollection ? parent : property, category, child));
			}
		}
		return properties;
	}

	public Document getXMLDocument() {
		if (data == null) {
			return null;
		}
		Document doc = XMLModelUtils.createDocument();
		new XMLModelCodec().encode(doc, data);
		return doc;
	}

	public XMLComplexElement getData() {
		return data;
	}

	class XMLProperty extends DefaultProperty {

		private static final long serialVersionUID = 8999344578570046084L;

		private XMLElement data;

		public XMLProperty(XMLElement data, String category, Class<?> type) {
			this.data = data;
			setName(data.toName());
			setDisplayName(data.toName());
			setShortDescription(data.toName());
			setCategory(category);
			setType(type);
		}

		public XMLElement getData() {
			return data;
		}

		public Object getElementValue() {
			String value = data.toValue();
			if (getType() == Boolean.class) {
				return Boolean.valueOf(value);
			} else if (getType() == Integer.class) {
				return Integer.valueOf(value);
			} else if (getType() == Double.class) {
				return Double.valueOf(value);
			}
			return value;
		}

		public boolean equals(Object other) {
			return super.equals(other) && this.data == ((XMLProperty) other).data;
		}

		public void readFromObject(Object object) {
			initializeValue(getElementValue());
		}

		public void writeToObject(Object object) {
			Object value = getValue();
			if (getType() == SelectionEditor.class) {
				if (value != null && !value.toString().trim().isEmpty()) {
					data.setValue(value.toString());
				} else {
					data.setValue(null);
				}
				if (customProperties.contains(XMLProperty.this)) {
					for (XMLProperty p : customProperties) {
						if (p == XMLProperty.this) {
							continue;
						}
						registry.unregisterEditor(p);
						String editor = XMLModelUtils.getXmlPropertyEditor(p.getData().getElementType());
						XMLPropertyEditor propertyEditor = XMLPropertyEditorFactory.getEditor(editor);
						if (propertyEditor != null) {
							List<String> values = propertyEditor.getAvailableValues(p.getData());
							registry.registerEditor(p, new SelectionEditor(values));
						}
					}
				}
			} else {
				data.setValue(value.toString());
			}
		}
	}

	class ReadOnlyXMLProperty extends DefaultProperty {

		private static final long serialVersionUID = 8999344578570046084L;

		private XMLElement data;

		public ReadOnlyXMLProperty(XMLElement data, String category) {
			this.data = data;
			setName(data.toName());
			setDisplayName(data.toName());
			setShortDescription(data.toName());
			setCategory(category);
		}

		public XMLElement getData() {
			return data;
		}

		public void readFromObject(Object object) {
			for (Property subProperty : getSubProperties()) {
				subProperty.readFromObject(object);
			}
		}

		public void writeToObject(Object object) {
			for (Property subProperty : getSubProperties()) {
				subProperty.writeToObject(object);
			}
		}
	}
}
