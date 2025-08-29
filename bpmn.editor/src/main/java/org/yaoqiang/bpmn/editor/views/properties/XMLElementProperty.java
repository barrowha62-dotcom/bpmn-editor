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
package org.yaoqiang.bpmn.editor.views.properties;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.yaoqiang.bpmn.editor.views.properties.editor.DataObjectRefEditor;
import org.yaoqiang.bpmn.editor.views.properties.editor.ItemKindEditor;
import org.yaoqiang.bpmn.editor.views.properties.editor.ItemSubjectRefEditor;
import org.yaoqiang.bpmn.editor.views.properties.editor.MessageRefEditor;
import org.yaoqiang.bpmn.editor.views.properties.editor.OperationRefEditor;
import org.yaoqiang.bpmn.editor.views.properties.editor.StructureRefEditor;
import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.core.common.ItemDefinition;
import org.yaoqiang.model.bpmn.elements.core.common.Message;
import org.yaoqiang.model.bpmn.elements.core.service.Interface;
import org.yaoqiang.model.bpmn.elements.core.service.Operation;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;

import com.l2fprod.common.propertysheet.DefaultProperty;
import com.l2fprod.common.propertysheet.PropertyEditorRegistry;

public class XMLElementProperty extends DefaultProperty {

	private static final long serialVersionUID = 4585018200285450853L;

	private XMLElement el;

	private PropertyEditorRegistry registry;

	private boolean readonly;

	public XMLElementProperty(XMLElement el, String category, PropertyEditorRegistry registry, boolean readonly) {
		this.el = el;
		this.registry = registry;
		this.readonly = readonly;
		setCategory(category);
		init();
	}

	public void readFromObject(Object object) {
		initializeValue(getElementValue());
	}

	public void writeToObject(Object object) {
		setElementValue(getValue());
	}

	public Object getElementValue() {
		String value = el.toValue();
		if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")) {
			return Boolean.valueOf(value);
		} else if (integerProperties.contains(el.toName())) {
			return Integer.valueOf(value);
		}
		return value;
	}

	public void setElementValue(Object value) {
		if (el.toName().equals("id")) {
			XMLElement parent = el.getParent().getParent();
			if (parent instanceof XMLCollectionElement) {
				XMLElement element = ((XMLCollectionElement) parent).remove(el.toValue());
				el.setValue(value.toString());
				((XMLCollectionElement) parent).add(element);
			}
		} else {
			el.setValue(value.toString());
		}
	}

	public XMLElement getXMLElement() {
		return el;
	}

	private void init() {
		setName(el.toName());
		setDisplayName(el.toName());

		if (readonly
				|| el.toName().equals("targetNamespace")
				|| el.toName().equals("exporter")
				|| el.toName().startsWith("exporterVersion")
				|| el.toName().equals("sourceRef")
				|| el.toName().startsWith("targetRef")
				|| el.toName().equals("dataInputRefs")
				|| el.toName().startsWith("dataOutputRefs")
				|| el.toName().equals("processRef")
				|| el.toName().equals("id")
				&& (el.getParent() instanceof ItemAwareElement || el.getParent() instanceof ItemDefinition || el.getParent() instanceof Message
						|| el.getParent() instanceof Interface || el.getParent() instanceof Operation || el.getParent() instanceof BPMNProcess || el
							.getParent() instanceof Participant)) {
			setEditable(false);
		}

		if (booleanProperties.contains(el.toName()) || el.toValue().equalsIgnoreCase("true") || el.toValue().equalsIgnoreCase("false")) {
			setType(Boolean.class);
		} else if (integerProperties.contains(el.toName())) {
			setType(Integer.class);
		} else {
			setType(String.class);
		}

		if (el.toName().equals("dataObjectRef")) {
			registry.registerEditor(this, new DataObjectRefEditor((DataObjectReference) el.getParent()));
		} else if (el.toName().equals("itemSubjectRef") || el.toName().equals("itemRef")) {
			registry.registerEditor(this, new ItemSubjectRefEditor(el.getParent()));
		} else if (el.toName().equals("structureRef")) {
			registry.registerEditor(this, new StructureRefEditor(el.getParent()));
		} else if (el.toName().equals("itemKind")) {
			registry.registerEditor(this, ItemKindEditor.class);
		} else if (el.toName().equals("messageRef") || el.toName().equals("inMessageRef") || el.toName().equals("outMessageRef")) {
			registry.registerEditor(this, new MessageRefEditor(el.getParent()));
		} else if (el.toName().equals("operationRef")) {
			registry.registerEditor(this, new OperationRefEditor(el.getParent()));
		}
	}

	private Set<String> booleanProperties = new HashSet<String>(
			Arrays.asList(new String[] { "isExecutable", "waitForCompletion", "isRequired", "isImmediate" }));

	private Set<String> integerProperties = new HashSet<String>(
			Arrays.asList(new String[] { "startQuantity", "completionQuantity", "capacity", "loopMaximum" }));

}
