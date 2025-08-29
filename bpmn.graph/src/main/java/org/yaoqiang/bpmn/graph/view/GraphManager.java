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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.yaoqiang.bpmn.graph.model.BPMNGraphModel;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.ChoreographyActivity;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.ChoreographyTask;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.SubChoreography;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.events.BoundaryEvent;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxEvent;
import com.mxgraph.util.mxEventObject;
import com.mxgraph.util.mxEventSource;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxRectangle;
import com.mxgraph.util.mxUndoableEdit;
import com.mxgraph.util.mxUndoableEdit.mxUndoableChange;

/**
 * GraphManager
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class GraphManager extends mxEventSource {

	protected BPMNGraph graph;

	protected BPMNGraphModel model;

	public GraphManager(BPMNGraph graph) {
		this.graph = graph;
		this.model = graph.getModel();

		if (this.graph != null) {
			this.graph.addListener(mxEvent.FOLD_CELLS, handler);
			this.graph.addListener(mxEvent.MOVE_CELLS, handler);
			this.graph.addListener(mxEvent.CELLS_ADDED, handler);
			this.graph.addListener(mxEvent.CELLS_RESIZED, handler);
		}
	}

	public final mxIEventListener getHandler() {
		return handler;
	}

	protected mxIEventListener handler = new mxIEventListener() {
		public void invoke(Object source, mxEventObject evt) {
			String eventName = evt.getName();

			mxCell cell = (mxCell) graph.getSelectionCell();
			if (cell == null) {
				Object[] cells = (Object[]) evt.getProperty("cells");
				if (cells != null && cells.length > 0) {
					cell = (mxCell) cells[0];
				}
			}
			if (cell == null) {
				return;
			}
			model.beginUpdate();
			try {
				if (eventName.equals(mxEvent.FOLD_CELLS)) {
					Map<mxCell, mxCell> associations = new HashMap<mxCell, mxCell>();
					for (mxCell a : GraphUtils.getAllAssociations(graph)) {
						Object innerCell = null;
						if (model.isAnnotation(a.getTarget())) {
							innerCell = a.getSource();
							if (cell != innerCell && model.isAncestor(cell, innerCell)) {
								associations.put(a, (mxCell) a.getTarget());
							}
						} else {
							innerCell = a.getTarget();
							if (cell != innerCell && model.isAncestor(cell, innerCell)) {
								associations.put(a, (mxCell) a.getSource());
							}
						}
					}
					boolean showAnnotation = true;
					if (graph.isSubChoreography(cell)) {
						showAnnotation = !model.isCollapsedSubProcess(GraphUtils.getChoreographyActivity(model, cell));
						GraphUtils.arrangeChoreography(model, cell, true);
					}
					if (model.isSubProcess(cell)) {
						showAnnotation = !model.isCollapsedSubProcess(cell);
					}
					if (graph.isSwimlane(cell)) {
						showAnnotation = !graph.isCollapsedSwimlane(cell);
					}
					for (Entry<mxCell, mxCell> e : associations.entrySet()) {
						model.setVisible(e.getKey(), showAnnotation);
						List<Object> edges = new ArrayList<Object>(Arrays.asList(graph.getConnections(e.getValue())));
						edges.remove(e.getKey());
						if (edges.isEmpty()) {
							model.setVisible(e.getValue(), showAnnotation);
						}
					}
				} else if (eventName.equals(mxEvent.MOVE_CELLS) || eventName.equals(mxEvent.CELLS_ADDED)) {
					if (model.isLane(cell) && cell.getParent().getParent() == model.getRoot()) {
						graph.orderCells(true, new Object[] { cell });
					} else if (cell.getValue() instanceof BoundaryEvent) {
						if (cell.getGeometry().isRelative()) {
							GraphUtils.setElementLabel(graph, cell);
						} else if (graph.getConnections(cell).length == 0) {
							arrangeAttachedEvent(cell);
						}
					} else if (model.isMessage(cell)) {
						if (cell.getGeometry().isRelative()) {
							GraphUtils.setElementLabel(graph, cell);
						} else if (model.isMessageFlow(model.getParent(cell))) {
							arrangeAttachedMessage(cell);
						}
					}
					if (model.isEvent(cell) || model.isGateway(cell)) {
						graph.orderCells(false, new Object[] { cell });
					}
					if (eventName.equals(mxEvent.CELLS_ADDED)) {
						if ((graph.isChoreography(cell) || graph.isSubChoreography(cell)) && model.getChildCount(cell) == 0) {
							insertChoreography(cell);
						}
					}
				} else if (eventName.equals(mxEvent.UNDO) || eventName.equals(mxEvent.REDO)) {
					Object edit = evt.getProperty("edit");
					if (edit != null) {
						List<mxUndoableChange> changes = ((mxUndoableEdit) edit).getChanges();
						cell = (mxCell) graph.getSelectionCell();
						if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
							graph.clearSelection();
							GraphUtils.arrangeChoreography(model, cell, changes.size() > 2);
						}
					}
				} else if (eventName.equals(mxEvent.CELLS_RESIZED)) {
					Object[] cells = (Object[]) evt.getProperty("cells");
					if (cells != null && cells.length > 0 && cells[0] != cell) {
						return;
					}
					if (cell != null && !graph.isImageArtifact(cell) && !graph.isSwimlane(cell)) {
						mxGeometry geo = cell.getGeometry();
						if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
							if (geo.getWidth() <= Constants.ACTIVITY_WIDTH) {
								geo.setWidth(Constants.ACTIVITY_WIDTH);
							}
							if (geo.getHeight() <= Constants.ACTIVITY_HEIGHT + Constants.PARTICIPANT_HEIGHT * 2) {
								geo.setHeight(Constants.ACTIVITY_HEIGHT + Constants.PARTICIPANT_HEIGHT * 2);
							}
							model.setGeometry(cell, geo);
							GraphUtils.arrangeChoreography(model, cell, false);
							if (graph.isSubChoreography(cell)) {
								Object[] selectedCells = new Object[] { GraphUtils.getChoreographyActivity(model, cell) };
								mxRectangle alterBounds = model.getGeometry(selectedCells[0]).getAlternateBounds();
								if (model.isCollapsedSubProcess(selectedCells[0])) {
									if (alterBounds.getWidth() <= Constants.FOLDED_SUBPROCESS_WIDTH) {
										alterBounds.setWidth(Constants.FOLDED_SUBPROCESS_WIDTH + 10);
									}
									if (alterBounds.getHeight() <= Constants.ACTIVITY_HEIGHT) {
										alterBounds.setHeight(Constants.ACTIVITY_HEIGHT * 2);
									}
									graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_MIDDLE, selectedCells);
								} else {
									if (alterBounds.getWidth() > Constants.FOLDED_SUBPROCESS_WIDTH) {
										alterBounds.setWidth(Constants.FOLDED_SUBPROCESS_WIDTH - 10);
									}
									if (alterBounds.getHeight() > Constants.ACTIVITY_HEIGHT) {
										alterBounds.setHeight(Constants.ACTIVITY_HEIGHT);
									}
									graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_TOP, selectedCells);
								}
							}
						} else {
							if (geo.getWidth() <= Constants.ACTIVITY_WIDTH / 2) {
								geo.setWidth(Constants.ACTIVITY_WIDTH / 2);
							}
							if (geo.getHeight() <= Constants.ACTIVITY_HEIGHT / 3) {
								geo.setHeight(Constants.ACTIVITY_HEIGHT / 3);
							}
							mxRectangle alterBounds = geo.getAlternateBounds();
							if (model.isSubProcess(cell) && alterBounds != null) {
								if (model.isCollapsedSubProcess(cell)) {
									if (alterBounds.getWidth() <= Constants.FOLDED_SUBPROCESS_WIDTH) {
										alterBounds.setWidth(Constants.FOLDED_SUBPROCESS_WIDTH + 10);
									}
									if (alterBounds.getHeight() <= Constants.ACTIVITY_HEIGHT) {
										alterBounds.setHeight(Constants.ACTIVITY_HEIGHT * 2);
									}
									graph.setCellStyles(mxConstants.STYLE_SPACING_TOP, "2");
									graph.setCellStyles(mxConstants.STYLE_SPACING_LEFT, "0");
									graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_CENTER);
									graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_MIDDLE);
								} else {
									if (alterBounds.getWidth() > Constants.FOLDED_SUBPROCESS_WIDTH) {
										alterBounds.setWidth(Constants.FOLDED_SUBPROCESS_WIDTH - 10);
									}
									if (alterBounds.getHeight() > Constants.ACTIVITY_HEIGHT) {
										alterBounds.setHeight(Constants.ACTIVITY_HEIGHT);
									}
									graph.setCellStyles(mxConstants.STYLE_SPACING_TOP, "5");
									graph.setCellStyles(mxConstants.STYLE_SPACING_LEFT, "15");
									graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_LEFT);
									graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_TOP);
								}
							}
							model.setGeometry(cell, geo);
						}
					}
				}
				graph.refresh();
			} finally {
				model.endUpdate();
			}
		}
	};

	protected void insertChoreography(mxCell cell) {
		String call = "";
		String name = "";
		String id = cell.getId();
		ChoreographyActivity activity = null;
		List<Object> cells = new ArrayList<Object>();
		if (graph.isCallChoreography(cell)) {
			call = ";call=1;strokeWidth=3";
			name = "Call \n";
		}

		if (graph.isChoreography(cell)) {
			activity = new ChoreographyTask(name + "Choreography \n Task");
			mxCell taskCell = new mxCell(activity, new mxGeometry(0, Constants.PARTICIPANT_HEIGHT, Constants.CHOREOGRAPHY_WIDTH, Constants.ACTIVITY_HEIGHT),
					"choreographyTask" + call);
			id += "_CT";
			taskCell.setId(id);
			taskCell.setVertex(true);
			cells.add(taskCell);
		} else {
			String value = "Choreography \n Sub-Process";
			if (graph.isCallChoreography(cell)) {
				value = "Call \n Choreography";
			}
			mxGeometry geo = new mxGeometry(0, Constants.PARTICIPANT_HEIGHT, Constants.CHOREOGRAPHY_WIDTH, Constants.ACTIVITY_HEIGHT);
			geo.setAlternateBounds(new mxRectangle(0, 0, 400, 250));
			activity = new SubChoreography(value);
			mxCell subprocessCell = new mxCell(activity, geo, "choreographySubprocess" + call);
			id += "_SC";
			subprocessCell.setId(id);
			subprocessCell.setVertex(true);
			cells.add(subprocessCell);
		}

		Map<String, Participant> participants = model.getAllParticipants();
		double ha = 1;
		Participant partA = participants.get("Participant A");
		String partAId = null;
		if (partA == null) {
			partA = new Participant("Participant A");
			partAId = model.createId(null);
		} else {
			if (partA.getMultiplicity() != 1) {
				ha = 1.75;
			}
			partAId = partA.getId();
		}
		activity.setInitiatingParticipantRef(partAId);

		double hb = 1;
		Participant partB = participants.get("Participant B");
		String partBId = null;
		if (partB == null) {
			partB = new Participant("Participant B");
			partBId = model.createId(null);
		} else {
			if (partB.getMultiplicity() != 1) {
				hb = 1.75;
			}
			partBId = partB.getId();
		}

		partAId = id + "_part_" + partAId;
		partBId = id + "_part_" + partBId;

		mxCell participantBCell = new mxCell(partB, new mxGeometry(0, 75, Constants.CHOREOGRAPHY_WIDTH, Constants.PARTICIPANT_HEIGHT * hb),
				"participantBottom" + call);
		participantBCell.setId(partBId);
		participantBCell.setVertex(true);
		cells.add(participantBCell);

		mxCell participantACell = new mxCell(partA, new mxGeometry(0, 0, Constants.CHOREOGRAPHY_WIDTH, Constants.PARTICIPANT_HEIGHT * ha),
				"participantTop" + call);
		participantACell.setId(partAId);
		participantACell.setVertex(true);
		cells.add(participantACell);

		graph.addCells(cells.toArray(), cell);
		graph.orderCells(true, new Object[] { participantACell, participantBCell });
		GraphUtils.arrangeChoreography(model, cell, false);
	}

	protected void arrangeAttachedEvent(mxCell cell) {
		Object parent = model.getParent(cell);
		if (model.isTask(parent) || (model.isCallActivity(parent) || model.isSubProcess(parent)) && parent != graph.getCurrentRoot()) {

			mxCell event = cell;
			mxCell subflow = (mxCell) parent;
			double eventWidth = event.getGeometry().getWidth();
			double xOffset = event.getGeometry().getX();
			double yOffset = event.getGeometry().getY();
			double height = subflow.getGeometry().getHeight();
			double width = subflow.getGeometry().getWidth();
			mxGeometry geo = new mxGeometry(0, 0, eventWidth, eventWidth);
			mxPoint eventOffset = new mxPoint(-eventWidth / 2, -eventWidth / 2);

			if (yOffset + eventWidth == height) { // align subprocess bottom
				geo.setY(1);
				eventOffset = new mxPoint(xOffset, -eventWidth / 2);
				mxGeometry pgeo = new mxGeometry(subflow.getGeometry().getX(), subflow.getGeometry().getY(), width, height - eventWidth / 4);
				pgeo.setAlternateBounds(subflow.getGeometry().getAlternateBounds());
				model.setGeometry(parent, pgeo);
				GraphUtils.moveLableToBottomLeft(graph, new Object[] { event });
			} else if (xOffset + eventWidth == width) { // align subprocess right
				geo.setX(1);
				eventOffset = new mxPoint(-eventWidth / 2, yOffset);
				mxGeometry pgeo = new mxGeometry(subflow.getGeometry().getX(), subflow.getGeometry().getY(), width - eventWidth / 4, height);
				pgeo.setAlternateBounds(subflow.getGeometry().getAlternateBounds());
				model.setGeometry(parent, pgeo);
				GraphUtils.moveLableToRightTop(graph, new Object[] { event });
			} else if (yOffset == 0) { // align subprocess top
				eventOffset = new mxPoint(xOffset, -eventWidth / 2);
				GraphUtils.moveLableToTopLeft(graph, new Object[] { event });
			} else if (xOffset == 0) { // align subprocess left
				eventOffset = new mxPoint(-eventWidth / 2, yOffset);
				GraphUtils.moveLableToLeftTop(graph, new Object[] { event });
			} else if (model.isTask(parent) || model.isCallActivity(parent) || model.isSubProcess(parent) && model.isCollapsedSubProcess(parent)
					|| model.isSubProcess(parent) && !model.isCollapsedSubProcess(parent) && event.getValue() instanceof BoundaryEvent) {
				if (xOffset + eventWidth < width / 2) {
					if (yOffset + eventWidth < height / 2) {
						if (xOffset < yOffset) { // align left
							eventOffset = new mxPoint(-eventWidth / 2, yOffset);
							GraphUtils.moveLableToLeftTop(graph, new Object[] { event });
						} else { // align left top
							eventOffset = new mxPoint(xOffset, -eventWidth / 2);
							GraphUtils.moveLableToTopLeft(graph, new Object[] { event });
						}
					} else {
						if (xOffset < yOffset) { // align left
							eventOffset = new mxPoint(-eventWidth / 2, yOffset);
							GraphUtils.moveLableToLeftTop(graph, new Object[] { event });
						} else { // align left bottom
							geo.setY(1);
							eventOffset = new mxPoint(xOffset, -eventWidth / 2);
							GraphUtils.moveLableToBottomLeft(graph, new Object[] { event });
						}
					}
				} else {
					if (yOffset + eventWidth < height / 2) {
						if (width - xOffset < yOffset) { // align right
							geo.setX(1);
							eventOffset = new mxPoint(-eventWidth / 2, yOffset);
							GraphUtils.moveLableToRightTop(graph, new Object[] { event });
						} else { // align right top
							eventOffset = new mxPoint(xOffset, -eventWidth / 2);
							GraphUtils.moveLableToTopLeft(graph, new Object[] { event });
						}
					} else {
						if (width - xOffset < yOffset) { // align right
							geo.setX(1);
							eventOffset = new mxPoint(-eventWidth / 2, yOffset);
							GraphUtils.moveLableToRightTop(graph, new Object[] { event });
						} else { // align right bottom
							geo.setY(1);
							eventOffset = new mxPoint(xOffset, -eventWidth / 2);
							GraphUtils.moveLableToBottomLeft(graph, new Object[] { event });
						}
					}
				}
			} else {
				eventOffset = null;
			}

			if (eventOffset != null) {
				geo.setOffset(eventOffset);
				geo.setRelative(true);
				model.setGeometry(cell, geo);
				GraphUtils.setElementLabel(graph, cell);
			}
		}
	}

	protected void arrangeAttachedMessage(mxCell cell) {
		cell.setConnectable(false);
		double messageWidth = cell.getGeometry().getWidth();
		double messageHeight = cell.getGeometry().getHeight();
		mxGeometry geo = new mxGeometry(0, 0, messageWidth, messageHeight);
		mxPoint messageOffset = new mxPoint(-messageWidth / 2, -messageHeight / 2);
		geo.setOffset(messageOffset);
		geo.setRelative(true);
		model.setGeometry(cell, geo);
		GraphUtils.setElementLabel(graph, cell);
	}

}
