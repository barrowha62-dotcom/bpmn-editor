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
package org.yaoqiang.graph.model;

import java.awt.print.PageFormat;
import java.util.Hashtable;

import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.model.bpmn.elements.artifacts.Artifact;
import org.yaoqiang.model.bpmn.elements.artifacts.Group;
import org.yaoqiang.model.bpmn.elements.artifacts.TextAnnotation;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.CallChoreography;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.ChoreographyActivity;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.ChoreographyTask;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.SubChoreography;
import org.yaoqiang.model.bpmn.elements.collaboration.MessageFlow;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.CallConversation;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.Conversation;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.ConversationLink;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.ConversationNode;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.SubConversation;
import org.yaoqiang.model.bpmn.elements.core.common.FlowNode;
import org.yaoqiang.model.bpmn.elements.core.common.Message;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.events.BoundaryEvent;
import org.yaoqiang.model.bpmn.elements.events.CancelEventDefinition;
import org.yaoqiang.model.bpmn.elements.events.CatchEvent;
import org.yaoqiang.model.bpmn.elements.events.CompensateEventDefinition;
import org.yaoqiang.model.bpmn.elements.events.EndEvent;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.events.IntermediateCatchEvent;
import org.yaoqiang.model.bpmn.elements.events.IntermediateThrowEvent;
import org.yaoqiang.model.bpmn.elements.events.LinkEventDefinition;
import org.yaoqiang.model.bpmn.elements.events.MessageEventDefinition;
import org.yaoqiang.model.bpmn.elements.events.StartEvent;
import org.yaoqiang.model.bpmn.elements.events.ThrowEvent;
import org.yaoqiang.model.bpmn.elements.gateways.ComplexGateway;
import org.yaoqiang.model.bpmn.elements.gateways.EventBasedGateway;
import org.yaoqiang.model.bpmn.elements.gateways.ExclusiveGateway;
import org.yaoqiang.model.bpmn.elements.gateways.Gateway;
import org.yaoqiang.model.bpmn.elements.gateways.InclusiveGateway;
import org.yaoqiang.model.bpmn.elements.gateways.ParallelGateway;
import org.yaoqiang.model.bpmn.elements.process.Lane;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.activities.AdHocSubProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.BusinessRuleTask;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;
import org.yaoqiang.model.bpmn.elements.process.activities.ReceiveTask;
import org.yaoqiang.model.bpmn.elements.process.activities.ScriptTask;
import org.yaoqiang.model.bpmn.elements.process.activities.SendTask;
import org.yaoqiang.model.bpmn.elements.process.activities.ServiceTask;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.Task;
import org.yaoqiang.model.bpmn.elements.process.activities.Transaction;
import org.yaoqiang.model.bpmn.elements.process.data.DataAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataInput;
import org.yaoqiang.model.bpmn.elements.process.data.DataObject;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutput;
import org.yaoqiang.model.bpmn.elements.process.data.DataStoreReference;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;
import org.yaoqiang.model.bpmn.elements.process.humaninteraction.ManualTask;
import org.yaoqiang.model.bpmn.elements.process.humaninteraction.UserTask;
import org.yaoqiang.model.dmn.elements.Association;
import org.yaoqiang.model.dmn.elements.BusinessKnowledgeModel;
import org.yaoqiang.model.dmn.elements.DMNElement;
import org.yaoqiang.model.dmn.elements.DRGElement;
import org.yaoqiang.model.dmn.elements.Decision;
import org.yaoqiang.model.dmn.elements.InputData;
import org.yaoqiang.model.dmn.elements.KnowledgeSource;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.model.mxICell;

/**
 * GraphModel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class GraphModel extends mxGraphModel {

	private static final long serialVersionUID = 1849803771002631750L;

	protected PageFormat pageFormat;

	public PageFormat getPageFormat() {
		return pageFormat;
	}

	public void setPageFormat(PageFormat pageFormat) {
		this.pageFormat = pageFormat;
	}

	public boolean isDMNElement(Object cell) {
		return getValue(cell) instanceof DMNElement;
	}

	public boolean isDRGElement(Object cell) {
		return getValue(cell) instanceof DRGElement;
	}

	public boolean isDMNAssociation(Object cell) {
		return getValue(cell) instanceof Association;
	}

	public boolean isDMNTextAnnotation(Object cell) {
		return getValue(cell) instanceof org.yaoqiang.model.dmn.elements.TextAnnotation;
	}

	public boolean isDecision(Object cell) {
		return getValue(cell) instanceof Decision;
	}

	public boolean isBusinessKnowledgeModel(Object cell) {
		return getValue(cell) instanceof BusinessKnowledgeModel;
	}

	public boolean isInputData(Object cell) {
		return getValue(cell) instanceof InputData;
	}

	public boolean isKnowledgeSource(Object cell) {
		return getValue(cell) instanceof KnowledgeSource;
	}

	public boolean isBPMNElement(Object cell) {
		return getValue(cell) instanceof BaseElement;
	}

	public boolean isPool(Object cell) {
		return getValue(cell) instanceof Participant && (getStyle(cell).startsWith("pool") || getStyle(cell).startsWith("verticalPool"));
	}

	public boolean isVerticalPool(Object cell) {
		return getValue(cell) instanceof Participant && getStyle(cell).startsWith("verticalPool");
	}

	public boolean isHorizontalPool(Object cell) {
		return getValue(cell) instanceof Participant && getStyle(cell).startsWith("pool");
	}

	public boolean isParticipant(Object cell) {
		return getValue(cell) instanceof Participant;
	}

	public boolean isLane(Object cell) {
		return getValue(cell) instanceof Lane || "Lane".equals(getValue(cell));
	}

	public boolean isHorizontalLane(Object cell) {
		return isLane(cell) && getStyle(cell).startsWith("lane");
	}

	public boolean isVerticalLane(Object cell) {
		return isLane(cell) && getStyle(cell).startsWith("verticalLane");
	}

	public boolean isEvent(Object cell) {
		return getValue(cell) instanceof Event;
	}

	public boolean isCatchEvent(Object cell) {
		return getValue(cell) instanceof CatchEvent;
	}

	public boolean isThrowEvent(Object cell) {
		return getValue(cell) instanceof ThrowEvent;
	}

	public boolean isStartEvent(Object cell) {
		return getValue(cell) instanceof StartEvent;
	}

	public boolean isEndEvent(Object cell) {
		return getValue(cell) instanceof EndEvent;
	}

	public boolean isIntermediateEvent(Object cell) {
		return getStyle(cell) != null && getStyle(cell).startsWith("intermediate");
	}

	public boolean isMultipleEvent(Object cell) {
		return getStyle(cell) != null && getStyle(cell).indexOf("Multiple") > 0;
	}

	public boolean isNoneEvent(Object cell) {
		return ((Event) getValue(cell)).getEventDefinition() == null && !isMultipleEvent(cell);
	}

	public boolean isInterruptingEvent(Event event) {
		return (event instanceof StartEvent && ((StartEvent) event).isInterrupting()
				|| event instanceof BoundaryEvent && ((BoundaryEvent) event).cancelActivity());
	}

	public boolean isNonInterruptingEvent(Event event) {
		return (event instanceof StartEvent && !((StartEvent) event).isInterrupting()
				|| event instanceof BoundaryEvent && !((BoundaryEvent) event).cancelActivity());
	}

	public boolean isIntermediateThrowEvent(Object cell) {
		return getValue(cell) instanceof IntermediateThrowEvent;
	}

	public boolean isIntermediateCatchEvent(Object cell) {
		return getValue(cell) instanceof IntermediateCatchEvent;
	}

	public boolean isCancelBoundaryEvent(Object cell) {
		return isBoundaryEvent(cell) && isCancelEvent(cell);
	}

	public boolean isCancelEndEvent(Object cell) {
		return isEndEvent(cell) && isCancelEvent(cell);
	}

	public boolean isCancelEvent(Object cell) {
		return isEvent(cell) && ((Event) getValue(cell)).getEventDefinition() instanceof CancelEventDefinition;
	}

	public boolean isLinkEvent(Object cell) {
		return isEvent(cell) && ((Event) getValue(cell)).getEventDefinition() instanceof LinkEventDefinition;
	}

	public boolean isMessageEvent(Object cell) {
		return isEvent(cell) && ((Event) getValue(cell)).getEventDefinition() instanceof MessageEventDefinition;
	}

	public boolean isCompensationEvent(Object cell) {
		return isEvent(cell) && ((Event) getValue(cell)).getEventDefinition() instanceof CompensateEventDefinition;
	}

	public boolean isCompensationIntermediateEvent(Object cell) {
		return isIntermediateEvent(cell) && isCompensationEvent(cell);
	}

	public boolean isMessageStartEvent(Object cell) {
		return isStartEvent(cell) && isMessageEvent(cell);
	}

	public boolean isMessageIntermediateEvent(Object cell) {
		return isIntermediateEvent(cell) && isMessageEvent(cell);
	}

	public boolean isMessageEndEvent(Object cell) {
		return isEndEvent(cell) && isMessageEvent(cell);
	}

	public boolean isSourceLinkEvent(Object cell) {
		return isLinkEvent(cell) && isIntermediateThrowEvent(cell);
	}

	public boolean isTargetLinkEvent(Object cell) {
		return isLinkEvent(cell) && isIntermediateCatchEvent(cell);
	}

	public boolean isFlowNode(Object cell) {
		return getValue(cell) instanceof FlowNode;
	}

	public boolean isActivity(Object cell) {
		return getValue(cell) instanceof Activity;
	}

	public boolean isLoopActivity(Object cell) {
		if (isActivity(cell)) {
			return ((Activity) getValue(cell)).getLoopCharacteristics() != null;
		}
		return false;
	}

	public boolean isCompensationActivity(Object cell) {
		if (isActivity(cell)) {
			return ((Activity) getValue(cell)).isForCompensation();
		}
		return false;
	}

	public boolean isTask(Object cell) {
		return getValue(cell) instanceof Task;
	}

	public boolean isUserTask(Object cell) {
		return getValue(cell) instanceof UserTask;
	}

	public boolean isSendTask(Object cell) {
		return getValue(cell) instanceof SendTask;
	}

	public boolean isReceiveTask(Object cell) {
		return getValue(cell) instanceof ReceiveTask;
	}

	public boolean isInstantiateReceiveTask(Object cell) {
		return isReceiveTask(cell) && ((ReceiveTask) getValue(cell)).isInstantiate();
	}

	public boolean isServiceTask(Object cell) {
		return getValue(cell) instanceof ServiceTask;
	}

	public boolean isScriptTask(Object cell) {
		return getValue(cell) instanceof ScriptTask;
	}

	public boolean isManualTask(Object cell) {
		return getValue(cell) instanceof ManualTask;
	}

	public boolean isBusinessRuleTask(Object cell) {
		return getValue(cell) instanceof BusinessRuleTask;
	}

	public boolean isAbstractTask(Object cell) {
		return isTask(cell) && ((Task) getValue(cell)).toName().equals("task");
	}

	public boolean isCallActivity(Object cell) {
		return getValue(cell) instanceof CallActivity;
	}

	public boolean isGateway(Object cell) {
		return getValue(cell) instanceof Gateway;
	}

	public boolean isExclusiveGateway(Object cell) {
		return getValue(cell) instanceof ExclusiveGateway;
	}

	public boolean isExclusiveGatewayWithIndicator(Object cell) {
		return getValue(cell) instanceof ExclusiveGateway && getStyle(cell).startsWith("exclusiveGatewayWithIndicator");
	}

	public boolean isInclusiveGateway(Object cell) {
		return getValue(cell) instanceof InclusiveGateway;
	}

	public boolean isParallelGateway(Object cell) {
		return getValue(cell) instanceof ParallelGateway;
	}

	public boolean isComplexGateway(Object cell) {
		return getValue(cell) instanceof ComplexGateway;
	}

	public boolean isEventGateway(Object cell) {
		return getValue(cell) instanceof EventBasedGateway;
	}

	public boolean isExclusiveEventGateway(Object cell) {
		return isEventGateway(cell) && ((EventBasedGateway) getValue(cell)).getEventGatewayType().equals("Exclusive");
	}

	public boolean isParallelEventGateway(Object cell) {
		return isEventGateway(cell) && ((EventBasedGateway) getValue(cell)).getEventGatewayType().equals("Parallel");
	}

	public boolean isInstantiateEventGateway(Object cell) {
		return isEventGateway(cell) && ((EventBasedGateway) getValue(cell)).isInstantiate();
	}

	public boolean isEventSubProcess(Object cell) {
		return isSubProcess(cell) && ((SubProcess) getValue(cell)).isTriggeredByEvent();
	}

	public boolean isAdhocSubProcess(Object cell) {
		return getValue(cell) instanceof AdHocSubProcess;
	}

	public boolean isTransactionSubProcess(Object cell) {
		return getValue(cell) instanceof Transaction;
	}

	public boolean isCollapsedSubProcess(Object cell) {
		if (isSubProcess(cell) || isChoreographySubprocess(cell)) {
			mxGeometry geo = ((mxCell) cell).getGeometry();
			return (geo.getWidth() > 0 && geo.getHeight() > 0) && (geo.getWidth() <= Constants.FOLDED_SUBPROCESS_WIDTH)
					&& (geo.getHeight() <= Constants.FOLDED_SUBPROCESS_HEIGHT);
		}
		return false;
	}

	public boolean isExpandedSubProcess(Object cell) {
		if (isSubProcess(cell) || isChoreographySubprocess(cell)) {
			mxGeometry geo = ((mxCell) cell).getGeometry();
			return geo.getWidth() > Constants.FOLDED_SUBPROCESS_WIDTH || geo.getHeight() > Constants.FOLDED_SUBPROCESS_HEIGHT;
		}
		return false;
	}

	public boolean isMessage(Object cell) {
		return getValue(cell) instanceof Message;
	}

	public boolean isAttachedMessage(Object cell) {
		if (isMessage(cell) && ((mxCell) cell).getParent() != null) {
			if (((mxCell) cell).getParent().isEdge()) {
				return true;
			}
		}
		return false;
	}

	public boolean isArtifact(Object cell) {
		return getValue(cell) instanceof Artifact;
	}

	public boolean isCustomArtifact(Object cell) {
		return getValue(cell) instanceof TextAnnotation && "image/png".equals(((TextAnnotation) getValue(cell)).getTextFormat());
	}

	public boolean isGroupArtifact(Object cell) {
		return getValue(cell) instanceof Group;
	}

	public boolean isAssociation(Object cell) {
		return getValue(cell) instanceof Association;
	}

	public boolean isItemAwareElement(Object cell) {
		return getValue(cell) instanceof ItemAwareElement;
	}

	public boolean isDataObject(Object cell) {
		return getValue(cell) instanceof DataObject || getValue(cell) instanceof DataObjectReference;
	}

	public boolean isCollectionDataObject(Object cell) {
		if (isDataInput(cell) || isDataOutput(cell) || getValue(cell) instanceof DataObject) {
			return Boolean.parseBoolean(((BaseElement) getValue(cell)).get("isCollection").toValue());
		} else if (getValue(cell) instanceof DataObjectReference) {
			DataObject dataObject = ((DataObjectReference) getValue(cell)).getRefDataObject();
			if (dataObject != null) {
				return dataObject.isCollection();
			}
		}
		return false;
	}

	public boolean isDataInput(Object cell) {
		return getValue(cell) instanceof DataInput;
	}

	public boolean isDataOutput(Object cell) {
		return getValue(cell) instanceof DataOutput;
	}

	public boolean isDataStore(Object cell) {
		return getValue(cell) instanceof DataStoreReference;
	}

	public boolean isConversationLink(Object cell) {
		return getValue(cell) instanceof ConversationLink;
	}

	public boolean isConversationNode(Object cell) {
		return getValue(cell) instanceof ConversationNode;
	}

	public boolean isConversation(Object cell) {
		return getValue(cell) instanceof Conversation;
	}

	public boolean isSubConversation(Object cell) {
		return getValue(cell) instanceof SubConversation;
	}

	public boolean isCallConversation(Object cell) {
		return getValue(cell) instanceof CallConversation;
	}

	public boolean isCallChoreographyActivity(Object cell) {
		return getValue(cell) instanceof CallChoreography;
	}

	public boolean isChoreographyParticipant(Object cell) {
		return getValue(cell) instanceof Participant && getStyle(cell).startsWith("participant");
	}

	public boolean isInitiatingChoreographyParticipant(Object cell) {
		if (isChoreographyParticipant(cell)) {
			int index = ((mxCell) cell).getId().indexOf("_part_");
			String actId = ((mxCell) cell).getId().substring(0, index);
			String partId = ((mxCell) cell).getId().substring(index + 6);
			Object act = getValue(getCell(actId));
			return partId.equals(((ChoreographyActivity) act).getInitiatingParticipantRef());
		}
		return false;
	}

	public boolean isMultiInstanceParticipant(Object cell) {
		if (getValue(cell) instanceof Participant) {
			return ((Participant) getValue(cell)).getMultiplicity() != 1;
		}
		return false;
	}

	public boolean isDataAssociation(Object cell) {
		return getValue(cell) instanceof DataAssociation;
	}

	public boolean isMessageFlow(Object cell) {
		return getValue(cell) instanceof MessageFlow;
	}

	public boolean isSequenceFlow(Object cell) {
		return getValue(cell) instanceof SequenceFlow;
	}

	public boolean isDefaultSequenceFlow(Object cell) {
		if (isSequenceFlow(cell)) {
			Object value = ((mxCell) cell).getSource().getValue();
			if (value instanceof FlowNode) {
				FlowNode source = (FlowNode) value;
				if (source.get("default") != null && ((mxCell) cell).getId().equals(source.get("default").toValue())) {
					return true;
				}
			}
		}
		return false;
	}

	public boolean isConditionalSequenceFlow(Object cell) {
		if (isSequenceFlow(cell)) {
			String expression = ((SequenceFlow) getValue(cell)).getConditionExpression().toValue();
			return expression.trim().length() != 0;
		}
		return false;
	}

	public boolean isAnnotation(Object cell) {
		return getValue(cell) instanceof TextAnnotation;
	}

	public boolean isBoundaryEvent(Object cell) {
		return getValue(cell) instanceof BoundaryEvent && getGeometry(cell).isRelative();
	}

	public boolean isSubProcess(Object cell) {
		return getValue(cell) instanceof SubProcess;
	}

	public boolean isCallProcess(Object cell) {
		return getValue(cell) instanceof CallActivity && getStyle(cell).startsWith("callProcess");
	}

	public boolean isChoreographyTask(Object cell) {
		return getValue(cell) instanceof ChoreographyTask;
	}

	public boolean isChoreographySubprocess(Object cell) {
		return getValue(cell) instanceof SubChoreography;
	}

	public String createId(Object cell) {
		String id = "_" + nextId++;
		while (getCell(id) != null) {
			id = "_" + nextId++;
		}
		return id;
	}

	public Object createRoot() {
		mxCell root = new mxCell();
		root.insert(GraphUtils.generateDiagramCell());
		return root;
	}

	protected void cellAdded(Object cell) {
		if (cell instanceof mxICell) {
			mxICell mxc = (mxICell) cell;

			if (mxc.getId() == null && isCreateIds()) {
				mxc.setId(createId(cell));
			}

			if (mxc.getId() != null) {
				Object collision = getCell(mxc.getId());

				if (collision != cell) {
					while (collision != null) {
						mxc.setId(createId(cell));
						collision = getCell(mxc.getId());
					}

					if (cells == null) {
						cells = new Hashtable<String, Object>();
					}

					cells.put(mxc.getId(), cell);
				}
			}

			// Makes sure IDs of deleted cells are not reused
			// ==============start==============
			// try
			// {
			// int id = Integer.parseInt(mxc.getId());
			// nextId = Math.max(nextId, id + 1);
			// }
			// catch (NumberFormatException e)
			// {
			// // ignore
			// }
			// ==============end================
			int childCount = mxc.getChildCount();

			for (int i = 0; i < childCount; i++) {
				cellAdded(mxc.getChildAt(i));
			}
		}
	}

}
