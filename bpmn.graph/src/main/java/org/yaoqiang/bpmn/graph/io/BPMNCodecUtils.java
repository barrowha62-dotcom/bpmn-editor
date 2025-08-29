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
package org.yaoqiang.bpmn.graph.io;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.w3c.dom.Element;
import org.yaoqiang.bpmn.graph.model.BPMNGraphModel;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.graph.model.GraphModel;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.view.Graph;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.artifacts.Artifact;
import org.yaoqiang.model.bpmn.elements.artifacts.Association;
import org.yaoqiang.model.bpmn.elements.artifacts.Group;
import org.yaoqiang.model.bpmn.elements.artifacts.TextAnnotation;
import org.yaoqiang.model.bpmn.elements.bpmndi.BPMNDiagram;
import org.yaoqiang.model.bpmn.elements.bpmndi.BPMNEdge;
import org.yaoqiang.model.bpmn.elements.bpmndi.BPMNShape;
import org.yaoqiang.model.bpmn.elements.bpmndi.Bounds;
import org.yaoqiang.model.bpmn.elements.bpmndi.Waypoint;
import org.yaoqiang.model.bpmn.elements.choreography.Choreography;
import org.yaoqiang.model.bpmn.elements.choreography.GlobalChoreographyTask;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.CallChoreography;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.ChoreographyActivity;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.ChoreographyTask;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.SubChoreography;
import org.yaoqiang.model.bpmn.elements.collaboration.Collaboration;
import org.yaoqiang.model.bpmn.elements.collaboration.MessageFlow;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.CallConversation;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.Conversation;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.ConversationLink;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.ConversationNode;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.GlobalConversation;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.SubConversation;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElement;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElementsContainer;
import org.yaoqiang.model.bpmn.elements.core.common.FlowNode;
import org.yaoqiang.model.bpmn.elements.core.common.Message;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.events.BoundaryEvent;
import org.yaoqiang.model.bpmn.elements.events.CatchEvent;
import org.yaoqiang.model.bpmn.elements.events.CompensateEventDefinition;
import org.yaoqiang.model.bpmn.elements.events.EndEvent;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.events.IntermediateCatchEvent;
import org.yaoqiang.model.bpmn.elements.events.IntermediateThrowEvent;
import org.yaoqiang.model.bpmn.elements.events.StartEvent;
import org.yaoqiang.model.bpmn.elements.events.ThrowEvent;
import org.yaoqiang.model.bpmn.elements.gateways.ComplexGateway;
import org.yaoqiang.model.bpmn.elements.gateways.ExclusiveGateway;
import org.yaoqiang.model.bpmn.elements.gateways.Gateway;
import org.yaoqiang.model.bpmn.elements.gateways.InclusiveGateway;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.Lane;
import org.yaoqiang.model.bpmn.elements.process.LaneSet;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.Task;
import org.yaoqiang.model.bpmn.elements.process.data.DataAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataInput;
import org.yaoqiang.model.bpmn.elements.process.data.DataInputAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutput;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutputAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataStoreReference;
import org.yaoqiang.model.bpmn.elements.process.data.InputOutputSpecification;

import com.mxgraph.io.mxCodec;
import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxRectangle;
import com.mxgraph.util.mxUtils;
import com.mxgraph.view.mxCellState;

/**
 * BPMNCodecUtils
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BPMNCodecUtils {

	public static mxCell generateNodeParent(BPMNGraph graph, Map<String, XMLElement> bpmnElementMap, Map<String, BPMNShape> decodedShapes, BPMNShape shape) {
		String parentId = null;
		XMLElement bpmnElement = bpmnElementMap.get(shape.getBpmnElement());
		if (bpmnElement instanceof BoundaryEvent) {
			parentId = ((BoundaryEvent) bpmnElement).getAttachedToRef();
		} else if (bpmnElement instanceof Participant) {
			String bandKind = shape.getParticipantBandKind();
			if (bandKind.length() != 0) {
				XMLElement pShape = bpmnElementMap.get(shape.getChoreographyActivityShape());
				parentId = ((BPMNShape) pShape).getBpmnElement() + "_act";
			}
		} else {
			XMLElement parent = bpmnElement.getParent().getParent();
			if (parent instanceof Collaboration) {

			} else if (parent instanceof LaneSet) {
				parent = parent.getParent();
				if (parent instanceof Lane) {
					parentId = ((Lane) parent).getId();
				} else {
					parent = parent.getParent();
					if (parent instanceof Lane) {
						parentId = ((Lane) parent).getId();
					} else if (parent instanceof SubProcess) {
						parentId = ((SubProcess) parent).getId();
					} else if (parent instanceof BPMNProcess) {
						String processId = ((BPMNProcess) parent).getId();
						parent = parent.getParent().getParent();
						Participant participant = BPMNModelUtils.getParticipantByProcessId(processId, (Definitions) parent);
						if (participant != null) {
							parentId = participant.getId();
						}
					}
				}
			} else if (parent instanceof BPMNProcess) {
				if (bpmnElement instanceof FlowElement || bpmnElement instanceof Artifact) {
					String nodeId = ((BaseElement) bpmnElement).getId();
					if (((BPMNProcess) parent).getLanes().isEmpty()) {
						String processId = ((BPMNProcess) parent).getId();
						parent = parent.getParent().getParent();
						Participant participant = BPMNModelUtils.getParticipantByProcessId(processId, (Definitions) parent);
						if (participant != null) {
							parentId = participant.getId();
						} else {
							parentId = processId;
						}
					} else {
						Map<String, BPMNShape> laneShapes = new HashMap<String, BPMNShape>();
						for (Lane lane : ((BPMNProcess) parent).getLanes()) {
							BPMNShape laneShape = decodedShapes.get(lane.getId());
							if (laneShape != null) {
								laneShapes.put(lane.getId(), laneShape);
							}
							for (XMLElement flownode : lane.getFlowNodeList()) {
								if (nodeId.equals(flownode.toValue())) {
									parentId = lane.getId();
									break;
								}
							}
							if (parentId != null) {
								break;
							}
						}
						if (parentId == null) {
							Bounds elBounds = shape.getBounds();
							for (Entry<String, BPMNShape> e : laneShapes.entrySet()) {
								Bounds bounds = e.getValue().getBounds();
								boolean isContained = new mxRectangle(bounds.getX(), bounds.getY(), bounds.getWidth(), bounds.getHeight())
										.contains(elBounds.getX(), elBounds.getY());
								if (isContained) {
									parentId = e.getKey();
									break;
								}
							}
						}
						boolean allLanesDecoded = false;
						if (parentId == null) {
							if (laneShapes.size() == ((BPMNProcess) parent).getLanes().size()) {
								allLanesDecoded = true;
								String processId = ((BPMNProcess) parent).getId();
								parent = parent.getParent().getParent();
								Participant participant = BPMNModelUtils.getParticipantByProcessId(processId, (Definitions) parent);
								if (participant == null) {
									parentId = processId;
								}
							}
						}
						if (parentId == null && !allLanesDecoded) {
							return null;
						}
					}
				}
			} else if (parent instanceof SubProcess) {
				parentId = ((SubProcess) parent).getId();
			} else if (parent instanceof SubChoreography) {
				parentId = ((SubChoreography) parent).getId();
			}
		}

		if (parentId == null || parentId.length() == 0 || graph.getModel().getCell(parentId) == null) {
			return (mxCell) graph.getModel().getChildAt(graph.getModel().getRoot(), 0);
		}
		return (mxCell) graph.getModel().getCell(parentId);
	}

	public static mxGeometry generateNodeGeometry(BPMNGraphModel model, mxCell parent, BPMNShape shape, XMLComplexElement bpmnElement) {
		Bounds bounds = shape.getBounds();
		if (bounds.getX() == -1 && bounds.getY() == -1 && !(bpmnElement instanceof BoundaryEvent)) {
			bounds.setX(20);
			bounds.setY(200);
			if (bounds.getWidth() == -1 && bounds.getHeight() == -1 && (bpmnElement instanceof SubProcess)) {
				bounds.setWidth(150);
				bounds.setHeight(200);
			}
		}
		if (bpmnElement instanceof Event) {
			String width = "";
			String height = "";
			if (bpmnElement instanceof StartEvent) {
				width = Constants.SETTINGS.getProperty("style_startEvent_size", "32");
				height = Constants.SETTINGS.getProperty("style_startEvent_size", "32");
			} else if (bpmnElement instanceof EndEvent) {
				width = Constants.SETTINGS.getProperty("style_endEvent_size", "32");
				height = Constants.SETTINGS.getProperty("style_endEvent_size", "32");
			} else {
				width = Constants.SETTINGS.getProperty("style_intermediateEvent_size", "32");
				height = Constants.SETTINGS.getProperty("style_intermediateEvent_size", "32");
			}
			bounds.setWidth(Integer.parseInt(width));
			bounds.setHeight(Integer.parseInt(height));
		} else if (bpmnElement instanceof Gateway) {
			String width = Constants.SETTINGS.getProperty("style_gateway_size", "42");
			String height = Constants.SETTINGS.getProperty("style_gateway_size", "42");
			bounds.setWidth(Integer.parseInt(width));
			bounds.setHeight(Integer.parseInt(height));
		} else if (bpmnElement instanceof DataObjectReference || bpmnElement instanceof DataInput || bpmnElement instanceof DataOutput) {
			String width = Constants.SETTINGS.getProperty("style_dataobject_width", "29");
			String height = Constants.SETTINGS.getProperty("style_dataobject_height", "38");
			bounds.setWidth(Integer.parseInt(width));
			bounds.setHeight(Integer.parseInt(height));
		} else if (bpmnElement instanceof DataStoreReference) {
			String width = Constants.SETTINGS.getProperty("style_datastore_width", "35");
			String height = Constants.SETTINGS.getProperty("style_datastore_height", "30");
			bounds.setWidth(Integer.parseInt(width));
			bounds.setHeight(Integer.parseInt(height));
		} else if (bpmnElement instanceof ConversationNode) {
			String width = Constants.SETTINGS.getProperty("style_conversation_width", "40");
			String height = Constants.SETTINGS.getProperty("style_conversation_height", "35");
			bounds.setWidth(Integer.parseInt(width));
			bounds.setHeight(Integer.parseInt(height));
		} else if (bpmnElement instanceof Activity) {
			String width = Constants.SETTINGS.getProperty("style_task_width", "85");
			String height = Constants.SETTINGS.getProperty("style_task_height", "55");
			if (bounds.getWidth() < Integer.parseInt(width)) {
				bounds.setWidth(Integer.parseInt(width));
			}
			if (bounds.getHeight() < Integer.parseInt(height)) {
				bounds.setHeight(Integer.parseInt(height));
			}
		} else if (bpmnElement instanceof Participant) {
			String bandKind = shape.getParticipantBandKind();
			if (bandKind.length() != 0) {
				if (((Participant) bpmnElement).getMultiplicity() > 1 || ((Participant) bpmnElement).getMultiplicity() == -1) {
					bounds.setHeight(Constants.PARTICIPANT_HEIGHT * 1.75);
				} else {
					bounds.setHeight(Constants.PARTICIPANT_HEIGHT);
				}
			}
		}

		mxGeometry pgeo = new mxGeometry();
		mxCell tmp = parent;
		while (tmp != null && tmp.getGeometry() != null) {
			pgeo.setX(pgeo.getX() + tmp.getGeometry().getX());
			pgeo.setY(pgeo.getY() + tmp.getGeometry().getY());
			tmp = (mxCell) model.getParent(tmp);
		}

		mxGeometry geometry = new mxGeometry(bounds.getX() - pgeo.getX(), bounds.getY() - pgeo.getY(), bounds.getWidth(), bounds.getHeight());
		if ((model.isPool(parent) || model.isLane(parent)) && bounds.getX() == 20 && bounds.getY() == 200) {
			geometry.setX(50);
			geometry.setY(parent.getGeometry().getHeight() / 2 - bounds.getWidth() / 2);
		}
		if (bpmnElement instanceof SubProcess) {
			mxRectangle rect = new mxRectangle(geometry.getX(), geometry.getY(), 85, 55);
			if (!shape.isExpanded()) {
				rect.setWidth(400);
				rect.setHeight(250);
			}
			geometry.setAlternateBounds(rect);
		}

		generateNodeLabelGeometry(model, geometry, pgeo, shape, bpmnElement, parent);

		return geometry;
	}

	public static void generateNodeLabelGeometry(BPMNGraphModel model, mxGeometry geometry, mxGeometry pgeo, BPMNShape shape, XMLComplexElement bpmnElement,
			mxCell parent) {
		Bounds labelBounds = shape.getLabelBounds();
		if (model.getBpmnModel().getExporterVersion().startsWith("2.1")) {
			if (bpmnElement instanceof BoundaryEvent) {
				geometry.setRelative(true);
				geometry.setOffset(new mxPoint(labelBounds.getX(), labelBounds.getY()));
				geometry.setX(labelBounds.getHeight());
				geometry.setY(labelBounds.getWidth());
			} else {
				geometry.setOffset(new mxPoint(labelBounds.getX(), labelBounds.getY()));
			}
		} else {
			if (labelBounds.getHeight() < 19.0) {
				labelBounds.setHeight(19.0);
			}
			generateLabelGeometry(geometry, pgeo, bpmnElement, labelBounds, parent);
		}
	}

	public static void generateEdgeLabelGeometry(BPMNGraphModel model, mxGeometry geometry, BPMNEdge edge, XMLComplexElement bpmnElement) {
		Bounds labelBounds = edge.getLabelBounds();
		if (model.getBpmnModel().getExporterVersion().startsWith("2.1")) {
			geometry.setX(labelBounds.getX());
			geometry.setY(labelBounds.getY());
			geometry.setOffset(new mxPoint(labelBounds.getWidth(), labelBounds.getHeight()));
		} else {
			generateLabelGeometry(geometry, null, bpmnElement, labelBounds, null);
		}
	}

	public static void generateLabelGeometry(mxGeometry geometry, mxGeometry pgeo, XMLComplexElement bpmnElement, Bounds labelBounds, mxCell parent) {
		XMLExtensionElement labelElement = ((BaseElement) bpmnElement).getExtensionElements().getChildElement("yaoqiang:label");
		if (labelElement != null) {
			String offsetX = labelElement.getAttribute("offset-x").toValue();
			String offsetY = labelElement.getAttribute("offset-y").toValue();
			geometry.setOffset(new mxPoint(Double.valueOf(offsetX), Double.valueOf(offsetY)));
			XMLElement x = labelElement.getAttribute("x");
			XMLElement y = labelElement.getAttribute("y");
			if (x != null && y != null) {
				geometry.setRelative(true);
				geometry.setX(Double.valueOf(x.toValue()));
				geometry.setY(Double.valueOf(y.toValue()));
			}
		} else {
			if (bpmnElement instanceof BoundaryEvent) {
				geometry.setOffset(new mxPoint(geometry.getX(), geometry.getY()));
				geometry.setX(0);
				geometry.setY(0);
				geometry.setRelative(true);
				if (labelBounds.getX() < 0 && labelBounds.getY() < 0) {
					geometry.setX(0);
					geometry.setY(1);
					if (parent != null && parent.getGeometry() != null) {
						geometry.setOffset(new mxPoint(parent.getGeometry().getWidth() * 0.15 + 32, -32 / 2));
					}
				}
			} else if (bpmnElement instanceof Event) {
				if (labelBounds.getX() > 0 && labelBounds.getY() > 0) {
					double offsetX = labelBounds.getX() - pgeo.getX() + labelBounds.getWidth() / 2 - geometry.getCenterX();
					double offsetY = labelBounds.getY() - pgeo.getY() + labelBounds.getHeight() / 2 - geometry.getY() - 50.02;
					geometry.setOffset(new mxPoint(offsetX, offsetY));
				}
			} else if (bpmnElement instanceof Gateway) {
				if (labelBounds.getX() > 0 && labelBounds.getY() > 0) {
					double offsetX = labelBounds.getX() - pgeo.getX() + labelBounds.getWidth() / 2 - geometry.getCenterX();
					double offsetY = labelBounds.getY() - pgeo.getY() - geometry.getY() - 44;
					geometry.setOffset(new mxPoint(offsetX, offsetY));
				}
			} else if (bpmnElement instanceof Message) {
				// TODO:
			}
		}
	}

	public static String generateNodeStyle(BPMNGraph graph, mxCell parent, Map<String, XMLElement> bpmnElementMap, BPMNShape shape) {
		String style = "";
		XMLElement bpmnElement = bpmnElementMap.get(shape.getBpmnElement());
		if (graph.isChoreography(parent)) {
			parent = (mxCell) parent.getParent();
		}

		if (bpmnElement instanceof Lane) {
			String collapsed = "";
			if (shape.isHorizontal()) {
				if (!shape.isExpanded()) {
					collapsed = ";horizontal=1";
				}
				style = "lane" + collapsed;
			} else {
				if (!shape.isExpanded()) {
					collapsed = ";horizontal=0";
				}
				style = "verticalLane" + collapsed;
			}
		} else if (bpmnElement instanceof Activity) {
			if (bpmnElement instanceof Task) {
				style = "task";
			} else if (bpmnElement instanceof SubProcess) {
				style = "subProcess";
			} else if (bpmnElement instanceof CallActivity) {
				String calledElementId = ((CallActivity) bpmnElement).getCalledElement();
				XMLElement calledElement = bpmnElementMap.get(calledElementId);
				if (calledElement == null || calledElement instanceof BPMNProcess) {
					style = "callProcess";
				} else {
					style = "callTask";
				}
			}
			style += ";whiteSpace=wrap";
		} else if (bpmnElement instanceof Gateway) {
			if (bpmnElement instanceof ExclusiveGateway) {
				if (shape.isMarkerVisible()) {
					style = "exclusiveGatewayWithIndicator";
				} else {
					style = "exclusiveGateway";
				}
			} else {
				style = "gateway";
			}
		} else if (bpmnElement instanceof Event) {
			if (bpmnElement instanceof CatchEvent) {
				if (bpmnElement instanceof StartEvent) {
					StartEvent event = (StartEvent) bpmnElement;
					List<XMLElement> eventDefs = event.getEventDefinitionList();
					eventDefs.addAll(event.getRefEventDefinitionList());
					if (eventDefs.size() > 1) {
						if (event.isParallelMultiple()) {
							style = "startParallelMultipleEvent";
						} else {
							style = "startMultipleEvent";
						}
					} else {
						style = "startEvent";
					}
				} else if (bpmnElement instanceof IntermediateCatchEvent) {
					IntermediateCatchEvent event = (IntermediateCatchEvent) bpmnElement;
					List<XMLElement> eventDefs = event.getEventDefinitionList();
					eventDefs.addAll(event.getRefEventDefinitionList());
					if (eventDefs.size() > 1) {
						if (event.isParallelMultiple()) {
							style = "intermediateParallelMultipleEvent";
						} else {
							style = "intermediateMultipleEvent";
						}
					} else {
						style = "intermediateEvent";
					}
				} else if (bpmnElement instanceof BoundaryEvent) {
					BoundaryEvent event = (BoundaryEvent) bpmnElement;
					List<XMLElement> eventDefs = event.getEventDefinitionList();
					eventDefs.addAll(event.getRefEventDefinitionList());
					if (eventDefs.size() > 1) {
						if (event.isParallelMultiple()) {
							style = "intermediateParallelMultipleEvent";
						} else {
							style = "intermediateMultipleEvent";
						}
					} else {
						style = "intermediateEvent";
					}
				}
			} else if (bpmnElement instanceof ThrowEvent) {
				if (bpmnElement instanceof EndEvent) {
					EndEvent event = (EndEvent) bpmnElement;
					List<XMLElement> eventDefs = event.getEventDefinitionList();
					eventDefs.addAll(event.getRefEventDefinitionList());
					if (eventDefs.size() > 1) {
						style = "endMultipleEvent";
					} else {
						style = "endEvent";
					}
				} else if (bpmnElement instanceof IntermediateThrowEvent) {
					IntermediateThrowEvent event = (IntermediateThrowEvent) bpmnElement;
					List<XMLElement> eventDefs = event.getEventDefinitionList();
					if (eventDefs.size() > 1) {
						style = "intermediateMultipleThrowEvent";
					} else {
						style = "intermediateEvent";
					}
				}
			}
		} else if (bpmnElement instanceof ConversationNode) {
			if (bpmnElement instanceof Conversation) {
				style = "conversation";
			} else if (bpmnElement instanceof SubConversation) {
				style = "subConversation";
			} else if (bpmnElement instanceof CallConversation) {
				XMLElement collaboration = bpmnElementMap.get(((CallConversation) bpmnElement).getCalledCollaboratioinRef());
				if (collaboration instanceof GlobalConversation) {
					style = "callConversation";
				} else if (collaboration == null || collaboration instanceof Collaboration) {
					style = "callCollaboration";
				}
			}
		} else if (bpmnElement instanceof ChoreographyActivity) {
			if (bpmnElement instanceof ChoreographyTask) {
				style = "choreography";
			} else if (bpmnElement instanceof SubChoreography) {
				style = "subChoreography";
			} else if (bpmnElement instanceof CallChoreography) {
				CallChoreography callC = (CallChoreography) bpmnElement;
				XMLElement choreography = bpmnElementMap.get(callC.getCalledChoreographyRef());
				if (choreography == null && callC.getId().endsWith("_CT") || choreography instanceof GlobalChoreographyTask) {
					style = "callChoreographyTask";
				} else if (choreography == null || choreography instanceof Choreography) {
					style = "callChoreography";
				}
			}
		} else if (bpmnElement instanceof Participant) {
			String bandKind = shape.getParticipantBandKind();
			Bounds bounds = shape.getBounds();
			XMLElement pShape = bpmnElementMap.get(shape.getChoreographyActivityShape());
			if (bandKind.length() == 0) {
				String collapsed = "";
				if (shape.isHorizontal()) {
					if (!shape.isExpanded()) {
						collapsed = ";horizontal=1";
					}
					style = "pool" + collapsed;
				} else {
					if (!shape.isExpanded()) {
						collapsed = ";horizontal=0";
					}
					style = "verticalPool" + collapsed;
				}
			} else if (pShape != null && bandKind.length() != 0) {
				Object act = graph.getModel().getCell(((BPMNShape) pShape).getBpmnElement());
				mxGeometry pgeo = graph.getModel().getGeometry(parent);
				mxGeometry ageo = graph.getModel().getGeometry(act);
				ageo.setHeight(ageo.getHeight() - bounds.getHeight());
				if (bandKind.equals("middle_initiating") || bandKind.equals("middle_non_initiating")) {
					if (bounds.getY() > ageo.getY() + pgeo.getY() + 1) {
						style = "participantAdditionalBottom";
					} else {
						ageo.setY(ageo.getY() + bounds.getHeight());
						style = "participantAdditionalTop";
					}
				} else if (bandKind.equals("top_initiating") || bandKind.equals("top_non_initiating")) {
					ageo.setY(ageo.getY() + bounds.getHeight());
					style = "participantTop";
				} else if (bandKind.equals("bottom_initiating") || bandKind.equals("bottom_non_initiating")) {
					style = "participantBottom";
				}
				graph.getModel().setGeometry(act, ageo);
				if (graph.getModel().isCallChoreographyActivity(act)) {
					style += ";call=1;strokeWidth=3";
				}
			}
		} else if (bpmnElement instanceof TextAnnotation) {
			String format = ((TextAnnotation) bpmnElement).getTextFormat();
			if ("image/png".equals(format)) {
				String image = ((TextAnnotation) bpmnElement).getText();
				XMLElement nameEl = ((TextAnnotation) bpmnElement).get("yaoqiang:name");
				if (nameEl != null) {
					image = nameEl.toValue();
				}
				style = "image;image=" + image;
			} else {
				style = "annotation";
			}
		} else if (bpmnElement instanceof Message) {
			style = "initiatingMessage";
			XMLExtensionElement styleElement = ((BaseElement) bpmnElement).getExtensionElements().getChildElement("yaoqiang:style");
			if (styleElement != null) {
				if ("0".equals(styleElement.getAttribute("init").toValue())) {
					style = "nonInitiatingMessage";
				}
			}
		} else if (bpmnElement instanceof Group) {
			style = "group";
		} else if (bpmnElement instanceof DataStoreReference) {
			style = "dataStore";
		} else if (bpmnElement instanceof DataObjectReference || bpmnElement instanceof DataInput || bpmnElement instanceof DataOutput) {
			style = "dataObject";
		}
		XMLExtensionElement styleElement = ((BaseElement) bpmnElement).getExtensionElements().getChildElement("yaoqiang:style");
		if (styleElement != null) {
			for (XMLElement el : styleElement.toElements()) {
				style += ";" + ((XMLAttribute) el).toName() + "=" + ((XMLAttribute) el).toValue();
			}
		}
		return style;
	}

	public static String generateEdgeStyle(BPMNGraphModel model, Map<String, XMLElement> bpmnElementMap, XMLComplexElement bpmnElement, mxCell source,
			mxCell target) {
		String style = "";
		if (bpmnElement instanceof SequenceFlow) {
			style = Constants.EDGE_TYPE_SEQUENCE_FLOW;
		} else if (bpmnElement instanceof MessageFlow) {
			if (model.isChoreographyParticipant(source)) {
				style = "messageFlow;startArrow=none";
			} else if (model.isChoreographyParticipant(target)) {
				style = "messageFlow;endArrow=none";
			} else {
				Object srcPool = model.getParentPool(source);
				Object tgtPool = model.getParentPool(target);
				if (model.isPool(source) || model.isPool(target)) {
					if (model.getStyle(target).startsWith("vertical") || model.getStyle(target).startsWith("vertical")) {
						style = "messageFlow;elbow=vertical";
					} else {
						style = Constants.EDGE_TYPE_MESSAGE_FLOW;
					}
				} else {
					if (srcPool != null && model.getStyle(srcPool).startsWith("vertical")
							|| tgtPool != null && model.getStyle(tgtPool).startsWith("vertical")) {
						style = Constants.EDGE_TYPE_MESSAGE_FLOW;
					} else {
						style = "messageFlow;elbow=vertical";
					}
				}
			}
		} else if (bpmnElement instanceof DataAssociation) {
			style = Constants.EDGE_TYPE_DATA_ASSOCIATION;
		} else if (bpmnElement instanceof Association) {
			if (bpmnElementMap.get(bpmnElement.get("sourceRef").toValue()) instanceof BoundaryEvent) {
				style = Constants.EDGE_TYPE_COMPENSATION_ASSOCIATION;
			} else {
				style = Constants.EDGE_TYPE_ASSOCIATION;
			}
		} else if (bpmnElement instanceof ConversationLink) {
			style = Constants.EDGE_TYPE_CONVERSATION_LINK;
		}

		XMLExtensionElement styleElement = ((BaseElement) bpmnElement).getExtensionElements().getChildElement("yaoqiang:style");
		if (styleElement != null) {
			for (XMLElement el : styleElement.toElements()) {
				style += ";" + ((XMLAttribute) el).toName() + "=" + ((XMLAttribute) el).toValue();
			}
		}

		return style;
	}

	public static mxCell getEdgeTerminal(mxGraphModel model, XMLComplexElement bpmnElement, boolean isSource) {
		if (bpmnElement.get("sourceRef") == null || bpmnElement.get("targetRef") == null) {
			return null;
		}
		String sourceId = bpmnElement.get("sourceRef").toValue();
		String targetId = bpmnElement.get("targetRef").toValue();
		if (bpmnElement instanceof DataInputAssociation) {
			sourceId = ((DataInputAssociation) bpmnElement).getSourceRef();
			FlowElement target = (FlowElement) bpmnElement.getParent().getParent();
			targetId = target.getId();
		} else if (bpmnElement instanceof DataOutputAssociation) {
			FlowElement source = (FlowElement) bpmnElement.getParent().getParent();
			sourceId = source.getId();
			targetId = ((DataOutputAssociation) bpmnElement).getTargetRef();
		}
		if (sourceId.equals("_1") || sourceId.equals("_0")) {
			sourceId = "_" + sourceId;
			bpmnElement.set("sourceRef", sourceId);
		}
		if (targetId.equals("_1") || targetId.equals("_0")) {
			targetId = "_" + targetId;
			bpmnElement.set("targetRef", targetId);
		}
		if (isSource) {
			return (mxCell) model.getCell(sourceId);
		} else {
			return (mxCell) model.getCell(targetId);
		}
	}

	public static Object insertChoreography(mxCodec codec, mxGraphModel model, String loopType, String id, mxCell parent, Object value, mxGeometry geometry,
			String style) {
		parent.setValue(null);

		mxCell cell = new mxCell(value, geometry, style);
		cell.setId(id);
		cell.setVertex(true);
		cell.setParent(parent);
		codec.insertIntoGraph(cell);
		model.getCells().put(cell.getId(), cell);
		return cell;
	}

	public static List<mxPoint> convertTomxPointList(List<Point> points, mxGeometry geo) {
		List<mxPoint> mxPointList = new ArrayList<mxPoint>();
		if (points == null) {
			return mxPointList;
		} else {
			if (!points.isEmpty()) {
				for (int i = 0; i < points.size(); i++) {
					Point p = points.get(i);
					mxPointList.add(new mxPoint(p.getX() - geo.getX(), p.getY() - geo.getY()));
				}
			}
		}
		return mxPointList;
	}

	public static void setBounds(BPMNGraph graph, mxCell cell, Element bounds) {
		BPMNGraphModel model = graph.getModel();
		mxCell pCell = (mxCell) model.getParent(cell);
		mxGeometry pgeo = new mxGeometry();
		while (pCell != null && pCell.getGeometry() != null) {
			pgeo.setX(pgeo.getX() + pCell.getGeometry().getX());
			pgeo.setY(pgeo.getY() + pCell.getGeometry().getY());
			pCell = (mxCell) model.getParent(pCell);
		}

		mxGeometry geo = (mxGeometry) model.getGeometry(cell).clone();
		if (model.isBoundaryEvent(cell)) {
			mxGeometry cellgeo = model.getGeometry(cell);
			mxGeometry parentgeo = model.getGeometry(model.getParent(cell));
			if (parentgeo != null) {
				mxPoint offset = cellgeo.getOffset();
				if (cellgeo.getX() == 0) {
					geo.setX(pgeo.getX() + offset.getX());
				} else if (cellgeo.getX() == 1) {
					geo.setX(pgeo.getX() + parentgeo.getWidth() + offset.getX());
				}
				if (cellgeo.getY() == 0) {
					geo.setY(pgeo.getY() + offset.getY());
				} else if (cellgeo.getY() == 1) {
					geo.setY(pgeo.getY() + parentgeo.getHeight() + offset.getY());
				}
			}
		} else if (model.isAttachedMessage(cell)) {
			mxPoint translate = graph.getView().getTranslate();
			mxCellState state = graph.getView().getState(cell);
			Rectangle rect = state.getRectangle();
			geo.setX(rect.getX() - translate.getX());
			geo.setY(rect.getY() - translate.getY());
		} else {
			geo.setX(geo.getX() + pgeo.getX());
			geo.setY(geo.getY() + pgeo.getY());
		}

		bounds.setAttribute("x", Double.toString(geo.getX()));
		bounds.setAttribute("y", Double.toString(geo.getY()));
		bounds.setAttribute("height", Double.toString(geo.getHeight()));
		bounds.setAttribute("width", Double.toString(geo.getWidth()));
	}

	public static void setLabelBounds(BPMNGraph graph, mxCell cell, Element bounds) {
		GraphModel model = graph.getModel();
		mxRectangle labelBounds = new mxRectangle();
		mxPoint translate = graph.getView().getTranslate();
		mxCellState state = graph.getView().getState(cell);
		if (state != null && state.getLabelBounds() != null) {
			labelBounds = mxUtils.getLabelPaintBounds(state.getLabel(), state.getStyle(), graph.isHtmlLabel(cell), state.getAbsoluteOffset(),
					(!model.isEdge(cell)) ? state : null, 1);
		}
		bounds.setAttribute("x", Double.toString(labelBounds.getX() == 0 ? 0 : Math.round((labelBounds.getX() - translate.getX()) * 100.0) / 100.0));
		bounds.setAttribute("y", Double.toString(labelBounds.getY() == 0 ? 0 : Math.round((labelBounds.getY() - translate.getY()) * 100.0) / 100.0));
		bounds.setAttribute("height", Double.toString(Math.round(labelBounds.getHeight() * 100.0) / 100.0));
		bounds.setAttribute("width", Double.toString(Math.round(labelBounds.getWidth() * 100.0) / 100.0));
	}

	public static Element generateEdgeElement(BPMNGraph graph, mxCell cell, Element plane, String bpmndiPrefix, String dcPrefix, String diPrefix) {
		Element el = plane.getOwnerDocument().createElement(bpmndiPrefix + "BPMNEdge");
		el.setAttribute("id", "Yaoqiang-" + cell.getId());
		el.setAttribute("bpmnElement", cell.getId());
		mxCell vSource = (mxCell) graph.getView().getVisibleTerminal(cell, true);
		mxCell vTarget = (mxCell) graph.getView().getVisibleTerminal(cell, false);
		if (vSource != cell.getSource() && vSource != null) {
			el.setAttribute("sourceElement", vSource.getId());
		}
		if (vTarget != cell.getTarget() && vTarget != null) {
			el.setAttribute("targetElement", vTarget.getId());
		}

		BPMNCodecUtils.generateWaypoints(diPrefix, el, graph, cell);

		Element label = plane.getOwnerDocument().createElement(bpmndiPrefix + "BPMNLabel");
		Element labelBounds = plane.getOwnerDocument().createElement(dcPrefix + "Bounds");
		setLabelBounds(graph, cell, labelBounds);
		label.appendChild(labelBounds);
		el.appendChild(label);

		return el;
	}

	public static void generateWaypoints(String prefix, Element edge, Graph graph, mxCell cell) {
		mxGeometry geo = graph.getModel().getGeometry(cell);
		mxCell pCell = (mxCell) graph.getModel().getParent(cell);
		mxGeometry pgeo = new mxGeometry();
		while (pCell != null && pCell.getGeometry() != null) {
			pgeo.setX(pgeo.getX() + pCell.getGeometry().getX());
			pgeo.setY(pgeo.getY() + pCell.getGeometry().getY());
			pCell = (mxCell) graph.getModel().getParent(pCell);
		}

		mxCellState state = graph.getView().getState(cell);
		List<mxPoint> abps = null;
		List<mxPoint> points = new ArrayList<mxPoint>();
		if (state == null) {
			Object srcCell = graph.getModel().getTerminal(cell, true);
			mxGeometry srcGeo = graph.getModel().getGeometry(srcCell);
			mxPoint src = new mxPoint(srcGeo.getCenterX() + pgeo.getX(), srcGeo.getCenterY() + pgeo.getY());
			points.add(src);
		} else {
			abps = state.getAbsolutePoints();
			if (abps != null && !abps.isEmpty()) {
				mxPoint src = (mxPoint) abps.get(0).clone();
				src.setX(src.getX() - graph.getView().getTranslate().getX());
				src.setY(src.getY() - graph.getView().getTranslate().getY());
				points.add(src);
			}
		}

		if (geo.getPoints() != null) {
			mxPoint cp = null;
			for (mxPoint p : geo.getPoints()) {
				cp = new mxPoint(p.getX() + pgeo.getX(), p.getY() + pgeo.getY());
				points.add(cp);
			}
		}

		if (state == null) {
			Object tgtCell = graph.getModel().getTerminal(cell, false);
			mxGeometry tgtGeo = graph.getModel().getGeometry(tgtCell);
			mxPoint tgt = new mxPoint(tgtGeo.getCenterX() + pgeo.getX(), tgtGeo.getCenterY() + pgeo.getY());
			points.add(tgt);
		} else {
			mxPoint tgt = (mxPoint) abps.get(abps.size() - 1).clone();
			tgt.setX(tgt.getX() - graph.getView().getTranslate().getX());
			tgt.setY(tgt.getY() - graph.getView().getTranslate().getY());
			points.add(tgt);
		}
		Element waypoint = null;
		for (mxPoint p : points) {
			waypoint = edge.getOwnerDocument().createElement(prefix + "waypoint");
			generateWaypoint(edge, waypoint, p);
		}
	}

	public static void generateWaypoint(Element edge, Element waypoint, mxPoint point) {
		waypoint.setAttribute("x", Double.toString(point.getX()));
		waypoint.setAttribute("y", Double.toString(point.getY()));
		edge.appendChild(waypoint);
	}

	public static void moveDiagram(BPMNDiagram diagram, Point offset) {
		List<XMLElement> shapes = diagram.getBPMNPlane().getBPMNShapes();
		for (XMLElement s : shapes) {
			BPMNShape shape = (BPMNShape) s;
			moveShape(shape, offset);
		}

		List<XMLElement> edges = diagram.getBPMNPlane().getBPMNEdges();
		for (XMLElement e : edges) {
			BPMNEdge edge = (BPMNEdge) e;
			moveEdge(edge, offset);
		}
	}

	public static void moveShape(BPMNShape shape, Point offset) {
		Bounds bounds = shape.getBounds();
		bounds.setX(bounds.getX() + offset.getX());
		bounds.setY(bounds.getY() + offset.getY());

		bounds = shape.getLabelBounds();
		bounds.setX(bounds.getX() + offset.getX());
		bounds.setY(bounds.getY() + offset.getY());
	}

	public static void moveEdge(BPMNEdge edge, Point offset) {
		Bounds bounds = edge.getLabelBounds();
		bounds.setX(bounds.getX() + offset.getX());
		bounds.setY(bounds.getY() + offset.getY());

		List<XMLElement> waypoints = ((XMLCollectionElement) edge.get("Waypoints")).getXMLElements();
		for (XMLElement wp : waypoints) {
			Waypoint waypoint = (Waypoint) wp;
			waypoint.setX(waypoint.getX() + offset.getX());
			waypoint.setY(waypoint.getY() + offset.getY());
		}
	}

	public static void mergeModel(BPMNGraph graph, Definitions fragment, Map<String, XMLElement> fragElementMap, Object target) {
		Definitions bpmnModel = graph.getBpmnModel();
		Map<String, XMLElement> bpmnElementMap = graph.getBpmnElementMap();
		BPMNDiagram diagram = fragment.getFirstBPMNDiagram();
		if (!fragElementMap.isEmpty()) {
			int num = 1;
			boolean ok = false;
			while (!ok) {
				boolean has = false;
				for (String id : fragElementMap.keySet()) {
					String newId = "F" + num + id;
					if (bpmnElementMap.containsKey(newId)) {
						has = true;
						break;
					}
				}
				if (has) {
					num++;
				} else {
					ok = true;
				}
			}
			String prefix = "F" + num;

			for (XMLElement el : fragElementMap.values()) {
				XMLComplexElement bpmnEl = (XMLComplexElement) el;
				String id = bpmnEl.get("id").toValue();
				XMLComplexElement shapeEl = diagram.getShapeByBpmnElement(id);
				if (shapeEl != null) {
					shapeEl.set("bpmnElement", prefix + id);
				}
				if (shapeEl instanceof BPMNEdge) {
					shapeEl.set("sourceElement", prefix + shapeEl.get("sourceElement").toValue());
					shapeEl.set("targetElement", prefix + shapeEl.get("targetElement").toValue());
					if (bpmnEl instanceof SequenceFlow) {
						SequenceFlow sequenceFlow = (SequenceFlow) bpmnEl;
						sequenceFlow.setSourceRef(prefix + sequenceFlow.getSourceRef());
						sequenceFlow.setTargetRef(prefix + sequenceFlow.getTargetRef());
					} else if (bpmnEl instanceof Association) {
						Association association = (Association) bpmnEl;
						association.setSourceRef(prefix + association.getSourceRef());
						association.setTargetRef(prefix + association.getTargetRef());
					} else if (bpmnEl instanceof DataAssociation) {
						DataAssociation association = (DataAssociation) bpmnEl;
						association.addSourceRef(prefix + association.getSourceRef());
						association.setTargetRef(prefix + association.getTargetRef());
						association.removeSourceRef(association.getSourceRef());
					} else {
						// TODO:
					}
				} else {
					if (bpmnEl instanceof FlowNode) {
						FlowNode flowNode = (FlowNode) bpmnEl;
						for (XMLElement incoming : flowNode.getIncomings().getXMLElements()) {
							flowNode.getIncomings().remove(incoming.toValue());
							incoming.setValue(prefix + incoming.toValue());
							flowNode.getIncomings().add(incoming);
						}
						for (XMLElement outgoing : flowNode.getOutgoings().getXMLElements()) {
							flowNode.getOutgoings().remove(outgoing.toValue());
							outgoing.setValue(prefix + outgoing.toValue());
							flowNode.getOutgoings().add(outgoing);
						}
						if (flowNode instanceof Activity || flowNode instanceof ExclusiveGateway || flowNode instanceof InclusiveGateway
								|| flowNode instanceof ComplexGateway) {
							if (flowNode.get("default").toValue().length() != 0) {
								flowNode.set("default", prefix + flowNode.get("default").toValue());
							}
						} else if (flowNode instanceof ThrowEvent) {
							for (XMLElement ed : ((ThrowEvent) flowNode).getEventDefinitionList()) {
								if (ed instanceof CompensateEventDefinition) {
									CompensateEventDefinition ced = (CompensateEventDefinition) ed;
									if (ced.getActivityRef().length() != 0) {
										ced.setActivityRef(prefix + ced.getActivityRef());
									}
								}
							}
						} else if (flowNode instanceof BoundaryEvent) {
							BoundaryEvent event = (BoundaryEvent) flowNode;
							event.setAttachedToRef(prefix + event.getAttachedToRef());
						}
					} else if (bpmnEl instanceof DataInput) {
						DataInput dataInput = (DataInput) bpmnEl;
						XMLElement parent = dataInput.getParent().getParent();
						if (parent instanceof InputOutputSpecification) {
							InputOutputSpecification ioSpec = (InputOutputSpecification) parent;
							ioSpec.removeDataInputRef(dataInput.getId());
							ioSpec.addDataInputRef(prefix + dataInput.getId());
						} else if (parent instanceof ThrowEvent) {
							ThrowEvent event = (ThrowEvent) parent;
							event.removeDataInputRef(dataInput.getId());
							event.addDataInputRef(prefix + dataInput.getId());
						}
					} else if (bpmnEl instanceof DataOutput) {
						DataOutput dataOutput = (DataOutput) bpmnEl;
						XMLElement parent = dataOutput.getParent().getParent();
						if (parent instanceof InputOutputSpecification) {
							InputOutputSpecification ioSpec = (InputOutputSpecification) parent;
							ioSpec.removeDataOutputRef(dataOutput.getId());
							ioSpec.addDataOutputRef(prefix + dataOutput.getId());
						} else if (parent instanceof CatchEvent) {
							CatchEvent event = (CatchEvent) parent;
							event.removeDataOutputRef(dataOutput.getId());
							event.addDataOutputRef(prefix + dataOutput.getId());
						}
					} else if (bpmnEl instanceof DataObjectReference) {
						DataObjectReference dataObjectReference = (DataObjectReference) bpmnEl;
						dataObjectReference.setDataObjectRef(prefix + dataObjectReference.getDataObjectRef());
					} else if (bpmnEl instanceof DataAssociation) {
						DataAssociation association = (DataAssociation) bpmnEl;
						association.addSourceRef(prefix + association.getSourceRef());
						association.setTargetRef(prefix + association.getTargetRef());
						association.removeSourceRef(association.getSourceRef());
					}
				}
				bpmnEl.set("id", prefix + id);
				if (bpmnEl.getParent() instanceof XMLCollectionElement) {
					((XMLCollectionElement) bpmnEl.getParent()).remove(id);
					((XMLCollectionElement) bpmnEl.getParent()).add(bpmnEl);
				}
				bpmnElementMap.put(prefix + id, bpmnEl);
			}

			// TODO:
			BPMNProcess fragProcess = BPMNModelUtils.getDefaultProcess(fragment);
			if (fragProcess != null) {
				GraphModel model = graph.getModel();
				FlowElementsContainer container = null;
				if (target == null) {
					if (model.getParent(graph.getCurrentRoot()) == model.getRoot()) {
						container = bpmnModel.getProcess(((mxCell) graph.getCurrentRoot()).getId());
					} else if (model.getValue(graph.getCurrentRoot()) instanceof FlowElementsContainer) {
						container = (FlowElementsContainer) model.getValue(graph.getCurrentRoot());
					}
					if (container == null) {
						container = BPMNModelUtils.getDefaultProcess(bpmnModel);
					}
				} else {
					if (model.getValue(target) instanceof FlowElementsContainer) {
						container = (FlowElementsContainer) model.getValue(target);
					} else if (model.getValue(target) instanceof Participant) {
						Participant participant = (Participant) model.getValue(target);
						container = bpmnModel.getProcess(participant.getProcessRef());
						if (container == null) {
							participant.setProcessRef(fragProcess.getId());
						}
					} else if (model.getValue(target) instanceof Lane) {
						container = BPMNModelUtils.getParentFlowElementsContainer((XMLElement) model.getValue(target));
						for (FlowNode flowNode : fragProcess.getFlowNodes()) {
							((Lane) model.getValue(target)).addFlowNodeRef(flowNode.getId());
						}
					} else if (graph.isPlane(target)) {
						container = bpmnModel.getProcess(((mxCell) target).getId());
					}
				}

				if (container == null) {
					bpmnModel.addRootElement(fragProcess);
				} else {
					if (container instanceof BPMNProcess) {
						((BPMNProcess) container).getIoSpecification().addDataInputs(fragProcess.getDataInputs());
						((BPMNProcess) container).getIoSpecification().addDataOutputs(fragProcess.getDataOutputs());
					}
					container.addFlowElements(fragProcess.getFlowElements());
					container.addArtifacts(fragProcess.getArtifacts());
				}
			}

		}
	}

}
