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
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElement;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.bpmn.elements.core.common.ItemDefinition;

/**
 * DataObject
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DataObject extends FlowElement implements ItemAwareElement {

	private static final long serialVersionUID = -4215633603526267600L;

	private Object data = null;

	public DataObject(String name, boolean isCollection) {
		this((FlowElements) null);
		setName(name);
		setIsCollection(isCollection);
	}

	public DataObject(FlowElements parent) {
		super(parent, "dataObject");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "isCollection", Boolean.FALSE.toString()));
		add(new XMLAttribute(this, "itemSubjectRef"));
		add(new DataState(this));
	}

	public final boolean isCollection() {
		return Boolean.parseBoolean(get("isCollection").toValue());
	}

	public final void setIsCollection(boolean isCollection) {
		set("isCollection", String.valueOf(isCollection));
	}

	public final String getDataState() {
		return ((DataState) get("dataState")).getName();
	}

	public final void setDataState(String dataState) {
		((DataState) get("dataState")).setName(dataState);
	}

	public final String getItemSubjectRef() {
		return get("itemSubjectRef").toValue();
	}

	public final String getStructureRef() {
		ItemDefinition itemDefinition = (ItemDefinition) BPMNModelUtils.getDefinitions(this).getRootElement(getItemSubjectRef());
		if (itemDefinition == null) {
			return getItemSubjectRef();
		}
		return itemDefinition.getStructureRef();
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

	public boolean isGraphicalElement() {
		return false;
	}

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
	}

}
