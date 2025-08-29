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
package org.yaoqiang.graph.view;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.graph.model.GraphModel;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.util.TooltipBuilder;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.model.mxIGraphModel;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxEvent;
import com.mxgraph.util.mxEventObject;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxUndoManager;
import com.mxgraph.util.mxUtils;
import com.mxgraph.view.mxCellState;
import com.mxgraph.view.mxGraph;
import com.mxgraph.view.mxStylesheet;

/**
 * Graph
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Graph extends mxGraph {

	public static final String MODE_EDIT = "Edit";

	public static final String MODE_SELECT = "Selection";

	public static final String MODE_NAVIGATION = "Navigation";

	public static final String MODE_RUNTIME = "runtime";

	private mxUndoManager undoManager;

	protected TooltipBuilder tooltipBuilder;

	private String mode;

	private boolean valid = true;

	public Graph(mxIGraphModel model, mxStylesheet stylesheet) {
		super(model, stylesheet);
		// setVertexLabelsMovable(true);
		setResetViewOnRootChange(false);
		setDisconnectOnMove(false);
		setAllowDanglingEdges(false);
		setResetEdgesOnConnect(false);
		setMultigraph(false);
		setConnectableEdges(Constants.SETTINGS.getProperty("connectableEdge", "0").equals("1"));
		// setSplitEnabled(false);
		// setCellsDisconnectable(false);
		// setKeepEdgesInForeground(true);
		// setKeepEdgesInBackground(true);
		setGridEnabled(Constants.SETTINGS.getProperty("snapToGrid", "0").equals("1"));
		setGridSize(Integer.parseInt(Constants.SETTINGS.getProperty("gridSize", "10")));
		this.mode = MODE_EDIT;
		this.tooltipBuilder = new TooltipBuilder();
	}

	public GraphModel getModel() {
		return (GraphModel) model;
	}

	public String getToolTipForCell(Object cell) {
		return tooltipBuilder.getTooltip(this, (mxCell) cell);
	}

	public mxUndoManager getUndoManager() {
		return undoManager;
	}

	public void setUndoManager(mxUndoManager undoManager) {
		this.undoManager = undoManager;
	}

	public String getMode() {
		return mode;
	}

	public void setMode(String mode) {
		this.mode = mode;
		clearSelection();
	}

	public boolean isValid() {
		return valid;
	}

	public void setValid(boolean valid) {
		this.valid = valid;
	}

	public boolean isEditMode() {
		return mode.equals(MODE_EDIT);
	}

	public boolean isSelectMode() {
		return mode.equals(MODE_SELECT);
	}

	public boolean isNavigationMode() {
		return mode.equals(MODE_NAVIGATION);
	}

	public boolean isRuntimeMode() {
		return mode.equals(MODE_RUNTIME);
	}

	public boolean isCellsSelectable() {
		return !isNavigationMode();
	}

	public boolean isCellConnectable(Object cell) {
		return isEditMode() && super.isCellConnectable(cell);
	}

	public boolean isCellEditable(Object cell) {
		return isEditMode() || isSelectMode();
	}

	public boolean isCellResizable(Object cell) {
		return isEditMode() && super.isCellResizable(cell);
	}

	public boolean isCellMovable(Object cell) {
		return isEditMode() && super.isCellMovable(cell);
	}

	public boolean isCellsDisconnectable() {
		return isEditMode();
	}

	public boolean isCellsBendable() {
		return isEditMode();
	}

	public boolean isCellsDeletable() {
		return isEditMode();
	}

	public boolean isRequirementEdge(Object cell) {
		return isInformationRequirement(cell) || isKnowledgeRequirement(cell) || isAuthorityRequirement(cell);
	}

	public boolean isInformationRequirement(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				String style = model.getStyle(cell);
				if (style != null && model.isEdge(cell)) {
					return style.startsWith(Constants.EDGE_TYPE_INFORMATION_REQUIREMENT);
				}
			}
		}

		return false;
	}

	public boolean isKnowledgeRequirement(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				String style = model.getStyle(cell);
				if (style != null && model.isEdge(cell)) {
					return style.startsWith(Constants.EDGE_TYPE_KNOWLEDGE_REQUIREMENT);
				}
			}
		}

		return false;
	}

	public boolean isAuthorityRequirement(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				String style = model.getStyle(cell);
				if (style != null && model.isEdge(cell)) {
					return style.startsWith(Constants.EDGE_TYPE_AUTHORITY_REQUIREMENT);
				}
			}
		}

		return false;
	}

	public boolean isVerticalSwimlane(Object cell) {
		if (isSwimlane(cell)) {
			return model.getStyle(cell).startsWith("vertical");
		}
		return false;
	}

	public boolean isCallChoreography(Object cell) {
		if (isChoreography(cell) || isSubChoreography(cell)) {
			return mxUtils.isTrue(getCellStyle(cell), Constants.STYLE_CALL);
		}
		return false;
	}

	public boolean isChoreography(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				mxCellState state = view.getState(cell);
				Map<String, Object> style = (state != null) ? state.getStyle() : getCellStyle(cell);

				if (style != null && !model.isEdge(cell)) {
					String shape = mxUtils.getString(style, mxConstants.STYLE_SHAPE, "");
					String type = mxUtils.getString(style, Constants.STYLE_TYPE, "");
					return shape.equals(Constants.SHAPE_ACTIVITY) && type.equals(Constants.ACTIVITY_STYLE_CHOREOGRAPHY);
				}
			}
		}

		return false;
	}

	public boolean isSubChoreography(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				mxCellState state = view.getState(cell);
				Map<String, Object> style = (state != null) ? state.getStyle() : getCellStyle(cell);

				if (style != null && !model.isEdge(cell)) {
					String shape = mxUtils.getString(style, mxConstants.STYLE_SHAPE, "");
					String type = mxUtils.getString(style, Constants.STYLE_TYPE, "");
					return shape.equals(Constants.SHAPE_ACTIVITY) && type.equals(Constants.ACTIVITY_STYLE_SUBCHOREOGRAPHY);
				}
			}
		}

		return false;
	}

	public boolean isCompensationAssociation(Object cell) {
		if (cell != null) {
			if (model.getParent(cell) != model.getRoot()) {
				String style = model.getStyle(cell);
				if (style != null && model.isEdge(cell)) {
					return style.startsWith(Constants.EDGE_TYPE_COMPENSATION_ASSOCIATION);
				}
			}
		}

		return false;
	}

	public Object[] moveCells(String dir, boolean slow) {
		double step = 5;
		if (slow) {
			step = 1;
		}
		Object[] cells = getSelectionCells();
		if (cells != null && cells.length > 0) {
			model.beginUpdate();
			try {
				for (Object cell : cells) {
					if (isCellMovable(cell) && !getModel().isBoundaryEvent(cell) && !isSwimlane(cell)) {
						mxGeometry geo = getCellGeometry(cell);
						if (geo != null) {
							geo = (mxGeometry) geo.clone();
							if (model.isVertex(cell)) {
								if ("up".equals(dir)) {
									geo.translate(0, -1 * step);
								} else if ("down".equals(dir)) {
									geo.translate(0, 1 * step);
								} else if ("right".equals(dir)) {
									geo.translate(1 * step, 0);
								} else if ("left".equals(dir)) {
									geo.translate(-1 * step, 0);
								}
							} else if (model.isEdge(cell)) {
								List<mxPoint> points = geo.getPoints();
								if (points != null) {
									for (mxPoint p : points) {
										if ("up".equals(dir)) {
											p.setY(p.getY() - 1 * step);
										} else if ("down".equals(dir)) {
											p.setY(p.getY() + 1 * step);
										} else if ("right".equals(dir)) {
											p.setX(p.getX() + 1 * step);
										} else if ("left".equals(dir)) {
											p.setX(p.getX() - 1 * step);
										}
									}
								}
							}

							model.setGeometry(cell, geo);
						}
					}
				}
				fireEvent(new mxEventObject(mxEvent.ALIGN_CELLS, "cells", cells, "align", dir));
			} finally {
				model.endUpdate();
			}
		}
		return cells;
	}

	public Object[] sameCells(String type) {
		Object[] cells = getSelectionCells();
		if (cells != null && cells.length > 1) {
			mxGeometry geo = getCellGeometry(cells[0]);
			if (this instanceof BPMNGraph) {
				if (!((BPMNGraph) this).getModel().isTask(cells[0]) && !((BPMNGraph) this).getModel().isCallActivity(cells[0])
						&& !((BPMNGraph) this).getModel().isCollapsedSubProcess(cells[0]) && !isSwimlane(cells[0])
						&& !((BPMNGraph) this).isOrganizationElement(cells[0])) {
					geo = getCellGeometry(cells[1]);
				}
			}
			double width = geo.getWidth();
			double height = geo.getHeight();

			boolean isSwimlane = isSwimlane(cells[0]);
			if (this instanceof BPMNGraph) {
				isSwimlane = isSwimlane && ((((BPMNGraph) this).hasChildNonLane(cells[0]) || ((BPMNGraph) this).isEmptySwimlane(cells[0])));
			}
			boolean isVerticalSwimlane = isVerticalSwimlane(cells[0]);
			model.beginUpdate();
			try {
				for (Object cell : cells) {
					geo = getCellGeometry(cell);
					if (geo != null) {
						geo = (mxGeometry) geo.clone();
						if (isSwimlane && isSwimlane(cell) && (this instanceof BPMNGraph)
								&& (((BPMNGraph) this).hasChildNonLane(cell) || ((BPMNGraph) this).isEmptySwimlane(cell))
								&& isVerticalSwimlane == isVerticalSwimlane(cell)) {
							if (type == null || type.length() == 0) {
								geo.setWidth(width);
								geo.setHeight(height);
							} else if (type.equals(Constants.HEIGHT)) {
								if (isVerticalSwimlane) {
									geo.setWidth(width);
								} else {
									geo.setHeight(height);
								}
							} else if (type.equals(Constants.WIDTH)) {
								if (isVerticalSwimlane) {
									geo.setHeight(height);
								} else {
									geo.setWidth(width);
								}
							}
						} else if ((this instanceof BPMNGraph) && (((BPMNGraph) this).getModel().isTask(cell)
								|| ((BPMNGraph) this).getModel().isCallActivity(cell) || ((BPMNGraph) this).getModel().isSubProcess(cell) || isSwimlane(cell)
								|| ((BPMNGraph) this).isOrganizationElement(cell))) {
							if (type == null || type.length() == 0) {
								geo.setWidth(width);
								geo.setHeight(height);
							} else if (type.equals(Constants.HEIGHT)) {
								geo.setHeight(height);
							} else if (type.equals(Constants.WIDTH)) {
								geo.setWidth(width);
							}
						}

						model.setGeometry(cell, geo);

						geo = (mxGeometry) geo.clone();
						if (isSwimlane(cell) || (this instanceof BPMNGraph) && ((BPMNGraph) this).getModel().isExpandedSubProcess(cell)) {
							for (Object child : this.getChildVertices(cell)) {
								Rectangle area = getCellContainmentArea(child);
								Rectangle rect = model.getGeometry(child).getRectangle();
								if (area != null && !area.contains(rect)) {
									geo.setWidth(Math.max(geo.getWidth(), rect.getX() + rect.getWidth() + 20));
									geo.setHeight(Math.max(geo.getHeight(), rect.getY() + rect.getHeight() + 20));
								}
							}
						}
						model.setGeometry(cell, geo);

					}
				}
				fireEvent(new mxEventObject(mxEvent.ALIGN_CELLS, "cells", cells, "align", type));
			} finally {
				model.endUpdate();
			}
		}
		return cells;
	}

	public Object[] distributeCells(String type) {
		Object[] cells = getSelectionCells();
		if (cells != null && cells.length > 2) {
			Object parent = null;
			mxGeometry geo = null;
			List<Object> cells4align = new ArrayList<Object>();
			for (Object cell : cells) {
				if (!model.isEdge(cell) && (parent == null || model.getParent(cell) == parent) && (this instanceof BPMNGraph)
						&& !((BPMNGraph) this).getModel().isBoundaryEvent(cell) && !((BPMNGraph) this).getModel().isAttachedMessage(cell)
						&& !((BPMNGraph) this).getModel().isChoreographyTask(cell) && !((BPMNGraph) this).getModel().isChoreographySubprocess(cell)
						&& !((BPMNGraph) this).getModel().isChoreographyParticipant(cell)) {
					if (parent == null) {
						parent = model.getParent(cell);
					}
					cells4align.add(cell);
				}
			}

			if (type.equals(mxConstants.ALIGN_CENTER)) {
				Collections.sort(cells4align, new Comparator<Object>() {
					public int compare(Object o1, Object o2) {
						mxGeometry geo1 = ((mxCell) o1).getGeometry();
						mxGeometry geo2 = ((mxCell) o2).getGeometry();
						return (int) (geo1.getCenterX() - geo2.getCenterX());
					}
				});
				double offset = ((mxCell) cells4align.get(0)).getGeometry().getCenterX();
				double space = (((mxCell) cells4align.get(cells4align.size() - 1)).getGeometry().getCenterX() - offset) / (cells4align.size() - 1);

				model.beginUpdate();
				try {
					for (Object cell : cells4align) {
						geo = (mxGeometry) getCellGeometry(cell).clone();
						geo.setX(offset - geo.getWidth() / 2);
						model.setGeometry(cell, geo);
						offset += space;
					}
					fireEvent(new mxEventObject(mxEvent.ALIGN_CELLS, "cells", cells, "distribute", type));
				} finally {
					model.endUpdate();
				}
			} else {
				Collections.sort(cells4align, new Comparator<Object>() {
					public int compare(Object o1, Object o2) {
						mxGeometry geo1 = ((mxCell) o1).getGeometry();
						mxGeometry geo2 = ((mxCell) o2).getGeometry();
						return (int) (geo1.getCenterY() - geo2.getCenterY());
					}
				});
				double offset = ((mxCell) cells4align.get(0)).getGeometry().getCenterY();
				double space = (((mxCell) cells4align.get(cells4align.size() - 1)).getGeometry().getCenterY() - offset) / (cells4align.size() - 1);

				model.beginUpdate();
				try {
					for (Object cell : cells4align) {
						geo = (mxGeometry) getCellGeometry(cell).clone();
						geo.setY(offset - geo.getHeight() / 2);
						model.setGeometry(cell, geo);
						offset += space;
					}
					fireEvent(new mxEventObject(mxEvent.ALIGN_CELLS, "cells", cells, "distribute", type));
				} finally {
					model.endUpdate();
				}
			}
		}
		return cells;
	}

	public String adjustEdgeStyle(Object source, Object target, Object edge) {
		return "defaultEdge";
	}

	public void home() {
		Object root = getRootCell();
		Object current = getCurrentRoot();
		if (current != null && current != root) {
			view.setCurrentRoot(root);

			mxCellState state = view.getState(current);
			if (state != null) {
				setSelectionCell(current);
			}
		}
	}

	public void exitGroup() {
		Object root = getRootCell();
		Object current = getCurrentRoot();

		if (current != null && current != root) {
			view.setCurrentRoot(model.getParent(current));

			mxCellState state = view.getState(current);
			if (state != null) {
				setSelectionCell(current);
			}
		}
	}

	public Object getRootCell() {
		Object root = model.getChildAt(model.getRoot(), 0);
		Object current = getCurrentRoot();
		if (current == null || current == root) {
			return root;
		}
		for (Object r : mxGraphModel.getChildren(model, model.getRoot())) {
			if (r != root && model.isAncestor(r, current)) {
				return r;
			}
		}
		return root;
	}

	protected String getTargetForCell(Object cell) {
		return "_blank";
	}

}
