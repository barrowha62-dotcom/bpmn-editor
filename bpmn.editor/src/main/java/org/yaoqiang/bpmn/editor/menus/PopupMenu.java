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
package org.yaoqiang.bpmn.editor.menus;

import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JPopupMenu;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.StaticActionMap;
import org.yaoqiang.bpmn.editor.diagram.DiagramTabbedPane;
import org.yaoqiang.bpmn.graph.model.BPMNGraphModel;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.graph.util.Resources;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.events.BoundaryEvent;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.events.IntermediateCatchEvent;
import org.yaoqiang.model.bpmn.elements.events.IntermediateThrowEvent;
import org.yaoqiang.model.bpmn.elements.events.StartEvent;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.BusinessRuleTask;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;
import org.yaoqiang.model.bpmn.elements.process.activities.LoopTypes;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.model.mxICell;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxUtils;

/**
 * PopupMenu
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class PopupMenu extends JPopupMenu {

	private static final long serialVersionUID = -3132749140550242191L;

	private static final String SHAPE_DIR = "/org/yaoqiang/graph/shape/markers/";

	private DiagramTabbedPane diagramPane;

	protected BPMNGraph graph;

	protected BPMNGraphModel model;

	protected mxCell cell;

	protected boolean wrapped = true;

	protected void populateEventMenu() {
		Event event = (Event) cell.getValue();
		if (model.isStartEvent(cell)) {
			JMenu eventmenu = (JMenu) add(new JMenu(ResourceMap.getString("eventType.Menu.text")));
			Object parent = model.getParent(cell);
			if (model.isEventSubProcess(parent)) {
				if (((StartEvent) event).isInterrupting()) {
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("messageEvent.Action.text"),
							getShapeImageIcon("event_message.png"), "messageEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("timerEvent.Action.text"),
							getShapeImageIcon("event_timer.png"), "timerEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("errorEvent.Action.text"),
							getShapeImageIcon("event_error.png"), "errorEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("escalationEvent.Action.text"),
							getShapeImageIcon("event_escalation.png"), "escalationEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("compensationEvent.Action.text"),
							getShapeImageIcon("event_compensate.png"), "compensateEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("conditionalEvent.Action.text"),
							getShapeImageIcon("event_conditional.png"), "conditionalEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("signalEvent.Action.text"),
							getShapeImageIcon("event_signal.png"), "signalEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("multipleEvent.Action.text"),
							getShapeImageIcon("event_multiple.png"), "multiple"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("parallelMultipleEvent.Action.text"),
							getShapeImageIcon("event_parallel_multiple.png"), "parallelMultiple"));
				} else {
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("messageEvent.Action.text"),
							getShapeImageIcon("event_message.png"), "messageEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("timerEvent.Action.text"),
							getShapeImageIcon("event_timer.png"), "timerEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("escalationEvent.Action.text"),
							getShapeImageIcon("event_escalation.png"), "escalationEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("conditionalEvent.Action.text"),
							getShapeImageIcon("event_conditional.png"), "conditionalEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("signalEvent.Action.text"),
							getShapeImageIcon("event_signal.png"), "signalEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("multipleEvent.Action.text"),
							getShapeImageIcon("event_multiple.png"), "multiple"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("parallelMultipleEvent.Action.text"),
							getShapeImageIcon("event_parallel_multiple.png"), "parallelMultiple"));
				}
			} else if (model.isSubProcess(parent)) {
				eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("noneEvent.Action.text"), ""));
			} else if (!model.isSubProcess(parent)) {
				eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("noneEvent.Action.text"), ""));
				eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("messageEvent.Action.text"),
						getShapeImageIcon("event_message.png"), "messageEventDefinition"));
				eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("timerEvent.Action.text"),
						getShapeImageIcon("event_timer.png"), "timerEventDefinition"));
				eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("conditionalEvent.Action.text"),
						getShapeImageIcon("event_conditional.png"), "conditionalEventDefinition"));
				eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("signalEvent.Action.text"),
						getShapeImageIcon("event_signal.png"), "signalEventDefinition"));
				eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("multipleEvent.Action.text"),
						getShapeImageIcon("event_multiple.png"), "multiple"));
				eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("parallelMultipleEvent.Action.text"),
						getShapeImageIcon("event_parallel_multiple.png"), "parallelMultiple"));
			}
		} else if (model.isIntermediateEvent(cell)) {
			if (model.isBoundaryEvent(cell)) {
				if (graph.getConnections(cell).length == 0 || !model.isCompensationEvent(cell)) {
					JMenu eventmenu = (JMenu) add(new JMenu(ResourceMap.getString("eventType.Menu.text")));
					if (((BoundaryEvent) event).cancelActivity()) {
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("messageEvent.Action.text"),
								getShapeImageIcon("event_message.png"), "messageEventDefinition"));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("timerEvent.Action.text"),
								getShapeImageIcon("event_timer.png"), "timerEventDefinition"));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("escalationEvent.Action.text"),
								getShapeImageIcon("event_escalation.png"), "escalationEventDefinition"));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("errorEvent.Action.text"),
								getShapeImageIcon("event_error.png"), "errorEventDefinition"));
						if (model.isTransactionSubProcess(model.getParent(cell))) {
							eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("cancelEvent.Action.text"),
									getShapeImageIcon("event_cancel.png"), "cancelEventDefinition"));
						}
						if (graph.getConnections(cell).length == 0) {
							eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("compensationEvent.Action.text"),
									getShapeImageIcon("event_compensate.png"), "compensateEventDefinition"));
						}
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("conditionalEvent.Action.text"),
								getShapeImageIcon("event_conditional.png"), "conditionalEventDefinition"));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("signalEvent.Action.text"),
								getShapeImageIcon("event_signal.png"), "signalEventDefinition"));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("multipleEvent.Action.text"),
								getShapeImageIcon("event_multiple.png"), "multiple"));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("parallelMultipleEvent.Action.text"),
								getShapeImageIcon("event_parallel_multiple.png"), "parallelMultiple"));
					} else {
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("messageEvent.Action.text"),
								getShapeImageIcon("event_message.png"), "messageEventDefinition"));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("timerEvent.Action.text"),
								getShapeImageIcon("event_timer.png"), "timerEventDefinition"));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("escalationEvent.Action.text"),
								getShapeImageIcon("event_escalation.png"), "escalationEventDefinition"));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("conditionalEvent.Action.text"),
								getShapeImageIcon("event_conditional.png"), "conditionalEventDefinition"));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("signalEvent.Action.text"),
								getShapeImageIcon("event_signal.png"), "signalEventDefinition"));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("multipleEvent.Action.text"),
								getShapeImageIcon("event_multiple.png"), "multiple"));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("parallelMultipleEvent.Action.text"),
								getShapeImageIcon("event_parallel_multiple.png"), "parallelMultiple"));
					}
				}
			} else {
				JMenu eventmenu = (JMenu) add(new JMenu(ResourceMap.getString("eventType.Menu.text")));
				Object[] incomingEdges = graph.getIncomingEdges(cell);
				if (incomingEdges.length > 0 && model.isEventGateway(model.getTerminal(incomingEdges[0], true))) {
					// P336 For Event Gateway, the following Intermediate Event
					// triggers are not valid: Error,
					// Cancel, Compensation, and Link.
				} else {
					if (event instanceof IntermediateCatchEvent) {
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("linkEvent.Action.text"),
								getShapeImageIcon("event_link.png"), "linkEventDefinition"));
					} else {
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("noneEvent.Action.text"), ""));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("escalationEvent.Action.text"),
								getShapeImageIcon("event_escalation_throwing.png"), "escalationEventDefinition"));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("compensationEvent.Action.text"),
								getShapeImageIcon("event_compensate_throwing.png"), "compensateEventDefinition"));
						eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("linkEvent.Action.text"),
								getShapeImageIcon("event_link_throwing.png"), "linkEventDefinition"));
					}
				}
				if (event instanceof IntermediateCatchEvent) {
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("messageEvent.Action.text"),
							getShapeImageIcon("event_message.png"), "messageEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("timerEvent.Action.text"),
							getShapeImageIcon("event_timer.png"), "timerEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("conditionalEvent.Action.text"),
							getShapeImageIcon("event_conditional.png"), "conditionalEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("signalEvent.Action.text"),
							getShapeImageIcon("event_signal.png"), "signalEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("multipleEvent.Action.text"),
							getShapeImageIcon("event_multiple.png"), "multiple"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("parallelMultipleEvent.Action.text"),
							getShapeImageIcon("event_parallel_multiple.png"), "parallelMultiple"));

				} else if (event instanceof IntermediateThrowEvent) {
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("messageEvent.Action.text"),
							getShapeImageIcon("event_message_throwing.png"), "messageEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("signalEvent.Action.text"),
							getShapeImageIcon("event_signal_throwing.png"), "signalEventDefinition"));
					eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("multipleEvent.Action.text"),
							getShapeImageIcon("event_multiple_throwing.png"), "multiple"));

				}
			}
		} else if (model.isEndEvent(cell)) {
			JMenu eventmenu = (JMenu) add(new JMenu(ResourceMap.getString("eventType.Menu.text")));
			eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("noneEvent.Action.text"), ""));
			eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("messageEvent.Action.text"),
					getShapeImageIcon("event_message_throwing.png"), "messageEventDefinition"));
			eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("escalationEvent.Action.text"),
					getShapeImageIcon("event_escalation_throwing.png"), "escalationEventDefinition"));
			eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("errorEvent.Action.text"),
					getShapeImageIcon("event_error_throwing.png"), "errorEventDefinition"));
			if (model.isTransactionSubProcess(model.getParent(cell))) {
				eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("cancelEvent.Action.text"),
						getShapeImageIcon("event_cancel_throwing.png"), "cancelEventDefinition"));
			}
			eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("compensationEvent.Action.text"),
					getShapeImageIcon("event_compensate_throwing.png"), "compensateEventDefinition"));
			eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("signalEvent.Action.text"),
					getShapeImageIcon("event_signal_throwing.png"), "signalEventDefinition"));
			eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("multipleEvent.Action.text"),
					getShapeImageIcon("event_multiple_throwing.png"), "multiple"));
			eventmenu.add(StaticActionMap.createAction("changeEventType", ResourceMap.getString("terminateEvent.Action.text"),
					getShapeImageIcon("event_terminate_throwing.png"), "terminateEventDefinition"));
		}
		if (!model.isNoneEvent(cell)) {
			if (model.isMultipleEvent(cell)) {
				add(StaticActionMap.getAction("eventDefinitions"));
			} else {
				add(StaticActionMap.getAction("eventDefinition"));
			}
		}
		add(StaticActionMap.getAction("dataProperties"));
		if (model.isThrowEvent(cell)) {
			add(StaticActionMap.createAction("dataInOut", ResourceMap.getString("dataInputs.Action.text")));
		} else {
			add(StaticActionMap.createAction("dataInOut", ResourceMap.getString("dataOutputs.Action.text")));
		}
	}

	private ImageIcon getShapeImageIcon(String icon) {
		return Resources.getImageIcon(SHAPE_DIR + icon, true);
	}

	protected void populateGatewayMenu() {
		JMenu gatewaymenu = (JMenu) add(new JMenu(ResourceMap.getString("gatewayType.Menu.text")));
		gatewaymenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("exclusiveGateway.Action.text"), "exclusiveGateway"));
		gatewaymenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("exclusiveGatewayWithIndicator.Action.text"),
				getShapeImageIcon("gateway_exclusive.png"), "exclusiveGatewayWithIndicator"));
		gatewaymenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("inclusiveGateway.Action.text"),
				getShapeImageIcon("gateway_inclusive.png"), "inclusiveGateway"));
		gatewaymenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("complexGateway.Action.text"),
				getShapeImageIcon("gateway_complex.png"), "complexGateway"));
		if (!model.hasDefaultSequenceFlow(cell)) {
			gatewaymenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("parallelGateway.Action.text"),
					getShapeImageIcon("gateway_parallel.png"), "parallelGateway"));
			gatewaymenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("eventBasedGateway.Action.text"),
					getShapeImageIcon("gateway_event.png"), "eventBasedGateway"));
			gatewaymenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("eventGatewayInstantiate.Action.text"),
					getShapeImageIcon("gateway_event_instantiate.png"), "eventGatewayInstantiate"));
			gatewaymenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("parallelEventGateway.Action.text"),
					getShapeImageIcon("gateway_event_parallel.png"), "parallelEventGateway"));
		}
		addSeparator();
	}

	protected void populateDefaultSequenceFlowMenu() {
		if (model.canHasDefaultSequenceFlow(cell) && graph.getOutgoingEdges(cell).length > 1) {
			List<Object> sfList = new ArrayList<Object>();
			for (Object edge : graph.getOutgoingEdges(cell)) {
				if (model.isSequenceFlow(edge) && !model.isConditionalSequenceFlow(edge)) {
					sfList.add(edge);
				}
			}
			if (sfList.size() > 0) {
				JMenu defaultSequenceFlowmenu = (JMenu) add(new JMenu(ResourceMap.getString("setDefaultSequenceFlow.Menu.text")));
				if (sfList.size() > 0) {
					for (Object e : sfList) {
						mxCell edge = (mxCell) e;
						defaultSequenceFlowmenu.add(StaticActionMap.createAction("defaultSequenceFlow", edge.getValue().toString(), edge.getId()));
					}
				}
				if (model.hasDefaultSequenceFlow(cell)) {
					defaultSequenceFlowmenu.addSeparator();
					defaultSequenceFlowmenu.add(StaticActionMap.createAction("defaultSequenceFlow", ResourceMap.getString("none.Action.text"), ""));
				}
			}
		}
	}

	protected void populateTaskAndSubProcessMenu() {
		if (model.isSubProcess(cell)) {
			JMenu subprocessmenu = (JMenu) add(new JMenu(ResourceMap.getString("subProcessType.Menu.text")));
			subprocessmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("subProcess.Action.text"), "subProcess"));
			subprocessmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("eventSubProcess.Action.text"), "eventSubProcess"));
			subprocessmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("tranSubProcess.Action.text"), "transaction"));
			subprocessmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("adHocSubProcess.Action.text"), "adHocSubProcess"));
		} else if (model.isCallActivity(cell) && !model.isCallProcess(cell)) {
			JMenu taskmenu = (JMenu) add(new JMenu(ResourceMap.getString("globalTaskType.Menu.text")));
			taskmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("callActivity.Action.text"), "globalTask"));
			taskmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("callUser.Action.text"),
					getShapeImageIcon("task_user.png"), "globalUserTask"));
			taskmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("callManual.Action.text"),
					getShapeImageIcon("task_manual.png"), "globalManualTask"));
			taskmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("callScript.Action.text"),
					getShapeImageIcon("task_script.png"), "globalScriptTask"));
			taskmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("callBusinessRule.Action.text"),
					getShapeImageIcon("task_businessrule.png"), "globalBusinessRuleTask"));
		} else if (model.isTask(cell)) {
			JMenu taskmenu = (JMenu) add(new JMenu(ResourceMap.getString("taskType.Menu.text")));
			taskmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("task.Action.text"), "task"));
			taskmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("sendTask.Action.text"),
					getShapeImageIcon("task_send.png"), "sendTask"));
			taskmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("receiveTask.Action.text"),
					getShapeImageIcon("task_receive.png"), "receiveTask"));
			taskmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("serviceTask.Action.text"),
					getShapeImageIcon("task_service.png"), "serviceTask"));
			taskmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("userTask.Action.text"),
					getShapeImageIcon("task_user.png"), "userTask"));
			taskmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("manualTask.Action.text"),
					getShapeImageIcon("task_manual.png"), "manualTask"));
			taskmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("scriptTask.Action.text"),
					getShapeImageIcon("task_script.png"), "scriptTask"));
			taskmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("businessRuleTask.Action.text"),
					getShapeImageIcon("task_businessrule.png"), "businessRuleTask"));
		}

		if (model.getChildCount(cell) == 0) {
			JMenu loopmenu = (JMenu) add(new JMenu(ResourceMap.getString("loopType.Menu.text")));
			loopmenu.add(StaticActionMap.createAction("changeLoopType", ResourceMap.getString("loopNone.Action.text"), new Object[] { "", false }));
			loopmenu.add(StaticActionMap.createAction("changeLoopType", ResourceMap.getString("loopStandard.Action.text"),
					getShapeImageIcon("loop_standard.png"), new Object[] { LoopTypes.STANDARD_LOOPCHARACTERISTICS, false }));
			loopmenu.add(StaticActionMap.createAction("changeLoopType", ResourceMap.getString("loopMultiInstance.Action.text"),
					getShapeImageIcon("loop_multiple.png"), new Object[] { LoopTypes.MULTI_INSTANCE_LOOPCHARACTERISTICS, false }));
			loopmenu.add(StaticActionMap.createAction("changeLoopType", ResourceMap.getString("loopMultiInstanceSequential.Action.text"),
					getShapeImageIcon("loop_multiple_sequential.png"), new Object[] { LoopTypes.MULTI_INSTANCE_LOOPCHARACTERISTICS, true }));
		}

		JMenu compensationmenu = (JMenu) add(new JMenu(ResourceMap.getString("compensation.Menu.text")));
		compensationmenu.add(StaticActionMap.createAction("changeCompensationType", ResourceMap.getString("true.Action.text"), true));
		compensationmenu.add(StaticActionMap.createAction("changeCompensationType", ResourceMap.getString("false.Action.text"), false));

		if (model.isReceiveTask(cell)) {
			JMenu instantiatemenu = (JMenu) add(new JMenu(ResourceMap.getString("instantiate.Menu.text")));
			instantiatemenu.add(StaticActionMap.createAction("changeInstantiateType", ResourceMap.getString("true.Action.text"), true));
			instantiatemenu.add(StaticActionMap.createAction("changeInstantiateType", ResourceMap.getString("false.Action.text"), false));
		}
		if (model.isLoopActivity(cell)) {
			add(StaticActionMap.getAction("loopCharacteristics"));
		}
		if (model.isTask(cell) && !model.isManualTask(cell) && !model.isAbstractTask(cell) || model.isCallActivity(cell)) {
			add(StaticActionMap.createAction("element", ResourceMap.getString("taskProperties.Action.text")));
		}
		if (model.isAdhocSubProcess(cell)) {
			add(StaticActionMap.createAction("element", ResourceMap.getString("adHocProperties.Action.text")));
		}
		if (model.isTransactionSubProcess(cell)) {
			add(StaticActionMap.createAction("element", ResourceMap.getString("tranProperties.Action.text")));
		}
		add(StaticActionMap.getAction("dataProperties"));
		if (model.isSubProcess(cell)) {
			add(StaticActionMap.getAction("dataObjects"));
		}
		add(StaticActionMap.createAction("dataInOut", ResourceMap.getString("dataInputOutputs.Action.text")));

		add(StaticActionMap.getAction("resourceAssignment"));
	}

	protected void populateChoreographyMenu() {
		JMenu initmenu = (JMenu) add(new JMenu(ResourceMap.getString("initiatingParticipant.Menu.text")));
		Object[] partCells = mxGraphModel.getChildVertices(model, cell);
		for (int i = 0; i < partCells.length; i++) {
			if (model.isChoreographyParticipant(partCells[i])) {
				String partName = ((mxCell) partCells[i]).getValue().toString();
				if (partName.length() == 0) {
					if (graph.isTopChoreographyParticipant(partCells[i])) {
						partName = ResourceMap.getString("topParticipant.Action.text");
					} else {
						partName = ResourceMap.getString("bottomParticipant.Action.text");
					}
				}
				initmenu.add(StaticActionMap.createAction("initPart", partName, ((mxCell) partCells[i]).getValue()));
			}
		}

		JMenu multipartmenu = (JMenu) add(new JMenu(ResourceMap.getString("multiParticipant.Menu.text")));
		for (int i = 0; i < partCells.length; i++) {
			if (model.isChoreographyParticipant(partCells[i])) {
				String partName = ((mxCell) partCells[i]).getValue().toString();
				JMenu submenu = (JMenu) multipartmenu.add(new JMenu(partName));
				submenu.add(StaticActionMap.createAction("multiPart", ResourceMap.getString("true.Action.text"),
						new Object[] { ((mxCell) partCells[i]).getValue(), "2" }));
				submenu.add(StaticActionMap.createAction("multiPart", ResourceMap.getString("false.Action.text"),
						new Object[] { ((mxCell) partCells[i]).getValue(), "1" }));
			}
		}

		JMenu loopmenu = (JMenu) add(new JMenu(ResourceMap.getString("loopType.Menu.text")));
		loopmenu.add(StaticActionMap.createAction("changeLoopType", ResourceMap.getString("loopNone.Action.text"), new Object[] { "None", false }));
		loopmenu.add(StaticActionMap.createAction("changeLoopType", ResourceMap.getString("loopStandard.Action.text"), getShapeImageIcon("loop_standard.png"),
				new Object[] { "Standard", false }));
		loopmenu.add(StaticActionMap.createAction("changeLoopType", ResourceMap.getString("loopMultiInstance.Action.text"),
				getShapeImageIcon("loop_multiple.png"), new Object[] { "MultiInstanceParallel", false }));
		loopmenu.add(StaticActionMap.createAction("changeLoopType", ResourceMap.getString("loopMultiInstanceSequential.Action.text"),
				getShapeImageIcon("loop_multiple_sequential.png"), new Object[] { "MultiInstanceSequential", true }));
		add(StaticActionMap.getAction("swapPart"));
	}

	protected void populateSubChoreographyMenu() {
		Object[] partCells = mxGraphModel.getChildVertices(model, cell);
		JMenu addmenu = (JMenu) add(new JMenu(ResourceMap.getString("addParticipant.Menu.text")));
		addmenu.add(StaticActionMap.createAction("addParticipant", ResourceMap.getString("toTop.Action.text"), true));
		addmenu.add(StaticActionMap.createAction("addParticipant", ResourceMap.getString("toBottom.Action.text"), false));

		JMenu deletemenu = (JMenu) add(new JMenu(ResourceMap.getString("deleteParticipant.Menu.text")));
		for (int i = 0; i < partCells.length; i++) {
			if (graph.isAdditionalChoreographyParticipant(partCells[i])) {
				String partName = ((mxCell) partCells[i]).getValue().toString();
				deletemenu.add(StaticActionMap.createAction("removePart", partName, partCells[i]));
			}
		}
	}

	protected void populateParticipantMenu() {
		add(StaticActionMap.createAction("element", ResourceMap.getString("partProperties.Action.text")));
		JMenu multipartmenu = (JMenu) add(new JMenu(ResourceMap.getString("multiParticipant.Menu.text")));
		multipartmenu.add(StaticActionMap.createAction("multiPart", ResourceMap.getString("true.Action.text"), new Object[] { cell.getValue(), "2" }));
		multipartmenu.add(StaticActionMap.createAction("multiPart", ResourceMap.getString("false.Action.text"), new Object[] { cell.getValue(), "1" }));

		addSeparator();
	}

	protected void populateDataObjectMenu() {
		XMLElement el = null;
		if (cell != null) {
			el = (XMLElement) cell.getValue();
		}
		if (el != null) {
			XMLComplexElement data = (XMLComplexElement) el;
			if (el instanceof DataObjectReference) {
				data = ((DataObjectReference) el).getRefDataObject();
			}
			if (data != null && data.get("itemSubjectRef").isEmpty()) {
				JMenu collectionmenu = (JMenu) add(new JMenu(ResourceMap.getString("collection.Menu.text")));
				collectionmenu.add(StaticActionMap.createAction("changeDataCollectionType", ResourceMap.getString("true.Action.text"), true));
				collectionmenu.add(StaticActionMap.createAction("changeDataCollectionType", ResourceMap.getString("false.Action.text"), false));
			}
		}

		if (model.isDataInput(cell) || model.isDataOutput(cell)) {
			if (!graph.hasDataAssociationConnections(cell)) {
				JMenu dataobjectmenu = (JMenu) add(new JMenu(ResourceMap.getString("dataObjectType.Menu.text")));
				dataobjectmenu.add(StaticActionMap.createAction("changeDataType", ResourceMap.getString("dataInput.Action.text"), "dataInput"));
				dataobjectmenu.add(StaticActionMap.createAction("changeDataType", ResourceMap.getString("dataOutput.Action.text"), "dataOutput"));
			}
			add(StaticActionMap.createAction("element",
					ResourceMap.getString(model.isDataInput(cell) ? "dataInputProperties.Action.text" : "dataOutputProperties.Action.text")));
		} else {
			add(StaticActionMap.getAction("dataState"));
		}

		addSeparator();
	}

	private void populateAlignMenu() {
		addSeparator();

		JMenu alignmenu = (JMenu) add(new JMenu(ResourceMap.getString("align.Menu.text")));
		alignmenu.add(StaticActionMap.getAction("alignLeft"));
		alignmenu.add(StaticActionMap.getAction("alignCenter"));
		alignmenu.add(StaticActionMap.getAction("alignRight"));
		alignmenu.add(StaticActionMap.getAction("alignTop"));
		alignmenu.add(StaticActionMap.getAction("alignMiddle"));
		alignmenu.add(StaticActionMap.getAction("alignBottom"));

		alignmenu.addSeparator();

		alignmenu.add(StaticActionMap.getAction("sameHeight"));
		alignmenu.add(StaticActionMap.getAction("sameWidth"));
		alignmenu.add(StaticActionMap.getAction("sameSize"));

		alignmenu.addSeparator();

		alignmenu.add(StaticActionMap.getAction("distributeHorizontally"));
		alignmenu.add(StaticActionMap.getAction("distributeVertically"));
	}

	protected void populateViewMenu() {
		if (graph.getDefaultParent() != model.getCell(diagramPane.getSelectedGraphComponent().getName())) {
			addSeparator();
			add(StaticActionMap.getAction("homeView"));
			add(StaticActionMap.getAction("exitSubprocess"));
		}
		if (model.isSubProcess(cell) && graph.getSelectionCount() == 1) {
			addSeparator();
			add(StaticActionMap.getAction("enterSubprocess"));
			add(StaticActionMap.getAction("disassembleSubprocess"));
			addSeparator();
		} else {
			if (graph.canBeAssembled()) {
				addSeparator();
				add(StaticActionMap.getAction("assembleSubprocess"));
				addSeparator();
			} else if (graph.getCurrentRoot() != null && graph.getCurrentRoot() != model.getCell(diagramPane.getSelectedGraphComponent().getName())) {
				addSeparator();
			}
		}

		if (model.isFlowNode(cell) && graph.getSelectionCount() == 1) {
			JMenu submenu = (JMenu) add(new JMenu(ResourceMap.getString("selection.Menu.text")));
			submenu.add(StaticActionMap.createAction("selectProcess", ResourceMap.getString("selectRightOfProcess.Action.text"), "right"));
			submenu.add(StaticActionMap.createAction("selectProcess", ResourceMap.getString("selectBottomOfProcess.Action.text"), "bottom"));
			submenu.add(StaticActionMap.createAction("selectProcess", ResourceMap.getString("selectLeftOfProcess.Action.text"), "left"));
			submenu.add(StaticActionMap.createAction("selectProcess", ResourceMap.getString("selectTopOfProcess.Action.text"), "top"));
			submenu.add(StaticActionMap.createAction("selectProcess", ResourceMap.getString("selectEntireProcess.Action.text"), "entire"));
		}

		if (cell == null) {
			addSeparator();
			JMenu addmenu = (JMenu) add(new JMenu(ResourceMap.getString("addPage.Menu.text")));
			addmenu.setIcon(ResourceMap.getImageIcon("icons/add_file.png"));
			addmenu.add(StaticActionMap.createAction("addRemovePage", ResourceMap.getString("horizontal.Action.text"), new Object[] { true, true }));
			addmenu.add(StaticActionMap.createAction("addRemovePage", ResourceMap.getString("vertical.Action.text"), new Object[] { true, false }));
			JMenu removemenu = (JMenu) add(new JMenu(ResourceMap.getString("removePage.Menu.text")));
			removemenu.setIcon(ResourceMap.getImageIcon("icons/remove_file.png"));
			removemenu.add(StaticActionMap.createAction("addRemovePage", ResourceMap.getString("horizontal.Action.text"), new Object[] { false, true }));
			removemenu.add(StaticActionMap.createAction("addRemovePage", ResourceMap.getString("vertical.Action.text"), new Object[] { false, false }));
			addSeparator();
			add(StaticActionMap.getAction("selectAll"));
		}
	}

	protected void populateEditMenu() {
		if (!model.isDataAssociation(cell) && !model.isAssociation(cell)) {
			add(StaticActionMap.getAction("editLabel"));
		}
		if (graph.isSwimlane(cell)) {
			add(ASAF.getAction("paste"));
		} else if (model.isEdge(cell)) {
			mxICell line = (mxICell) cell;
			if (model.isSequenceFlow(line) && !model.isDefaultSequenceFlow(line) && !model.isEvent(line.getTerminal(true))
					&& !model.isEventGateway(line.getTerminal(true)) && !model.isParallelGateway(line.getTerminal(true))) {
				add(StaticActionMap.getAction("conditionExpression"));
			} else if (model.isDataAssociation(line)) {
				add(StaticActionMap.createAction("element", ResourceMap.getString("dataAssociationProperties.Action.text"),
						ResourceMap.getImageIcon("icons/rename.gif"), null));
			}
			if (model.isSequenceFlow(line)) {
				add(ASAF.getAction("paste"));
			}
			add(ASAF.getAction("delete"));
		} else {
			populateCommonEditMenu();
		}
	}

	protected void populateCommonEditMenu() {
		populateCallActivityOrBusinessRuleTaskEditMenu();
		add(ASAF.getAction("cut"));
		add(ASAF.getAction("copy"));
		add(ASAF.getAction("paste"));

		add(ASAF.getAction("delete"));
	}

	protected void populateCallActivityOrBusinessRuleTaskEditMenu() {
		if (model.isCallProcess(cell)) {
			CallActivity callActivity = (CallActivity) model.getValue(cell);
			String calledElement = callActivity.getCalledElement();
			int index = calledElement.indexOf(":");
			String tns = graph.getBpmnModel().getTargetNamespacePrefix();
			if (calledElement.equals("callProcess")
					|| (index == -1 || calledElement.substring(0, index).equals(tns)) && graph.getBpmnModel().getRootElement(calledElement) != null) {
				add(StaticActionMap.getAction("editCalledProcess"));
			} else if (index > 0) {
				String bpmnFile = graph.getBpmnModel().getImportedBPMNFile(calledElement.substring(0, index));
				if (bpmnFile != null) {
					add(StaticActionMap.createAction("openFile", ResourceMap.getString("openCalledProcess.Action.text"),
							new Object[] { bpmnFile, calledElement.substring(index + 1) }));
				}
			}
		} else if (model.isBusinessRuleTask(cell)) {
			BusinessRuleTask task = (BusinessRuleTask) model.getValue(cell);
			String selectedDecision = task.getImplementation();
			int index = selectedDecision.indexOf(":");
			if (index != -1) {
				String dmnFile = graph.getBpmnModel().getImportedDMNFile(selectedDecision.substring(0, index));
				if (dmnFile != null) {
					add(StaticActionMap.createAction("openFile", ResourceMap.getString("openCalledDMNFile.Action.text"), new Object[] { dmnFile, "dmnFile" }));
				}
			}
		}
	}

	protected void populateStyleMenu() {
		if (model.isEdge(cell)) {
			mxICell line = (mxICell) cell;
			if (model.isAnnotation(line.getTerminal(true)) || model.isAnnotation(line.getTerminal(false))) {
			} else if (model.isConversationNode(line.getTerminal(true)) || model.isConversationNode(line.getTerminal(false))) {
				addSeparator();
				JMenu edgemenu = (JMenu) add(new JMenu(ResourceMap.getString("edgeStyle.Menu.text")));
				edgemenu.add(StaticActionMap.getAction("edgeHorizontal"));
				edgemenu.add(StaticActionMap.getAction("edgeVertical"));
			} else if (model.isMessageFlow(line) || model.isConditionalSequenceFlow(line) && !model.isGateway(line.getTerminal(true))
					|| model.isDefaultSequenceFlow(line)) {

			} else {
				addSeparator();
				JMenu edgemenu = (JMenu) add(new JMenu(ResourceMap.getString("edgeStyle.Menu.text")));
				edgemenu.add(StaticActionMap.getAction("edgeStraight"));
				edgemenu.add(StaticActionMap.getAction("edgeCurve"));
				edgemenu.add(StaticActionMap.getAction("edgeHorizontal"));
				edgemenu.add(StaticActionMap.getAction("edgeVertical"));
				edgemenu.addSeparator();
				edgemenu.add(StaticActionMap.getAction("edgeReset"));
			}
			addSeparator();
		} else {
			if (graph.getSelectionCount() > 1) {
				populateAlignMenu();
			}

			addSeparator();
			JMenu backgroundmenu = (JMenu) add(new JMenu(ResourceMap.getString("background.Menu.text")));
			backgroundmenu.add(StaticActionMap.getAction("fillColor"));
			backgroundmenu.add(StaticActionMap.getAction("gradient"));
			backgroundmenu.add(StaticActionMap.getAction("opacity"));
			backgroundmenu.addSeparator();
			backgroundmenu.add(StaticActionMap.getAction("resetBackground"));
		}
		add(StaticActionMap.getAction("stroke"));

		if (model.isBoundaryEvent(cell)) {
			JMenu labelmenu = (JMenu) add(new JMenu(ResourceMap.getString("labelposition.Menu.text")));
			labelmenu.add(StaticActionMap.getAction("labelTop"));
			labelmenu.add(StaticActionMap.getAction("labelTopLeft"));
			labelmenu.add(StaticActionMap.getAction("labelLeft"));
			labelmenu.add(StaticActionMap.getAction("labelBottomLeft"));
			labelmenu.add(StaticActionMap.getAction("labelBottom"));
			labelmenu.add(StaticActionMap.getAction("labelBottomRight"));
			labelmenu.add(StaticActionMap.getAction("labelRight"));
			labelmenu.add(StaticActionMap.getAction("labelTopRight"));
		}

		JMenu labelsubmenu = (JMenu) add(new JMenu(ResourceMap.getString("labelstyle.Menu.text")));
		labelsubmenu.add(StaticActionMap.getAction("fontColor"));

		if (model.isEvent(cell) || model.isGateway(cell) || model.isArtifact(cell) || model.isDataObject(cell) || model.isDataStore(cell)
				|| model.isEdge(cell)) {
			labelsubmenu.add(StaticActionMap.getAction("labelFill"));
			labelsubmenu.add(StaticActionMap.getAction("labelBorder"));
			labelsubmenu.addSeparator();
			labelsubmenu.add(StaticActionMap.getAction("resetLabelStyle"));

			if (model.isEdge(cell)) {
				add(StaticActionMap.getAction("rotateLabel"));
			}
		}

		if (mxUtils.isTrue(graph.getCellStyle(cell), mxConstants.STYLE_NOLABEL, false)) {
			add(StaticActionMap.getAction("showLabel"));
		} else {
			add(StaticActionMap.getAction("hideLabel"));
		}

		if (!model.isMessage(cell)) {
			if (wrapped) {
				add(StaticActionMap.getAction("noLabelWrap"));
			} else {
				add(StaticActionMap.getAction("labelWrap"));
			}
		}

	}

	protected void populateSwimlaneMenu() {
		if (graph.isLaneMovable(cell)) {
			addSeparator();
			if (graph.isVerticalSwimlane(cell)) {
				add(StaticActionMap.createAction("moveLane", ResourceMap.getString("moveleft.Action.text"), ResourceMap.getImageIcon("left.icon"), true));
				add(StaticActionMap.createAction("moveLane", ResourceMap.getString("moveright.Action.text"), ResourceMap.getImageIcon("right.icon"), false));
			} else {
				add(StaticActionMap.createAction("moveLane", ResourceMap.getString("moveup.Action.text"), ResourceMap.getImageIcon("up.icon"), true));
				add(StaticActionMap.createAction("moveLane", ResourceMap.getString("movedown.Action.text"), ResourceMap.getImageIcon("down.icon"), false));
			}
		}
		addSeparator();
	}

	protected void populateAddonMenu() {
		// boolean hasmenu = false;
		// for (Addon addon : bpmnEditor.getAddonsManager().getAddons()) {
		// if (addon != null && addon.getPopupMenuItem() != null) {
		// add(addon.getPopupMenuItem());
		// hasmenu = hasmenu || true;
		// }
		// }
		// if (hasmenu) {
		// addSeparator();
		// }
	}

	protected void populateConvertMenu() {
		if (graph.isCellConvertable(cell)) {
			JMenu convertmenu = (JMenu) add(new JMenu(ResourceMap.getString("convertTo.Menu.text")));
			if (model.isIntermediateCatchEvent(cell) || model.isEndEvent(cell)) {
				convertmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("intermediateThrowEvent.Action.text"),
						"intermediateThrowEvent"));
			} else if (model.isIntermediateThrowEvent(cell)) {
				convertmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("intermediateCatchEvent.Action.text"),
						"intermediateCatchEvent"));
				convertmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("endEvent.Action.text"), "endEvent"));
			} else if (model.isTask(cell) || model.isGateway(cell) || model.isSubProcess(cell)) {
				if (!model.isTask(cell)) {
					convertmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("task.Action.text"), "task"));
				}
				if (!model.isGateway(cell)) {
					convertmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("gateway.Action.text"), "exclusiveGateway"));
				}
				if (!model.isSubProcess(cell)) {
					convertmenu.add(StaticActionMap.createAction("changeFlowElementType", ResourceMap.getString("subProcess.Action.text"), "subProcess"));
				}
			}
			addSeparator();
		}
	}

	protected void populateDocumentationMenu() {
		add(StaticActionMap.getAction("documentations"));
	}

	private void populateExtensionsMenu() {
		add(StaticActionMap.getAction("extensionElements"));
	}

	protected void populateWhitespaceMenu(MouseEvent e) {
		boolean atProcess = false;
		BPMNProcess process = BPMNModelUtils.getDefaultProcess(graph.getBpmnModel());
		Object cell = diagramPane.getSelectedGraphComponent().getCellAt(e.getX(), e.getY());
		if (cell == null) {
			if (process == null) {
				if (graph.getCurrentRoot() != null && graph.getBpmnModel().getProcess(((mxCell) graph.getCurrentRoot()).getId()) != null) {
					atProcess = true;
				}
			} else {
				if (graph.getCurrentRoot() == null || graph.getCurrentRoot() == graph.getDefaultParent()) {
					atProcess = true;
				}
			}
		} else {
			if (model.isLane(cell)
					|| model.isPool(cell) && graph.getBpmnModel().getProcess(((Participant) ((mxCell) cell).getValue()).getProcessRef()) != null) {
				atProcess = true;
			}
		}

//		if (cell == null
//				&& (process != null && (graph.getCurrentRoot() == null || graph.getCurrentRoot() == graph.getDefaultParent()) || process == null
//						&& graph.getCurrentRoot() != null && graph.getBpmnModel().getProcess(((mxCell) graph.getCurrentRoot()).getId()) != null)
//				|| cell != null && (model.isLane(cell)
//						|| model.isPool(cell) && graph.getBpmnModel().getProcess(((Participant) ((mxCell) cell).getValue()).getProcessRef()) != null)) {
		if (atProcess) {
			addSeparator();
			populateDocumentationMenu();
			add(StaticActionMap.getAction("processProperties"));
			add(StaticActionMap.getAction("dataProperties"));
			add(StaticActionMap.getAction("dataObjects"));
			add(StaticActionMap.createAction("dataInOut", ResourceMap.getString("dataInputOutputs.Action.text")));
			add(StaticActionMap.getAction("resourceAssignment"));
		}

		addSeparator();
		add(ASAF.getAction("paste"));
		addSeparator();
		if (cell == null) {
			add(StaticActionMap.getAction("background"));
		}
	}

	public PopupMenu(DiagramTabbedPane diagramPane, MouseEvent e) {
		this.diagramPane = diagramPane;
		this.graph = diagramPane.getGraph();
		this.model = graph.getModel();
		this.cell = (mxCell) graph.getSelectionCell();

		if (cell == null && graph.getCurrentRoot() != null && model.getParent(graph.getCurrentRoot()) != model.getRoot()) {
			this.cell = (mxCell) graph.getCurrentRoot();
		}

		add(ASAF.getAction("undo"));
		add(ASAF.getAction("redo"));

		if (cell != null) {
			Object c = cell;
			if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
				c = GraphUtils.getChoreographyActivity(model, cell);
			}
			String wrap = mxUtils.getString(graph.getCellStyle(c), mxConstants.STYLE_WHITE_SPACE, "nowrap");
			if (wrap.equals("nowrap")) {
				wrapped = false;
			}

			populateSwimlaneMenu();

			populateDocumentationMenu();

			if (model.isEvent(cell) || model.isGateway(cell) || model.isManualTask(cell) || model.isSubProcess(cell) || model.isSequenceFlow(cell)) {
				populateExtensionsMenu();
			}

			populateDefaultSequenceFlowMenu();

			if (model.isEvent(cell)) {
				populateEventMenu();
				addSeparator();
			} else if (model.isGateway(cell)) {
				populateGatewayMenu();
			} else if (model.isActivity(cell)) {
				populateTaskAndSubProcessMenu();
				addSeparator();
			} else if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
				populateChoreographyMenu();
				if (graph.isSubChoreography(cell)) {
					populateSubChoreographyMenu();
				}
				addSeparator();
			} else if (model.isPool(cell)) {
				populateParticipantMenu();

			} else if (model.isDataObject(cell) || model.isDataInput(cell) || model.isDataOutput(cell)) {
				populateDataObjectMenu();
			} else {
				addSeparator();
			}

			if (model.isLane(cell) || model.isPool(cell) && graph.getBpmnModel().getProcess(((Participant) cell.getValue()).getProcessRef()) != null) {
				add(StaticActionMap.getAction("processProperties"));
				add(StaticActionMap.getAction("dataProperties"));
				add(StaticActionMap.getAction("dataObjects"));
				add(StaticActionMap.createAction("dataInOut", ResourceMap.getString("dataInputOutputs.Action.text")));
				add(StaticActionMap.getAction("resourceAssignment"));
				addSeparator();
			}

			populateAddonMenu();

			populateConvertMenu();

			populateEditMenu();

			populateStyleMenu();

		} else {
			populateWhitespaceMenu(e);
		}

		populateViewMenu();
	}

}
