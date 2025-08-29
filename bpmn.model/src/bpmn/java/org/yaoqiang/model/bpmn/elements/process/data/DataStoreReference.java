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
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;

/**
 * DataStoreReference
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DataStoreReference extends FlowElement implements ItemAwareElement {

	private static final long serialVersionUID = -6862262129645999291L;

	private Object data = null;

	public DataStoreReference() {
		this((FlowElements) null);
	}

	public DataStoreReference(FlowElements parent) {
		super(parent, "dataStoreReference");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "dataStoreRef"));
		add(new XMLAttribute(this, "itemSubjectRef"));
		add(new DataState(this));
	}

	public final DataStore getRefDataStore() {
		Definitions defs = BPMNModelUtils.getDefinitions(this);
		return defs == null ? null : defs.getDataStore(getDataStoreRef());
	}

	public final String getDataStoreRef() {
		return get("dataStoreRef").toValue();
	}

	public final void setDataStoreRef(String dataStoreRef) {
		set("dataStoreRef", dataStoreRef);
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

	public boolean isCollection() {
		return false;
	}

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
	}

	public String toString() {
		return getRefDataStore() == null ? getName() : getRefDataStore().toString();
	}

}
