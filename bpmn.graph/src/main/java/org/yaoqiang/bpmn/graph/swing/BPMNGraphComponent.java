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
package org.yaoqiang.bpmn.graph.swing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.util.EventObject;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Set;

import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

import org.yaoqiang.bpmn.graph.io.BPMNCodec;
import org.yaoqiang.bpmn.graph.model.BPMNGraphModel;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.graph.handler.ConnectionHandler;
import org.yaoqiang.graph.handler.GraphHandler;
import org.yaoqiang.graph.swing.GraphComponent;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.graph.util.Resources;
import org.yaoqiang.graph.view.Graph;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.ChoreographyActivity;
import org.yaoqiang.model.bpmn.elements.core.common.FlowNode;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.events.BoundaryEvent;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.activities.AdHocSubProcess;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxICell;
import com.mxgraph.model.mxIGraphModel;
import com.mxgraph.swing.util.mxCellOverlay;
import com.mxgraph.swing.view.mxICellEditor;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxRectangle;
import com.mxgraph.util.mxUtils;
import com.mxgraph.view.mxCellState;
import com.mxgraph.view.mxGraphView;

public class BPMNGraphComponent extends GraphComponent {

	private static final long serialVersionUID = -329084395625279321L;

	public BPMNGraphComponent(Graph graph) {
		super(graph);
		if (!GraphicsEnvironment.isHeadless()) {
			getConnectionHandler().setCreateTarget(true);
		}
	}

	public BPMNGraph getGraph() {
		return (BPMNGraph) graph;
	}

	public Definitions getBpmnModel() {
		return getGraph().getBpmnModel();
	}

	protected ConnectionHandler createConnectionHandler() {
		return new ConnectionHandler(this);
	}

	protected GraphHandler createGraphHandler() {
		return new GraphHandler(this);
	}

	protected mxICellEditor createCellEditor() {
		return new CellEditor(this);
	}

	public boolean canImportCell(Object cell) {
		if (!getGraph().isEditMode()) {
			return false;
		}
		if (cell == null) {
			return false;
		}
		BPMNGraph graph = getGraph();
		BPMNGraphModel model = graph.getModel();
		if (model.isDMNElement(cell)) {
			return false;
		}
		return true;
	}

	public boolean canExportCell(Object cell) {
		if (cell == null) {
			return false;
		}
		BPMNGraph graph = getGraph();
		BPMNGraphModel model = graph.getModel();
		if (model.isBoundaryEvent(cell)) {
			return false;
		} else if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
			return false;
		}
		return true;
	}

	/**
	 * target is never null<br>
	 * Undo/Redo Action will not run into this method
	 */
	public Object[] importCells(Object[] cells, double dx, double dy, Object target, Point location) {
		BPMNGraph graph = getGraph();
		BPMNGraphModel model = graph.getModel();
		Set<String> ids = getImportedCellIds(cells);

		for (Object cell : cells) {
			if (target == graph.getDefaultParent()) {
				if (model.getValue(cell) instanceof BoundaryEvent) {
					JOptionPane.showMessageDialog(null, Resources.getString("WarningBoundaryEventMustBeAttachedToActivityBoundary.text"),
							Resources.getString("validationError.Dialog.title"), JOptionPane.WARNING_MESSAGE);
					return null;
				}
				if (model.isLane(cell) && GraphUtils.hasLane(graph, !model.isVerticalLane(cell))) {
					return null;
				}
				// 1) target == model.getChildAt(model.getRoot(), 0), in the root of first diagram
				// 2) target != model.getChildAt(model.getRoot(), 0), in the root of other diagrams
				if (target != model.getChildAt(model.getRoot(), 0) && model.isPool(cell)) {
					JOptionPane.showMessageDialog(null, Resources.getString("WarningSubProcessCannotContainPool.text"), "Not Supported",
							JOptionPane.WARNING_MESSAGE);
					return null;
				}
			}
		}

		// cells.length should always 1 when imported from Palette
		// cells.length may > 1 when imported from Paste Action
		mxICell importedCell = (mxICell) cells[0];

		// cell id != null means imported from Paste Action
		boolean pastedCell = importedCell.getId() != null;

		if (pastedCell) {
			if (target == graph.getDefaultParent()) {
				mxPoint translate = graph.getView().getTranslate();
				double scale = graph.getView().getScale();
				mxRectangle bounds = graph.getBoundingBoxFromGeometry(cells);
				mxICell srcCell = (mxICell) getCellAt((int) ((bounds.getCenterX() + translate.getX()) * scale),
						(int) ((bounds.getCenterY() + translate.getY()) * scale));
				if (getPasteToPoint() != null) {
					srcCell = (mxICell) getCellAt(getPasteToPoint().x, getPasteToPoint().y);
				}

				if (srcCell == null) {
					target = null;
				} else if (ids.contains(srcCell.getId())) {
					target = model.getParent(srcCell);
				} else {
					if (model.isSubProcess(srcCell) || graph.isSwimlane(srcCell)) {
						target = srcCell;
					} else {
						target = model.getParent(srcCell);
					}
				}
			}
		} else {
			if (graph.isFragments(importedCell)) {
				insertFragment(importedCell, dx, dy, target);
				return null;
			}
			if (model.isMessage(importedCell)) {
				GraphUtils.setElementStyles(graph, importedCell, "init");
			}
			if (Constants.SETTINGS.getProperty("labelWrap", "0").equals("1")) {
				model.setStyle(importedCell, importedCell.getStyle() + ";whiteSpace=wrap;");
				GraphUtils.setElementStyles(graph, importedCell, "whiteSpace");
			}
		}

		return graph.moveCells(cells, dx, dy, true, target, location);
	}

	private Set<String> getImportedCellIds(Object[] cells) {
		Set<String> ids = new HashSet<String>();
		for (Object cell : cells) {
			ids.add(((mxICell) cell).getId());
		}
		return ids;
	}

	private void insertFragment(Object importedCell, double dx, double dy, Object target) {
		String imagepath = mxUtils.getString(graph.getCellStyle(importedCell), mxConstants.STYLE_IMAGE);
		int begin = 0;
		if (imagepath.startsWith("File:///")) {
			begin = 8;
		}
		String bpmnfilepath = imagepath.substring(begin, imagepath.lastIndexOf(".")) + ".bpmn";
		BPMNCodec codec = new BPMNCodec(getGraph());
		codec.decode(bpmnfilepath, true, new Point((int) dx - 14, (int) dy - 41), target);
		if (target == null) {
			return;
		}
		graph.setSelectionCells(graph.getChildCells(target));
		Point offset = new Point(1, 1);
		while (offset.x != 0 || offset.y != 0) {
			for (Object cell : graph.getChildCells(target)) {
				graph.extendParent(cell);
				offset = graph.constrainChild(cell);
				if (offset.x != 0 || offset.y != 0) {
					break;
				}
			}
		}
	}

	public ImageIcon getFoldingIcon(mxCellState state) {
		if (state != null) {
			// ==============start==============
			if (getGraph().getModel().isCollapsedSubProcess(state.getCell())) {
				return SUB_PROCESS_ICON;
				// ==============end================
			} else {
				if (isFoldingEnabled() && !graph.getModel().isEdge(state.getCell())) {
					Object cell = state.getCell();
					boolean tmp = graph.isCellCollapsed(cell);

					if (graph.isCellFoldable(cell, !tmp)) {
						return (tmp) ? collapsedIcon : expandedIcon;
					}
				}
			}
		}

		return null;
	}

	public Rectangle getFoldingIconBounds(mxCellState state, ImageIcon icon) {
		if (getGraph().getModel().isCollapsedSubProcess(state.getCell())) {
			FlowNode flowNode = (FlowNode) ((mxICell) state.getCell()).getValue();
			double scale = getGraph().getView().getScale();
			Rectangle iconBounds = state.getRectangle();
			int imgWidth = (int) (32 * scale);
			int imgHeight = (int) (16 * scale);

			String compensationMarker = null;
			String loopMarker = null;

			if (flowNode instanceof Activity) {
				Activity subProcess = (Activity) flowNode;
				compensationMarker = subProcess.isForCompensation() ? "" : null;
				if (subProcess.getLoopCharacteristics() != null) {
					loopMarker = "";
				}
			} else if (flowNode instanceof ChoreographyActivity) {
				ChoreographyActivity subProcess = (ChoreographyActivity) flowNode;
				if (!subProcess.getLoopType().equals("None")) {
					loopMarker = "";
				}
			}

			if (flowNode instanceof AdHocSubProcess) {
				if (loopMarker != null || compensationMarker != null) {
					if (loopMarker != null && compensationMarker != null) {
						iconBounds.setRect(iconBounds.getX() + iconBounds.getWidth() / 2, iconBounds.getY() + iconBounds.getHeight() - imgHeight, imgWidth / 2,
								imgHeight);
					} else {
						iconBounds.setRect(iconBounds.getX() + (2 * iconBounds.getWidth() - imgWidth) / 4,
								iconBounds.getY() + iconBounds.getHeight() - imgHeight, imgWidth / 2, imgHeight);
					}
				} else {
					iconBounds.setRect(iconBounds.getX() + (iconBounds.getWidth() - imgWidth) / 2, iconBounds.getY() + iconBounds.getHeight() - imgHeight,
							imgWidth / 2, imgHeight);
				}
			} else {
				if (loopMarker != null || compensationMarker != null) {
					if (loopMarker != null && compensationMarker != null) {
						iconBounds.setRect(iconBounds.getX() + (2 * iconBounds.getWidth() + imgWidth) / 4,
								iconBounds.getY() + iconBounds.getHeight() - imgHeight, imgWidth / 2, imgHeight);
					} else {
						iconBounds.setRect(iconBounds.getX() + iconBounds.getWidth() / 2, iconBounds.getY() + iconBounds.getHeight() - imgHeight, imgWidth / 2,
								imgHeight);
					}
				} else {
					iconBounds.setRect(iconBounds.getX() + (2 * iconBounds.getWidth() - imgWidth) / 4, iconBounds.getY() + iconBounds.getHeight() - imgHeight,
							imgWidth / 2, imgHeight);
				}
			}
			return iconBounds;
		} else {
			return super.getFoldingIconBounds(state, icon);
		}

	}

	public boolean isGridEnabledEvent(MouseEvent event) {
		boolean enable = Constants.SETTINGS.getProperty("snapToGrid", "0").equals("1");
		return (event != null) ? enable ? !event.isAltDown() && !getGraph().isSwimlane(graph.getSelectionCell()) : event.isAltDown() : false;
	}

	public boolean isConstrainedEvent(MouseEvent event) {
		return (event != null) ? event.isShiftDown() || getGraph().getModel().isBoundaryEvent(graph.getSelectionCell())
				|| getGraph().getModel().isMessage(graph.getSelectionCell())
						&& getGraph().getModel().isMessageFlow(graph.getModel().getParent(graph.getSelectionCell()))
				|| getGraph().isRootLane(graph.getSelectionCell()) : false;
	}

	public CellEditor getCellEditor() {
		return (CellEditor) cellEditor;
	}

	public Object getEditingValue(Object cell, EventObject trigger) {
		BPMNGraphModel model = getGraph().getModel();
		if (model.isGroupArtifact(cell) || model.isDataStore(cell) || model.isDataObject(cell)) {
			return model.getValue(cell);
		} else if (model.isSequenceFlow(cell)) {
			return ((BaseElement) model.getValue(cell)).get("name").toValue();
		}
		return graph.convertValueToString(cell);
	}

	public void startEditing() {
		Object cell = graph.getSelectionCell();
		if (getGraph().getModel().isAssociation(cell) || getGraph().getModel().isDataAssociation(cell)) {
			return;
		}
		if (getGraph().isChoreography(cell) || getGraph().isSubChoreography(cell)) {
			cell = GraphUtils.getChoreographyActivity(getGraph().getModel(), cell);
		}
		startEditingAtCell(cell);
	}

	public String validateGraph(Object cell, Hashtable<Object, Object> context) {
		mxIGraphModel model = graph.getModel();
		mxGraphView view = graph.getView();
		boolean isValid = true;
		int childCount = model.getChildCount(cell);

		for (int i = 0; i < childCount; i++) {
			Object tmp = model.getChildAt(cell, i);
			Hashtable<Object, Object> ctx = context;

			if (graph.isValidRoot(tmp)) {
				ctx = new Hashtable<Object, Object>();
			}

			String warn = validateGraph(tmp, ctx);
			// ==============start==============
			if (Constants.SETTINGS.getProperty("showWarning", "0").equals("0")) {
				setCellWarning(tmp, null);
				setCellAttachmentIcon(tmp);
				continue;
			}
			// ==============end================
			if (warn != null) {
				String html = warn.replaceAll("\n", "<br>");
				int len = html.length();
				setCellWarning(tmp, html.substring(0, Math.max(0, len - 4)));
			} else {
				setCellWarning(tmp, null);
			}
			setCellAttachmentIcon(tmp);// ==============start -- end==============
			isValid = isValid && warn == null;
		}

		// ==============start==============
		if (Constants.SETTINGS.getProperty("showWarning", "0").equals("0")) {
			setCellWarning(cell, null);
			setCellAttachmentIcon(cell);
			return null;
		}
		// ==============end================
		StringBuffer warning = new StringBuffer();

		// Adds error for invalid children if collapsed (children invisible)
		// if (graph.isCellCollapsed(cell) && !isValid) {
		// warning.append(mxResources.get("containsValidationErrors", "Contains Validation Errors") + "\n");
		// }

		// Checks edges and cells using the defined multiplicities
		if (model.isEdge(cell)) {
			String tmp = graph.getEdgeValidationError(cell, model.getTerminal(cell, true), model.getTerminal(cell, false));

			if (tmp != null) {
				warning.append(tmp);
			}
		}

		// Checks custom validation rules
		String err = graph.validateCell(cell, context);

		if (err != null) {
			warning.append(err);
		}

		// Updates the display with the warning icons before any potential
		// alerts are displayed
		if (model.getParent(cell) == null) {
			view.validate();
		}

		return (warning.length() > 0 || !isValid) ? warning.toString() : null;
	}

	public Object getCellAt(int x, int y, boolean hitSwimlaneContent, Object parent) {
		if (parent == null) {
			parent = graph.getDefaultParent();
		}

		if (parent != null) {
			mxPoint previousTranslate = canvas.getTranslate();
			double previousScale = canvas.getScale();

			try {
				canvas.setScale(graph.getView().getScale());
				canvas.setTranslate(0, 0);

				mxIGraphModel model = graph.getModel();
				mxGraphView view = graph.getView();

				Rectangle hit = new Rectangle(x, y, 1, 1);
				int childCount = model.getChildCount(parent);

				for (int i = childCount - 1; i >= 0; i--) {
					Object cell = model.getChildAt(parent, i);
					Object result = getCellAt(x, y, hitSwimlaneContent, cell);

					if (result != null) {
						return result;
					} else if (graph.isCellVisible(cell)) {
						mxCellState state = view.getState(cell);

						if (state != null && graph.intersects(hit, state) && (!graph.isSwimlane(cell) && !getGraph().getModel().isGroupArtifact(cell)
								|| hitSwimlaneContent || (transparentSwimlaneContent && !graph.hitSwimlaneContent(state, x, y)))) {
							return cell;
						}
					}
				}
			} finally {
				canvas.setScale(previousScale);
				canvas.setTranslate((int) previousTranslate.getX(), (int) previousTranslate.getY());
			}
		}

		return null;
	}

	public void setCellAttachmentIcon(Object cell) {
		mxCellOverlay overlay = new mxCellOverlay(GraphUtils.ATTACHMENT_ICON, "Attachments");
		if (((mxCell) cell).isVertex() && ((mxCell) cell).getValue() instanceof BaseElement) {
			BaseElement el = (BaseElement) ((mxCell) cell).getValue();
			if (el == null) {
				return;
			}
			if (GraphUtils.hasAttachments(cell)) {
				addCellOverlay(cell, overlay);
			} else {
				removeCellOverlayComponent(overlay, cell);
			}
		}
	}

	public void paintAuxiliaryLines(Graphics2D g, Rectangle bounds) {
		g.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, new float[] { 30.0f, 3.0f, 2.0f, 3.0f }, 0.0f));
		g.setColor(Color.BLACK);
		g.drawLine(bounds.x, 0, bounds.x, graphControl.getHeight());
		g.drawLine(bounds.x + bounds.width / 2, 0, bounds.x + bounds.width / 2, graphControl.getHeight());
		g.drawLine(bounds.x + bounds.width, 0, bounds.x + bounds.width, graphControl.getHeight());
		g.drawLine(0, bounds.y, graphControl.getWidth(), bounds.y);
		g.drawLine(0, bounds.y + bounds.height / 2, graphControl.getWidth(), bounds.y + bounds.height / 2);
		g.drawLine(0, bounds.y + bounds.height, graphControl.getWidth(), bounds.y + bounds.height);
	}

}
