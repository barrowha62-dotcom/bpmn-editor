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
package org.yaoqiang.model.bpmn.elements.process;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElements;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.artifacts.Artifacts;
import org.yaoqiang.model.bpmn.elements.core.common.CallableElement;
import org.yaoqiang.model.bpmn.elements.core.common.CorrelationSubscriptions;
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
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceRoles;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.bpmn.elements.process.data.DataObject;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;
import org.yaoqiang.model.bpmn.elements.process.data.Properties;
import org.yaoqiang.model.bpmn.elements.process.data.Property;

/**
 * BPMNProcess
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BPMNProcess extends CallableElement implements FlowElementsContainer {

	private static final long serialVersionUID = -8015487087996076750L;

	public class Type {
		public static final String NONE = "None";
		public static final String PRIVATE = "Private";
		public static final String PUBLIC = "Public";
	}

	public BPMNProcess(XMLElement parent) {
		super(parent, "process");
	}

	public BPMNProcess(String id) {
		super(null, "process");
		setId(id);
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "processType", Type.NONE));
		add(new XMLAttribute(this, "isClosed", Boolean.FALSE.toString()));
		add(new XMLAttribute(this, "isExecutable"));
		add(new XMLAttribute(this, "definitionalCollaborationRef"));
		add(new Auditing(this));
		add(new Monitoring(this));
		add(new Properties(this));
		add(new LaneSets(this));
		add(new FlowElements(this));
		add(new Artifacts(this));
		add(new ResourceRoles(this));
		add(new CorrelationSubscriptions(this));
		add(new XMLTextElements(this, "supports"));
	}

	public final String getProcessType() {
		return get("processType").toValue();
	}

	public final boolean isExecutable() {
		return Boolean.parseBoolean(get("isExecutable").toValue());
	}

	public final boolean isClosed() {
		return Boolean.parseBoolean(get("isClosed").toValue());
	}

	public final List<Lane> getLanes() {
		List<Lane> lanes = new ArrayList<Lane>();
		for (XMLElement laneSet : ((LaneSets) get("laneSets")).getXMLElements()) {
			lanes.addAll(BPMNModelUtils.getLanes((LaneSet) laneSet));
		}
		return lanes;
	}

	public final LaneSets getLaneSets() {
		return (LaneSets) get("laneSets");
	}

	public final void removeFlowElement(String id) {
		getFlowElements().remove(id);
	}

	public final FlowElement getFlowElement(String id) {
		return (FlowElement) getFlowElements().getCollectionElement(id);
	}

	public final List<XMLElement> getFlowElementList() {
		return getFlowElements().getXMLElements();
	}

	public final FlowElements getFlowElements() {
		return (FlowElements) get("flowElements");
	}

	public final List<DataObject> getDataObjects() {
		return getFlowElements().getDataObjects();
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
					|| flowNode instanceof SubProcess && ((SubProcess) flowNode).isTriggeredByEvent()
					|| flowNode instanceof Activity && ((Activity) flowNode).isForCompensation()) {
				continue;
			}
			if (flowNode.getIncomingSequenceFlows().isEmpty() && flowNode.getIncomingMessageFlows().isEmpty()) {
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

	public final Map<String, XMLElement> getData() {
		Map<String, XMLElement> ids = new HashMap<String, XMLElement>();
		List<XMLElement> data = getPropertyList();
		data.addAll(getDataObjects());
		data.addAll(getDataInOuts());
		for (XMLElement d : data) {
			ids.put(((BaseElement) d).getId(), d);
		}
		return ids;
	}

	public final Artifacts getArtifacts() {
		return (Artifacts) get("artifacts");
	}

	public final Properties getProperties() {
		return (Properties) get("properties");
	}

	public final Property getProperty(String id) {
		return (Property) getProperties().getCollectionElement(id);
	}

	public List<XMLElement> getPropertyList() {
		return getProperties().getXMLElements();
	}

	public final ResourceRoles getResourceRoles() {
		return (ResourceRoles) get("resources");
	}

	public final Properties setProperties(Properties properties) {
		getProperties().clear();
		getProperties().addAll(properties.getXMLElements());
		return properties;
	}

	public boolean isEmptyProcess() {
		boolean isEmpty = true;
		for (XMLElement el : getXMLElements()) {
			isEmpty = isEmpty && el.isEmpty();
		}
		return isEmpty;
	}

	public final void setProcessType(String processType) {
		set("processType", processType);
	}

	public final void setIsExecutable(boolean isExecutable) {
		set("isExecutable", String.valueOf(isExecutable));
	}

	public final void setIsClosed(boolean isClosed) {
		set("isClosed", String.valueOf(isClosed));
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

	public final Lane addLane(String id, String name) {
		LaneSet laneSet = null;
		if (getLaneSets().size() == 0) {
			laneSet = (LaneSet) getLaneSets().generateNewElement();
			getLaneSets().add(laneSet);
		} else {
			laneSet = (LaneSet) getLaneSets().getXMLElements().get(0);
		}
		return laneSet.addLane(id, name);
	}

	public final XMLElement generateFlowElement(String type) {
		return getFlowElements().generateFlowElement(type);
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

	public final void addArtifact(XMLElement artifact) {
		getArtifacts().add(artifact);
	}

}
