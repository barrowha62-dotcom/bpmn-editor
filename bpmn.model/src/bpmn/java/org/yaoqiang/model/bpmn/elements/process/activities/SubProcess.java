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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.artifacts.Artifacts;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElement;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElementsContainer;
import org.yaoqiang.model.bpmn.elements.core.common.FlowNode;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.events.BoundaryEvent;
import org.yaoqiang.model.bpmn.elements.events.CompensateEventDefinition;
import org.yaoqiang.model.bpmn.elements.events.IntermediateCatchEvent;
import org.yaoqiang.model.bpmn.elements.events.StartEvent;
import org.yaoqiang.model.bpmn.elements.process.Lane;
import org.yaoqiang.model.bpmn.elements.process.LaneSet;
import org.yaoqiang.model.bpmn.elements.process.LaneSets;
import org.yaoqiang.model.bpmn.elements.process.data.DataObject;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;

/**
 * SubProcess
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class SubProcess extends Activity implements FlowElementsContainer {

	private static final long serialVersionUID = -1614514029751956052L;

	public SubProcess(String name) {
		this((FlowElements) null);
		setName(name);
	}

	public SubProcess(String name, boolean triggeredByEvent) {
		this((FlowElements) null);
		setName(name);
		setTriggeredByEvent(triggeredByEvent);
	}

	public SubProcess(FlowElements parent) {
		super(parent, "subProcess");
	}

	public SubProcess(FlowElements parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "triggeredByEvent", Boolean.FALSE.toString()));
		add(new LaneSets(this));
		add(new FlowElements(this));
		add(new Artifacts(this));
	}

	public final boolean isTriggeredByEvent() {
		return Boolean.parseBoolean(get("triggeredByEvent").toValue());
	}

	public final FlowElement getFlowElement(String id) {
		return (FlowElement) getFlowElements().getFlowElement(id);
	}

	public final List<XMLElement> getFlowElementList() {
		return getFlowElements().getXMLElements();
	}

	public final FlowElements getFlowElements() {
		return (FlowElements) get("flowElements");
	}

	public final List<FlowNode> getFlowNodes() {
		List<FlowNode> flowNodes = new ArrayList<FlowNode>();
		for (XMLElement flowElement : getFlowElementList()) {
			if (flowElement instanceof FlowNode) {
				flowNodes.add((FlowNode) flowElement);
			}
		}
		return flowNodes;
	}

	public final List<FlowNode> getStartingFlowNodes() {
		List<FlowNode> flowNodes = new ArrayList<FlowNode>();
		for (FlowNode flowNode : getFlowNodes()) {
			if (flowNode instanceof BoundaryEvent || flowNode instanceof IntermediateCatchEvent
					|| flowNode instanceof SubProcess && ((SubProcess) flowNode).isTriggeredByEvent()) {
				continue;
			}
			if (flowNode.getIncomingSequenceFlows().isEmpty() && flowNode.getIncomingMessageFlows().isEmpty() && flowNode.getIncomingAssociation() == null) {
				flowNodes.add(flowNode);
			}
		}
		return flowNodes;
	}

	public final List<SequenceFlow> getSequenceFlows() {
		List<SequenceFlow> sequenceFlows = new ArrayList<SequenceFlow>();
		for (XMLElement flowElement : getFlowElementList()) {
			if (flowElement instanceof SequenceFlow) {
				sequenceFlows.add((SequenceFlow) flowElement);
			}
		}
		return sequenceFlows;
	}

	public final Artifacts getArtifacts() {
		return (Artifacts) get("artifacts");
	}

	public final LaneSets getLaneSets() {
		return (LaneSets) get("laneSets");
	}

	public DataObject getDataObject(String dataObjectId) {
		return getFlowElements().getDataObject(dataObjectId);
	}

	public final List<DataObject> getDataObjects() {
		return getFlowElements().getDataObjects();
	}

	public List<DataObject> getAccessibleDataObjects() {
		return getFlowElements().getAccessibleDataObjects();
	}

	public final List<DataObject> getDataObjects(boolean isCollection) {
		return getFlowElements().getDataObjects(isCollection);
	}

	public List<DataObject> getAccessibleDataObjects(boolean isCollection) {
		return getFlowElements().getAccessibleDataObjects(isCollection);
	}

	public final Map<String, XMLElement> getData() {
		Map<String, XMLElement> ids = new HashMap<String, XMLElement>();
		List<XMLElement> data = getPropertyList();
		data.addAll(getDataObjects());
		for (XMLElement d : data) {
			ids.put(((BaseElement) d).getId(), d);
		}
		return ids;
	}

	public final List<SubProcess> getEventSubProcesses() {
		List<SubProcess> subProcesss = new ArrayList<SubProcess>();
		for (XMLElement el : getFlowElementList()) {
			if (el instanceof SubProcess && ((SubProcess) el).isTriggeredByEvent()) {
				subProcesss.add((SubProcess) el);
			}
		}
		return subProcesss;
	}

	public final boolean hasCompensationEventSubProcess() {
		return getCompensationEventSubProcess() != null;
	}

	public final SubProcess getCompensationEventSubProcess() {
		for (SubProcess subProcess : getEventSubProcesses()) {
			for (XMLElement e : subProcess.getFlowElementList()) {
				if (e instanceof StartEvent && ((StartEvent) e).getEventDefinition() instanceof CompensateEventDefinition) {
					return subProcess;
				}
			}
		}
		return null;
	}

	public final void addLane(Lane lane) {
		LaneSet laneSet = null;
		if (getLaneSets().size() == 0) {
			laneSet = (LaneSet) getLaneSets().generateNewElement();
			getLaneSets().add(laneSet);
		} else {
			laneSet = (LaneSet) getLaneSets().getXMLElements().get(0);
		}
		laneSet.addLane(lane);
	}

	public final void addFlowElements(FlowElements flowElements) {
		for (XMLElement flowElement : flowElements.getXMLElements()) {
			getFlowElements().add(flowElement);
		}
		flowElements.clear();
	}

	public final void addArtifacts(Artifacts artifacts) {
		for (XMLElement arti : artifacts.getXMLElements()) {
			getArtifacts().add(arti);
		}
		artifacts.clear();
	}

	public final void setTriggeredByEvent(boolean triggeredByEvent) {
		set("triggeredByEvent", String.valueOf(triggeredByEvent));
	}

	public final XMLElement generateFlowElement(String type) {
		FlowElements flowElements = getFlowElements();
		flowElements.setType(type);
		XMLElement el = flowElements.generateNewElement();
		return el;
	}

	public final void addFlowElement(XMLElement el) {
		getFlowElements().add(el);
		if (el instanceof DataObjectReference) {
			((DataObjectReference) el).resetDataObjectRef();
		} else if (el instanceof SubProcess) {
			for (XMLElement doRef : BPMNModelUtils.getFlowElements((SubProcess) el, null, DataObjectReference.class)) {
				((DataObjectReference) doRef).resetDataObjectRef();
			}
		}
	}

	public final void addArtifact(XMLElement artifact) {
		getArtifacts().add(artifact);
	}

	public void copyFlowElements(FlowElementsContainer container) {
		for (XMLElement el : container.getFlowElements().getXMLElements()) {
			getFlowElements().add(el);
		}
	}

}
