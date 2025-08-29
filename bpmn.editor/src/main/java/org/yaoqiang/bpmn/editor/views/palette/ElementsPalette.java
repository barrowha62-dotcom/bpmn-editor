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
package org.yaoqiang.bpmn.editor.views.palette;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.CallConversation;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.Conversation;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.ConversationNode;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.SubConversation;
import org.yaoqiang.model.bpmn.elements.core.common.Message;
import org.yaoqiang.model.bpmn.elements.events.BoundaryEvent;
import org.yaoqiang.model.bpmn.elements.events.EndEvent;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.events.IntermediateCatchEvent;
import org.yaoqiang.model.bpmn.elements.events.IntermediateThrowEvent;
import org.yaoqiang.model.bpmn.elements.events.StartEvent;
import org.yaoqiang.model.bpmn.elements.gateways.ComplexGateway;
import org.yaoqiang.model.bpmn.elements.gateways.EventBasedGateway;
import org.yaoqiang.model.bpmn.elements.gateways.ExclusiveGateway;
import org.yaoqiang.model.bpmn.elements.gateways.Gateway;
import org.yaoqiang.model.bpmn.elements.gateways.InclusiveGateway;
import org.yaoqiang.model.bpmn.elements.gateways.ParallelGateway;
import org.yaoqiang.model.bpmn.elements.process.Lane;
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
import org.yaoqiang.model.bpmn.elements.process.data.DataInput;
import org.yaoqiang.model.bpmn.elements.process.data.DataObject;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutput;
import org.yaoqiang.model.bpmn.elements.process.data.DataStoreReference;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;
import org.yaoqiang.model.bpmn.elements.process.humaninteraction.ManualTask;
import org.yaoqiang.model.bpmn.elements.process.humaninteraction.UserTask;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.util.mxRectangle;

public class ElementsPalette extends PalettePane {

	private static final long serialVersionUID = 7869633232280424784L;

	public static final String CATEGORY_SWIMLANE = "swimlane";
	public static final String CATEGORY_EVENT = "event";
	public static final String CATEGORY_TASK = "task";
	public static final String CATEGORY_GATEWAY = "gateway";
	public static final String CATEGORY_SUBPROCESS = "subProcess";
	public static final String CATEGORY_CALLACTIVITY = "callActivity";
	public static final String CATEGORY_CHOREOGRAPHY = "choreography";
	public static final String CATEGORY_CONVERSATION = "conversation";
	public static final String CATEGORY_DATA = "data";

	public ElementsPalette() {
		super("elements", true);
		initElementsPalette();
	}

	private void initElementsPalette() {
		addSwimlaneElement("pool", new Participant(ResourceMap.getString("participant.Element.text")));
		addSwimlaneElement("lane", new Lane(ResourceMap.getString("lane.Element.text")));
		addSwimlaneElement("verticalPool", new Participant(ResourceMap.getString("participant.Element.text")));
		addSwimlaneElement("verticalLane", new Lane(ResourceMap.getString("lane.Element.text")));

		addEventElement("startEvent", "startEvent", new StartEvent(ResourceMap.getString("startEvent.Element.text")));
		addEventElement("startNonInterruptingEvent", "startEvent", new StartEvent(ResourceMap.getString("startEvent.Element.text"), false));
		addEventElement("intermediateThrowEvent", "intermediateEvent",
				new IntermediateThrowEvent(ResourceMap.getString("intermediateThrowEvent.Element.text")));
		addEventElement("endEvent", "endEvent", new EndEvent(ResourceMap.getString("endEvent.Element.text")));
		addEventElement("boundaryEvent", "intermediateEvent", new BoundaryEvent(ResourceMap.getString("boundaryEvent.Element.text")));
		addEventElement("boundaryNonInterruptingEvent", "intermediateEvent", new BoundaryEvent(ResourceMap.getString("boundaryEvent.Element.text"), false));
		addEventElement("intermediateCatchEvent", "intermediateEvent",
				new IntermediateCatchEvent(ResourceMap.getString("intermediateCatchEvent.Element.text")));

		addTaskElement("task", new Task(ResourceMap.getString("task.Element.text")));
		addTaskElement("sendTask", new SendTask(ResourceMap.getString("sendTask.Element.text")));
		addTaskElement("receiveTask", new ReceiveTask(ResourceMap.getString("receiveTask.Element.text")));
		addTaskElement("serviceTask", new ServiceTask(ResourceMap.getString("serviceTask.Element.text")));
		addTaskElement("userTask", new UserTask(ResourceMap.getString("userTask.Element.text")));
		addTaskElement("manualTask", new ManualTask(ResourceMap.getString("manualTask.Element.text")));
		addTaskElement("scriptTask", new ScriptTask(ResourceMap.getString("scriptTask.Element.text")));
		addTaskElement("businessRuleTask", new BusinessRuleTask(ResourceMap.getString("businessRuleTask.Element.text")));

		addGatewayElement("exclusiveGateway", new ExclusiveGateway(ResourceMap.getString("exclusiveGateway.Element.text")));
		addGatewayElement("exclusiveGatewayWithIndicator", new ExclusiveGateway(ResourceMap.getString("exclusiveGateway.Element.text")));
		addGatewayElement("parallelGateway", new ParallelGateway(ResourceMap.getString("parallelGateway.Element.text")));
		addGatewayElement("inclusiveGateway", new InclusiveGateway(ResourceMap.getString("inclusiveGateway.Element.text")));
		addGatewayElement("complexGateway", new ComplexGateway(ResourceMap.getString("complexGateway.Element.text")));
		addGatewayElement("eventGateway", new EventBasedGateway(ResourceMap.getString("eventGateway.Element.text")));
		addGatewayElement("eventGatewayInstantiate", new EventBasedGateway(ResourceMap.getString("eventGatewayInstantiate.Element.text"), true));
		addGatewayElement("parallelEventGateway", new EventBasedGateway(ResourceMap.getString("parallelEventGateway.Element.text"), "Parallel", true));

		addSubProcessElement("subProcess", new SubProcess(ResourceMap.getString("subProcess.Element.text")));
		addSubProcessElement("eventSubProcess", new SubProcess(ResourceMap.getString("eventSubProcess.Element.text"), true));
		addSubProcessElement("tranSubProcess", new Transaction(ResourceMap.getString("tranSubProcess.Element.text")));
		addSubProcessElement("adHocSubProcess", new AdHocSubProcess(ResourceMap.getString("adHocSubProcess.Element.text")));

		addCallActivityElement("callActivity", new CallActivity(ResourceMap.getString("callActivity.Label.text"), "globalTask"));
		addCallActivityElement("callUser", new CallActivity(ResourceMap.getString("callActivity.Label.text"), "globalUserTask"));
		addCallActivityElement("callManual", new CallActivity(ResourceMap.getString("callActivity.Label.text"), "globalManualTask"));
		addCallActivityElement("callScript", new CallActivity(ResourceMap.getString("callActivity.Label.text"), "globalScriptTask"));
		addCallActivityElement("callBusinessRule", new CallActivity(ResourceMap.getString("callActivity.Label.text"), "globalBusinessRuleTask"));
		addCallActivityElement("callProcess", new CallActivity(ResourceMap.getString("callActivity.Label.text"), "callProcess"));

		addDataObjectElement("dataInput", new DataInput(ResourceMap.getString("dataInput.Element.text"), false));
		addDataObjectElement("dataOutput", new DataOutput(ResourceMap.getString("dataOutput.Element.text"), false));
		addDataObjectElement("dataInputs", new DataInput(ResourceMap.getString("dataInputs.Element.text"), true));
		addDataObjectElement("dataOutputs", new DataOutput(ResourceMap.getString("dataOutputs.Element.text"), true));
		addDataObjectElement("dataObject", new DataObject(ResourceMap.getString("dataObject.Element.text"), false));
		addDataObjectElement("dataObjects", new DataObject(ResourceMap.getString("dataObjects.Element.text"), true));
		addMessageElement("initiatingMessage", new Message());
		addMessageElement("nonInitiatingMessage", new Message());
		addDataObjectElement("dataStore", new DataStoreReference());

		addChoreographyElement("choreographyTask");
		addChoreographyElement("subChoreography");
		addChoreographyElement("callChoreographyTask");
		addChoreographyElement("callChoreography");

		addConversationElement("conversation", new Conversation(""));
		addConversationElement("subConversation", new SubConversation(""));
		addConversationElement("callConversation", new CallConversation(""));
		addConversationElement("callCollaboration", new CallConversation(""));
	}

	private void addSwimlaneElement(String name, Object swimlane) {
		int height = Integer.parseInt(Constants.SETTINGS.getProperty("style_pool_height", "200"));
		mxCell cell = new mxCell(swimlane, new mxGeometry(0, 0, 990, height), name);
		cell.setVertex(true);
		if (name.startsWith("vertical")) {
			cell.setGeometry(new mxGeometry(0, 0, height, 700));
		}
		addElement(CATEGORY_SWIMLANE, name, cell);
	}

	private void addEventElement(String name, String style, Event task) {
		int size = Integer.parseInt(Constants.SETTINGS.getProperty("style_" + style + "_size", "32"));
		mxCell cell = new mxCell(task, new mxGeometry(0, 0, size, size), style);
		cell.setVertex(true);
		addElement(CATEGORY_EVENT, name, cell);
	}

	private void addTaskElement(String name, Task task) {
		int width = Integer.parseInt(Constants.SETTINGS.getProperty("style_task_width", "85"));
		int height = Integer.parseInt(Constants.SETTINGS.getProperty("style_task_height", "55"));
		mxCell cell = new mxCell(task, new mxGeometry(0, 0, width, height), "task");
		cell.setVertex(true);
		addElement(CATEGORY_TASK, name, cell);
	}

	private void addGatewayElement(String name, Gateway gateway) {
		int size = Integer.parseInt(Constants.SETTINGS.getProperty("style_gateway_size", "42"));
		String style = "gateway";
		if (name.equals("exclusiveGatewayWithIndicator")) {
			style = "exclusiveGatewayWithIndicator";
		} else if (name.equals("exclusiveGateway")) {
			style = "exclusiveGateway";
		}
		mxCell cell = new mxCell(gateway, new mxGeometry(0, 0, size, size), style);
		cell.setVertex(true);
		addElement(CATEGORY_GATEWAY, name, cell);
	}

	private void addSubProcessElement(String name, SubProcess subprocess) {
		int width = Integer.parseInt(Constants.SETTINGS.getProperty("style_subProcess_width", "400"));
		int height = Integer.parseInt(Constants.SETTINGS.getProperty("style_subProcess_height", "250"));
		mxGeometry geo = new mxGeometry(0, 0, width, height);

		int altWidth = Integer.parseInt(Constants.SETTINGS.getProperty("style_task_width", "85"));
		int altHeight = Integer.parseInt(Constants.SETTINGS.getProperty("style_task_height", "55"));
		geo.setAlternateBounds(new mxRectangle(0, 0, altWidth, altHeight));

		mxCell cell = new mxCell(subprocess, geo, "subProcess");
		cell.setVertex(true);
		addElement(CATEGORY_SUBPROCESS, name, cell);
	}

	private void addCallActivityElement(String name, CallActivity callActivity) {
		int width = Integer.parseInt(Constants.SETTINGS.getProperty("style_task_width", "85"));
		int height = Integer.parseInt(Constants.SETTINGS.getProperty("style_task_height", "55"));
		String style = "callTask";
		if (name.equals("callProcess")) {
			style = "callProcess";
		}
		mxCell cell = new mxCell(callActivity, new mxGeometry(0, 0, width, height), style);
		cell.setVertex(true);
		addElement(CATEGORY_CALLACTIVITY, name, cell);
	}

	private void addDataObjectElement(String name, ItemAwareElement data) {
		int width = Integer.parseInt(Constants.SETTINGS.getProperty("style_dataObject_width", "29"));
		int height = Integer.parseInt(Constants.SETTINGS.getProperty("style_dataObject_height", "38"));
		String style = "dataObject";
		if ("dataStore".equals(name)) {
			style = name;
			width = Integer.parseInt(Constants.SETTINGS.getProperty("style_dataStore_width", "35"));
			height = Integer.parseInt(Constants.SETTINGS.getProperty("style_dataStore_height", "30"));
		}

		mxCell cell = new mxCell(data, new mxGeometry(0, 0, width, height), style);
		cell.setVertex(true);
		addElement(CATEGORY_DATA, name, cell);
	}

	private void addMessageElement(String name, Message message) {
		int width = Integer.parseInt(Constants.SETTINGS.getProperty("style_message_width", "35"));
		int height = Integer.parseInt(Constants.SETTINGS.getProperty("style_message_height", "30"));
		mxCell cell = new mxCell(message, new mxGeometry(0, 0, width, height), name);
		cell.setVertex(true);
		addElement(CATEGORY_DATA, name, cell);
	}

	private void addChoreographyElement(String name) {
		String style = name;
		if (name.equals("choreographyTask")) {
			style = "choreography";
		}
		mxCell cTask = new mxCell("", new mxGeometry(0, 0, 93, 95), style);
		cTask.setVertex(true);
		cTask.setConnectable(false);
		addElement(CATEGORY_CHOREOGRAPHY, name, cTask);
	}

	private void addConversationElement(String name, ConversationNode node) {
		int width = Integer.parseInt(Constants.SETTINGS.getProperty("style_conversation_width", "40"));
		int height = Integer.parseInt(Constants.SETTINGS.getProperty("style_conversation_height", "35"));
		mxCell cell = new mxCell(node, new mxGeometry(0, 0, width, height), name);
		cell.setVertex(true);
		addElement(CATEGORY_CONVERSATION, name, cell);
	}

}
