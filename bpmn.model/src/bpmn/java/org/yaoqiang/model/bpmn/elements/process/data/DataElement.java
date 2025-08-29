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
package org.yaoqiang.model.bpmn.elements.process.data;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.ItemDefinition;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;

/**
 * DataElement
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public abstract class DataElement extends BaseElement implements ItemAwareElement {

	private static final long serialVersionUID = -3963588660300210208L;

	private Object data = null;

	public DataElement(XMLElement parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "name"));
		add(new XMLAttribute(this, "itemSubjectRef"));
		add(new DataState(this));
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final void setName(String name) {
		set("name", name);
	}

	public final String getItemSubjectRef() {
		return get("itemSubjectRef").toValue();
	}

	public final void setItemSubjectRef(String itemSubjectRef) {
		set("itemSubjectRef", itemSubjectRef);
	}

	public final String getStructureRef() {
		ItemDefinition itemDefinition = (ItemDefinition) BPMNModelUtils.getDefinitions(this).getRootElement(getItemSubjectRef());
		if (itemDefinition == null) {
			return getItemSubjectRef();
		}
		return itemDefinition.getStructureRef();
	}

	public final String getDataState() {
		return ((DataState) get("dataState")).getName();
	}

	public final void setDataState(String dataState) {
		((DataState) get("dataState")).setName(dataState);
	}

	public final XMLComplexElement getStructure() {
		ItemDefinition itemDefinition = (ItemDefinition) BPMNModelUtils.getDefinitions(this).getRootElement(getItemSubjectRef());
		if (itemDefinition == null) {
			return null;
		}
		return itemDefinition.getRefStructure();
	}

	public boolean isComplexData() {
		ItemDefinition itemDefinition = (ItemDefinition) BPMNModelUtils.getDefinitions(this).getRootElement(getItemSubjectRef());
		if (itemDefinition == null) {
			return getItemSubjectRef().endsWith("base64Binary");
		} else {
			return itemDefinition.getRefStructure() != null;
		}
	}

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
		XMLExtensionElement extensions = getExtensionElements();
		XMLExtensionElement dataElement = extensions.getChildElement("yaoqiang:data");
		if (dataElement != null) {
			extensions.removeChildElement(dataElement);
			dataElement = null;
		}
		if (data != null && this instanceof DataOutput) {
			dataElement = new XMLExtensionElement(extensions, "yaoqiang:data");
			dataElement.setPrefix("yaoqiang");
			extensions.addChildElement(dataElement);
			if (data instanceof XMLElement) {
				dataElement.addElement((XMLElement) data);
			} else {
				XMLExtensionElement textElement = new XMLExtensionElement(dataElement, "#text");
				dataElement.addChildElement(textElement);
				textElement.setValue(data.toString());
			}
		}
	}

}
