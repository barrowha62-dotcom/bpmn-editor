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
package org.yaoqiang.model.bpmn.elements.process.activities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.bpmn.elements.core.common.FlowNode;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.events.BoundaryEvent;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.data.DataInput;
import org.yaoqiang.model.bpmn.elements.process.data.DataInputAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataInputAssociations;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutput;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutputAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutputAssociations;
import org.yaoqiang.model.bpmn.elements.process.data.InputOutputSpecification;
import org.yaoqiang.model.bpmn.elements.process.data.InputSet;
import org.yaoqiang.model.bpmn.elements.process.data.OutputSet;
import org.yaoqiang.model.bpmn.elements.process.data.Properties;
import org.yaoqiang.model.bpmn.elements.process.data.Property;

/**
 * Activity
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public abstract class Activity extends FlowNode {

	private static final long serialVersionUID = -4546869324197772950L;

	public Activity(FlowElements parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "isForCompensation", Boolean.FALSE.toString()));
		add(new XMLAttribute(this, "startQuantity", "1"));
		add(new XMLAttribute(this, "completionQuantity", "1"));
		add(new XMLAttribute(this, "default"));
		add(new InputOutputSpecification(this));
		add(new Properties(this));
		add(new DataInputAssociations(this));
		add(new DataOutputAssociations(this));
		add(new ResourceRoles(this));
		add(new LoopTypes(this));
	}

	public final boolean isForCompensation() {
		return Boolean.parseBoolean(get("isForCompensation").toValue());
	}

	public final void setIsForCompensation(boolean isForCompensation) {
		set("isForCompensation", String.valueOf(isForCompensation));
	}

	public final Properties getProperties() {
		return (Properties) get("properties");
	}

	public final Property getProperty(String id) {
		return (Property) getProperties().getCollectionElement(id);
	}

	public final Property getPropertyByName(String name) {
		for (XMLElement p : getPropertyList()) {
			Property property = (Property) p;
			if (property.getName().equals(name)) {
				return property;
			}
		}
		return null;
	}

	public List<XMLElement> getPropertyList() {
		return getProperties().getXMLElements();
	}

	public List<XMLElement> getProcessProperties() {
		List<XMLElement> properties = new ArrayList<XMLElement>();
		if (getParent().getParent() instanceof SubProcess) {
			properties.addAll(((SubProcess) getParent().getParent()).getAccessibleProperties());
		} else if (getParent().getParent() instanceof BPMNProcess) {
			properties.addAll(((BPMNProcess) getParent().getParent()).getPropertyList());
		}
		return properties;
	}

	public List<XMLElement> getProcessDataInputs() {
		List<XMLElement> dataInputs = new ArrayList<XMLElement>();
		if (getParent().getParent() instanceof SubProcess) {
			dataInputs.addAll(((SubProcess) getParent().getParent()).getProcessDataInputs());
		} else if (getParent().getParent() instanceof BPMNProcess) {
			dataInputs.addAll(((BPMNProcess) getParent().getParent()).getDataInputs());
		}
		return dataInputs;
	}

	public List<XMLElement> getProcessDataObjects() {
		List<XMLElement> dataInputs = new ArrayList<XMLElement>();
		if (getParent().getParent() instanceof SubProcess) {
			dataInputs.addAll(((SubProcess) getParent().getParent()).getProcessDataObjects());
		} else if (getParent().getParent() instanceof BPMNProcess) {
			dataInputs.addAll(((BPMNProcess) getParent().getParent()).getDataObjects());
		}
		return dataInputs;
	}

	public List<XMLElement> getAccessibleProperties() {
		List<XMLElement> properties = getProperties().getXMLElements();
		if (getParent().getParent() instanceof SubProcess) {
			properties.addAll(((SubProcess) getParent().getParent()).getAccessibleProperties());
		} else if (getParent().getParent() instanceof BPMNProcess) {
			properties.addAll(((BPMNProcess) getParent().getParent()).getPropertyList());
		}
		return properties;
	}

	public List<XMLElement> getProcessDataInOuts() {
		List<XMLElement> dataios = new ArrayList<XMLElement>();
		if (getParent().getParent() instanceof BPMNProcess) {
			dataios.addAll(((BPMNProcess) getParent().getParent()).getDataInOuts());
		}
		return dataios;
	}

	public final InputOutputSpecification getIoSpecification() {
		return (InputOutputSpecification) get("ioSpecification");
	}

	public final DataInputAssociations getDataInputAssociations() {
		return (DataInputAssociations) get("dataInputAssociations");
	}

	public final List<XMLElement> getDataInputAssociationList() {
		return getDataInputAssociations().getXMLElements();
	}

	public final XMLElement removeDataInputAssociation(String id) {
		return getDataInputAssociations().remove(id);
	}

	public final DataOutputAssociations getDataOutputAssociations() {
		return (DataOutputAssociations) get("dataOutputAssociations");
	}

	public final List<XMLElement> getDataOutputAssociationList() {
		return getDataOutputAssociations().getXMLElements();
	}

	public final XMLElement removeDataOutputAssociation(String id) {
		return getDataOutputAssociations().remove(id);
	}

	public final List<XMLElement> getDataInOuts() {
		List<XMLElement> dio = getIoSpecification().getDataInputList();
		dio.addAll(getIoSpecification().getDataOutputList());
		return dio;
	}

	public final List<XMLElement> getDataInputs() {
		return getIoSpecification().getDataInputList();
	}

	public final List<DataInput> getDataInputs(boolean isCollection) {
		return getIoSpecification().getDataInputs(isCollection);
	}

	public final List<XMLElement> getDataOutputs() {
		return getIoSpecification().getDataOutputList();
	}

	public final List<DataOutput> getDataOutputs(boolean isCollection) {
		return getIoSpecification().getDataOutputs(isCollection);
	}

	public final DataInput getDataInput(String id) {
		return getIoSpecification().getDataInput(id);
	}

	public final DataInput getDataInputByItemRef(String itemRef) {
		return getIoSpecification().getDataInputByItemRef(itemRef);
	}

	public final DataInput getDataInputByName(String name) {
		return getIoSpecification().getDataInputByName(name);
	}

	public final DataOutput getDataOutput(String id) {
		return getIoSpecification().getDataOutput(id);
	}

	public final DataOutput getDataOutputByItemRef(String itemRef) {
		return getIoSpecification().getDataOutputByItemRef(itemRef);
	}

	public final DataOutput getDataOutputByName(String name) {
		return getIoSpecification().getDataOutputByName(name);
	}

	public final InputSet getInputSet() {
		return getIoSpecification().getInputSet();
	}

	public final OutputSet getOutputSet() {
		return getIoSpecification().getOutputSet();
	}

	public final List<XMLElement> getDataInOutAssociations() {
		List<XMLElement> dio = getDataInputAssociations().getXMLElements();
		dio.addAll(getDataOutputAssociations().getXMLElements());
		return dio;
	}

	public final Properties setProperties(Properties properties) {
		getProperties().clear();
		getProperties().addAll(properties.getXMLElements());
		return properties;
	}

	public final void clearDataProperties() {
		getProperties().clear();
	}

	public final void clearDataInOuts() {
		getIoSpecification().clear();
		getDataInputAssociations().clear();
		getDataOutputAssociations().clear();
	}

	public final DataInput getDataInputAssociationTarget(String sourceId) {
		for (XMLElement dia : getDataInputAssociationList()) {
			if (((DataInputAssociation) dia).getSourceRef().equals(sourceId)) {
				return getDataInput(((DataInputAssociation) dia).getTargetRef());
			}
		}
		return null;
	}

	public final DataOutput getDataOutputAssociationSource(String targetId) {
		for (XMLElement doa : getDataOutputAssociationList()) {
			if (((DataOutputAssociation) doa).getTargetRef().equals(targetId)) {
				return getDataOutput(((DataOutputAssociation) doa).getSourceRef());
			}
		}
		return null;
	}

	public final DataInputAssociation addDataInputAssociation(String id, String sourceId, String dataInputId) {
		DataInputAssociation dia = (DataInputAssociation) getDataInputAssociations().generateNewElement();
		dia.setId(id);
		dia.addSourceRef(sourceId);
		dia.setTargetRef(dataInputId);
		getDataInputAssociations().add(dia);
		return dia;
	}

	public final DataOutputAssociation addDataOutputAssociation(String id, String dataOutputId, String targetId) {
		DataOutputAssociation doa = (DataOutputAssociation) getDataOutputAssociations().generateNewElement();
		doa.setId(id);
		doa.addSourceRef(dataOutputId);
		doa.setTargetRef(targetId);
		getDataOutputAssociations().add(doa);
		return doa;
	}

	public String getLoopType() {
		LoopCharacteristics loopType = getLoopCharacteristics();
		String type = "None";
		if (loopType instanceof StandardLoopCharacteristics) {
			type = "Standard";
		} else if (loopType instanceof MultiInstanceLoopCharacteristics) {
			type = "Multi-Instance";
		}
		return type;
	}

	public void setLoopType(String type) {
		if ("None".equals(type)) {
			setLoopCharacteristics("");
		} else if ("Standard".equals(type)) {
			setLoopCharacteristics(LoopTypes.STANDARD_LOOPCHARACTERISTICS);
		} else if ("Multi-Instance".equals(type)) {
			setLoopCharacteristics(LoopTypes.MULTI_INSTANCE_LOOPCHARACTERISTICS);
		}
	}

	public boolean isTestBefore() {
		return ((StandardLoopCharacteristics) getLoopCharacteristics()).isTestBefore();
	}

	public void setTestBefore(boolean testBefore) {
		((StandardLoopCharacteristics) getLoopCharacteristics()).setTestBefore(testBefore);
	}

	public String getLoopMaximum() {
		return ((StandardLoopCharacteristics) getLoopCharacteristics()).getLoopMaximum();
	}

	public void setLoopMaximum(String loopMaximum) {
		((StandardLoopCharacteristics) getLoopCharacteristics()).setLoopMaximum(loopMaximum);
	}

	public String getLoopCondition() {
		return ((StandardLoopCharacteristics) getLoopCharacteristics()).getLoopCondition();
	}

	public void setLoopCondition(String loopCondition) {
		((StandardLoopCharacteristics) getLoopCharacteristics()).setLoopCondition(loopCondition);
	}

	public boolean getIsSequential() {
		return ((MultiInstanceLoopCharacteristics) getLoopCharacteristics()).isSequential();
	}

	public void setIsSequential(boolean isSequential) {
		((MultiInstanceLoopCharacteristics) getLoopCharacteristics()).setIsSequential(isSequential);
	}

	public final LoopTypes getLoopTypes() {
		return (LoopTypes) get("loopCharacteristics");
	}

	public final LoopCharacteristics getLoopCharacteristics() {
		List<XMLElement> loopTypes = getLoopTypes().getXMLElements();
		if (loopTypes.isEmpty()) {
			return null;
		} else {
			return (LoopCharacteristics) loopTypes.get(0);
		}

	}

	public final LoopCharacteristics setLoopCharacteristics(LoopCharacteristics loopCharacteristics) {
		getLoopTypes().clear();
		getLoopTypes().add(loopCharacteristics);
		return loopCharacteristics;
	}

	public final LoopCharacteristics setLoopCharacteristics(String loopType) {
		getLoopTypes().setType(loopType);
		LoopCharacteristics loopCharacteristics = (LoopCharacteristics) getLoopTypes().generateNewElement();
		getLoopTypes().clear();
		getLoopTypes().add(loopCharacteristics);
		return loopCharacteristics;
	}

	public final ResourceRoles getResourceRoles() {
		return (ResourceRoles) get("resources");
	}

	public final ResourceRoles setResourceRoles(ResourceRoles resourceRoles) {
		getResourceRoles().clear();
		getResourceRoles().addAll(resourceRoles.getXMLElements());
		return resourceRoles;
	}

	public final void clearResourceRoles() {
		getResourceRoles().clear();
	}

	public final String getPerformer() {
		for (XMLElement r : getResourceRoles().toElements()) {
			if (r.toName().equals("humanPerformer") || r.toName().equals("performer")) {
				return ((ResourceRole) r).getResourceAssignmentExpression();
			}
		}
		return "";
	}

	public final String getPotentialOwner() {
		for (XMLElement r : getResourceRoles().toElements()) {
			if (r.toName().equals("potentialOwner")) {
				return ((ResourceRole) r).getResourceAssignmentExpression();
			}
		}
		return "";
	}

	public final String getDefault() {
		return get("default").toValue();
	}

	public final void setDefault(String _default) {
		set("default", _default);
	}

	public SequenceFlow getDefaultSequenceFlow() {
		return (SequenceFlow) getParent().getFlowElement(getDefault());
	}

	public final Set<BoundaryEvent> getBoundaryEvents() {
		Set<BoundaryEvent> events = getParent().getBoundaryEventMap().get(getId());
		if (events == null) {
			events = Collections.emptySet();
		}
		return events;
	}

}
