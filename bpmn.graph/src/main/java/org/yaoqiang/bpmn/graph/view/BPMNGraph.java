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
package org.yaoqiang.bpmn.graph.view;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import javax.swing.JOptionPane;

import org.w3c.dom.Element;
import org.yaoqiang.bpmn.graph.model.BPMNGraphModel;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.graph.util.Resources;
import org.yaoqiang.graph.util.SvgUtils;
import org.yaoqiang.graph.view.Graph;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.artifacts.Association;
import org.yaoqiang.model.bpmn.elements.artifacts.Group;
import org.yaoqiang.model.bpmn.elements.artifacts.TextAnnotation;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElementsContainer;
import org.yaoqiang.model.bpmn.elements.core.common.FlowNode;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.events.BoundaryEvent;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.process.Lane;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.bpmn.elements.process.data.DataAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataInput;
import org.yaoqiang.model.bpmn.elements.process.data.DataObject;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutput;
import org.yaoqiang.model.bpmn.elements.process.data.DataStore;
import org.yaoqiang.model.bpmn.elements.process.data.DataStoreReference;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;

import com.mxgraph.canvas.mxICanvas;
import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.model.mxGraphModel.mxChildChange;
import com.mxgraph.model.mxGraphModel.mxCollapseChange;
import com.mxgraph.model.mxGraphModel.mxGeometryChange;
import com.mxgraph.model.mxGraphModel.mxStyleChange;
import com.mxgraph.model.mxGraphModel.mxTerminalChange;
import com.mxgraph.model.mxGraphModel.mxValueChange;
import com.mxgraph.model.mxGraphModel.mxVisibleChange;
import com.mxgraph.model.mxICell;
import com.mxgraph.model.mxIGraphModel;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxEvent;
import com.mxgraph.util.mxEventObject;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxRectangle;
import com.mxgraph.util.mxUndoableEdit.mxUndoableChange;
import com.mxgraph.util.mxUtils;
import com.mxgraph.view.mxCellState;
import com.mxgraph.view.mxGraphView;

public class BPMNGraph extends Graph {

	protected Map<String, XMLElement> bpmnElementMap = new HashMap<String, XMLElement>();

	public BPMNGraph(mxGraphModel model) {
		super(model, null);
		setVertexLabelsMovable(true);
	}

	public final Definitions getBpmnModel() {
		return getModel().getBpmnModel();
	}

	public Map<String, XMLElement> getBpmnElementMap() {
		return bpmnElementMap;
	}

	public void clearBpmnModel() {
		getBpmnModel().clear();
		bpmnElementMap.clear();
		getBpmnModel().setName("");
		getBpmnModel().setExporter("");
		getBpmnModel().setExporterVersion("");
	}

	public final void setBpmnElementMap(Map<String, XMLElement> bpmnElementMap) {
		this.bpmnElementMap = bpmnElementMap;
	}

	public BPMNGraphModel getModel() {
		return (BPMNGraphModel) model;
	}

	public BPMNGraphView getView() {
		return (BPMNGraphView) view;
	}

	protected BPMNGraphView createGraphView() {
		return new BPMNGraphView(this);
	}

	public String convertValueToString(Object cell) {
		if (cell instanceof mxCell) {
			Object value = ((mxCell) cell).getValue();
			String name = null;
			if (value instanceof Element) {
				Element elt = (Element) value;
				if (isOrganizationElement(cell)) {
					name = elt.getAttribute("cn");
					if (isOrganization(cell) || isOrganizationRoot(cell)) {
						name = elt.getAttribute("o");
					} else if (isOrganizationalUnit(cell)) {
						name = elt.getAttribute("ou");
					}
				} else {
					name = elt.getAttribute("name");
				}
				return name;
			} else if (value instanceof BaseElement) {
				if (value instanceof TextAnnotation) {
					return ((BaseElement) value).get("text").toValue();
				} else if (value instanceof Group) {
					return BPMNModelUtils.getCategoryValueString(getBpmnModel(), ((Group) value).getCategoryValueRef());
				} else if (value instanceof Association || value instanceof DataAssociation) {
					return "";
				} else if (value instanceof DataStoreReference) {
					String dataStoreRefName = ((DataStoreReference) value).getName();
					String dsRef = ((DataStoreReference) value).getDataStoreRef();
					if (dsRef.length() == 0) {
						return dataStoreRefName;
					} else {
						DataStore ds = getBpmnModel().getDataStore(dsRef);
						if (ds == null || ds.getName().isEmpty()) {
							return dataStoreRefName;
						} else {
							return ds.getName();
						}
					}
				} else if (value instanceof ItemAwareElement) {
					String dataState = null;
					if (value instanceof DataObjectReference) {
						String doRefName = ((DataObjectReference) value).getName();
						DataObject obj = ((DataObjectReference) value).getRefDataObject();
						if (obj == null) {
							return doRefName;
						} else {
							name = obj.getName();
							if (name.length() == 0) {
								name = doRefName;
							}
							dataState = ((DataObjectReference) value).getDataState();
						}
					} else if (value instanceof DataInput || value instanceof DataOutput) {
						name = ((BaseElement) value).get("name").toValue();
						dataState = ((ItemAwareElement) value).getDataState();
					}
					if (dataState == null || dataState.length() == 0) {
						return name;
					} else {
						return name + "\n[" + dataState + "]";
					}
				} else if (getModel().isConditionalSequenceFlow(cell)) {
					name = ((BaseElement) value).get("name").toValue();
					if (Constants.SETTINGS.getProperty("showConditionExpression", "1").equals("0")) {
						return name;
					}
					String expression = ((SequenceFlow) value).getConditionExpression().toValue();
					if (name.length() == 0) {
						return expression;
					} else {
						return name + "\n" + expression;
					}
				}
				return ((BaseElement) value).get("name").toValue();
			}
		}
		return super.convertValueToString(cell);
	}

	public void cellLabelChanged(Object cell, Object newValue, boolean autoSize) {
		if (cell instanceof mxCell && newValue != null) {
			Object value = ((mxCell) cell).getValue();

			if (value instanceof Element) {
				String label = newValue.toString();
				Element elt = (Element) value;

				// Clones the value for correct undo/redo
				elt = (Element) elt.cloneNode(true);
				String attrName = "value";
				if (isOrganizationElement(cell)) {
					attrName = "cn";
					if (isOrganization(cell) || isOrganizationRoot(cell)) {
						attrName = "o";
					} else if (isOrganizationalUnit(cell)) {
						attrName = "ou";
					}
				}
				elt.setAttribute(attrName, label);
				newValue = elt;
			} else if (value instanceof BaseElement && newValue instanceof String) {
				String label = newValue.toString();
				BaseElement baseElement = (BaseElement) ((BaseElement) value).clone();
				baseElement.setParent(((BaseElement) value).getParent());
				if (value instanceof FlowElementsContainer) {
					FlowElements flowElements = ((FlowElementsContainer) value).getFlowElements();
					flowElements.setParent(baseElement);
					baseElement.add(flowElements);
				}
				if (value instanceof TextAnnotation) {
					baseElement.set("text", label);
				} else if (value instanceof ItemAwareElement) {
					int index = label.lastIndexOf("\n[");
					if (index > 0) {
						String name = label.substring(0, index);
						String state = label.substring(index + 2, label.length() - 1);
						baseElement.set("name", name);
						((ItemAwareElement) baseElement).setDataState(state);
					} else {
						baseElement.set("name", label);
						((ItemAwareElement) baseElement).setDataState("");
					}
				} else {
					baseElement.set("name", label);
					if (getModel().isLinkEvent(cell)) {
						((Event) baseElement).getEventDefinition().set("name", label);
					}

				}
				newValue = baseElement;
			} else if (value instanceof BaseElement && newValue instanceof BaseElement) {
				((BaseElement) newValue).setParent(((BaseElement) value).getParent());
			}
			if (getModel().isLinkEvent(cell) && newValue.toString().length() == 0) {
				JOptionPane.showMessageDialog(null, Resources.getString("WarningLinkEventMustHaveAName.text"),
						Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
				return;
			}
			if (value instanceof BaseElement && newValue instanceof BaseElement) {
				if (value instanceof DataObjectReference || value instanceof DataStoreReference) {
					if (value.toString().equals(newValue.toString())) {
						return;
					}
				} else if (value instanceof Group) {
					if (((Group) value).getCategoryValueRef().equals(((Group) newValue).getCategoryValueRef())) {
						return;
					}
				} else {
					XMLElement name = ((BaseElement) value).get("name");
					if (name != null) {
						if (name.toValue().equals(((BaseElement) newValue).get("name").toValue())) {
							return;
						}
					} else if (value.toString().equals(newValue.toString())) {
						return;
					}
				}
			} else if (value.equals(newValue)) {
				return;
			}
			model.beginUpdate();

			if (getModel().isChoreographyParticipant(cell)) {
				int index = ((mxCell) cell).getId().indexOf("_part_");
				String partId = ((mxCell) cell).getId().substring(index + 6);
				String actId = ((mxCell) cell).getId().substring(0, index);

				int option = JOptionPane.YES_OPTION;
				Map<String, String> participants = getAllParticipants();
				if (participants.get(newValue.toString()) == null && getModel().hasParticipantRef((mxCell) cell, partId)) {
					option = JOptionPane.showConfirmDialog(null, Resources.getString("InfoYesToRenameSelectedParticipantOrNoToCreateNewParticipant.text"),
							Resources.getString("renameOrCreate.Dialog.title"), JOptionPane.YES_NO_OPTION);
					if (option == JOptionPane.NO_OPTION) {
						String newPartId = getModel().createId(cell);
						mxCell newCell = (mxCell) model.cloneCells(new Object[] { cell }, false)[0];
						newCell.setValue(new Participant(newValue.toString()));
						newCell.setId(actId + "_part_" + newPartId);
						newCell.setParent(null);
						Object parent = ((mxCell) cell).getParent();
						removeCells(new Object[] { cell });
						addCell(newCell, parent);
						if (this.isAdditionalChoreographyParticipant(newCell)) {
							orderCells(false, new Object[] { newCell });
						} else {
							orderCells(true, new Object[] { newCell });
						}
						cell = newCell;
					} else {
						Map<String, mxCell> participantCells = getModel().getAllChoreographyParticipants();
						for (Entry<String, mxCell> part : participantCells.entrySet()) {
							if (part.getKey().endsWith(partId)) {
								model.setValue(part.getValue(), newValue);
							}
						}
					}
				} else if (participants.get(newValue.toString()) != null) {
					String newPartId = participants.get(newValue.toString());
					mxCell newCell = (mxCell) model.cloneCells(new Object[] { cell }, false)[0];
					newCell.setId(actId + "_part_" + newPartId);
					if (getModel().getCell(newCell.getId()) != null) {
						JOptionPane.showMessageDialog(null, Resources.getString("WarningChoreographyActivityMustNotInvolveDuplicatedParticipants.text"),
								Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
						model.endUpdate();
						return;
					}
					newCell.setParent(null);
					newCell.setValue(newValue);
					Object parent = ((mxCell) cell).getParent();
					removeCells(new Object[] { cell });
					addCell(newCell, parent);
					if (this.isAdditionalChoreographyParticipant(newCell)) {
						orderCells(false, new Object[] { newCell });
					} else {
						orderCells(true, new Object[] { newCell });
					}
					cell = newCell;
				} else if (!getModel().hasParticipantRef((mxCell) cell, partId)) {
					model.setValue(cell, newValue);
				}
			} else {
				model.setValue(cell, newValue);
			}

			model.endUpdate();
		}

		if (newValue != null) {
			fireEvent(new mxEventObject(mxEvent.LABEL_CHANGED, "cells", new Object[] { cell }));
		}
	}

	public boolean isLaneMovable(Object cell) {
		if (getModel().isLane(cell) && !isRootLane(cell) && model.getChildCount(model.getParent(cell)) > 1) {
			return true;
		}
		return false;
	}

	public boolean isLabelMovable(Object cell) {
		return !isRuntimeMode() && !isCellLocked(cell)
				&& ((model.isEdge(cell) && isEdgeLabelsMovable()) || ((getModel().isGateway(cell) || getModel().isEvent(cell) || getModel().isDataObject(cell)
						|| getModel().isDataInput(cell) || getModel().isDataOutput(cell) || getModel().isDataStore(cell) || getModel().isConversationNode(cell)
						|| getModel().isMessage(cell) || isImageArtifact(cell)) && isVertexLabelsMovable()));
	}

	public boolean isCellSelectable(Object cell) {
		return isCellsSelectable() && !getModel().isChoreographyTask(cell) && !getModel().isChoreographySubprocess(cell)
				&& !getModel().isChoreographyParticipant(cell) && !isOrganizationName(cell) && (isRuntimeMode() ? !model.isEdge(cell) : true);
	}

	public boolean isCellCollapsed(Object cell) {
		return isCollapsedSwimlane(cell) || model.isCollapsed(cell);
	}

	public boolean isCellEditable(Object cell) {
		if (getModel().isAssociation(cell) || getModel().isDataAssociation(cell) || isOrganizationName(cell)) {
			return false;
		}
		return super.isCellEditable(cell);
	}

	public boolean isCellResizable(Object cell) {
		if (((mxCell) cell).getStyle() != null && (isSwimlane(cell) && hasChildLane(cell) || getModel().isDataObject(cell) || getModel().isDataInput(cell)
				|| getModel().isDataOutput(cell) || getModel().isDataStore(cell) || getModel().isMessage(cell) || getModel().isChoreographyTask(cell)
				|| getModel().isChoreographySubprocess(cell) || getModel().isChoreographyParticipant(cell) || getModel().isConversationNode(cell)
				|| getModel().isEvent(cell) || getModel().isGateway(cell) || isOrganizationName(cell) || isOrganizationElement(cell))) {
			return false;
		}
		return super.isCellResizable(cell);
	}

	public boolean isCellFoldable(Object cell, boolean collapse) {
		return !isNavigationMode() && (!getModel().isCallActivity(cell) && !isSubChoreography(cell) && !isChoreography(cell) && !getModel().isTask(cell)
				&& !getModel().isMessageFlow(cell) && model.getChildCount(cell) > 0 || getModel().isSubProcess(cell)
				|| getModel().isChoreographySubprocess(cell) || isSwimlane(cell));
	}

	public boolean isCellMovable(Object cell) {
		if (getModel().isLane(cell) && !isRootLane(cell) || getModel().isChoreographyTask(cell) || getModel().isChoreographySubprocess(cell)
				|| getModel().isChoreographyParticipant(cell) || isOrganizationName(cell)) {
			return false;
		}
		return isEditMode() && (super.isCellMovable(cell) || getModel().isBoundaryEvent(cell) || getModel().isMessage(cell));
	}

	public boolean isExtendParent(Object cell) {
		return !getModel().isEdge(cell) && !(getModel().getValue(cell) instanceof BoundaryEvent) && !getModel().isCollapsedSubProcess(model.getParent(cell))
				&& isExtendParents();
	}

	public boolean isValidDropTarget(Object cell, Object[] cells) {
		if (!isEditMode()) {
			return false;
		}
		if (cells == null) {
			cells = getSelectionCells();
		}
		if (getModel().isDMNElement(cells[0])) {
			return false;
		}
		// Vertical Swimlane and Horizontal Swimlane cannot inside each other
		if (isSwimlane(cells[0]) && isSwimlane(cell) && (isVerticalSwimlane(cells[0]) == !isVerticalSwimlane(cell))) {
			return false;
		}
		if (isSwimlane(cells[0]) && GraphUtils.hasLane(this, !getModel().isVerticalLane(cells[0]), cell)) {
			return false;
		}
		if (hasChildNonLane(cell) && isSwimlane(cells[0]) && model.getParent(cells[0]) != cell) {
			return false;
		}
		if (hasChildLane(cell) && !isSwimlane(cells[0])) {
			return false;
		}
		if (getModel().isSubProcess(cell) && getModel().isPool(cells[0])) {
			return false;
		}
		if (model.isCollapsed(cell) && isSwimlane(cell)) {
			return false;
		}
		if (isSwimlane(cell) && getModel().isPool(cells[0])) {
			return false;
		}
		if (isSwimlane(cell) && isRootLane(cells[0])) {
			return false;
		}
		if (isSwimlane(cell) && model.isAncestor(cells[0], cell)) {
			return false;
		}
		if ((isSwimlane(cell) || getModel().isChoreographySubprocess(cell)) && model.getValue(cells[0]) instanceof BoundaryEvent) {
			return false;
		}
		if (getModel().isChoreographyTask(cell) || getModel().isCollapsedSubProcess(cell) && getModel().isChoreographySubprocess(cell)) {
			return false;
		}
		if ((getModel().isTask(cell) || getModel().isCallActivity(cell) || getModel().isCollapsedSubProcess(cell))
				&& (getConnections(cells[0]).length > 0 || getModel().isLinkEvent(cells[0]) || getModel().isThrowEvent(cells[0]))) {
			return false;
		}
		if ((getModel().isTask(cell) || getModel().isCallActivity(cell)) && (!getModel().isIntermediateEvent(cells[0]) || cells.length > 1)) {
			return false;
		}
		if (getModel().isCollapsedSubProcess(cell) && (!getModel().isEvent(cells[0]) || getModel().isStartEvent(cells[0]) && !getModel().isNoneEvent(cells[0])
				|| getModel().isThrowEvent(cells[0]) && !getModel().isEndEvent(cells[0]) && !getModel().isNoneEvent(cells[0]))) {
			return false;
		}
		if (getModel().isReceiveTask(cell) && getModel().isIntermediateEvent(cells[0])) {
			Object[] edges = getIncomingEdges(cell);
			if (edges.length > 0 && getModel().isEventGateway(model.getTerminal(edges[0], true))) {
				return false;
			}
		}

		if (getModel().isBoundaryEvent(cells[0]) && model.getParent(cells[0]) != cell) {
			return false;
		}
		if (getModel().isArtifact(cells[0]) && !isSwimlane(cell) && !getModel().isSubProcess(cell) && !isSubChoreography(cell)) {
			return false;
		}
		if (getModel().isGroupArtifact(cells[0]) && !getModel().isSubProcess(cell) && !isSubChoreography(cell)) {
			return false;
		}
		if ((isChoreography(cells[0]) || isSubChoreography(cells[0]))
				&& (!getModel().isChoreographySubprocess(cell) || getModel().isChoreographySubprocess(cell) && model.isAncestor(cells[0], cell))) {
			return false;
		}
		if (!getModel().isChoreographyParticipant(cells[0]) && !getModel().isChoreographySubprocess(cells[0]) && !getModel().isChoreographyTask(cells[0])
				&& (isChoreography(cell) || isSubChoreography(cell))) {
			return false;
		}
		if (!getModel().isGroupArtifact(cells[0]) && !getModel().isEvent(cells[0]) && !getModel().isGateway(cells[0]) && !getModel().isMessage(cells[0])
				&& !isChoreography(cells[0]) && !isSubChoreography(cells[0]) && getModel().isChoreographySubprocess(cell)) {
			return false;
		}
		if (cells != null) {
			for (int i = 0; i < cells.length; i++) {
				if (isSubChoreography(cells[i]) && getModel().isChoreographySubprocess(cell) && model.isAncestor(cells[i], cell))
					return false;
				if (getModel().isSubProcess(cells[i]) && getModel().isSubProcess(cell) && model.isAncestor(cells[i], cell))
					return false;
				if (isSwimlane(cells[i]) && isSwimlane(cell) && model.isAncestor(cells[i], cell))
					return false;
			}
		}

		if (!isPlane(cell) && getModel().isConversationNode(cells[0])) {
			return false;
		}
		if (!getModel().isMessageFlow(cell) && !isPlane(cell) && getModel().isMessage(cells[0])) {
			return false;
		}
		if (getModel().isMessageFlow(cell) && model.getChildCount(cell) > 0) {
			return false;
		}
		return cell != null && cells != null && cell != cells[0]
				&& ((isSplitEnabled() && isSplitTarget(cell, cells)) || getModel().isMessageFlow(cell) && getModel().isMessage(cells[0])
						|| (!model.isEdge(cell) && (isSwimlane(cell) || getModel().isTask(cell) && getModel().isIntermediateEvent(cells[0])
								|| getModel().isCallActivity(cell) && getModel().isIntermediateEvent(cells[0]) || getModel().isSubProcess(cell)
								|| getModel().isChoreographySubprocess(cell) || (model.getChildCount(cell) > 0 && !isCellCollapsed(cell)))));
	}

	public Object getDropTarget(Object[] cells, Point pt, Object cell) {
		if (!isSwimlaneNesting()) {
			for (int i = 0; i < cells.length; i++) {
				if (isSwimlane(cells[i])) {
					return null;
				}
			}
		}

		if (getModel().isGroupArtifact(cell)) {
			cell = getSwimlaneAt(pt.x, pt.y, null);
		}

		// FIXME the else below does nothing if swimlane is null
		Object swimlane = null; // getSwimlaneAt(pt.x, pt.y);

		if (cell == null) {
			cell = swimlane;
		}
		/*
		 * else if (swimlane != null) { // Checks if the cell is an ancestor of the swimlane // under the mouse and uses
		 * the swimlane in that case Object tmp = model.getParent(swimlane);
		 * 
		 * while (tmp != null && isSwimlane(tmp) && tmp != cell) { tmp = model.getParent(tmp); }
		 * 
		 * if (tmp == cell) { cell = swimlane; } }
		 */

		while (cell != null && !isValidDropTarget(cell, cells) && model.getParent(cell) != model.getRoot()) {
			cell = model.getParent(cell);
		}

		return (model.getParent(cell) != model.getRoot() && !mxUtils.contains(cells, cell)) ? cell : null;
	};

	public boolean isSplitTarget(Object target, Object[] cells) {
		if (getModel().isMessageFlow(target) || isCompensationAssociation(target) || getModel().isDataAssociation(target) || getModel().isAssociation(target)) {
			return false;
		}
		if (cells == null || cells.length != 1 || getModel().isArtifact(cells[0]) || isSwimlane(cells[0]) || getModel().isStartEvent(cells[0])
				|| getModel().isEndEvent(cells[0]) || getModel().isDataObject(cells[0]) || getModel().isDataInput(cells[0]) || getModel().isDataOutput(cells[0])
				|| getModel().isDataStore(cells[0])) {
			return false;
		}
		return super.isSplitTarget(target, cells);

	}

	public Object splitEdge(Object edge, Object[] cells, double dx, double dy) {
		if (getModel().isMessage(cells[0])) {
			return null;
		}
		if (getModel().isSubProcess(cells[0])) {
			mxGeometry geo = ((mxICell) cells[0]).getGeometry();
			geo.setAlternateBounds(new mxRectangle(0, 0, Constants.ACTIVITY_WIDTH, Constants.ACTIVITY_HEIGHT));
			model.setGeometry(cells[0], geo);
			foldCells(true, false, new Object[] { cells[0] });
		}

		if (Constants.SETTINGS.getProperty("labelWrap", "0").equals("1")) {
			model.setStyle(cells[0], model.getStyle(cells[0]) + ";whiteSpace=wrap;");
			GraphUtils.setElementStyles(this, cells[0], "whiteSpace");
		}

		Object cellParent, redgeParent, ledgeParent;
		cellParent = redgeParent = ledgeParent = model.getParent(edge);
		Object source = model.getTerminal(edge, true);
		Object srcParent = model.getParent(source);
		Object srcPool = getModel().getParentPool(srcParent);
		Object target = model.getTerminal(edge, false);
		Object tgtParent = model.getParent(target);
		Object tgtPool = getModel().getParentPool(tgtParent);
		if (srcPool == tgtPool && srcParent != tgtParent && getModel().isLane(srcParent) && getModel().isLane(tgtParent)) {
			for (Object lane : GraphUtils.getAllLeafLanes(this, srcPool)) {
				if (GraphUtils.getCellAbsoluteGeometry(getModel(), lane).contains(dx, dy)) {
					cellParent = lane;
					if (srcParent == lane) {
						ledgeParent = lane;
					}
					if (tgtParent == lane) {
						redgeParent = lane;
					}
					break;
				}
			}
		}
		model.beginUpdate();
		try {
			cellsMoved(cells, dx, dy, false);
			cellsAdded(cells, cellParent, model.getChildCount(cellParent), null, null, true);
			Object leftEdge = cloneCells(new Object[] { edge })[0];
			Object rightEdge = cloneCells(new Object[] { edge })[0];
			cellsAdded(new Object[] { leftEdge }, ledgeParent, model.getChildCount(ledgeParent), source, cells[0], false);
			cellsAdded(new Object[] { rightEdge }, redgeParent, model.getChildCount(redgeParent), cells[0], target, false);
			removeCells(new Object[] { edge }, true);
			fireEvent(new mxEventObject(mxEvent.SPLIT_EDGE, "edge", edge, "cells", cells, "dx", dx, "dy", dy));
		} finally {
			model.endUpdate();
		}

		return edge;
	}

	public mxRectangle getBoundsForGroup(Object group, Object[] children, double border) {
		mxRectangle result = getBoundingBoxFromGeometry(children);

		if (result != null) {
			if (isSwimlane(group)) {
				mxRectangle size = getStartSize(group);

				result.setX(result.getX() - size.getWidth());
				result.setY(result.getY() - size.getHeight());
				result.setWidth(result.getWidth() + size.getWidth());
				result.setHeight(result.getHeight() + size.getHeight());
			} else if (getModel().isSubProcess(group)) {
				if (result.getWidth() <= Constants.FOLDED_SUBPROCESS_WIDTH) {
					result.setWidth(Constants.FOLDED_SUBPROCESS_WIDTH);
				}
				if (result.getHeight() <= Constants.FOLDED_SUBPROCESS_HEIGHT) {
					result.setY(result.getY() - (Constants.FOLDED_SUBPROCESS_HEIGHT - result.getHeight()) / 2);
					result.setHeight(Constants.FOLDED_SUBPROCESS_HEIGHT);
				}
			}

			// Adds the border
			result.setX(result.getX() - border);
			result.setY(result.getY() - border);
			result.setWidth(result.getWidth() + 2 * border);
			result.setHeight(result.getHeight() + 2 * border);
		}

		return result;
	}

	public Object groupCells(Object group, double border, Object[] cells) {
		if (cells == null) {
			cells = mxUtils.sortCells(getSelectionCells(), true);
		}

		cells = getCellsForGroup(cells);

		if (group == null) {
			group = createGroupCell(cells);
		}

		mxRectangle bounds = getBoundsForGroup(group, cells, border);

		if (cells.length > 0 && bounds != null) {
			// Uses parent of group or previous parent of first child
			Object parent = model.getParent(group);

			if (parent == null) {
				parent = model.getParent(cells[0]);
			}

			model.beginUpdate();
			try {
				// Checks if the group has a geometry and
				// creates one if one does not exist
				if (getCellGeometry(group) == null) {
					model.setGeometry(group, new mxGeometry());
				}

				// Adds the children into the group and moves
				// int index = model.getChildCount(group);
				// cellsAdded(cells, group, index, null, null, false);
				// cellsMoved(cells, -bounds.getX(), -bounds.getY(), false, true);

				// Adds the group into the parent and resizes
				int index = model.getChildCount(parent);
				cellsAdded(new Object[] { group }, parent, index, null, null, false, false);
				cellsResized(new Object[] { group }, new mxRectangle[] { bounds });

				// ==============start==============
				for (Object cell : cells) {
					if (model.isVertex(cell)) {
						List<Object> edges = Arrays.asList(getConnections(cell));
						for (Object edge : edges) {
							String id = ((mxCell) edge).getId();
							Object source = model.getTerminal(edge, true);
							Object target = model.getTerminal(edge, false);
							if (!Arrays.asList(cells).contains(source)) {
								model.setTerminal(edge, group, false);
								Object value = model.getValue(target);
								if (value instanceof FlowNode) {
									((FlowNode) value).removeIncoming(id);
								}
							} else if (!Arrays.asList(cells).contains(target)) {
								model.setTerminal(edge, group, true);
								Object value = model.getValue(source);
								if (value instanceof FlowNode) {
									((FlowNode) value).removeOutgoing(id);
								}
							}
						}
					}
				}
				// ==============end================

				fireEvent(new mxEventObject(mxEvent.GROUP_CELLS, "group", group, "cells", cells, "border", border));
			} finally {
				model.endUpdate();
			}
		}

		return group;
	}

	public Object[] getCellsForGroup(Object[] cells) {
		List<Object> result = new ArrayList<Object>(cells.length);

		if (cells.length > 0) {
			Object parent = model.getParent(cells[0]);
			result.add(cells[0]);

			// Filters selection cells with the same parent
			for (int i = 1; i < cells.length; i++) {
				if (model.getParent(cells[i]) == parent) {
					result.add(cells[i]);
				}
			}
		}

		Set<Object> tmp = new HashSet<Object>();
		for (Object cell : result) {
			if (model.isEdge(cell)) {
				if (!result.contains(model.getTerminal(cell, true)) || !result.contains(model.getTerminal(cell, false))) {
					tmp.add(cell);
				}
			}
		}
		result.removeAll(tmp);

		Set<Object> addEdges = new HashSet<Object>();
		for (Object cell : result) {
			if (model.isVertex(cell)) {
				List<Object> edges = Arrays.asList(getConnections(cell));
				for (Object edge : edges) {
					Object source = model.getTerminal(edge, true);
					Object target = model.getTerminal(edge, false);
					if (result.contains(source) && result.contains(target) && !result.contains(edge)) {
						addEdges.add(edge);
					}
				}
			}
		}

		result.addAll(addEdges);

		return result.toArray();
	}

	public Object createGroupCell(Object[] cells) {
		mxGeometry geo = new mxGeometry();
		geo.setAlternateBounds(new mxRectangle(0, 0, 85, 55));
		mxCell group = new mxCell(new SubProcess(Resources.getString("subProcess.text")), geo, "subProcess");
		group.setVertex(true);
		return group;
	}

	public Object[] ungroupCells(Object[] cells) {
		List<Object> result = new ArrayList<Object>();

		model.beginUpdate();
		try {
			Object[] children = mxGraphModel.getChildren(model, cells[0]);
			if (children != null && children.length > 0) {
				// Object parent = model.getParent(cells[0]);
				// int index = model.getChildCount(parent);
				// cellsAdded(children, parent, index, null, null, true);
				result.addAll(Arrays.asList(children));
			}
			cellsRemoved(cells);
			fireEvent(new mxEventObject(mxEvent.UNGROUP_CELLS, "cells", cells));
		} finally {
			model.endUpdate();
		}

		return result.toArray();
	}

	public Object[] foldCells(boolean collapse, boolean recurse, Object[] cells) {
		if (cells == null) {
			cells = getFoldableCells(getSelectionCells(), collapse);
			if (cells == null || cells.length < 1)
				return null;
		}

		model.beginUpdate();
		try {
			if (getModel().isSubProcess(cells[0]) || getModel().isChoreographySubprocess(cells[0])) {
				Object[] selectedCells = cells;
				if (getModel().isCollapsedSubProcess(cells[0])) {
					if (isSubChoreography(cells[0])) {
						selectedCells = new Object[] { GraphUtils.getChoreographyActivity(getModel(), cells[0]) };
					}
					setCellStyles(mxConstants.STYLE_SPACING_TOP, "5", selectedCells);
					setCellStyles(mxConstants.STYLE_SPACING_LEFT, "15", selectedCells);
					setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_LEFT, selectedCells);
					setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_TOP, selectedCells);
					if (getAttechedEventCount(cells[0]) > 0) {
						mxCell subflow = (mxCell) cells[0];
						for (Object eventCell : getAttechedEvents(subflow)) {
							mxGeometry eventGeo = (mxGeometry) model.getGeometry(eventCell).clone();
							mxRectangle alterBounds = eventGeo.getAlternateBounds();
							if (alterBounds != null) {
								alterBounds.setX(eventGeo.getOffset().getX());
								alterBounds.setY(eventGeo.getOffset().getY());
								mxPoint offset = new mxPoint(alterBounds.getHeight(), alterBounds.getWidth());
								eventGeo.setOffset(offset);
								model.setGeometry(eventCell, eventGeo);
							}
						}
					}
				} else {
					if (isSubChoreography(cells[0])) {
						selectedCells = new Object[] { GraphUtils.getChoreographyActivity(getModel(), cells[0]) };
					}
					setCellStyles(mxConstants.STYLE_SPACING_TOP, "2", selectedCells);
					setCellStyles(mxConstants.STYLE_SPACING_LEFT, "0", selectedCells);
					setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_CENTER, selectedCells);
					setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_MIDDLE, selectedCells);

					if (getAttechedEventCount(cells[0]) > 0) {
						mxCell subflow = (mxCell) cells[0];
						mxGeometry geo = subflow.getGeometry();
						mxRectangle rect = geo.getAlternateBounds();
						if (rect != null && (rect.getHeight() <= 65 || rect.getWidth() <= 95)) {
							rect.setHeight(65);
							rect.setWidth(95);
							geo.setAlternateBounds(rect);
							model.setGeometry(subflow, geo);
						}
						for (Object eventCell : getAttechedEvents(subflow)) {
							mxGeometry eventGeo = (mxGeometry) model.getGeometry(eventCell).clone();
							Point offset = null;
							mxRectangle alterBounds = eventGeo.getAlternateBounds();
							if (alterBounds == null) {
								alterBounds = new mxRectangle();
								alterBounds.setHeight(eventGeo.getOffset().getX());
								alterBounds.setWidth(eventGeo.getOffset().getY());
								if (eventGeo.getX() == 1 || eventGeo.getY() == 0 && eventGeo.getOffset().getX() < 0) {
									alterBounds.setX(eventGeo.getOffset().getX());
									alterBounds.setY(10);
								} else if (eventGeo.getY() == 1 || eventGeo.getX() == 0 && eventGeo.getOffset().getY() < 0) {
									alterBounds.setX(50);
									alterBounds.setY(eventGeo.getOffset().getY());
								}
								offset = alterBounds.getPoint();
								eventGeo.setAlternateBounds(alterBounds);
							} else {
								alterBounds.setWidth(eventGeo.getOffset().getY());
								alterBounds.setHeight(eventGeo.getOffset().getX());
								offset = eventGeo.getAlternateBounds().getPoint();
							}
							eventGeo.setOffset(new mxPoint(offset));
							model.setGeometry(eventCell, eventGeo);
						}
					}
				}
			} else if (isSwimlane(cells[0])) {
				boolean horizontal = true;
				toggleCellStyles(mxConstants.STYLE_HORIZONTAL, horizontal, cells);

				mxGeometry geo = model.getGeometry(cells[0]);
				mxRectangle rect = geo.getAlternateBounds();
				if (rect == null) {
					if (isVerticalSwimlane(cells[0])) {
						rect = new mxRectangle(geo.getX(), geo.getY(), collapse ? Constants.SWIMLANE_SIZE / 3 : getMinSwimlaneSize(cells[0]), geo.getHeight());
						geo.setAlternateBounds(rect);
						model.setGeometry(cells[0], geo);
					} else {
						rect = new mxRectangle(geo.getX(), geo.getY(), geo.getWidth(), collapse ? Constants.SWIMLANE_SIZE / 3 : getMinSwimlaneSize(cells[0]));
						geo.setAlternateBounds(rect);
						model.setGeometry(cells[0], geo);
					}
				}
			}
			cellsFolded(cells, collapse, recurse);
			fireEvent(new mxEventObject(mxEvent.FOLD_CELLS, "cells", cells, "collapse", collapse, "recurse", recurse));
		} finally {
			model.endUpdate();
		}

		return cells;
	}

	public void cellsFolded(Object[] cells, boolean collapse, boolean recurse) {
		if (cells != null && cells.length > 0) {
			model.beginUpdate();
			try {
				for (int i = 0; i < cells.length; i++) {
					if (collapse != isCellCollapsed(cells[i])) {
						// ==============start==============
						if (!getModel().isSubProcess(cells[i]) && !getModel().isChoreographySubprocess(cells[i])) {
							model.setCollapsed(cells[i], collapse);
						}
						// ==============end================
						swapBounds(cells[i], collapse);

						if (isExtendParent(cells[i])) {
							extendParent(cells[i]);
						}

						// ==============start==============
						if (getModel().isExpandedSubProcess(cells[i])) {
							for (Object cell : this.getChildVertices(cells[i])) {
								if (isExtendParent(cell)) {
									extendParent(cell);
								}
							}
						}
						// ==============end================

						if (recurse) {
							Object[] children = mxGraphModel.getChildren(model, cells[i]);
							cellsFolded(children, collapse, recurse);
						}
					}
				}

				fireEvent(new mxEventObject(mxEvent.CELLS_FOLDED, "cells", cells, "collapse", collapse, "recurse", recurse));
			} finally {
				model.endUpdate();
			}
		}
	}

	public void cellsRemoved(Object[] cells) {
		if (cells != null && cells.length > 0) {
			model.beginUpdate();
			try {
				for (int i = 0; i < cells.length; i++) {

					Collection<Object> cellSet = new HashSet<Object>();
					cellSet.addAll(Arrays.asList(cells));
					Object[] edges = getConnections(cells[i]);

					// removes edges which are not in cells
					for (int j = 0; j < edges.length; j++) {
						if (!cellSet.contains(edges[j])) {
							removeCells(new Object[] { edges[j] }, true);
						}
					}

					// merge edges
					if (Constants.SETTINGS.getProperty("autoMergeEdges", "1").equals("1") && edges.length == 2 && getModel().isSequenceFlow(edges[0])
							&& getModel().isSequenceFlow(edges[1])) {
						Object source = null;
						Object target = null;
						Object edge = null;
						Object parent = null;
						if (model.getTerminal(edges[0], false) == cells[i] && model.getTerminal(edges[1], true) == cells[i]) {
							source = model.getTerminal(edges[0], true);
							target = model.getTerminal(edges[1], false);
							parent = model.getParent(edges[0]);
							edge = cloneCells(new Object[] { edges[0] })[0];
						} else if (model.getTerminal(edges[0], true) == cells[i] && model.getTerminal(edges[1], false) == cells[i]) {
							source = model.getTerminal(edges[1], true);
							target = model.getTerminal(edges[0], false);
							parent = model.getParent(edges[1]);
							edge = cloneCells(new Object[] { edges[1] })[0];
						}
						if (edge != null && cells.length == 3) {
							cellsAdded(new Object[] { edge }, parent, model.getChildCount(parent), source, target, false);
						}
					}

					model.remove(cells[i]);
				}

				fireEvent(new mxEventObject(mxEvent.CELLS_REMOVED, "cells", cells));
			} finally {
				model.endUpdate();
			}
		}
	}

	public void cellsResized(Object[] cells, mxRectangle[] bounds) {
		if (cells != null && bounds != null && cells.length == bounds.length) {
			model.beginUpdate();
			try {
				for (int i = 0; i < cells.length; i++) {
					mxRectangle tmp = bounds[i];
					mxGeometry geo = model.getGeometry(cells[i]);

					if (geo != null && (geo.getX() != tmp.getX() || geo.getY() != tmp.getY() || geo.getWidth() != tmp.getWidth()
							|| geo.getHeight() != tmp.getHeight())) {
						geo = (mxGeometry) geo.clone();

						if (geo.isRelative()) {
							mxPoint offset = geo.getOffset();

							if (offset != null) {
								offset.setX(offset.getX() + tmp.getX());
								offset.setY(offset.getY() + tmp.getY());
							}
						} else {
							geo.setX(tmp.getX());
							geo.setY(tmp.getY());
						}

						geo.setWidth(tmp.getWidth());
						geo.setHeight(tmp.getHeight());

						if (!geo.isRelative() && model.isVertex(cells[i]) && !isAllowNegativeCoordinates()) {
							geo.setX(Math.max(0, geo.getX()));
							geo.setY(Math.max(0, geo.getY()));
						}

						model.setGeometry(cells[i], geo);

						if (isExtendParent(cells[i])) {
							extendParent(cells[i]);
						}
						// ==============start==============
						geo = (mxGeometry) geo.clone();
						if (isSwimlane(cells[i]) || getModel().isExpandedSubProcess(cells[i])) {
							for (Object cell : this.getChildVertices(cells[i])) {
								Rectangle area = getCellContainmentArea(cell);
								Rectangle rect = model.getGeometry(cell).getRectangle();
								if (area != null && !area.contains(rect)) {
									geo.setWidth(Math.max(geo.getWidth(), rect.getX() + rect.getWidth() + 20));
									geo.setHeight(Math.max(geo.getHeight(), rect.getY() + rect.getHeight() + 20));
								}
							}
						}
						model.setGeometry(cells[i], geo);
						// ==============end================
					}
				}

				if (isResetEdgesOnResize()) {
					resetEdges(cells);
				}

				// RENAME BOUNDSARRAY TO BOUNDS
				fireEvent(new mxEventObject(mxEvent.CELLS_RESIZED, "cells", cells, "bounds", bounds));
			} finally {
				model.endUpdate();
			}
		}
	}

	public Object[] moveCells(Object[] cells, double dx, double dy, boolean clone, Object target, Point location) {
		// ==============start==============
		Object previous_parent = null;
		if (clone && cells.length == 1 && (getModel().isBoundaryEvent(cells[0]) || getModel().isAttachedMessage(cells[0]))) {
			return null;
		}
		for (Object cell : cells) {
			Object parent = model.getParent(cell);
			// parent == null means dragged from palette or pasted from clipboard
			// parent != null means moved from other place
			if (parent != null && (target == null ? getDefaultParent() : target) != parent) {
				Object value = getModel().getValue(cell);
				if (value instanceof Lane) {
					return null;
				}
			}
		}

		// all moved cells must be in the same swimlane
		Object swimlane = null;
		for (Object cell : cells) {
			if (swimlane == null) {
				swimlane = getParentSwimlane(cell);
			} else if (swimlane != getParentSwimlane(cell)) {
				return null;
			}
		}

		// cannot move only edges
		boolean onlyEdge = true;
		for (Object cell : cells) {
			if (model.isVertex(cell)) {
				onlyEdge = false;
				break;
			}
		}
		if (onlyEdge) {
			return null;
		}

		boolean returnEmpty = false;

		for (int i = 0; i < cells.length; i++) {
			if (clone && model.getChildCount(cells[i]) > 0 && (isChoreography(cells[i]) || isSubChoreography(cells[i]))) {
				JOptionPane.showMessageDialog(null, Resources.getString("WarningCopyPasteNotApplicableForChoreography.text"),
						Resources.getString("notApplicable.Dialog.title"), JOptionPane.WARNING_MESSAGE);
				return null;
			}
			if (clone && model.getChildCount(cells[i]) > 0 && isSwimlane(cells[i])) {
				JOptionPane.showMessageDialog(null, Resources.getString("WarningCopyPasteNotApplicableForSwimlane.text"),
						Resources.getString("notApplicable.Dialog.title"), JOptionPane.WARNING_MESSAGE);
				return null;
			}
			if (clone && model.getParent(cells[i]) != null && (getModel().isDataInput(cells[i]) || (getModel().isDataOutput(cells[i])))) {
				JOptionPane.showMessageDialog(null, Resources.getString("WarningInvalidOperation.text"),
						Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
				return null;
			}
			Object[] edges = getConnections(cells[i]);
			Set<Object> movedEdges = new HashSet<Object>(Arrays.asList(edges));
			Set<Object> movedCells = new HashSet<Object>(Arrays.asList(cells));
			for (Object movedCell : cells) {
				if (getAttechedEventCount(movedCell) > 0) {
					for (Object event : getAttechedEvents(movedCell)) {
						movedEdges.addAll(new HashSet<Object>(Arrays.asList(getConnections(event))));
						movedCells.add(event);
					}
				}
			}
			if (!getModel().isBoundaryEvent(cells[i]) && !movedEdges.isEmpty()) {
				Object moveTarget = target == null ? getDefaultParent() : target;
				while (getModel().isLane(moveTarget)) {
					moveTarget = getParentCell((mxCell) moveTarget);
				}
				for (Object edge : movedEdges) {
					Object src = model.getTerminal(edge, true);
					if (src == null) {
						continue;
					}
					Object srcParent = getParentCell((mxCell) src);
					while (getModel().isLane(srcParent)) {
						srcParent = getParentCell((mxCell) srcParent);
					}
					Object tgt = model.getTerminal(edge, false);
					if (tgt == null) {
						continue;
					}
					Object tgtParent = getParentCell((mxCell) tgt);
					while (getModel().isLane(tgtParent)) {
						tgtParent = getParentCell((mxCell) tgtParent);
					}
					if (getModel().isSequenceFlow(edge)) {
						if ((!movedCells.contains(src) || !movedCells.contains(tgt)) && (srcParent != moveTarget || tgtParent != moveTarget)) {
							JOptionPane.showMessageDialog(null, Resources.getString("WarningInvalidOperation.text"),
									Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
							return null;
						}
					} else if (getModel().isAssociation(edge)) {
						if ((!movedCells.contains(src) || !movedCells.contains(tgt)) && movedCells.contains(edge)) {
							return null;
						}
					} else if (getModel().isMessageFlow(edge)) {
						if (movedCells.contains(src) && (srcParent != moveTarget) || movedCells.contains(tgt) && (tgtParent != moveTarget)) {
							return null;
						}
					}
				}
			}

			Object parent = model.getParent(cells[i]);
			if (previous_parent == null) {
				previous_parent = parent;
			} else if (previous_parent != parent) {
				return null;
			} else if (!clone && (target == null ? getDefaultParent() : target) != parent) {
				returnEmpty = true;
			}

			if (getModel().isEventSubProcess(target)) {
				if (getModel().isStartEvent(cells[i])) {
					if (hasStartEvent(target) && model.getParent(cells[i]) != target) {
						JOptionPane.showMessageDialog(null, Resources.getString("WarningEventSubProcessMustHaveOneAndOnlyOneStartEvent.text"),
								Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
						return null;
					}
				}
			}
			if (getModel().isStartEvent(cells[i]) && getModel().isEventSubProcess(model.getParent(cells[i])) && model.getParent(cells[i]) != target) {
				JOptionPane.showMessageDialog(null, Resources.getString("WarningEventSubProcessMustHaveOneAndOnlyOneStartEvent.text"),
						Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
				return null;
			}
			if (hasElementNotAllowedInChoreography()) {
				if (isChoreography(cells[i]) || isSubChoreography(cells[i])) {
					JOptionPane.showMessageDialog(null, Resources.getString("WarningOnlyEventGatewayArtifactAndPoolAreAllowedInChoreography.text"),
							Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
					return null;
				}
			}

			if (hasElementNotAllowedInConversation()) {
				if (getModel().isConversationNode(cells[i])) {
					JOptionPane.showMessageDialog(null, Resources.getString("WarningOnlyParticipantsAreAllowedInConversation.text"),
							Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
					return null;
				}
			}

			if (hasChoreography()) {
				if (isElementNotAllowedInChoreography(cells[i]) && !isSwimlane(target) && !getModel().isSubProcess(target)
						|| isSwimlane(cells[i]) && isSwimlane(target)) {
					JOptionPane.showMessageDialog(null, Resources.getString("WarningOnlyEventGatewayArtifactAndPoolAreAllowedInChoreography.text"),
							Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
					return null;
				}
			}

			if (hasConversation()) {
				if (isElementNotAllowedInConversation(cells[i]) && !isSwimlane(target) && !getModel().isSubProcess(target)
						|| isSwimlane(cells[i]) && isSwimlane(target)) {
					JOptionPane.showMessageDialog(null, Resources.getString("WarningOnlyParticipantsAreAllowedInConversation.text"),
							Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
					return null;
				}
			}

			if (getModel().isCancelEndEvent(cells[i]) && !getModel().isTransactionSubProcess(target)) {
				JOptionPane.showMessageDialog(null, Resources.getString("WarningCancelEndEventCanOnlyBeUsedWithinTranSubProcess.text"),
						Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
				return null;
			}

			if (getModel().isAdhocSubProcess(target)) {
				if (getModel().isStartEvent(cells[i])) {
					JOptionPane.showMessageDialog(null, Resources.getString("WarningStartEventMustNotBeUsedInAdHocSubProcess.text"),
							Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
					return null;
				}
				if (getModel().isEndEvent(cells[i])) {
					JOptionPane.showMessageDialog(null, Resources.getString("WarningEndEventMustNotBeUsedInAdHocSubProcess.text"),
							Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
					return null;
				}
			}

			if (getModel().isSubProcess(target)) {
				if (getModel().isDataInput(cells[i]) || getModel().isDataOutput(cells[i])) {
					JOptionPane.showMessageDialog(null, Resources.getString("WarningSubProcessMustNotDefineDataInputsOutputsDirectly.text"),
							Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
					return null;
				}
			}
			previous_parent = model.getParent(cells[i]);
			if (isSwimlane(cells[i])) {
				if (target == null || isPlane(target)) {
					((mxCell) cells[i]).setConnectable(true);
				} else if (isSwimlane(target)) {
					if ((isVerticalSwimlane(cells[i]) && !isVerticalSwimlane(target)) || (!isVerticalSwimlane(cells[i]) && isVerticalSwimlane(target))) {
						return null;
					}
					((mxCell) cells[i]).setConnectable(false);
				}
			} else {

				if (clone && model.isEdge(cells[i])) {
					mxCell flow = (mxCell) cells[i];
					if (!movedCells.contains(flow.getSource()) || !movedCells.contains(flow.getTarget())) {
						return null;
					}
				}

				if (getModel().isBoundaryEvent(cells[i]) && target != model.getParent(cells[i])) {
					target = model.getParent(cells[i]);
				}

				if ((getModel().isTask(target) || getModel().isCallActivity(target) && target != getCurrentRoot() || getModel().isCollapsedSubProcess(target))
						&& getModel().isEvent(cells[i]) && !getModel().isBoundaryEvent(cells[i])) {
					if (getAttechedEventCount(target) < 4) {
						mxCell subflow = (mxCell) target;
						mxGeometry geo = subflow.getGeometry();
						if (geo.getWidth() <= Constants.ACTIVITY_WIDTH) {
							geo.grow(5);
							getModel().setGeometry(target, geo);
						}
					}
				}
			}
		}
		if (returnEmpty) {
			return new Object[] {};
		}
		// ==============end================
		if (cells != null && (dx != 0 || dy != 0 || clone || target != null)) {
			model.beginUpdate();
			try {
				if (clone) {
					cells = cloneCells(cells, isCloneInvalidEdges());

					if (target == null) {
						target = getDefaultParent();
					}
				}

				// Need to disable allowNegativeCoordinates if target not null
				// to
				// allow for temporary negative numbers until cellsAdded is
				// called.
				boolean previous = isAllowNegativeCoordinates();

				if (target != null) {
					setAllowNegativeCoordinates(true);
				}

				cellsMoved(cells, dx, dy, !clone && isDisconnectOnMove() && isAllowDanglingEdges());

				setAllowNegativeCoordinates(previous);

				if (target != null) {
					// ==============start==============
					boolean changeParent = false;
					Set<Object> parents = new HashSet<Object>(Arrays.asList(cells));
					parents.add(target);
					for (Object cell : cells) {
						if (!parents.contains(model.getParent(cell))) {
							changeParent = true;
							break;
						}
					}
					if (changeParent) {
						Integer index = model.getChildCount(target);
						cellsAdded(cells, target, index, null, null, true);
					} else {
					}

					setSelectionCells(cells);
					Point offset = new Point(1, 1);
					while (offset.x != 0 || offset.y != 0) {
						for (Object cell : cells) {
							extendParent(cell);
							offset = constrainChild(cell);
							if (offset.x != 0 || offset.y != 0) {
								break;
							}
						}
					}
					// ==============end================
				}

				fireEvent(new mxEventObject(mxEvent.MOVE_CELLS, "cells", cells, "dx", dx, "dy", dy, "clone", clone, "target", target, "location", location));
			} finally {
				model.endUpdate();
			}
		}

		return cells;
	}

	public Object[] alignCells(String align, Object[] cells, Object param) {
		if (cells == null) {
			cells = getSelectionCells();
		}

		if (cells != null && cells.length > 1) {
			Object parent = model.getParent(cells[0]);
			// Finds the required coordinate for the alignment
			if (param == null) {
				for (int i = 0; i < cells.length; i++) {
					mxGeometry geo = getCellGeometry(cells[i]);

					if (geo != null && !model.isEdge(cells[i]) && model.getParent(cells[i]) == parent && !getModel().isBoundaryEvent(cells[i])
							&& !getModel().isAttachedMessage(cells[i]) && !getModel().isChoreographyTask(cells[i])
							&& !getModel().isChoreographySubprocess(cells[i]) && !getModel().isChoreographyParticipant(cells[i])) {
						if (param == null) {
							if (align == null || align.equals(mxConstants.ALIGN_LEFT)) {
								param = geo.getX();
							} else if (align.equals(mxConstants.ALIGN_CENTER)) {
								param = geo.getX() + geo.getWidth() / 2;
								break;
							} else if (align.equals(mxConstants.ALIGN_RIGHT)) {
								param = geo.getX() + geo.getWidth();
							} else if (align.equals(mxConstants.ALIGN_TOP)) {
								param = geo.getY();
							} else if (align.equals(mxConstants.ALIGN_MIDDLE)) {
								param = geo.getY() + geo.getHeight() / 2;
								break;
							} else if (align.equals(mxConstants.ALIGN_BOTTOM)) {
								param = geo.getY() + geo.getHeight();
							}
						} else {
							double tmp = Double.parseDouble(String.valueOf(param));

							if (align == null || align.equals(mxConstants.ALIGN_LEFT)) {
								param = Math.min(tmp, geo.getX());
							} else if (align.equals(mxConstants.ALIGN_RIGHT)) {
								param = Math.max(tmp, geo.getX() + geo.getWidth());
							} else if (align.equals(mxConstants.ALIGN_TOP)) {
								param = Math.min(tmp, geo.getY());
							} else if (align.equals(mxConstants.ALIGN_BOTTOM)) {
								param = Math.max(tmp, geo.getY() + geo.getHeight());
							}
						}
					}
				}
			}

			// Aligns the cells to the coordinate
			model.beginUpdate();
			try {
				double tmp = Double.parseDouble(String.valueOf(param));

				for (int i = 0; i < cells.length; i++) {
					mxGeometry geo = getCellGeometry(cells[i]);

					if (geo != null && !model.isEdge(cells[i]) && model.getParent(cells[i]) == parent && !getModel().isBoundaryEvent(cells[i])
							&& !getModel().isAttachedMessage(cells[i]) && !getModel().isChoreographyTask(cells[i])
							&& !getModel().isChoreographySubprocess(cells[i]) && !getModel().isChoreographyParticipant(cells[i])) {
						geo = (mxGeometry) geo.clone();

						if (align == null || align.equals(mxConstants.ALIGN_LEFT)) {
							geo.setX(tmp);
						} else if (align.equals(mxConstants.ALIGN_CENTER)) {
							geo.setX(tmp - geo.getWidth() / 2);
						} else if (align.equals(mxConstants.ALIGN_RIGHT)) {
							geo.setX(tmp - geo.getWidth());
						} else if (align.equals(mxConstants.ALIGN_TOP)) {
							geo.setY(tmp);
						} else if (align.equals(mxConstants.ALIGN_MIDDLE)) {
							geo.setY(tmp - geo.getHeight() / 2);
						} else if (align.equals(mxConstants.ALIGN_BOTTOM)) {
							geo.setY(tmp - geo.getHeight());
						}

						model.setGeometry(cells[i], geo);

						if (isResetEdgesOnMove()) {
							resetEdges(new Object[] { cells[i] });
						}
					}
				}

				fireEvent(new mxEventObject(mxEvent.ALIGN_CELLS, "cells", cells, "align", align));
			} finally {
				model.endUpdate();
			}
		}

		return cells;
	}

	public List<Object> findTreeRoots(Object parent, boolean isolate, boolean invert) {
		List<Object> roots = new ArrayList<Object>();

		if (parent != null) {
			int childCount = model.getChildCount(parent);
			Object best = null;
			int maxDiff = 0;

			for (int i = 0; i < childCount; i++) {
				Object cell = model.getChildAt(parent, i);

				if (model.isVertex(cell) && isCellVisible(cell)) {
					Object[] conns = getConnections(cell, (isolate) ? parent : null);
					int fanOut = 0;
					int fanIn = 0;

					for (int j = 0; j < conns.length; j++) {
						Object src = view.getVisibleTerminal(conns[j], true);

						if (src == cell) {
							fanOut++;
						} else {
							fanIn++;
						}
					}

					if ((invert && fanOut == 0 && fanIn > 0) || (!invert && fanIn == 0 && fanOut > 0)) {
						roots.add(0, cell);
					}

					int diff = (invert) ? fanIn - fanOut : fanOut - fanIn;

					if (diff > maxDiff) {
						maxDiff = diff;
						best = cell;
					}
					roots.addAll(Arrays.asList(getAttechedEvents(cell)));
				}
			}

			if (roots.isEmpty() && best != null) {
				roots.add(best);
			}
		}

		return roots;
	}

	public Object[] getSelectionCellsForChanges(List<mxUndoableChange> changes) {
		Set<Object> cells = new HashSet<Object>();
		Iterator<mxUndoableChange> it = changes.iterator();

		while (it.hasNext()) {
			Object change = it.next();

			if (change instanceof mxChildChange) {
				cells.add(((mxChildChange) change).getChild());
			} else if (change instanceof mxTerminalChange) {
				cells.add(((mxTerminalChange) change).getCell());
			} else if (change instanceof mxValueChange) {
				cells.add(((mxValueChange) change).getCell());
			} else if (change instanceof mxStyleChange) {
				cells.add(((mxStyleChange) change).getCell());
			} else if (change instanceof mxGeometryChange) {
				cells.add(((mxGeometryChange) change).getCell());
			} else if (change instanceof mxCollapseChange) {
				cells.add(((mxCollapseChange) change).getCell());
			} else if (change instanceof mxVisibleChange) {
				mxVisibleChange vc = (mxVisibleChange) change;

				if (vc.isVisible()) {
					cells.add(((mxVisibleChange) change).getCell());
				}
			}
		}

		return getModel().getTopmostCells(cells);
	}

	public Object[] getSelectionCells() {
		List<Object> cells = new ArrayList<Object>();
		for (Object cell : Arrays.asList(selectionModel.getCells())) {
			if (model.isVertex(cell)) {
				cells.add(0, cell);
			} else {
				cells.add(cell);
			}
		}
		return cells.toArray();
	}

	public void extendParent(Object cell) {
		if (cell != null && (!isSwimlane(cell) || getModel().isSubProcess(model.getParent(cell)))) {
			Object parent = model.getParent(cell);
			mxGeometry p = model.getGeometry(parent);

			if (parent != null && p != null && !isCellCollapsed(parent) && !isChoreography(parent) && !isSubChoreography(parent)) {
				mxGeometry geo = model.getGeometry(cell);

				if (geo != null) {
					if (isSwimlane(cell) && (p.getWidth() < geo.getWidth() || p.getHeight() < geo.getHeight())
							|| !isSwimlane(cell) && (p.getWidth() < geo.getX() + geo.getWidth() || p.getHeight() < geo.getY() + geo.getHeight())) {
						p = (mxGeometry) p.clone();

						if (isSwimlane(cell)) {
							p.setWidth(Math.max(p.getWidth(), geo.getWidth()) + Constants.SWIMLANE_START_POINT + 20);
							p.setHeight(Math.max(p.getHeight(), geo.getHeight()) + Constants.SWIMLANE_START_POINT + 20);
						} else {
							p.setWidth(Math.max(p.getWidth(), geo.getX() + geo.getWidth()) + 20);
							p.setHeight(Math.max(p.getHeight(), geo.getY() + geo.getHeight()) + 20);
						}

						cellsResized(new Object[] { parent }, new mxRectangle[] { p });
					}
				}
			}
		}
	}

	public Rectangle getCellContainmentArea(Object cell) {
		if (cell != null && !model.isEdge(cell)) {
			Object parent = model.getParent(cell);

			if (parent == getDefaultParent() || parent == getCurrentRoot()) {
				return getMaximumGraphBounds();
			} else if (parent != null && parent != getDefaultParent()) {
				mxGeometry g = model.getGeometry(parent);
				if (g != null) {
					double x = 0;
					double y = 0;
					double w = g.getWidth();
					double h = g.getHeight();

					if (isSwimlane(parent)) {
						mxRectangle size = getStartSize(parent);

						x = size.getWidth();
						w -= size.getWidth();
						y = size.getHeight();
						h -= size.getHeight();
					}

					return new mxRectangle(x + (isSwimlane(cell) ? 0 : 20), y + (isSwimlane(cell) ? 0 : 20), w, h).getRectangle();
				}
			}
		}

		return null;
	}

	public Point constrainChild(Object cell) {
		Point offset = new Point();
		if (cell != null && !getModel().isChoreographyTask(cell) && !getModel().isChoreographySubprocess(cell) && !getModel().isChoreographyParticipant(cell)) {
			mxGeometry geo = model.getGeometry(cell);
			Rectangle area = getCellContainmentArea(cell);

			if (geo != null && area != null) {
				offset = geo.getPoint();
				// Keeps child within the content area of the parent
				if (!geo.isRelative() && (geo.getX() < area.getX() || geo.getY() < area.getY() || area.getWidth() < geo.getX() + geo.getWidth()
						|| area.getHeight() < geo.getY() + geo.getHeight())) {
					double overlap = getOverlap(cell);

					if (area.getWidth() > 0) {
						geo.setX(Math.min(geo.getX(), area.getX() + area.getWidth() - (1 - overlap) * geo.getWidth()));
					}

					if (area.getHeight() > 0) {
						geo.setY(Math.min(geo.getY(), area.getY() + area.getHeight() - (1 - overlap) * geo.getHeight()));
					}

					geo.setX(Math.max(geo.getX(), area.getX() - geo.getWidth() * overlap));
					geo.setY(Math.max(geo.getY(), area.getY() - geo.getHeight() * overlap));
				}
				offset.setLocation(geo.getX() - offset.getX(), geo.getY() - offset.getY());
			}
		}

		// ==============start==============
		if (offset.x != 0 || offset.y != 0) {
			for (Object child : getSelectionCells()) {
				if (child != cell) {
					model.getGeometry(child).translate(offset.getX(), offset.getY());
				}
			}
			refresh();
		}
		// ==============end================

		return offset;
	}

	public boolean isCellConvertable(Object cell) {
		return !hasDataAssociationConnections(cell)
				&& (getModel().isEndEvent(cell) || getModel().isIntermediateCatchEvent(cell) || getModel().isIntermediateThrowEvent(cell)
						|| getModel().isTask(cell) || getModel().isCollapsedSubProcess(cell) && model.getChildCount(cell) == 0 || getModel().isGateway(cell));
	}

	public void resetSelection() {
		Object cell = selectionModel.getCell();
		selectionModel.clear();
		selectionModel.setCell(cell);
	}

	public String getCellValue(String id) {
		Object value = model.getValue(getModel().getCell(id));
		return value == null ? "" : value.toString();
	}

	public String adjustEdgeStyle(Object edge) {
		Object source = model.getTerminal(edge, true);
		Object target = model.getTerminal(edge, false);
		return adjustEdgeStyle(source, target, edge);
	}

	public String adjustEdgeStyle(Object source, Object target, Object edge) {
		String style = null;
		if (!getModel().hasSameParentPool(source, target) && !getModel().isConversationNode(source) && !getModel().isConversationNode(target)
				|| getModel().isPool(source) || getModel().isPool(target)) {
			if (getModel().isChoreographyParticipant(source)) {
				style = "messageFlow;startArrow=none";
			} else if (getModel().isChoreographyParticipant(target)) {
				style = "messageFlow;endArrow=none";
			} else {
				Object srcPool = getModel().getParentPool(source);
				Object tgtPool = getModel().getParentPool(target);
				if (isSwimlane(source) || isSwimlane(target)) {
					if (isVerticalSwimlane(source) || isVerticalSwimlane(target)) {
						style = "messageFlow;elbow=vertical";
					} else {
						style = "messageFlow";
					}
				} else {
					if (isVerticalSwimlane(srcPool) || isVerticalSwimlane(tgtPool)) {
						style = "messageFlow";
					} else {
						style = "messageFlow;elbow=vertical";
					}
				}
			}
		}
		if (getModel().isItemAwareElement(source) || getModel().isItemAwareElement(target)) {
			if (model.isEdge(source) || model.isEdge(target)) {
				style = "association";
			} else {
				style = "dataAssociation";
			}
		}

		if (getModel().isBoundaryEvent(source) && getModel().isCompensationIntermediateEvent(source)) {
			style = "compensationAssociation";
		}
		if (getModel().isConversationNode(source) || getModel().isConversationNode(target)) {
			style = "conversationLink";
		}
		if (getModel().isAnnotation(source) || getModel().isAnnotation(target) || isImageArtifact(source) || isImageArtifact(target)
				|| getModel().isMessage(source) || getModel().isMessage(target)) {
			style = "association";
		}
		if (isOrganizationElement(source) || isOrganizationElement(target)) {
			style = "organizationFlow";
		}
		if (style == null) {
			style = "defaultEdge";
		}
		return style;
	}

	public double getMinSwimlaneSize(Object cell) {
		double size = Constants.SWIMLANE_SIZE;
		if (isVerticalSwimlane(cell)) {
			for (Object child : mxGraphModel.getChildVertices(model, cell)) {
				mxGeometry geo = model.getGeometry(child);
				if (size < geo.getX() + geo.getWidth()) {
					size = geo.getX() + geo.getWidth();
				}
			}
		} else {
			for (Object child : mxGraphModel.getChildVertices(model, cell)) {
				mxGeometry geo = model.getGeometry(child);
				if (size < geo.getY() + geo.getHeight()) {
					size = geo.getY() + geo.getHeight();
				}
			}
		}
		return size;
	}

	public String validateEdge(Object edge, Object source, Object target) {
		return GraphUtils.validateEdge(this, edge, source, target);
	}

	public String validateCell(Object cell, Hashtable<Object, Object> context) {
		return GraphUtils.validateCell(this, cell);
	}

	// public void enterGroup(Object cell) {
	// if (cell == null) {
	// cell = getSelectionCell();
	// }
	//
	// if (cell != null && isValidRoot(cell)) {
	// view.setCurrentRoot(cell);
	// clearSelection();
	// }
	// }

	public boolean isValidRoot(Object cell) {
		return (cell != null && (getModel().isSubProcess(cell) || isPlane(cell)));
	}

	public boolean isPlane(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) == model.getRoot() || cell == view.getCurrentRoot() && !getModel().isSubProcess(cell)) {
				return true;
			}
		}
		return false;
	}

	public boolean isInCollapsedSwimlane(Object cell) {
		if (isPlane(cell)) {
			return false;
		}
		if (!isSwimlane(cell)) {
			cell = model.getParent(cell);
			while (!isSwimlane(cell) && !isPlane(cell)) {
				cell = model.getParent(cell);
			}
		}

		if (isSwimlane(cell)) {
			while (isSwimlane(cell)) {
				if (isCollapsedSwimlane(cell)) {
					return true;
				} else {
					cell = model.getParent(cell);
				}
			}
			return false;
		} else {
			return false;
		}
	}

	public boolean isCollapsedSwimlane(Object cell) {
		mxCellState state = view.getState(cell);
		Map<String, Object> style = (state != null) ? state.getStyle() : getCellStyle(cell);

		if (style != null && !model.isEdge(cell)) {
			if (mxUtils.isTrue(style, mxConstants.STYLE_HORIZONTAL, false)) {
				return !isVerticalSwimlane(cell);
			} else {
				return isVerticalSwimlane(cell);
			}
		}
		return false;
	}

	public boolean isRootLane(Object cell) {
		return getModel().isLane(cell) && (model.getParent(cell) == getDefaultParent() || getModel().isSubProcess(model.getParent(cell)));
	}

	public boolean isInitiatingMessage(Object cell) {
		if (getModel().isMessage(cell)) {
			if (mxUtils.isTrue(view.getState(cell).getStyle(), Constants.STYLE_INIT, false)) {
				return true;
			}
		}
		return false;
	}

	public boolean isImageArtifact(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				mxCellState state = view.getState(cell);
				Map<String, Object> style = (state != null) ? state.getStyle() : getCellStyle(cell);

				if (style != null && !model.isEdge(cell)) {
					String shape = mxUtils.getString(style, mxConstants.STYLE_SHAPE, "");
					String type = mxUtils.getString(style, Constants.STYLE_TYPE, "");
					return shape.equals(mxConstants.SHAPE_IMAGE) && type.equals(mxConstants.SHAPE_IMAGE);
				}
			}
		}

		return false;
	}

	public boolean isOrganizationFlow(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				String style = model.getStyle(cell);
				if (style != null && model.isEdge(cell)) {
					return style.startsWith(Constants.EDGE_TYPE_ORGANIZATION_FLOW);
				}
			}
		}

		return false;
	}

	public boolean isTopChoreographyParticipant(Object cell) {
		if (getModel().isChoreographyParticipant(cell)) {
			String position = mxUtils.getString(getCellStyle(cell), Constants.STYLE_POSITION, "top");
			if (position.equals(mxConstants.ALIGN_TOP)) {
				return true;
			}
		}
		return false;
	}

	public boolean isBottomChoreographyParticipant(Object cell) {
		if (getModel().isChoreographyParticipant(cell)) {
			String position = mxUtils.getString(getCellStyle(cell), Constants.STYLE_POSITION, "top");
			if (position.equals(mxConstants.ALIGN_BOTTOM)) {
				return true;
			}
		}
		return false;
	}

	public boolean isAdditionalChoreographyParticipant(Object cell) {
		if (getModel().isChoreographyParticipant(cell)) {
			if (!mxUtils.isTrue(getCellStyle(cell), Constants.STYLE_BORDER, true)) {
				return true;
			}
		}
		return false;
	}

	public boolean isEmptySwimlane(Object cell) {
		return isEmptyPool(cell) || isEmptyLane(cell);
	}

	public boolean isEmptyPool(Object cell) {
		if (getModel().isPool(cell)) {
			int count = model.getChildCount(cell);
			if (count == 0) {
				return true;
			}
			return false;
		}
		return false;
	}

	public boolean isEmptyLane(Object cell) {
		if (getModel().isLane(cell)) {
			int count = model.getChildCount(cell);
			if (count == 0) {
				return true;
			}
			return false;
		}
		return false;
	}

	public boolean hasChildLane(Object cell) {
		if (isSwimlane(cell)) {
			int count = model.getChildCount(cell);
			if (count == 0) {
				return false;
			} else {
				for (int i = 0; i < count; i++) {
					Object child = model.getChildAt(cell, i);
					if (isSwimlane(child)) {
						return true;
					}
				}
			}
			return false;
		}
		return false;
	}

	public boolean hasChildNonLane(Object cell) {
		if (isSwimlane(cell)) {
			int count = model.getChildCount(cell);
			if (count == 0) {
				return false;
			} else {
				for (int i = 0; i < count; i++) {
					Object child = model.getChildAt(cell, i);
					if (!isSwimlane(child) && !model.isEdge(child)) {
						return true;
					}
				}
			}
			return false;
		}
		return false;
	}

	public boolean isInCollapsedSubProcess(Object cell) {
		if (isPlane(cell)) {
			return false;
		}
		if (!getModel().isSubProcess(cell)) {
			cell = model.getParent(cell);
			while (!getModel().isSubProcess(cell) && !isPlane(cell)) {
				cell = model.getParent(cell);
			}
		}

		if (getModel().isSubProcess(cell)) {
			while (getModel().isSubProcess(cell)) {
				if (getModel().isCollapsedSubProcess(cell)) {
					return true;
				} else {
					cell = model.getParent(cell);
				}
			}
			return false;
		} else {
			return false;
		}
	}

	public boolean isElementNotAllowedInChoreography(Object cell) {
		if (cell != model.getChildAt(model.getRoot(), 0) && !isSwimlane(cell) && !getModel().isMessage(cell) && !getModel().isEvent(cell)
				&& !getModel().isGateway(cell) && !getModel().isArtifact(cell) && !getModel().isSequenceFlow(cell) && !getModel().isMessageFlow(cell)
				&& !isChoreography(cell) && !isSubChoreography(cell) && !getModel().isChoreographySubprocess(cell)) {
			return true;
		}
		return false;
	}

	public boolean isElementNotAllowedInConversation(Object cell) {
		if (cell != model.getChildAt(model.getRoot(), 0) && !isSwimlane(cell) && !getModel().isMessage(cell) && !getModel().isArtifact(cell)
				&& !getModel().isMessageFlow(cell) && !getModel().isConversationLink(cell) && !getModel().isConversationNode(cell)) {
			return true;
		}
		return false;
	}

	public boolean isFragments(Object cell) {
		if (cell != null) {
			return model.getStyle(cell).startsWith("pattern=") || model.getStyle(cell).startsWith("fragment=");
		}
		return false;
	}

	public boolean isOrganizationElement(Object cell) {
		if (isOrganizationRoot(cell) || isOrganization(cell) || isOrganizationalUnit(cell) || isOrganizationalGroup(cell) || isOrganizationalRole(cell)
				|| isOrganizationalPerson(cell)) {
			return true;
		}
		return false;
	}

	public boolean isOrganizationName(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				String style = model.getStyle(cell);
				if (style != null && !model.isEdge(cell)) {
					return style.startsWith(Constants.STYLE_ORGANIZATION_NAME);
				}
			}
		}
		return false;
	}

	public boolean isOrganizationRoot(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				String style = model.getStyle(cell);
				if (style != null && !model.isEdge(cell)) {
					return style.startsWith(Constants.STYLE_ORGANIZATIONAL_ROOT);
				}
			}
		}
		return false;
	}

	public boolean isOrganization(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				String style = model.getStyle(cell);
				if (style != null && !model.isEdge(cell)) {
					return style.equals(Constants.STYLE_ORGANIZATION) || style.startsWith(Constants.STYLE_ORGANIZATION + ";");
				}
			}
		}
		return false;
	}

	public boolean isOrganizationalUnit(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				String style = model.getStyle(cell);
				if (style != null && !model.isEdge(cell)) {
					return style.startsWith(Constants.STYLE_ORGANIZATIONAL_UNIT);
				}
			}
		}
		return false;
	}

	public boolean isOrganizationalGroup(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				String style = model.getStyle(cell);
				if (style != null && !model.isEdge(cell)) {
					return style.startsWith(Constants.STYLE_ORGANIZATIONAL_GROUP);
				}
			}
		}
		return false;
	}

	public boolean isOrganizationalRole(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				String style = model.getStyle(cell);
				if (style != null && !model.isEdge(cell)) {
					return style.startsWith(Constants.STYLE_ORGANIZATIONAL_ROLE);
				}
			}
		}
		return false;
	}

	public boolean isOrganizationalPerson(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				String style = model.getStyle(cell);
				if (style != null && !model.isEdge(cell)) {
					return style.startsWith(Constants.STYLE_ORGANIZATIONAL_PERSON);
				}
			}
		}
		return false;
	}

	public boolean hasPool() {
		Object[] cells = mxGraphModel.getChildVertices(model, this.getDefaultParent());
		if (cells == null) {
			return false;
		}

		for (Object cell : cells) {
			if (getModel().isPool(cell)) {
				return true;
			}
		}
		return false;

	}

	public boolean hasChoreography() {
		Object[] cells = mxGraphModel.getChildVertices(model, this.getDefaultParent());
		if (cells == null) {
			return false;
		}

		for (Object cell : cells) {
			if (isChoreography(cell) || isSubChoreography(cell)) {
				return true;
			}
		}
		return false;
	}

	public boolean hasConversation() {
		Object[] cells = mxGraphModel.getChildVertices(model, this.getDefaultParent());
		if (cells == null) {
			return false;
		}

		for (Object cell : cells) {
			if (getModel().isConversationNode(cell)) {
				return true;
			}
		}
		return false;
	}

	public boolean hasElementNotAllowedInChoreography() {
		if (getCurrentRoot() != null && isElementNotAllowedInChoreography(getCurrentRoot())) {
			return true;
		}
		Object[] cells = mxGraphModel.getChildVertices(model, getDefaultParent());
		if (cells == null) {
			return false;
		}

		for (Object cell : cells) {
			if (isElementNotAllowedInChoreography(cell)) {
				return true;
			}
		}
		return false;

	}

	public boolean hasElementNotAllowedInConversation() {
		if (getCurrentRoot() != null && isElementNotAllowedInConversation(getCurrentRoot())) {
			return true;
		}
		Object[] cells = mxGraphModel.getChildVertices(model, getDefaultParent());
		if (cells == null) {
			return false;
		}

		for (Object cell : cells) {
			if (isElementNotAllowedInConversation(cell)) {
				return true;
			}
		}
		return false;

	}

	public boolean hasDataAssociationConnections(Object cell) {
		Object[] connections = getConnections(cell);
		for (Object conn : connections) {
			if (getModel().isDataAssociation(conn)) {
				return true;
			}
		}
		return false;
	}

	public boolean canBeAssembled() {
		List<Object> cells = new ArrayList<Object>(Arrays.asList(getSelectionCells()));
		Object cell = getSelectionCell();
		if (cells.isEmpty()) {
			return false;
		}
		if (cells.size() == 1 && (model.isEdge(cell) || !getModel().isTask(cell))) {
			return false;
		}

		Set<Object> delEdges = new HashSet<Object>();
		for (Object c : cells) {
			if (model.isEdge(c)) {
				if (!cells.contains(model.getTerminal(c, true)) || !cells.contains(model.getTerminal(c, false))) {
					delEdges.add(c);
				}
			}
		}
		cells.removeAll(delEdges);
		if (cells.isEmpty() || (cells.size() == 1 && !getModel().isTask(cell))) {
			return false;
		}

		for (Object c : cells) {
			if (isSwimlane(c) || getModel().isConversationNode(c) || getModel().isDataOutput(c) || getModel().isDataInput(c)) {
				return false;
			}
		}

		return true;
	}

	public List<Object> getArtifacts() {
		List<Object> artifacts = new ArrayList<Object>();
		Object[] cells = mxGraphModel.getChildren(model, this.getDefaultParent());
		if (cells == null) {
			return artifacts;
		}
		for (Object cell : cells) {
			if (getModel().isArtifact(cell)) {
				artifacts.add(cell);
			}
		}
		return artifacts;
	}

	public Object getParentSwimlane(Object cell) {
		Object parent = null;
		if (cell != null) {
			if (isSwimlane(cell)) {
				return cell;
			}
			if (model.getParent(cell) != model.getRoot()) {
				parent = model.getParent(cell);
				while (parent != null && !isSwimlane(parent)) {
					parent = model.getParent(cell);
					cell = parent;
				}
			}
		}

		return parent;
	}

	public mxCell getParentCell(mxCell cell) {
		mxCell parent = (mxCell) cell.getParent();
		if (parent != null) {
			if (getModel().isBoundaryEvent(cell) || getModel().isAttachedMessage(cell) || getModel().isChoreographyTask(cell)
					|| getModel().isChoreographySubprocess(cell) || getModel().isChoreographyParticipant(cell)) {
				parent = (mxCell) parent.getParent();
			}
		}
		return parent;
	}

	public List<Object> getAllPools() {
		List<Object> pools = new ArrayList<Object>();
		Object[] cells = mxGraphModel.getChildVertices(model, getDefaultParent());
		if (cells == null) {
			return pools;
		}

		for (Object cell : cells) {
			if (getModel().isPool(cell)) {
				pools.add(cell);
			}
		}
		return pools;
	}

	public List<Object> getAllLanesAndSubprocesses() {
		List<Object> parents = new ArrayList<Object>();
		List<Object> vertices = new ArrayList<Object>();
		Object parent = getCurrentRoot() == null ? getDefaultParent() : getCurrentRoot();
		vertices.add(parent);
		GraphUtils.getAllVerticesInOrder(getModel(), parent, vertices);

		for (Object cell : vertices) {
			if (hasChildNonLane(cell) || isPlane(cell) || getModel().isPool(cell)) {
				parents.add(cell);
			} else if (getModel().isExpandedSubProcess(cell)) {
				parents.add(0, cell);
			}
		}

		return parents;
	}

	public Map<String, String> getAllParticipants() {
		Map<String, String> participants = new HashMap<String, String>();
		for (mxCell cell : getModel().getAllChoreographyParticipants().values()) {
			if (getModel().isChoreographyParticipant(cell)) {
				mxCell participant = cell;
				int index = participant.getId().indexOf("_part_");
				if (index != -1) {
					participants.put(cell.getValue().toString(), cell.getId().substring(index + 6));
				}
			}
		}
		return participants;
	}

	public Map<String, mxCell> getAllAdditionalChoreographyParticipants() {
		Map<String, mxCell> participants = new HashMap<String, mxCell>();
		Object[] cells = getModel().getCells().values().toArray();
		for (Object cell : cells) {
			if (this.isAdditionalChoreographyParticipant(cell)) {
				participants.put(((mxCell) cell).getId(), (mxCell) cell);
			}
		}
		return participants;
	}

	public Map<String, mxCell> getAllChoreographyParticipants(Object activity) {
		Map<String, mxCell> participants = new HashMap<String, mxCell>();
		Object[] cells = mxGraphModel.getChildVertices(model, activity);
		for (Object cell : cells) {
			if (getModel().isChoreographyParticipant(cell)) {
				participants.put(((mxCell) cell).getId(), (mxCell) cell);
			}
		}
		return participants;
	}

	public Object getAttechedMessage(Object cell) {
		if (cell == null || !getModel().isMessageFlow(cell) || model.getChildCount(cell) != 1) {
			return null;
		}
		return model.getChildAt(cell, 0);
	}

	public Object[] getAttechedEvents(Object cell) {
		if (cell == null) {
			return null;
		}
		int childCount = model.getChildCount(cell);
		List<Object> result = new ArrayList<Object>(childCount);
		if (getModel().isSubProcess(cell) || getModel().isCallActivity(cell) || getModel().isTask(cell)) {
			for (int i = 0; i < childCount; i++) {
				Object child = model.getChildAt(cell, i);
				if (getModel().isBoundaryEvent(child)) {
					result.add(child);
				}
			}
		}
		return result.toArray();
	}

	public int getAttechedEventCount(Object cell) {
		if (getModel().isSubProcess(cell)) {
			Object[] events = getAttechedEvents(cell);
			if (events == null) {
				return 0;
			} else {
				return events.length;
			}
		} else if (getModel().isCallActivity(cell) || getModel().isTask(cell)) {
			return model.getChildCount(cell);
		}
		return 0;
	}

	public boolean hasStartEvent(Object cell) {
		Object[] cells = mxGraphModel.getChildVertices(model, cell);
		for (int i = 0; i < cells.length; i++) {
			if (getModel().isStartEvent(cells[i]) || getModel().isInstantiateReceiveTask(cells[i]) || getModel().isInstantiateEventGateway(cells[i])) {
				return true;
			}
		}
		return false;
	}

	public boolean hasEndEvent(Object cell) {
		Object[] cells = mxGraphModel.getChildVertices(model, cell);
		for (int i = 0; i < cells.length; i++) {
			if (getModel().isEndEvent(cells[i])) {
				return true;
			}
		}
		return false;
	}

	public Object[] getLinkEvent(Object cell, boolean source, String name) {
		Object[] cells = mxGraphModel.getChildVertices(model, cell);
		List<Object> links = new ArrayList<Object>();
		for (int i = 0; i < cells.length; i++) {
			if (source ? getModel().isSourceLinkEvent(cells[i]) : getModel().isTargetLinkEvent(cells[i])) {
				if (name == null || getModel().getLinkEventName(cells[i]).equals(name)) {
					links.add(cells[i]);
				}
			}
		}

		return links.toArray();
	}

	public void selectProcess(String direction) {
		Object cell = getSelectionCell();
		Set<Object> selectedCells = new HashSet<Object>();
		Set<Object> outgoingCells = new HashSet<Object>();
		Set<Object> incomingCells = new HashSet<Object>();
		GraphUtils.getOutgoingCells(outgoingCells, this, cell, null, model.getParent(cell));
		GraphUtils.getIncomingCells(incomingCells, this, cell, null, model.getParent(cell));
		if ("entire".equals(direction)) {
			selectedCells.addAll(incomingCells);
			selectedCells.addAll(outgoingCells);
		} else {
			mxGeometry geo = model.getGeometry(cell);
			if ("right".equals(direction) || "bottom".equals(direction)) {
				selectedCells.addAll(outgoingCells);
				for (Object c : outgoingCells) {
					if (model.isVertex(c)) {
						mxGeometry g = model.getGeometry(c);
						if (g.getCenterX() < geo.getCenterX() && "right".equals(direction)) {
							selectedCells.remove(c);
							selectedCells.removeAll(Arrays.asList(getConnections(c, model.getParent(cell))));
						} else if (g.getCenterY() < geo.getCenterY() && "bottom".equals(direction)) {
							selectedCells.remove(c);
							selectedCells.removeAll(Arrays.asList(getConnections(c, model.getParent(cell))));
						}
					}
				}
			} else if ("left".equals(direction) || "top".equals(direction)) {
				selectedCells.addAll(incomingCells);
				for (Object c : incomingCells) {
					if (model.isVertex(c)) {
						mxGeometry g = model.getGeometry(c);
						if (g.getCenterX() > geo.getCenterX() && "left".equals(direction)) {
							selectedCells.remove(c);
							selectedCells.removeAll(Arrays.asList(getConnections(c, model.getParent(cell))));
						} else if (g.getCenterY() > geo.getCenterY() && "top".equals(direction)) {
							selectedCells.remove(c);
							selectedCells.removeAll(Arrays.asList(getConnections(c, model.getParent(cell))));
						}
					}
				}
			}
		}
		setSelectionCells(selectedCells);
	}

	public Object getSwimlaneAt(int x, int y, Object parent) {
		if (parent == null) {
			parent = getDefaultParent();
		}

		if (parent != null) {
			mxIGraphModel model = getModel();
			mxGraphView view = getView();

			Rectangle hit = new Rectangle(x, y, 1, 1);
			int childCount = model.getChildCount(parent);

			for (int i = childCount - 1; i >= 0; i--) {
				Object cell = model.getChildAt(parent, i);
				Object result = getSwimlaneAt(x, y, cell);

				if (result != null) {
					return result;
				} else if (isCellVisible(cell)) {
					mxCellState state = view.getState(cell);

					if (state != null && intersects(hit, state)
							&& (!isSwimlane(cell) && !getModel().isGroupArtifact(cell) || isSwimlane(cell) || !hitSwimlaneContent(state, x, y))) {
						return cell;
					}
				}
			}
		}

		return null;
	}

	protected void cellDrawn(mxICanvas canvas, mxCellState state, Object element, Object labelElement) {
		if (labelElement instanceof Element) {
			String link = SvgUtils.getSVGLinkForCell(this, state.getCell());

			if (link != null) {
				String title = SvgUtils.getSVGLinkTitleForCell(this, state.getCell());
				Element elem = (Element) labelElement;

				if (elem.getNodeName().startsWith("v:")) {
					elem.setAttribute("href", link.toString());

					if (title != null) {
						elem.setAttribute("title", title);
					}
				} else if (elem.getOwnerDocument().getElementsByTagName("svg").getLength() > 0) {
					elem.setAttribute("class", "linkable");
					Element xlink = elem.getOwnerDocument().createElement("a");
					xlink.setAttribute("xlink:href", link.toString());

					elem.getParentNode().replaceChild(xlink, elem);
					xlink.appendChild(elem);

					if (title != null) {
						xlink.setAttribute("xlink:title", title);
					}

					elem = xlink;
				} else {
					Element a = elem.getOwnerDocument().createElement("a");
					a.setAttribute("href", link.toString());
					a.setAttribute("style", "text-decoration:none;");

					elem.getParentNode().replaceChild(a, elem);
					a.appendChild(elem);

					if (title != null) {
						a.setAttribute("title", title);
					}

					elem = a;
				}

				String target = getTargetForCell(state.getCell());

				if (target != null) {
					elem.setAttribute("target", target);
				}
			}
		}
	}

	public static void main(String[] args) {
		System.out.println("BPMN 2.0 Graph version \"" + VERSION + "\"");
		if (args.length > 1) {
			List<String> argList = Arrays.asList(args);
			if (argList.contains("--export")) {
				String file = "";
				if (args.length == 3) {
					file = args[2];
				}
				GraphUtils.export(args[0], file);
				System.exit(1);
				return;
			}
		}
	}

}
