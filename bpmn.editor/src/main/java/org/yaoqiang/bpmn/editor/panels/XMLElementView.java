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
package org.yaoqiang.bpmn.editor.panels;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.bpmn.elements.core.common.BPMNError;
import org.yaoqiang.model.bpmn.elements.core.common.Expression;
import org.yaoqiang.model.bpmn.elements.core.common.ItemDefinition;
import org.yaoqiang.model.bpmn.elements.core.common.Message;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.service.Operation;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;
import org.yaoqiang.model.bpmn.elements.process.data.DataStoreReference;

/**
 * XMLElementView
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class XMLElementView {

	public final static int TONAME = 1;

	public final static int TOVALUE = 2;

	protected XMLElement element;

	protected String elementString = "";

	protected int type = 1;

	public XMLElementView(XMLElement el, int type) {
		this.element = el;
		this.type = type;
	}

	public XMLElementView(String el) {
		this.elementString = el;
	}

	public XMLElement getElement() {
		return element;
	}

	public void setElement(XMLElement el) {
		this.element = el;
	}

	public String getElementString() {
		return this.elementString;
	}

	public boolean equals(Object obj) {
		if (!(obj instanceof XMLElementView))
			return false;
		if (getElement() != null) {
			XMLElement el = getElement();
			XMLElement el2 = (((XMLElementView) obj).getElement());
			if (el2 == null) {
				return false;
			} else if (el == el2) {
				return true;
			} else if (el instanceof BaseElement && el.getClass().equals(el2.getClass()) && el.toName().equals(el2.toName())) {
				return (((BaseElement) el).getId().equals(((BaseElement) el2).getId()));
			} else if (el instanceof XMLTextElement && el.getClass().equals(el2.getClass()) && el.toName().equals(el2.toName())) {
				return (((XMLTextElement) el).toValue().equals(((XMLTextElement) el2).toValue()));
			}
		} else if (getElementString() != null) {
			return getElementString().equals(((XMLElementView) obj).getElementString());
		}
		return false;
	}

	public String toString() {
		if (element != null) {
			if (type == TONAME) {
				if (element instanceof SequenceFlow || element instanceof org.yaoqiang.model.dmn.elements.ItemDefinition) {
					return element.toString();
				} else if (element instanceof BaseElement) {
					XMLElement name = ((BaseElement) element).get("name");
					String id = ((BaseElement) element).getId();
					String value = "";
					if (element instanceof Message || element instanceof BPMNError) {
						if (name != null && name.toValue().length() != 0) {
							value = name.toValue();
						} else {
							value = id;
						}
						if (element instanceof Message) {
							value += " (" + ((Message) element).getItemStructureRef() + ")";
						} else if (element instanceof BPMNError) {
							value += " (" + ((BPMNError) element).getErrorStructureRef() + ")";
						}
					} else {
						if (name != null && name.toValue().length() != 0) {
							if (id.length() != 0 && !(element instanceof Operation)) {
								value = id + " (" + name.toValue() + ")";
							} else {
								value = name.toValue();
							}
						} else if (id.length() != 0) {
							if (element instanceof ItemDefinition) {
								value = ((ItemDefinition) element).getStructureRef() + " (" + id + ")";
							} else {
								value = id;
							}
						} else if (element instanceof Expression) {
							value = ResourceMap.getString(element.toName() + ".Element.text");
						}
					}

					if (element instanceof DataObjectReference || element instanceof DataStoreReference) {
						value += " Reference (" + element.toString() + ")";
					} else if (element instanceof Operation) {
						value = ((Operation) element).getParent().getParent().getName() + ":" + value;
					}
					return value;
				}

				return element.toName();
			}
			return element.toValue();

		} else {
			return elementString;
		}
	}
}