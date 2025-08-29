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

import java.awt.Rectangle;

import org.yaoqiang.bpmn.graph.model.BPMNGraphModel;
import org.yaoqiang.bpmn.graph.swing.BPMNGraphComponent;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.Lane;
import org.yaoqiang.model.bpmn.elements.process.LaneSets;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxEvent;
import com.mxgraph.util.mxEventObject;
import com.mxgraph.util.mxEventSource;

/**
 * SwimlaneManager
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class SwimlaneManager extends mxEventSource {

	protected BPMNGraphComponent graphComponent;

	protected BPMNGraph graph;

	protected BPMNGraphModel model;

	public SwimlaneManager(BPMNGraphComponent graphComponent) {
		if (this.graph != null) {
			this.graph.removeListener(handler);
		}

		this.graphComponent = graphComponent;
		this.graph = graphComponent.getGraph();
		this.model = graphComponent.getGraph().getModel();

		if (this.graph != null) {
			this.graph.addListener(null, handler);
		}
	}

	public final mxIEventListener getHandler() {
		return handler;
	}

	protected mxIEventListener handler = new mxIEventListener() {
		public void invoke(Object source, mxEventObject evt) {
			String eventName = evt.getName();
			if (evt.getName().equals(mxEvent.REPAINT) || evt.getName().equals(mxEvent.CONNECT_CELL) || evt.getName().equals(mxEvent.CELL_CONNECTED)
					|| evt.getName().equals(mxEvent.CHANGE) || evt.getName().equals(mxEvent.ORDER_CELLS) || evt.getName().equals(mxEvent.CELLS_ORDERED)) {
				return;
			}

			Object cell = null;
			Object[] cells = (Object[]) evt.getProperty("cells");
			if (cells != null && cells.length > 0) {
				cell = (mxCell) cells[0];
			}
			if (!graph.isSwimlane(cell) && !eventName.equals(mxEvent.ROOT) && !eventName.equals(mxEvent.MOVE_CELLS) && !eventName.equals(mxEvent.FOLD_CELLS)
					&& !eventName.equals(mxEvent.RESIZE_CELLS)) {
				return;
			}

			if (graph.isSwimlane(cell)) {
				Object swimlane = cell;
				if (eventName.equals(mxEvent.MOVE_CELLS)) {
					Object target = evt.getProperty("target");
					moveSwimlaneToXOffset(swimlane, target, false);
					Object rootSwimlane = moveSwimlaneToYOffset(swimlane, target);
					layoutSwimlane(rootSwimlane);
				} else if (eventName.equals(mxEvent.REMOVE_CELLS)) {
					if (model.isLane(swimlane)) {
						arrangeLanesAndResize(getRemovedSwimlaneParent(swimlane));
					}
				} else if (eventName.equals(mxEvent.CELLS_RESIZED) || eventName.equals(mxEvent.FOLD_CELLS)) {
					// Length
					if (model.isLane(swimlane)) {
						moveSwimlaneToXOffset(swimlane, model.getParent(swimlane), true);
						setSwimlaneLength(swimlane, graph.isVerticalSwimlane(swimlane));
					}

					// Height
					Object parent = model.getParent(swimlane);
					if (graph.isSwimlane(parent)) {
						arrangeLanesAndResize(parent);
					} else {
						layoutSwimlane(swimlane);
					}
				}
			} else {
				if (eventName.equals(mxEvent.MOVE_CELLS) || eventName.equals(mxEvent.FOLD_CELLS)) {
					Object clone = evt.getProperty("clone");
					if (clone != null && (Boolean) clone) {
						return;
					}
					Object target = evt.getProperty("target");
					if (target == null) {
						target = graph.getParentSwimlane(cell);
					}
					if (target == null) {
						return;
					}

					// Length
					if (model.isLane(target)) {
						setSwimlaneLength(target, graph.isVerticalSwimlane(target));
					}

					// Height
					Object parent = model.getParent(target);
					if (graph.isSwimlane(target)) {
						if (graph.isSwimlane(parent)) {
							arrangeLanesAndResize(parent);
						} else {
							layoutSwimlane(target);
						}
					}
				}
			}
		}
	};

	private void setSwimlaneLength(Object swimlane, boolean vertical) {
		double length = 0;
		if (vertical) {
			length = model.getGeometry(swimlane).getHeight();
		} else {
			length = model.getGeometry(swimlane).getWidth();
		}
		Object parent = model.getParent(swimlane);
		for (Object lane : model.getChildLanes(parent)) {
			if (lane == swimlane) {
				continue;
			}
			mxGeometry geo = (mxGeometry) model.getGeometry(lane).clone();
			if (vertical) {
				geo.setHeight(length);
			} else {
				geo.setWidth(length);
			}
			model.setGeometry(lane, geo);
			setChildLanesLength(lane, vertical);
		}
		if (graph.isSwimlane(parent)) {
			mxGeometry geo = (mxGeometry) model.getGeometry(parent).clone();
			if (vertical) {
				geo.setHeight(length + mxConstants.DEFAULT_STARTSIZE);
			} else {
				geo.setWidth(length + mxConstants.DEFAULT_STARTSIZE);
			}
			model.setGeometry(parent, geo);
			setSwimlaneLength(parent, vertical);
		}
	}

	private void setChildLanesLength(Object swimlane, boolean vertical) {
		double length = 0;
		if (vertical) {
			length = model.getGeometry(swimlane).getHeight() - mxConstants.DEFAULT_STARTSIZE;
		} else {
			length = model.getGeometry(swimlane).getWidth() - mxConstants.DEFAULT_STARTSIZE;
		}

		for (Object lane : model.getChildLanes(swimlane)) {
			mxGeometry geo = (mxGeometry) model.getGeometry(lane).clone();
			if (vertical) {
				geo.setHeight(length);
			} else {
				geo.setWidth(length);
			}
			model.setGeometry(lane, geo);
			setChildLanesLength(lane, vertical);
		}
	}

	private void moveSwimlaneToXOffset(Object swimlane, Object target, boolean resize) {
		mxGeometry geo = (mxGeometry) model.getGeometry(swimlane).clone();

		if (graph.isSwimlane(target)) { // it's lane
			if (graph.isVerticalSwimlane(swimlane)) {
				geo.setY(mxConstants.DEFAULT_STARTSIZE); // align with parent swimlane title
				if (!resize) {
					geo.setHeight(model.getGeometry(target).getHeight() - mxConstants.DEFAULT_STARTSIZE);
				}
			} else {
				geo.setX(mxConstants.DEFAULT_STARTSIZE); // align with parent swimlane title
				if (!resize) {
					geo.setWidth(model.getGeometry(target).getWidth() - mxConstants.DEFAULT_STARTSIZE);
				}
			}
		} else {
			if (graph.isVerticalSwimlane(swimlane)) {
				if (geo.getY() < Constants.SWIMLANE_START_POINT) { // outside page
					geo.setY(Constants.SWIMLANE_START_POINT); // move in page
				} else { // inside page
					if (model.isLane(swimlane)) {
						geo.setY(Constants.SWIMLANE_START_POINT); // align swimlane title
					}
				}
			} else {
				if (geo.getX() < Constants.SWIMLANE_START_POINT) { // outside page
					geo.setX(Constants.SWIMLANE_START_POINT); // move in page
				} else { // inside page
					if (model.isLane(swimlane)) {
						geo.setX(Constants.SWIMLANE_START_POINT); // align swimlane title
					}
				}
			}
		}

		model.setGeometry(swimlane, geo);
	}

	private Object moveSwimlaneToYOffset(Object swimlane, Object target) {
		Object rootSwimlane = null;

		mxGeometry geo = (mxGeometry) model.getGeometry(swimlane).clone();
		if (graph.isSwimlane(target)) { // it's lane
			double yOffset = calculateLaneYOffset(swimlane, target); // align with sibling lane
			if (graph.isVerticalSwimlane(swimlane)) {
				geo.setX(yOffset);
			} else {
				geo.setY(yOffset);
			}
			rootSwimlane = resizeParentSwimlane(swimlane); // resize parent swimlane
		} else {
			double yOffset = Constants.SWIMLANE_START_POINT;
			if (model.isPool(swimlane)) {// pool need below lanes
				double lastLaneOffset = GraphUtils.getLastLaneOffset(graph, graph.isVerticalSwimlane(swimlane));
				yOffset += lastLaneOffset;
			}
			if (graph.isVerticalSwimlane(swimlane)) {
				if (geo.getX() < yOffset) { // outside page
					geo.setX(yOffset); // move in page
				}
			} else {
				if (geo.getY() < yOffset) { // outside page
					geo.setY(yOffset); // move in page
				}
			}
			rootSwimlane = swimlane;
		}
		model.setGeometry(swimlane, geo);

		return rootSwimlane;
	}

	private double calculateLaneYOffset(Object swimlane, Object parent) {
		double yOffset = 0;
		if (graph.hasChildLane(parent)) {
			BPMNGraphModel model = graph.getModel();
			int laneCount = model.getChildCount(parent);

			for (int i = 0; i < laneCount; i++) {
				Object lane = model.getChildAt(parent, i);
				if (model.isLane(lane) && lane != swimlane) {
					if (graph.isVerticalSwimlane(swimlane)) {
						yOffset += model.getGeometry(lane).getWidth();
					} else {
						yOffset += model.getGeometry(lane).getHeight();
					}
				}
			}
		}
		return yOffset;
	}

	private Object resizeParentSwimlane(Object swimlane) {
		Object rootSwimlane = model.getParent(swimlane);

		Object parent = rootSwimlane;
		while (graph.isSwimlane(parent)) {
			rootSwimlane = parent;

			mxGeometry geo = (mxGeometry) model.getGeometry(parent).clone();
			double size = calculateSwimlaneSize(parent);
			if (graph.isVerticalSwimlane(swimlane)) {
				geo.setWidth(size);
			} else {
				geo.setHeight(size);
			}
			model.setGeometry(parent, geo);

			parent = model.getParent(parent);
			GraphUtils.arrangeChildLanesInOrder(graph, parent);
		}

		return rootSwimlane;
	}

	private double calculateSwimlaneSize(Object swimlane) {
		double size = 0;
		int laneCount = model.getChildCount(swimlane);
		for (int i = 0; i < laneCount; i++) {
			Object lane = model.getChildAt(swimlane, i);
			if (model.isLane(lane)) {
				if (graph.isVerticalSwimlane(swimlane)) {
					size += model.getGeometry(lane).getWidth();
				} else {
					size += model.getGeometry(lane).getHeight();
				}
			}
		}
		return size;
	}

	private Object getRemovedSwimlaneParent(Object swimlane) {
		Object parent = null;
		XMLElement parentElement = ((Lane) model.getValue(swimlane)).getParent().getParent().getParent();
		if (parentElement instanceof LaneSets) {
			parentElement = parentElement.getParent();
			if (parentElement instanceof SubProcess) {
				parent = model.getCell(((SubProcess) parentElement).getId());
			} else if (parentElement instanceof BPMNProcess) {
				Participant participant = BPMNModelUtils.getParticipantByProcessId(((BPMNProcess) parentElement).getId(),
						BPMNModelUtils.getDefinitions(parentElement));
				if (participant != null) {
					parent = model.getCell(participant.getId());
				} else {
					parent = model.getCell(((BPMNProcess) parentElement).getId());
				}
			}
		} else if (parentElement instanceof Lane) {
			parent = model.getCell(((Lane) parentElement).getId());
		}
		if (parent == null) {
			parent = graph.getDefaultParent();
		}
		return parent;
	}

	private void layoutSwimlane(Object swimlane) {
		if (model.isPool(swimlane)) {
			layoutPool(swimlane, model.isVerticalPool(swimlane));
		} else if (model.isLane(swimlane)) {
			layoutLane(swimlane, model.isVerticalLane(swimlane));
			arrangeLanesAndResize(model.getParent(swimlane));
		}
	}

	private void layoutPool(Object pool, boolean vertical) {
		mxGeometry geo = (mxGeometry) model.getGeometry(pool).clone();

		int tolerance = Constants.POOL_SPACING - 10;
		Rectangle rect = (Rectangle) geo.getRectangle().clone();
		rect.grow(0, tolerance);

		Object root = model.getParent(pool);
		int cellCount = model.getChildCount(root);
		if (vertical) {
			for (int i = 0; i < cellCount; i++) {
				Object cell = model.getChildAt(root, i);
				if (model.isVerticalPool(cell) && cell != pool) {
					mxGeometry tmp = (mxGeometry) model.getGeometry(cell).clone();
					if (rect.intersects(tmp.getRectangle())) {
						if (geo.getX() > tmp.getX()) {
							geo.setX(tmp.getX() + tmp.getWidth() + Constants.POOL_SPACING);
							model.setGeometry(pool, geo);
							layoutPool(pool, vertical);
						} else {
							tmp.setX(geo.getX() + geo.getWidth() + Constants.POOL_SPACING);
							model.setGeometry(cell, tmp);
							layoutPool(cell, vertical);
						}
					}
				}
			}
		} else {
			for (int i = 0; i < cellCount; i++) {
				Object cell = model.getChildAt(root, i);
				if (model.isHorizontalPool(cell) && cell != pool) {
					mxGeometry tmp = (mxGeometry) model.getGeometry(cell).clone();
					if (rect.intersects(tmp.getRectangle())) {
						if (geo.getY() > tmp.getY()) {
							geo.setY(tmp.getY() + tmp.getHeight() + Constants.POOL_SPACING);
							model.setGeometry(pool, geo);
							layoutPool(pool, vertical);
						} else {
							tmp.setY(geo.getY() + geo.getHeight() + Constants.POOL_SPACING);
							model.setGeometry(cell, tmp);
							layoutPool(cell, vertical);
						}
					}
				}
			}
		}

	}

	private void layoutLane(Object lane, boolean vertical) {
		mxGeometry geo = (mxGeometry) model.getGeometry(lane).clone();
		Rectangle rect = (Rectangle) geo.getRectangle().clone();

		Object root = model.getParent(lane);
		int cellCount = model.getChildCount(root);
		if (vertical) {
			for (int i = 0; i < cellCount; i++) {
				Object cell = model.getChildAt(root, i);
				if (model.isVerticalLane(cell) && cell != lane) {
					mxGeometry tmp = (mxGeometry) model.getGeometry(cell).clone();
					if (rect.intersects(tmp.getRectangle())) {
						if (geo.getX() > tmp.getX()) {
							geo.setX(tmp.getX() + tmp.getWidth());
							model.setGeometry(lane, geo);
							layoutLane(lane, vertical);
						} else {
							tmp.setX(geo.getX() + geo.getWidth());
							model.setGeometry(cell, tmp);
							layoutLane(cell, vertical);
						}
					}
				}
			}
		} else {
			for (int i = 0; i < cellCount; i++) {
				Object cell = model.getChildAt(root, i);
				if (model.isHorizontalLane(cell) && cell != lane) {
					mxGeometry tmp = (mxGeometry) model.getGeometry(cell).clone();
					if (rect.intersects(tmp.getRectangle())) {
						if (geo.getY() > tmp.getY()) {
							geo.setY(tmp.getY() + tmp.getHeight());
							model.setGeometry(lane, geo);
							layoutLane(lane, vertical);
						} else {
							tmp.setY(geo.getY() + geo.getHeight());
							model.setGeometry(cell, tmp);
							layoutLane(cell, vertical);
						}
					}
				}
			}
		}
	}

	private void arrangeLanesAndResize(Object parent) {
		double yOffset = graph.isSwimlane(parent) ? 0 : Constants.SWIMLANE_START_POINT;
		for (Object lane : model.getChildLanesInOrder(parent)) {
			mxGeometry geo = (mxGeometry) model.getGeometry(lane).clone();
			if (graph.isVerticalSwimlane(lane)) {
				if (geo.getX() != yOffset) {
					geo.setX(yOffset);
					model.setGeometry(lane, geo);
				}
				yOffset += geo.getWidth();
			} else {
				if (geo.getY() != yOffset) {
					geo.setY(yOffset);
					model.setGeometry(lane, geo);
				}
				yOffset += geo.getHeight();
			}
		}
		if (graph.isSwimlane(parent)) {
			double size = calculateSwimlaneSize(parent);
			if (size > 0) {
				mxGeometry geo = (mxGeometry) model.getGeometry(parent).clone();
				if (graph.isVerticalSwimlane(parent)) {
					if (geo.getWidth() != size) {
						geo.setWidth(size);
						model.setGeometry(parent, geo);
						arrangeLanesAndResize(model.getParent(parent));
					}
				} else {
					if (geo.getHeight() != size) {
						geo.setHeight(size);
						model.setGeometry(parent, geo);
						arrangeLanesAndResize(model.getParent(parent));
					}
				}

			}
		}
	}

}
