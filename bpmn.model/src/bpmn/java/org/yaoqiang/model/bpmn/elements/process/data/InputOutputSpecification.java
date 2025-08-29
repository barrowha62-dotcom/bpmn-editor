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

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;

/**
 * InputOutputSpecification
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class InputOutputSpecification extends BaseElement {

	private static final long serialVersionUID = 7583470044108280711L;

	public InputOutputSpecification(XMLElement parent) {
		super(parent, "ioSpecification");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new DataInputs(this));
		add(new DataOutputs(this));
		add(new InputSets(this));
		add(new OutputSets(this));
	}

	public final DataInputs getDataInputs() {
		return (DataInputs) get("dataInputs");
	}

	public final DataOutputs getDataOutputs() {
		return (DataOutputs) get("dataOutputs");
	}

	public final List<DataInput> getDataInputs(boolean isCollection) {
		List<DataInput> dataInputs = new ArrayList<DataInput>();
		for (XMLElement el : getDataInputList()) {
			if (((DataInput) el).isCollection() == isCollection) {
				dataInputs.add((DataInput) el);
			}
		}
		return dataInputs;
	}

	public final List<XMLElement> getDataInputList() {
		return getDataInputs().getXMLElements();
	}

	public final DataInput getDataInput(String id) {
		return (DataInput) getDataInputs().getCollectionElement(id);
	}

	public final DataInput getDataInputByItemRef(String itemRef) {
		for (XMLElement d : getDataInputList()) {
			if (((DataInput) d).getItemSubjectRef().equals(itemRef)) {
				return (DataInput) d;
			}
		}
		return null;
	}

	public final DataInput getDataInputByName(String name) {
		for (XMLElement d : getDataInputList()) {
			if (((DataInput) d).getName().equals(name)) {
				return (DataInput) d;
			}
		}
		return null;
	}

	public final List<DataOutput> getDataOutputs(boolean isCollection) {
		List<DataOutput> dataInputs = new ArrayList<DataOutput>();
		for (XMLElement el : getDataOutputList()) {
			if (((DataOutput) el).isCollection() == isCollection) {
				dataInputs.add((DataOutput) el);
			}
		}
		return dataInputs;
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

	public final XMLElement getDataInOut(String id) {
		XMLElement dout = getDataOutputs().getCollectionElement(id);
		if (dout == null) {
			return getDataInputs().getCollectionElement(id);
		} else {
			return dout;
		}
	}

	public final InputSets getInputSets() {
		return (InputSets) get("inputSets");
	}

	public final OutputSets getOutputSets() {
		return (OutputSets) get("outputSets");
	}

	public final InputSet getInputSet() {
		InputSet inputSet = null;
		if (getInputSets().isEmpty()) {
			inputSet = (InputSet) getInputSets().generateNewElement();
			getInputSets().add(inputSet);
		} else {
			inputSet = (InputSet) getInputSets().getXMLElements().get(0);
		}
		return inputSet;
	}

	public final OutputSet getOutputSet() {
		OutputSet outputSet = null;
		if (getOutputSets().isEmpty()) {
			outputSet = (OutputSet) getOutputSets().generateNewElement();
			getOutputSets().add(outputSet);
		} else {
			outputSet = (OutputSet) getOutputSets().getXMLElements().get(0);
		}
		return outputSet;
	}

	public boolean isEmpty() {
		boolean isEmpty = true;
		for (XMLElement el : getXMLElements()) {
			isEmpty = isEmpty && (el.isEmpty() || ((XMLCollectionElement) el).getXMLElements().get(0).isEmpty());
		}
		return isEmpty;
	}

	public void clear() {
		getDataInputs().clear();
		getDataOutputs().clear();
		getInputSets().clear();
		getOutputSets().clear();
	}

	public final DataInput addDataInput(String id, String name, String itemSubjectRef, boolean isCollection) {
		DataInput dataInput = (DataInput) getDataInputs().generateNewElement();
		dataInput.setId(id);
		dataInput.setItemSubjectRef(itemSubjectRef);
		dataInput.setIsCollection(isCollection);
		dataInput.setName(name);
		getDataInputs().add(dataInput);
		addDataInputRef(id);
		return dataInput;
	}

	public final void addDataInput(DataInput dataInput) {
		getDataInputs().add(dataInput);
		addDataInputRef(dataInput.getId());
	}

	public final void addDataInputs(List<XMLElement> dataInputs) {
		getDataInputs().addAll(dataInputs);
		for (XMLElement di : dataInputs) {
			addDataInputRef(((BaseElement) di).getId());
		}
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

	public final void addDataOutput(DataOutput dataOutput) {
		getDataOutputs().add(dataOutput);
		addDataOutputRef(dataOutput.getId());
	}

	public final void addDataOutputs(List<XMLElement> dataOutputs) {
		getDataOutputs().addAll(dataOutputs);
		for (XMLElement d : dataOutputs) {
			addDataOutputRef(((BaseElement) d).getId());
		}
	}

	public final void addDataInputRef(String id) {
		InputSet inputSet = getInputSet();
		if (getOutputSets().isEmpty()) {
			getOutputSets().add(getOutputSets().generateNewElement());
		}
		if (!inputSet.getDataInputRefs().contains(id)) {
			XMLTextElement dataInputRef = (XMLTextElement) inputSet.getDataInputRefs().generateNewElement();
			dataInputRef.setValue(id);
			inputSet.getDataInputRefs().add(dataInputRef);
		}
	}

	public final void addDataOutputRef(String id) {
		if (getInputSets().isEmpty()) {
			getInputSets().add(getInputSets().generateNewElement());
		}
		OutputSet outputSet = getOutputSet();
		if (!outputSet.getDataOutputRefs().contains(id)) {
			XMLTextElement dataOutputRef = (XMLTextElement) outputSet.getDataOutputRefs().generateNewElement();
			dataOutputRef.setValue(id);
			outputSet.getDataOutputRefs().add(dataOutputRef);
		}
	}

	public final void removeDataInput(String id) {
		getDataInputs().remove(id);
		InputSet inputSet = (InputSet) getInputSets().getXMLElements().get(0);
		inputSet.getDataInputRefs().remove(id);
	}

	public final void removeDataInputRef(String value) {
		InputSet inputSet = (InputSet) getInputSets().getXMLElements().get(0);
		inputSet.getDataInputRefs().remove(value);
	}

	public final void removeDataOutput(String id) {
		getDataOutputs().remove(id);
		OutputSet outputSet = (OutputSet) getOutputSets().getXMLElements().get(0);
		outputSet.getDataOutputRefs().remove(id);
	}

	public final void removeDataOutputRef(String value) {
		OutputSet outputSet = (OutputSet) getOutputSets().getXMLElements().get(0);
		outputSet.getDataOutputRefs().remove(value);
	}
}
