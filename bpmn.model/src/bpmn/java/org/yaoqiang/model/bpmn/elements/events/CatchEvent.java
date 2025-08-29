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
package org.yaoqiang.model.bpmn.elements.events;

import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.XMLTextElements;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutput;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutputAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutputAssociations;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutputs;
import org.yaoqiang.model.bpmn.elements.process.data.OutputSet;

/**
 * CatchEvent
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public abstract class CatchEvent extends Event {

	private static final long serialVersionUID = 1722441028570528345L;

	public CatchEvent(FlowElements parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "parallelMultiple", Boolean.FALSE.toString()));
		add(new DataOutputs(this));
		add(new DataOutputAssociations(this));
		add(new OutputSet(this));
		add(new EventDefinitions(this));
		add(new XMLTextElements(this, "eventDefinitionRef"));
	}

	public final boolean isParallelMultiple() {
		return Boolean.parseBoolean(get("parallelMultiple").toValue());
	}

	public final DataOutputs getDataOutputs() {
		return (DataOutputs) get("dataOutputs");
	}

	public final List<XMLElement> getDataOutputList() {
		return getDataOutputs().getXMLElements();
	}

	public final DataOutput getDataOutput(String id) {
		return (DataOutput) getDataOutputs().getCollectionElement(id);
	}

	public final DataOutput getDataOutputByItemRef(String itemRef) {
		for (XMLElement d : getDataOutputList()) {
			if (((DataOutput) d).getItemSubjectRef().equals(itemRef)) {
				return (DataOutput) d;
			}
		}
		return null;
	}

	public final DataOutput getDataOutputByName(String name) {
		for (XMLElement d : getDataOutputList()) {
			if (((DataOutput) d).getName().equals(name)) {
				return (DataOutput) d;
			}
		}
		return null;
	}

	public final DataOutputAssociations getDataOutputAssociations() {
		return (DataOutputAssociations) get("dataOutputAssociations");
	}

	public final List<XMLElement> getDataOutputAssociationList() {
		return getDataOutputAssociations().getXMLElements();
	}

	public final OutputSet getOutputSet() {
		return (OutputSet) get("outputSet");
	}

	public final void setParallelMultiple(boolean parallelMultiple) {
		set("parallelMultiple", String.valueOf(parallelMultiple));
	}

	public final DataOutput addDataOutput(String id, String name, String itemSubjectRef, boolean isCollection) {
		DataOutput dataOutput = (DataOutput) getDataOutputs().generateNewElement();
		dataOutput.setId(id);
		dataOutput.setName(name);
		dataOutput.setItemSubjectRef(itemSubjectRef);
		dataOutput.setIsCollection(isCollection);
		getDataOutputs().add(dataOutput);
		addDataOutputRef(id);
		return dataOutput;
	}

	public final void addDataOutputRef(String id) {
		if (!getOutputSet().getDataOutputRefs().contains(id)) {
			XMLTextElement dataOutputRef = (XMLTextElement) getOutputSet().getDataOutputRefs().generateNewElement();
			dataOutputRef.setValue(id);
			getOutputSet().getDataOutputRefs().add(dataOutputRef);
		}
	}

	public final DataOutputAssociation addDataOutputAssociation(String id, String dataOutputId, String targetId) {
		DataOutputAssociation doa = (DataOutputAssociation) getDataOutputAssociations().generateNewElement();
		doa.setId(id);
		doa.addSourceRef(dataOutputId);
		doa.setTargetRef(targetId);
		getDataOutputAssociations().add(doa);
		return doa;
	}

	public final void removeDataOutput(String id) {
		getDataOutputs().remove(id);
		getOutputSet().getDataOutputRefs().remove(id);
	}

	public final void removeDataOutputRef(String value) {
		getOutputSet().getDataOutputRefs().remove(value);
	}

	public final void removeDataOutputAssociation(String id) {
		getDataOutputAssociations().remove(id);
	}

	public final void clearDataOutputs() {
		getDataOutputs().clear();
		getOutputSet().getDataOutputRefs().clear();
	}

}
