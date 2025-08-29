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
package org.yaoqiang.bpmn.graph.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import javax.swing.JOptionPane;

import org.yaoqiang.graph.model.GraphModel;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.graph.util.Resources;
import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.bpmn.BPMNModelConstants;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.artifacts.Artifact;
import org.yaoqiang.model.bpmn.elements.artifacts.Artifacts;
import org.yaoqiang.model.bpmn.elements.artifacts.Association;
import org.yaoqiang.model.bpmn.elements.artifacts.Category;
import org.yaoqiang.model.bpmn.elements.artifacts.CategoryValue;
import org.yaoqiang.model.bpmn.elements.artifacts.Group;
import org.yaoqiang.model.bpmn.elements.artifacts.TextAnnotation;
import org.yaoqiang.model.bpmn.elements.choreography.Choreography;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.ChoreographyActivity;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.ChoreographyTask;
import org.yaoqiang.model.bpmn.elements.collaboration.Collaboration;
import org.yaoqiang.model.bpmn.elements.collaboration.MessageFlow;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.ConversationLink;
import org.yaoqiang.model.bpmn.elements.collaboration.conversations.ConversationNode;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElement;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElementsContainer;
import org.yaoqiang.model.bpmn.elements.core.common.FlowNode;
import org.yaoqiang.model.bpmn.elements.core.common.Message;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElements;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.events.BoundaryEvent;
import org.yaoqiang.model.bpmn.elements.events.CatchEvent;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.events.EventDefinition;
import org.yaoqiang.model.bpmn.elements.events.LinkEventDefinition;
import org.yaoqiang.model.bpmn.elements.events.ThrowEvent;
import org.yaoqiang.model.bpmn.elements.gateways.ExclusiveGateway;
import org.yaoqiang.model.bpmn.elements.gateways.Gateway;
import org.yaoqiang.model.bpmn.elements.gateways.ParallelGateway;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.GlobalTask;
import org.yaoqiang.model.bpmn.elements.process.Lane;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.bpmn.elements.process.data.DataAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataInput;
import org.yaoqiang.model.bpmn.elements.process.data.DataInputAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataObject;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutput;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutputAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataStore;
import org.yaoqiang.model.bpmn.elements.process.data.DataStoreReference;
import org.yaoqiang.model.bpmn.elements.process.data.InputOutputSpecification;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.model.mxICell;

public class BPMNGraphModel extends GraphModel {

	private static final long serialVersionUID = 680578554227955290L;

	static {
		Resources.set("org.yaoqiang.graph.resources.graph");
	}

	protected Definitions bpmnModel;

	public BPMNGraphModel() {
		this("6.2");
	}

	public BPMNGraphModel(String version) {
		super();
		setBpmnModel(new Definitions(), version);
		setPageFormat(Constants.PAGE_FORMAT);
	}

	public BPMNGraphModel(Definitions bpmnModel) {
		super();
		if (bpmnModel == null) {
			setBpmnModel(new Definitions(), "6.2");
		} else {
			setBpmnModel(bpmnModel);
		}
		setPageFormat(Constants.PAGE_FORMAT);
	}

	public Definitions getBpmnModel() {
		return bpmnModel;
	}

	public void setBpmnModel(Definitions bpmnModel) {
		this.bpmnModel = bpmnModel;
	}

	public void setBpmnModel(Definitions bpmnModel, String version) {
		this.bpmnModel = bpmnModel;
		bpmnModel.setExporter(Resources.getString("bpmnEditor.App.title"));
		bpmnModel.setExporterVersion(version);
		bpmnModel.setId("_" + System.currentTimeMillis());
		bpmnModel.setTargetNamespace(BPMNModelConstants.BPMN_TARGET_MODEL_NS + getBpmnModel().getId());
	}

	public List<Object> getAllEdgesInOrder(Object root) {
		List<Object> edges = new ArrayList<Object>();
		Collection<Object> cells = getCells().values();
		for (Object cell : cells) {
			if (isEdge(cell) && isAncestor(root, cell)) {
				edges.add(cell);
			}
		}
		return edges;
	}

	public List<Object> getChildLanesInOrder(Object parent) {
		List<Object> lanes = getChildLanes(parent);

		Collections.sort(lanes, new Comparator<Object>() {
			public int compare(Object o1, Object o2) {
				mxGeometry geo1 = ((mxCell) o1).getGeometry();
				mxGeometry geo2 = ((mxCell) o2).getGeometry();
				return (int) ((geo1.getX() - geo2.getX()) + (geo1.getY() - geo2.getY()));
			}
		});

		return lanes;
	}

	public List<Object> getChildLanes(Object parent) {
		List<Object> lanes = new ArrayList<Object>();
		for (Object child : mxGraphModel.getChildVertices(this, parent)) {
			if (isLane(child)) {
				lanes.add(child);
			}
		}

		return lanes;
	}

	public Object getParentPool(Object cell) {
		Object parent = null;
		if (cell != null) {
			if (isPool(cell)) {
				return cell;
			}
			if (getParent(cell) != getRoot()) {
				parent = getParent(cell);
				while (parent != null && !isPool(parent)) {
					parent = getParent(cell);
					cell = parent;
				}
			}
		}

		return parent;
	}

	public boolean hasSameParentPool(Object source, Object target) {
		Object srcPool = getParentPool(source);
		Object tgtPool = getParentPool(target);
		if (srcPool == null && source != null && ((mxICell) source).getId() == null) {
			srcPool = tgtPool;
		}
		if (tgtPool == null && target != null && ((mxICell) target).getId() == null) {
			tgtPool = srcPool;
		}
		return srcPool == tgtPool;
	}

	public String getLinkEventName(Object cell) {
		if (isLinkEvent(cell)) {
			LinkEventDefinition ed = (LinkEventDefinition) ((Event) getValue(cell)).getEventDefinition();
			return ed.getName();
		}
		return "";
	}

	public boolean canHasDefaultSequenceFlow(Object cell) {
		if (isActivity(cell) || isGateway(cell) && !isEventGateway(cell) && !isParallelGateway(cell)) {
			return true;
		}
		return false;
	}

	public boolean hasConditionalSequenceFlow(Object cell) {
		if (!isGateway(cell) && canHasDefaultSequenceFlow(cell)) {
			for (Object edge : getOutgoingEdges(this, cell)) {
				if (isConditionalSequenceFlow(edge)) {
					return true;
				}
			}
		}
		return false;
	}

	public boolean hasDefaultSequenceFlow(Object cell) {
		if (canHasDefaultSequenceFlow(cell)) {
			for (Object edge : getOutgoingEdges(this, cell)) {
				if (isDefaultSequenceFlow(edge)) {
					return true;
				}
			}
		}
		return false;
	}

	public Map<String, Participant> getAllParticipants() {
		Map<String, Participant> participants = new HashMap<String, Participant>();
		Choreography choreography = BPMNModelUtils.getChoreography(bpmnModel);
		if (choreography != null) {
			for (XMLElement p : choreography.getParticipantList()) {
				Participant participant = (Participant) p;
				participants.put(participant.getName(), participant);
			}
		}
		return participants;
	}

	public Map<String, mxCell> getAllChoreographyParticipants() {
		Map<String, mxCell> participants = new HashMap<String, mxCell>();
		for (Object cell : getCells().values()) {
			if (isChoreographyParticipant(cell)) {
				participants.put(((mxCell) cell).getId(), (mxCell) cell);
			}
		}
		return participants;
	}

	public boolean hasParticipantRef(mxCell owner, String participantId) {
		Map<String, mxCell> participantCells = getAllChoreographyParticipants();
		for (Entry<String, mxCell> part : participantCells.entrySet()) {
			if (part.getKey().endsWith(participantId) && part.getValue() != owner) {
				return true;
			}
		}
		return false;
	}

	public String getCustomArtifact(Object cell) {
		if (isCustomArtifact(cell)) {
			return ((TextAnnotation) getValue(cell)).getText();
		}
		return null;
	}

	public Object[] getTopmostCells(Set<Object> cells) {
		for (Object cell : new HashSet<Object>(cells)) {
			if (isChoreographyTask(cell) || isChoreographySubprocess(cell) || isChoreographyParticipant(cell)) {
				cells.add(getParent(cell));
				cells.remove(cell);
			}
		}

		List<Object> result = new ArrayList<Object>(cells.size());

		for (Object cell : cells) {
			boolean topmost = true;
			Object parent = getParent(cell);

			while (parent != null) {
				if (cells.contains(parent)) {
					topmost = false;
					break;
				}
				parent = getParent(parent);
			}

			if (topmost) {
				result.add(cell);
			}

		}

		return result.toArray();
	}

	public Object getCell(String id) {
		Object result = super.getCell(id);
		if (result == null && cells != null && id != null) {
			for (String cellId : cells.keySet()) {
				if (cellId.endsWith("_part_" + id) || cellId.startsWith(id + "_CT") || cellId.startsWith(id + "_SC")) {
					return cells.get(cellId);
				}
			}
		}
		return result;
	}

	protected Object parentForCellChanged(Object cell, Object parent, int index) {
		mxICell child = (mxICell) cell;
		mxICell previous = (mxICell) getParent(cell);

		boolean changed = false;
		if (parent != null) {
			if (parent != previous || previous.getIndex(child) != index) {
				if (index > ((mxICell) parent).getChildCount()) {
					index = 0;
				}
				((mxICell) parent).insert(child, index);
				changed = true;
			}
		} else if (previous != null) {
			int oldIndex = previous.getIndex(child);
			previous.remove(oldIndex);
		}

		// Checks if the previous parent was already in the
		// model and avoids calling cellAdded if it was.
		if (!contains(previous) && (previous == null || previous.getParent() != null) && parent != null) {
			cellAdded(cell);
			if (isVertex(cell)) {
				addNodeElements(child, parent);
			}
		} else if (parent == null) {
			cellRemoved(cell);
			Object value = getValue(cell);
			if (value instanceof BaseElement) {
				XMLElement parentElement = ((BaseElement) value).getParent();
				if (parentElement instanceof XMLCollectionElement) {
					((XMLCollectionElement) parentElement).remove(child.getId());
				}
				if (value instanceof Participant) {
					if (isChoreographyParticipant(cell)) {
						Choreography choreography = BPMNModelUtils.getChoreography(bpmnModel);
						if (choreography != null) {
							int idx = child.getId().indexOf("_part_");
							String partId = child.getId().substring(idx + 6);
							String actId = child.getId().substring(0, idx);
							if (getValue(getCell(actId)) != null) {
								((ChoreographyActivity) getValue(getCell(actId))).removeParticipantRef(partId);
							}
							if (!hasParticipantRef((mxCell) child, partId)) {
								choreography.removeParticipant(partId);
							}
						}
					}
					BPMNProcess process = bpmnModel.getProcess(((Participant) value).getProcessRef());
					if (process != null) {
						((XMLCollectionElement) process.getParent()).remove(process.getId());
					}
				} else if (value instanceof FlowNode) {
					Object parentValue = getValue(previous);
					if (parentValue instanceof Lane) {
						((Lane) parentValue).removeFlowNodeRef(child.getId());
					}
					Set<BoundaryEvent> boundaryEvents = ((FlowElements) parentElement).getBoundaryEventMap().get(((BaseElement) value).getId());
					if (boundaryEvents != null) {
						for (BoundaryEvent boundaryEvent : boundaryEvents) {
							((XMLCollectionElement) parentElement).remove(boundaryEvent.getId());
						}
					}
				} else if (value instanceof Lane) {
					BPMNProcess process = BPMNModelUtils.getParentProcess((XMLElement) value);
					for (String id : BPMNModelUtils.getFlowNodeRefs((Lane) value)) {
						process.removeFlowElement(id);
					}
					for (String id : GraphUtils.getAllDataRefsInLane(this, cell)) {
						process.removeFlowElement(id);
					}
				} else if (value instanceof DataInput || value instanceof DataOutput) {
					FlowElementsContainer container = getFlowElementsContainer(child, previous);
					InputOutputSpecification ioSpec = getIoSpecification(container);
					if (value instanceof DataInput) {
						ioSpec.removeDataInputRef(((DataInput) value).getId());
					} else {
						ioSpec.removeDataOutputRef(((DataOutput) value).getId());
					}
				}
				BPMNModelUtils.removeEmptyProcess(bpmnModel, (XMLElement) value);
			} else if (child.getStyle() != null && (child.getStyle().startsWith("choreography") || child.getStyle().startsWith("subChoreography"))) {
				for (Object c : GraphModel.getChildVertices(this, child)) {
					remove(c);
				}
				BPMNModelUtils.getChoreography(bpmnModel).removeUnusedMessageFlows();
			}
		} else if (changed && (getValue(cell) instanceof XMLElement) && !isEdge(cell) && !isMessage(cell)) {
			Object value = getValue(cell);
			XMLElement parentElement = ((BaseElement) value).getParent();
			Set<BoundaryEvent> boundaryEvents = null;
			if (parentElement instanceof XMLCollectionElement) {
				if (getValue(previous) instanceof Lane) {
					if (value instanceof FlowNode) {
						((Lane) getValue(previous)).removeFlowNodeRef(child.getId());
					}
				}
				if (parentElement instanceof FlowElements) {
					boundaryEvents = ((FlowElements) parentElement).getBoundaryEventMap().get(((BaseElement) value).getId());
				}
				((XMLCollectionElement) parentElement).remove(child.getId());
				if (value instanceof DataInput) {
					((InputOutputSpecification) parentElement.getParent()).removeDataInputRef(child.getId());
				} else if (value instanceof DataOutput) {
					((InputOutputSpecification) parentElement.getParent()).removeDataOutputRef(child.getId());
				}
				if (boundaryEvents != null) {
					for (BoundaryEvent boundaryEvent : boundaryEvents) {
						((XMLCollectionElement) parentElement).remove(boundaryEvent.getId());
					}
				}
				BPMNModelUtils.removeEmptyProcess(bpmnModel, (XMLElement) value);
			}
			if (value instanceof Lane) {
				if (getValue(parent) instanceof Participant) {
					BPMNProcess process = bpmnModel.getProcess(((Participant) getValue(parent)).getProcessRef());
					if (process == null) {
						process = bpmnModel.createProcess(false);
						((Participant) getValue(parent)).setProcessRef(process.getId());
					}
					process.addLane((Lane) value);
				} else if (getValue(parent) instanceof Lane) {
					((Lane) getValue(parent)).addChildLane((Lane) value);
				} else {
					BPMNProcess process = bpmnModel.getProcess(((mxICell) parent).getId());
					if (process == null) {
						process = BPMNModelUtils.getDefaultProcess(bpmnModel);
					}
					if (process == null) {
						process = bpmnModel.createProcess(BPMNModelUtils.getCollaboration(bpmnModel) == null);
					}
					process.addLane((Lane) value);
				}
			} else if (value instanceof Participant) {
				Choreography choreography = BPMNModelUtils.getChoreography(bpmnModel);
				choreography.addParticipant((Participant) value);
			} else {
				FlowElementsContainer container = getFlowElementsContainer(child, (mxICell) parent);
				if (container != null) {
					if (value instanceof Artifact) {
						container.addArtifact((XMLElement) value);
					} else if (value instanceof FlowElement) {
						container.addFlowElement((XMLElement) value);
						if (boundaryEvents != null) {
							for (BoundaryEvent boundaryEvent : boundaryEvents) {
								container.addFlowElement(boundaryEvent);
							}
						}
					} else if (value instanceof DataInput || value instanceof DataOutput) {
						InputOutputSpecification ioSpec = getIoSpecification(container);
						if (value instanceof DataInput) {
							ioSpec.addDataInput((DataInput) value);
						} else {
							ioSpec.addDataOutput((DataOutput) value);
						}
					}
				}
			}
		} else if (changed && (getValue(cell) instanceof Association)) {
			Object value = getValue(cell);
			XMLElement parentElement = ((BaseElement) value).getParent();
			if (parentElement instanceof XMLCollectionElement) {
				((XMLCollectionElement) parentElement).remove(child.getId());
				BPMNModelUtils.removeEmptyProcess(bpmnModel, (XMLElement) value);
			}
		} else if (changed) {
			String style = getStyle(cell);
			if ("choreography".equals(style) || "subChoreography".equals(style)) {
				mxCell caCell = GraphUtils.getChoreographyActivity(this, cell);
				Object value = caCell.getValue();
				if (value instanceof BaseElement) {
					XMLElement parentElement = ((BaseElement) value).getParent();
					FlowElementsContainer container = getFlowElementsContainer(caCell, (mxICell) parent);
					((XMLCollectionElement) parentElement).remove(caCell.getId());
					container.addFlowElement((XMLElement) value);
				}
			}
		}

		return previous;
	}

	protected Object terminalForCellChanged(Object edge, Object terminal, boolean isSource) {
		mxICell previous = (mxICell) getTerminal(edge, isSource);
		mxCell cell = (mxCell) edge;
		Object value = cell.getValue();
		if (terminal != null) {
			if (isSequenceFlow(cell) && previous != null && previous != terminal) {
				FlowNode prevNode = (FlowNode) previous.getValue();
				if (isSource) {
					prevNode.removeOutgoing(cell.getId());
				} else {
					prevNode.removeIncoming(cell.getId());
				}
			}
			((mxICell) terminal).insertEdge(cell, isSource);
			if (!isSource || isSource && previous != null && previous != terminal) {
				insertEdge(cell);
			}
		} else if (previous != null) {
			previous.removeEdge(cell, isSource);
			if (isSource) {
				postRemoveEdge(value);
			}
		}

		return previous;
	}

	protected Object valueForCellChanged(Object cell, Object value) {
		Object oldValue = ((mxICell) cell).getValue();
		((mxICell) cell).setValue(value);
		if (oldValue instanceof BaseElement && value instanceof BaseElement) {
			XMLElement parent = ((BaseElement) oldValue).getParent();
			if (parent instanceof XMLCollectionElement) {
				((XMLCollectionElement) parent).add((XMLElement) value);
			}
		}
		return oldValue;
	}

	private void insertEdge(mxCell cell) {
		Object value = cell.getValue();
		Object source = cell.getSource().getValue();
		Object target = cell.getTarget().getValue();
		BaseElement newElement = null;

		if (source instanceof TextAnnotation || target instanceof TextAnnotation || source instanceof Message || target instanceof Message
				|| isEdge(cell.getSource()) || isEdge(cell.getTarget())
				|| (isBoundaryEvent(cell.getSource()) && isCompensationIntermediateEvent(cell.getSource()))) {
			Artifacts artifacts = null;
			if (source instanceof Artifact) {
				artifacts = ((Artifact) source).getParent();
			} else if (target instanceof Artifact) {
				artifacts = ((Artifact) target).getParent();
			} else if (source instanceof BoundaryEvent) {
				FlowElementsContainer container = (FlowElementsContainer) ((BoundaryEvent) source).getParent().getParent();
				artifacts = container.getArtifacts();
			} else {
				artifacts = BPMNModelUtils.getArtifacts(bpmnModel);
			}
			Association association = null;
			if (value instanceof Association) {
				association = (Association) value;
			} else {
				association = new Association(artifacts);
				if (isBoundaryEvent(cell.getSource())) {
					association.setAssociationDirection("One");
				}
			}
			association.setId(cell.getId());
			association.setSourceRef(((BaseElement) source).getId());
			association.setTargetRef(((BaseElement) target).getId());
			artifacts.add(association);
			cell.setValue(association);
			newElement = association;
		} else if (source instanceof ItemAwareElement || target instanceof ItemAwareElement) {
			DataAssociation da = null;
			if (value instanceof DataAssociation) {
				da = (DataAssociation) value;
				if (!(source instanceof ItemAwareElement) && !((BaseElement) source).getId().equals(da.getSourceRef())) {
					XMLElement actOrEvent = BPMNModelUtils.getParentActivityOrEvent(da);
					if (actOrEvent instanceof Activity) {
						Activity act = (Activity) actOrEvent;
						act.getIoSpecification().removeDataOutput(da.getSourceRef());
						act.removeDataOutputAssociation(da.getId());
					} else if (actOrEvent instanceof CatchEvent) {
						CatchEvent evt = (CatchEvent) actOrEvent;
						evt.removeDataOutput(da.getSourceRef());
						evt.removeDataOutputAssociation(da.getId());
					}
				} else if (!(target instanceof ItemAwareElement) && !((BaseElement) target).getId().equals(da.getTargetRef())) {
					XMLElement actOrEvent = BPMNModelUtils.getParentActivityOrEvent(da);
					if (actOrEvent instanceof Activity) {
						Activity act = (Activity) actOrEvent;
						act.getIoSpecification().removeDataInput(da.getTargetRef());
						act.removeDataInputAssociation(da.getId());
					} else if (actOrEvent instanceof ThrowEvent) {
						ThrowEvent evt = (ThrowEvent) actOrEvent;
						evt.removeDataInput(da.getTargetRef());
						evt.removeDataInputAssociation(da.getId());
					}
				}
				da.getSourceRefs().clear();
			}
			ItemAwareElement data = null;
			String dataId = null;
			mxCell sCell = (mxCell) cell.getSource();
			mxCell tCell = (mxCell) cell.getTarget();
			int opt = JOptionPane.YES_OPTION;
			if (isItemAwareElement(sCell)) {
				dataId = "Din" + tCell.getId() + sCell.getId();
				XMLElement actOrEvent = (XMLElement) tCell.getValue();
				if (actOrEvent instanceof Activity) {
					Activity act = (Activity) actOrEvent;
					int size = act.getIoSpecification().getDataInputs().size();
					if (size > 0 && da == null) {
						opt = JOptionPane.showConfirmDialog(null, Resources.getString("InfoYesToCreateNewInputOutputOrNoToSelectExistedInputOutput.text"),
								Resources.getString("createOrSelect.Dialog.title"), JOptionPane.YES_NO_OPTION);
					}
					if (opt == JOptionPane.NO_OPTION) {
						data = (ItemAwareElement) JOptionPane.showInputDialog(null, Resources.getString("dataInput.Element.text"),
								Resources.getString("selectDataInput.Dialog.title"), JOptionPane.PLAIN_MESSAGE, null,
								BPMNModelUtils.getDataInOuts(actOrEvent, "selectDataInput").toArray(), null);
					}
					if (data == null) {
						data = act.getIoSpecification().addDataInput(dataId, ((ItemAwareElement) source).getName(),
								((ItemAwareElement) source).getItemSubjectRef(), ((ItemAwareElement) source).isCollection());
					}
					if (da == null) {
						da = (DataInputAssociation) act.getDataInputAssociations().generateNewElement();
					}
					da.setId(cell.getId());
					da.addSourceRef(sCell.getId());
					da.setTargetRef(data.getId());
					act.getDataInputAssociations().add(da);
				} else if (actOrEvent instanceof ThrowEvent) {
					ThrowEvent evt = (ThrowEvent) actOrEvent;
					int size = evt.getDataInputs().size();
					if (size > 0 && da == null) {
						opt = JOptionPane.showConfirmDialog(null, Resources.getString("InfoYesToCreateNewInputOutputOrNoToSelectExistedInputOutput.text"),
								Resources.getString("createOrSelect.Dialog.title"), JOptionPane.YES_NO_OPTION);
					}
					if (opt == JOptionPane.NO_OPTION) {
						data = (ItemAwareElement) JOptionPane.showInputDialog(null, Resources.getString("dataInput.Element.text"),
								Resources.getString("selectDataInput.Dialog.title"), JOptionPane.PLAIN_MESSAGE, null,
								BPMNModelUtils.getDataInOuts(actOrEvent, "selectDataInput").toArray(), null);

					}
					if (data == null) {
						data = evt.addDataInput(dataId, ((ItemAwareElement) source).getName(), ((ItemAwareElement) source).getItemSubjectRef(),
								((ItemAwareElement) source).isCollection());
					}
					if (da == null) {
						da = (DataInputAssociation) evt.getDataInputAssociations().generateNewElement();
					}
					da.setId(cell.getId());
					da.addSourceRef(sCell.getId());
					da.setTargetRef(data.getId());
					evt.getDataInputAssociations().add(da);
				}
			} else if (isItemAwareElement(tCell)) {
				dataId = "Dout" + sCell.getId() + tCell.getId();
				XMLElement actOrEvent = (XMLElement) sCell.getValue();
				if (actOrEvent instanceof Activity) {
					Activity act = (Activity) actOrEvent;
					int size = act.getIoSpecification().getDataOutputs().size();
					if (size > 0 && da == null) {
						opt = JOptionPane.showConfirmDialog(null, Resources.getString("InfoYesToCreateNewInputOutputOrNoToSelectExistedInputOutput.text"),
								Resources.getString("createOrSelect.Dialog.title"), JOptionPane.YES_NO_OPTION);
					}
					if (opt == JOptionPane.NO_OPTION) {
						data = (ItemAwareElement) JOptionPane.showInputDialog(null, Resources.getString("dataOutput.Element.text"),
								Resources.getString("selectDataOutput.Dialog.title"), JOptionPane.PLAIN_MESSAGE, null,
								BPMNModelUtils.getDataInOuts(actOrEvent, "selectDataOutput").toArray(), null);
					}
					if (data == null) {
						data = act.getIoSpecification().addDataOutput(dataId, ((ItemAwareElement) target).getName(),
								((ItemAwareElement) target).getItemSubjectRef(), ((ItemAwareElement) target).isCollection());
					}
					if (da == null) {
						da = (DataOutputAssociation) act.getDataOutputAssociations().generateNewElement();
					}
					da.setId(cell.getId());
					da.addSourceRef(data.getId());
					da.setTargetRef(tCell.getId());
					act.getDataOutputAssociations().add(da);
				} else if (actOrEvent instanceof CatchEvent) {
					CatchEvent evt = (CatchEvent) actOrEvent;
					int size = evt.getDataOutputs().size();
					if (size > 0 && da == null) {
						opt = JOptionPane.showConfirmDialog(null, Resources.getString("InfoYesToCreateNewInputOutputOrNoToSelectExistedInputOutput.text"),
								Resources.getString("createOrSelect.Dialog.title"), JOptionPane.YES_NO_OPTION);
					}
					if (opt == JOptionPane.NO_OPTION) {
						data = (ItemAwareElement) JOptionPane.showInputDialog(null, Resources.getString("dataOutput.Element.text"),
								Resources.getString("selectDataOutput.Dialog.title"), JOptionPane.PLAIN_MESSAGE, null,
								BPMNModelUtils.getDataInOuts(actOrEvent, "selectDataOutput").toArray(), null);

					}
					if (data == null) {
						data = evt.addDataOutput(dataId, ((ItemAwareElement) target).getName(), ((ItemAwareElement) target).getItemSubjectRef(),
								((ItemAwareElement) target).isCollection());
					}
					if (da == null) {
						da = (DataOutputAssociation) evt.getDataOutputAssociations().generateNewElement();
					}
					da.setId(cell.getId());
					da.addSourceRef(data.getId());
					da.setTargetRef(tCell.getId());
					evt.getDataOutputAssociations().add(da);
				}
			}
			cell.setValue(da);
			newElement = da;
		} else if ((source instanceof ConversationNode) || (target instanceof ConversationNode)) {
			Collaboration collaboration = BPMNModelUtils.getCollaboration(bpmnModel);
			ConversationLink conversationLink = null;
			if (value instanceof ConversationLink) {
				conversationLink = (ConversationLink) value;
			} else {
				conversationLink = (ConversationLink) collaboration.getConversationLinks().generateNewElement();
			}
			conversationLink.setId(cell.getId());
			conversationLink.setSourceRef(((BaseElement) source).getId());
			conversationLink.setTargetRef(((BaseElement) target).getId());
			collaboration.getConversationLinks().add(conversationLink);
			cell.setValue(conversationLink);
			newElement = conversationLink;
		} else if (source instanceof Participant || target instanceof Participant || !hasSameParentPool(cell.getSource(), cell.getTarget())) {
			Collaboration collaboration = BPMNModelUtils.getCollaboration(bpmnModel);
			MessageFlow messageFlow = null;
			if (value instanceof MessageFlow) {
				messageFlow = (MessageFlow) value;
			} else {
				messageFlow = (MessageFlow) collaboration.getMessageFlows().generateNewElement();
			}
			messageFlow.setId(cell.getId());
			messageFlow.setSourceRef(cell.getSource().getId());
			messageFlow.setTargetRef(cell.getTarget().getId());
			collaboration.getMessageFlows().add(messageFlow);
			cell.setValue(messageFlow);
			newElement = messageFlow;
		} else if ((source instanceof FlowNode) && (target instanceof FlowNode)) {
			SequenceFlow sequenceFlow = null;
			FlowElements srcParent = ((FlowNode) source).getParent();
			FlowElements tgtParent = ((FlowNode) target).getParent();
			if (value instanceof SequenceFlow) {
				sequenceFlow = (SequenceFlow) value;
				FlowElements parent = sequenceFlow.getParent();
				if (parent != tgtParent && parent != srcParent) {
					if (parent != null) {
						parent.remove(cell.getId());
					}
				}
			} else {
				for (XMLElement outgoing : ((FlowNode) source).getOutgoings().getXMLElements()) {
					boolean exist = false;
					for (XMLElement incoming : ((FlowNode) target).getIncomings().getXMLElements()) {
						if (incoming.toValue().equals(outgoing.toValue())) {
							getCells().remove(cell.getId());
							cell.setId(incoming.toValue());
							getCells().put(incoming.toValue(), cell);
							exist = true;
							break;
						}
					}
					if (exist) {
						break;
					}
				}
				sequenceFlow = new SequenceFlow(srcParent);
			}
			sequenceFlow.setId(cell.getId());
			sequenceFlow.setSourceRef(((FlowNode) source).getId());
			sequenceFlow.setTargetRef(((FlowNode) target).getId());
			if (srcParent == tgtParent) {
				srcParent.add(sequenceFlow);
			} else {
				// TODO: NO this case
				// if (sequenceFlow.getParent() != tgtParent && sequenceFlow.getParent() != srcParent) {
				// tgtParent.add(sequenceFlow);
				// }
			}
			cell.setValue(sequenceFlow);
			newElement = sequenceFlow;
			((FlowNode) source).addOutgoing(sequenceFlow.getId());
			((FlowNode) target).addIncoming(sequenceFlow.getId());
			if (source instanceof Gateway) {
				setGatewayDirection((Gateway) source);
			}
			if (target instanceof Gateway) {
				setGatewayDirection((Gateway) target);
			}
		}
		processExtensionElements(newElement.getExtensionElements());
	}

	private void postRemoveEdge(Object value) {
		if (value instanceof SequenceFlow) {
			FlowNode source = (FlowNode) getValue(getCell(((SequenceFlow) value).getSourceRef()));
			if (source != null) {
				String id = ((SequenceFlow) value).getId();
				if (source.get("default") != null && (id.equals(source.get("default").toValue()))) {
					source.set("default", "");
				}
				source.removeOutgoing(((SequenceFlow) value).getId());
				if (source instanceof Gateway) {
					setGatewayDirection((Gateway) source);
				}
			}
			FlowNode target = (FlowNode) getValue(getCell(((SequenceFlow) value).getTargetRef()));
			if (target != null) {
				target.removeIncoming(((SequenceFlow) value).getId());
				if (target instanceof Gateway) {
					setGatewayDirection((Gateway) target);
				}
			}
		} else if (value instanceof DataAssociation) {
			String sourceRef = ((DataAssociation) value).getSourceRef();
			String targetRef = ((DataAssociation) value).getTargetRef();
			XMLComplexElement parentElement = (XMLComplexElement) ((DataAssociation) value).getParent().getParent();
			if (parentElement instanceof Activity) {
				InputOutputSpecification ios = ((Activity) parentElement).getIoSpecification();
				ios.removeDataInput(targetRef);
				ios.removeDataOutput(sourceRef);
			} else if (parentElement instanceof CatchEvent) {
				((CatchEvent) parentElement).removeDataOutput(sourceRef);
			} else if (parentElement instanceof ThrowEvent) {
				((ThrowEvent) parentElement).removeDataInput(targetRef);
			}
		}
	}

	private void setGatewayDirection(Gateway gateway) {
		if (gateway instanceof ExclusiveGateway || gateway instanceof ParallelGateway) {
			if (gateway.getOutgoings().size() < gateway.getIncomings().size() && gateway.getIncomings().size() > 1) {
				gateway.setGatewayDirection("Converging");
			} else {
				gateway.setGatewayDirection("Diverging");
			}
		}
	}

	private void addNodeElements(mxICell child, Object parent) {
		addElement(child, parent);
		for (Object c : getChildVertices(this, child)) {
			addNodeElements((mxICell) c, child);
		}
	}

	private void addElement(mxICell child, Object parent) {
		Object value = getValue(child);
		if (value instanceof BaseElement) {
			XMLElement parentElement = ((BaseElement) value).getParent();
			if (parentElement == null) {
				processExtensionElements(((BaseElement) value).getExtensionElements());
				if (value instanceof Participant) {
					if (child.getStyle().startsWith("participant")) {
						int idx = child.getId().indexOf("_part_");
						String actId = child.getId().substring(0, idx);
						String partId = child.getId().substring(idx + 6);
						Choreography choreography = BPMNModelUtils.getChoreography(bpmnModel);
						if (choreography == null) {
							choreography = bpmnModel.createChoreography();
						}
						((Participant) value).setId(partId);
						choreography.addParticipant((Participant) value);
						XMLElement act = (XMLElement) getValue(getCell(actId));
						if (act instanceof ChoreographyActivity) {
							ChoreographyActivity ca = (ChoreographyActivity) act;
							ca.addParticipantRef(partId);
							if (ca.getParticipantRefs().size() > 1 && !ca.getParticipantList().contains(ca.getInitiatingParticipantRef())) {
								ca.setInitiatingParticipantRef(partId);
							}
						}
						if (act instanceof ChoreographyTask) {
							addMessageFlowForChoreographyTask(choreography, (ChoreographyTask) act);
						}
					} else {
						Collaboration collaboration = BPMNModelUtils.getCollaboration(bpmnModel);
						if (collaboration == null) {
							collaboration = bpmnModel.createCollaboration();
						}
						collaboration.addParticipant((Participant) value);
					}
				} else if (value instanceof ConversationNode) {
					Collaboration collaboration = BPMNModelUtils.getCollaboration(bpmnModel);
					if (collaboration == null) {
						collaboration = bpmnModel.createCollaboration();
					}
					collaboration.addConversationNode((ConversationNode) value);
				} else if (value instanceof Lane) {
					if (getValue(parent) instanceof Participant) {
						BPMNProcess process = bpmnModel.getProcess(((Participant) getValue(parent)).getProcessRef());
						if (process == null) {
							process = bpmnModel.createProcess(false);
							((Participant) getValue(parent)).setProcessRef(process.getId());
						}
						process.addLane((Lane) value);
					} else if (getValue(parent) instanceof SubProcess) {
						((SubProcess) getValue(parent)).addLane((Lane) value);
					} else if (getValue(parent) instanceof Lane) {
						((Lane) getValue(parent)).addChildLane((Lane) value);
					} else {
						BPMNProcess process = bpmnModel.getProcess(((mxICell) parent).getId());
						if (process == null) {
							process = BPMNModelUtils.getDefaultProcess(bpmnModel);
						}
						if (process == null) {
							process = bpmnModel.createProcess(BPMNModelUtils.getCollaboration(bpmnModel) == null);
						}
						process.addLane((Lane) value);
					}
				} else if (value instanceof ChoreographyActivity) {
					FlowElementsContainer container = getFlowElementsContainer(child, (mxICell) getParent(parent));
					if (container == null) {
						container = BPMNModelUtils.getChoreography(bpmnModel);
					}
					if (container == null) {
						container = bpmnModel.createChoreography();
					}
					container.addFlowElement((XMLElement) value);
					if (Constants.SETTINGS.getProperty("labelWrap", "0").equals("1")) {
						XMLExtensionElement yaoqiangStyle = ((BaseElement) value).getExtensionElements();
						XMLExtensionElement styleElement = new XMLExtensionElement(yaoqiangStyle, "yaoqiang:style");
						styleElement.setPrefix("yaoqiang");
						yaoqiangStyle.addChildElement(styleElement);
						styleElement.setAttribute("whiteSpace", "wrap");
						setStyle(child, child.getStyle() + ";whiteSpace=wrap;");
					}
				} else if (value instanceof Message) {
					bpmnModel.addRootElement((XMLElement) value);
					if (isAttachedMessage(child)) {
						MessageFlow messageFlow = (MessageFlow) getValue(child.getParent());
						messageFlow.setMessageRef(child.getId());
					}
				} else if (value instanceof DataInput || value instanceof DataOutput) {
					FlowElementsContainer container = getFlowElementsContainer(child, (mxICell) parent);
					InputOutputSpecification ioSpec = getIoSpecification(container);
					if (value instanceof DataInput) {
						ioSpec.addDataInput((DataInput) value);
					} else {
						ioSpec.addDataOutput((DataOutput) value);
					}
				} else {
					FlowElementsContainer container = getFlowElementsContainer(child, (mxICell) parent);
					if (value instanceof Artifact) {
						if (value instanceof Group) {
							CategoryValue categoryValue = bpmnModel.getDefaultCategoryValue();
							if (categoryValue == null) {
								Category category = null;
								if (bpmnModel.getCategories().isEmpty()) {
									category = (Category) bpmnModel.generateRootElement(RootElements.TYPE_CATEGORY);
									bpmnModel.addRootElement(category);
								} else {
									category = (Category) bpmnModel.getCategories().get(0);
								}
								categoryValue = category.addCategoryValue(Resources.getString("group.Element.text"));
							}
							((Group) value).setCategoryValueRef(categoryValue.getId());
						}
						container.addArtifact((XMLElement) value);
					} else if (value instanceof DataStoreReference) {
						DataStore dataStore = null;
						if (bpmnModel.getDataStores().isEmpty()) {
							dataStore = bpmnModel.createDataStore(Resources.getString("dataStore.Element.text"));
						} else {
							dataStore = (DataStore) bpmnModel.getDataStores().get(0);
						}
						((DataStoreReference) value).setDataStoreRef(dataStore.getId());
					} else if (value instanceof CallActivity) {
						String calledElement = ((CallActivity) value).getCalledElement();
						if (child.getStyle().startsWith("callTask")) {
							GlobalTask task = null;
							for (XMLElement gt : bpmnModel.getGlobalTasks(calledElement)) {
								task = (GlobalTask) gt;
								break;
							}
							if (task == null) {
								task = bpmnModel.createGlobalTask(calledElement);
							}
							((CallActivity) value).setCalledElement(task.getId());
						} else {

						}
					} else if (value instanceof DataObject) {
						DataObjectReference dataObjectRef = (DataObjectReference) container.generateFlowElement(FlowElements.TYPE_DATAOBJECT_REFERENCE);
						DataObject dataObject = null;
						for (DataObject obj : container.getFlowElements().getAccessibleDataObjects(((DataObject) value).isCollection())) {
							dataObject = obj;
							break;
						}
						if (dataObject == null) {
							dataObject = (DataObject) value;
							dataObject.setId(dataObjectRef.getId());
							container.addFlowElement(dataObject);
						}
						dataObjectRef.setId(child.getId());
						dataObjectRef.setDataObjectRef(dataObject.getId());
						value = dataObjectRef;
						child.setValue(value);
						if (Constants.SETTINGS.getProperty("labelWrap", "0").equals("1")) {
							XMLExtensionElement yaoqiangStyle = ((BaseElement) value).getExtensionElements();
							XMLExtensionElement styleElement = new XMLExtensionElement(yaoqiangStyle, "yaoqiang:style");
							styleElement.setPrefix("yaoqiang");
							yaoqiangStyle.addChildElement(styleElement);
							styleElement.setAttribute("whiteSpace", "wrap");
						}
					} else if (value instanceof Activity) {
						((Activity) value).clearDataProperties();
						((Activity) value).clearDataInOuts();
						((Activity) value).clearResourceRoles();
					} else if (value instanceof Event) {
						Event event = (Event) value;
						for (XMLElement ed : event.getEventDefinitionList()) {
							EventDefinition eventDefinition = (EventDefinition) ed;
							String id = eventDefinition.getId();
							event.removeEventDefinition(id);
							int idx = id.indexOf("_ED");
							if (idx > 0) {
								eventDefinition.setId(event.getId() + id.substring(idx));
							}
							event.addEventDefinition(eventDefinition);
						}
						if (value instanceof CatchEvent) {
							((CatchEvent) value).clearDataOutputs();
						} else if (value instanceof ThrowEvent) {
							((ThrowEvent) value).clearDataInputs();
						}
					}

					if (value instanceof FlowNode) {
						((FlowNode) value).removeIncomingOutgoings();
					}
					if (value instanceof FlowElement) {
						container.addFlowElement((XMLElement) value);
					}
				}
			} else if (parentElement instanceof XMLCollectionElement) {
				BPMNProcess process = BPMNModelUtils.getParentProcess(parentElement);
				if (process != null && !((XMLCollectionElement) process.getParent()).contains(process.getId())) {
					((XMLCollectionElement) process.getParent()).add(process);
				}
				if (getValue(parent) instanceof Participant) {
					Participant participant = (Participant) getValue(parent);
					if (participant.getProcessRef().length() == 0) {
						participant.setProcessRef(process.getId());
					}
				} else if (getValue(parent) instanceof Lane) {
					if (value instanceof FlowNode) {
						((Lane) getValue(parent)).addFlowNodeRef(child.getId());
					}
				}
				if (value instanceof Participant) {
					if (child.getStyle().startsWith("participant")) {
						int idx = child.getId().indexOf("_part_");
						String partId = child.getId().substring(idx + 6);
						String actId = child.getId().substring(0, idx);
						((Participant) value).setId(partId);

						Choreography choreography = BPMNModelUtils.getChoreography(bpmnModel);
						XMLElement act = (XMLElement) getValue(getCell(actId));
						if (act instanceof ChoreographyActivity) {
							ChoreographyActivity ca = (ChoreographyActivity) act;
							ca.addParticipantRef(partId);
							if (ca.getParticipantRefs().size() > 1 && !ca.getParticipantList().contains(ca.getInitiatingParticipantRef())) {
								ca.setInitiatingParticipantRef(partId);
							}
						}
						if (act instanceof ChoreographyTask) {
							addMessageFlowForChoreographyTask(choreography, (ChoreographyTask) act);
						}
					}
					if (child.getChildCount() > 0) {
						Object childValue = child.getChildAt(0).getValue();
						if (childValue instanceof BaseElement) {
							bpmnModel.addRootElement(BPMNModelUtils.getParentProcess((XMLElement) childValue));
						}
					}
				} else if (value instanceof Lane) {
					addFlowElementsToProcess(child, process);
				} else if (value instanceof DataInput || value instanceof DataOutput) {
					FlowElementsContainer container = getFlowElementsContainer(child, (mxICell) parent);
					InputOutputSpecification ioSpec = getIoSpecification(container);
					if (value instanceof DataInput) {
						ioSpec.addDataInputRef(((DataInput) value).getId());
					} else {
						ioSpec.addDataOutputRef(((DataOutput) value).getId());
					}
				} else if (value instanceof DataObject) {
					DataObjectReference dataObjectRef = (DataObjectReference) process.generateFlowElement(FlowElements.TYPE_DATAOBJECT_REFERENCE);
					DataObject dataObject = null;
					for (DataObject obj : process.getFlowElements().getAccessibleDataObjects(((DataObject) value).isCollection())) {
						dataObject = obj;
						break;
					}
					if (dataObject == null) {
						dataObject = (DataObject) value;
						dataObject.setId(dataObjectRef.getId());
					}
					dataObjectRef.setId(child.getId());
					dataObjectRef.setDataObjectRef(dataObject.getId());
					process.addFlowElement(dataObject);
					value = dataObjectRef;
					child.setValue(value);
				}
				((XMLCollectionElement) parentElement).add((XMLElement) value);
			}
		}
	}

	private void addMessageFlowForChoreographyTask(Choreography choreography, ChoreographyTask ct) {
		String initPartId = ct.getInitiatingParticipantRef();
		ct.clearMessageFlowRefs();

		if (initPartId.length() != 0) {
			for (XMLElement participantRef : ct.getParticipantRefList()) {
				if (!initPartId.equals(participantRef.toValue())) {
					String id = choreography.getId() + initPartId + participantRef.toValue();
					choreography.addMessageFlow(id, initPartId, participantRef.toValue());
					ct.addMessageFlowRef(id);
					id = choreography.getId() + participantRef.toValue() + initPartId;
					choreography.addMessageFlow(id, participantRef.toValue(), initPartId);
					ct.addMessageFlowRef(id);
				}
			}
		}

		for (XMLElement mf : choreography.getMessageFlowList()) {
			if (!BPMNModelUtils.hasMessageFlowRef(choreography, ((MessageFlow) mf).getId())) {
				choreography.getMessageFlows().remove(((MessageFlow) mf).getId());
			}
		}
	}

	private void addFlowElementsToProcess(Object child, BPMNProcess process) {
		for (Object c : getChildren(this, child)) {
			Object v = getValue(c);
			if (v instanceof Lane) {
				addFlowElementsToProcess(c, process);
			} else if (v instanceof BaseElement) {
				process.addFlowElement((XMLElement) v);
			}
		}
	}

	private InputOutputSpecification getIoSpecification(FlowElementsContainer container) {
		InputOutputSpecification ioSpec = null;
		if (container instanceof BPMNProcess) {
			ioSpec = ((BPMNProcess) container).getIoSpecification();
		} else if (container instanceof SubProcess) {
			ioSpec = ((SubProcess) container).getIoSpecification();
		}
		return ioSpec;
	}

	private FlowElementsContainer getFlowElementsContainer(mxICell child, mxICell parent) {
		FlowElementsContainer container = null;
		Object value = getValue(child);
		if (value instanceof BoundaryEvent) {
			container = BPMNModelUtils.getParentFlowElementsContainer((XMLElement) getValue(parent));
			((BoundaryEvent) value).setAttachedToRef(parent.getId());
		} else if (getParent(parent) == getRoot()) {
			if ((value instanceof DataInput || value instanceof DataOutput) && ((XMLElement) value).getParent() != null) {
				XMLElement parentElement = ((XMLElement) value).getParent().getParent().getParent();
				if (parentElement instanceof FlowElementsContainer) {
					container = (FlowElementsContainer) parentElement;
					return container;
				}
			}
			container = BPMNModelUtils.getChoreography(bpmnModel);
			if (container == null) {
				if (value instanceof ChoreographyActivity) {
					container = bpmnModel.createChoreography();
				} else if (parent != null) {
					container = bpmnModel.getProcess(parent.getId());
				}
			}
			if (container == null) {
				container = BPMNModelUtils.getDefaultProcess(bpmnModel);
			}
			if (container == null) {
				container = bpmnModel.createProcess(BPMNModelUtils.getCollaboration(bpmnModel) == null);
			}
		} else if (getValue(parent) instanceof FlowElementsContainer) {
			container = (FlowElementsContainer) getValue(parent);
		} else if (getValue(parent) instanceof Participant) {
			Participant participant = (Participant) getValue(parent);
			container = bpmnModel.getProcess(participant.getProcessRef());
			if (container == null) {
				container = bpmnModel.createProcess(false);
				participant.setProcessRef(((BaseElement) container).getId());
			}
		} else if (getValue(parent) instanceof Lane) {
			container = BPMNModelUtils.getParentFlowElementsContainer((XMLElement) getValue(parent));
			if (value instanceof FlowNode) {
				((Lane) getValue(parent)).addFlowNodeRef(child.getId());
			}
		}
		return container;
	}

	private void processExtensionElements(XMLExtensionElement extEl) {
		if (extEl.getPrefix() != null) {
			extEl.setPrefix(null);
		}
		for (XMLElement el : extEl.toElements()) {
			int index = el.toName().indexOf(":");
			if (index > 0) {
				String prefix = el.toName().substring(0, index);
				if (!bpmnModel.hasNamespacePrefix(prefix)) {
					bpmnModel.addUnknownNamespace(prefix);
				}
			}
		}
	}

}
