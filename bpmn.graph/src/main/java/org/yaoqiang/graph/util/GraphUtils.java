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
package org.yaoqiang.graph.util;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.bpmn.graph.io.BPMNCodec;
import org.yaoqiang.bpmn.graph.model.BPMNGraphModel;
import org.yaoqiang.bpmn.graph.swing.BPMNGraphComponent;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.graph.canvas.SvgCanvas;
import org.yaoqiang.graph.model.GraphModel;
import org.yaoqiang.graph.view.Graph;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.Documentation;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.bpmn.elements.process.data.DataElement;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;
import org.yaoqiang.model.bpmn.elements.process.data.DataStoreReference;
import org.yaoqiang.model.dmn.elements.DMNElement;
import org.yaoqiang.model.util.XMLModelUtils;

import com.mxgraph.canvas.mxICanvas;
import com.mxgraph.canvas.mxImageCanvas;
import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.model.mxGraphModel.mxStyleChange;
import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.swing.view.mxInteractiveCanvas;
import com.mxgraph.util.mxCellRenderer;
import com.mxgraph.util.mxCellRenderer.CanvasFactory;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxDomUtils;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxRectangle;
import com.mxgraph.util.mxUndoableEdit.mxUndoableChange;
import com.mxgraph.util.mxUtils;
import com.mxgraph.view.mxCellState;
import com.mxgraph.view.mxGraphView;

/**
 * GraphUtils
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class GraphUtils {

	public static ImageIcon ATTACHMENT_ICON = new ImageIcon(GraphUtils.class.getResource("/org/yaoqiang/graph/images/attachment.png"));

	static ImageIcon CURSOR_ICON = new ImageIcon(GraphUtils.class.getResource("/org/yaoqiang/graph/images/arrow.gif"));

	public static Cursor getConnectCursor(mxGraphComponent graphComponent) {
		Point hotSpot = new Point(CURSOR_ICON.getIconWidth(), CURSOR_ICON.getIconHeight());
		if (!System.getProperty("os.name").startsWith("Windows")) {
			hotSpot = new Point(CURSOR_ICON.getIconWidth() / 2, CURSOR_ICON.getIconHeight() / 2);
		}
		Cursor cursor = graphComponent.getToolkit().createCustomCursor(CURSOR_ICON.getImage(), hotSpot, "ConnectCursor");
		return cursor;
	}

	public static boolean hasLane(final BPMNGraph graph, final boolean vertical) {
		return getLanes(graph, vertical, graph.getDefaultParent()).size() > 0;
	}

	public static boolean hasLane(final BPMNGraph graph, final boolean vertical, Object parent) {
		return getLanes(graph, vertical, parent).size() > 0;
	}

	public static List<Object> getLanes(final BPMNGraph graph, final boolean vertical) {
		return getLanes(graph, vertical, graph.getDefaultParent());
	}

	public static List<Object> getLanes(final BPMNGraph graph, final boolean vertical, Object parent) {
		List<Object> lanes = new ArrayList<Object>();
		for (Object cell : mxGraphModel.getChildVertices(graph.getModel(), parent)) {
			if (vertical ? graph.getModel().isVerticalLane(cell) : graph.getModel().isHorizontalLane(cell)) {
				lanes.add(cell);
			}
		}
		return lanes;
	}

	public static double getLastLaneOffset(final BPMNGraph graph, final boolean vertical) {
		double maxOffset = 0;
		for (Object lane : getLanes(graph, vertical)) {
			mxGeometry geo = graph.getModel().getGeometry(lane);
			double offset = 0;
			if (vertical) {
				offset = geo.getX() + geo.getWidth();
			} else {
				offset = geo.getY() + geo.getHeight();
			}
			if (offset > maxOffset) {
				maxOffset = offset;
			}
		}
		return maxOffset;
	}

	public static void getOutgoingCells(Set<Object> outgoingCells, BPMNGraph graph, Object cell, Object edge, Object parent) {
		outgoingCells.add(cell);
		for (Object e : graph.getOutgoingEdges(cell, parent)) {
			if (e == edge) {
				continue;
			}
			Object next = graph.getModel().getTerminal(e, false);
			if (outgoingCells.contains(e)) {
				return;
			}
			outgoingCells.add(e);
			outgoingCells.add(next);
			getIncomingCells(outgoingCells, graph, next, e, parent);
			getOutgoingCells(outgoingCells, graph, next, null, parent);
		}
	}

	public static void getIncomingCells(Set<Object> incomingCells, BPMNGraph graph, Object cell, Object edge, Object parent) {
		incomingCells.add(cell);
		for (Object e : graph.getIncomingEdges(cell, parent)) {
			if (e == edge) {
				continue;
			}
			Object previous = graph.getModel().getTerminal(e, true);
			if (incomingCells.contains(e)) {
				return;
			}
			incomingCells.add(e);
			incomingCells.add(previous);
			getOutgoingCells(incomingCells, graph, previous, e, parent);
			getIncomingCells(incomingCells, graph, previous, null, parent);
		}
	}

	public static List<mxCell> getAllAssociations(BPMNGraph graph) {
		List<mxCell> associations = new ArrayList<mxCell>();
		BPMNGraphModel model = graph.getModel();
		Object[] edges = mxGraphModel.getChildEdges(model, graph.getDefaultParent());
		if (edges != null) {
			for (Object edge : edges) {
				if (model.isAssociation(edge)) {
					associations.add((mxCell) edge);
				}
			}
		}
		return associations;
	}

	public static void getAllVerticesInOrder(GraphModel model, Object parent, List<Object> vertices) {
		Object[] children = mxGraphModel.getChildVertices(model, parent);
		if (children != null) {
			vertices.addAll(Arrays.asList(children));
			for (Object v : children) {
				getAllVerticesInOrder(model, v, vertices);
			}
		}
	}

	public static List<mxCell> getAllGroups(BPMNGraph graph) {
		List<mxCell> groups = new ArrayList<mxCell>();
		for (Object cell : graph.getChildVertices(graph.getDefaultParent())) {
			mxCell group = (mxCell) cell;
			if (graph.getModel().isGroupArtifact(group) && group.getValue().toString().length() != 0) {
				groups.add(group);
			}
		}
		return groups;
	}

	public static List<Object> getAllPools(BPMNGraphComponent graphComponent, boolean auto) {
		BPMNGraphModel model = graphComponent.getGraph().getModel();
		List<Object> pools = new ArrayList<Object>();
		Object[] cells = model.getCells().values().toArray();

		for (int i = 0; i < cells.length; i++) {
			if (model.isPool(cells[i])) {
				if (auto) {
					pools.add(cells[i]);
				} else {
					pools.add(cells[i]);
				}
			}
		}

		return pools;
	}

	public static List<Object> getAllLeafLanes(BPMNGraph graph, Object parent) {
		List<Object> lanes = new ArrayList<Object>();
		List<Object> vertices = new ArrayList<Object>();
		if (parent == null) {
			parent = graph.getDefaultParent();
		}
		GraphUtils.getAllVerticesInOrder(graph.getModel(), parent, vertices);

		for (Object cell : vertices) {
			if (graph.getModel().isLane(cell) && !graph.hasChildLane(cell)) {
				lanes.add(cell);
			}
		}

		return lanes;
	}

	public static List<String> getAllDataRefsInLane(GraphModel model, Object laneCell) {
		List<String> dataRefs = new ArrayList<String>();
		List<Object> vertices = new ArrayList<Object>();

		GraphUtils.getAllVerticesInOrder(model, laneCell, vertices);

		for (Object cell : vertices) {
			Object value = model.getValue(cell);
			if (value instanceof DataObjectReference || value instanceof DataStoreReference) {
				dataRefs.add(((FlowElement) value).getId());
			}
		}

		return dataRefs;
	}

	public static mxCell getChoreographyActivity(GraphModel model, Object parent) {
		Object[] partCells = mxGraphModel.getChildVertices(model, parent);
		Object act = null;
		for (int i = 0; i < partCells.length; i++) {
			if (model.isChoreographyTask(partCells[i]) || model.isChoreographySubprocess(partCells[i])) {
				act = partCells[i];
			}
		}
		return (mxCell) act;
	}

	public static mxGeometry getCellAbsoluteGeometry(GraphModel model, Object cell) {
		mxCell pCell = (mxCell) model.getParent(cell);
		mxGeometry pgeo = new mxGeometry();
		while (pCell != null && pCell.getGeometry() != null) {
			pgeo.setX(pgeo.getX() + pCell.getGeometry().getX());
			pgeo.setY(pgeo.getY() + pCell.getGeometry().getY());
			pCell = (mxCell) model.getParent(pCell);
		}
		mxGeometry geo = (mxGeometry) model.getGeometry(cell).clone();
		geo.setX(geo.getX() + pgeo.getX());
		geo.setY(geo.getY() + pgeo.getY());
		return geo;
	}

	public static void arrangeChoreography(BPMNGraphModel model, Object cell, boolean fold) {
		mxGeometry geo = model.getGeometry(cell);
		Object act = getChoreographyActivity(model, cell);
		if (act == null) {
			return;
		}
		mxGeometry ageo = model.getGeometry(act);
		double partHeight = 0;

		Object[] partCells = mxGraphModel.getChildVertices(model, cell);

		// arrange width
		for (Object part : partCells) {
			if (model.isChoreographyParticipant(part)) {
				mxGeometry pgeo = model.getGeometry(part);
				if (fold) {
					pgeo.setWidth(ageo.getWidth());
				} else {
					pgeo.setWidth(geo.getWidth());
				}
				partHeight += pgeo.getHeight();
				model.setGeometry(part, pgeo);
			}
		}

		if (fold) {
			// arrange parent size
			geo.setHeight(partHeight + ageo.getHeight());
			geo.setWidth(ageo.getWidth());
			model.setGeometry(cell, geo);
		} else {
			// arrange activity size
			ageo.setWidth(geo.getWidth());
			ageo.setHeight(geo.getHeight() - partHeight);
			model.setGeometry(act, ageo);
		}

		List<Object> partList = new ArrayList<Object>();
		partList.addAll(Arrays.asList(partCells));
		Collections.sort(partList, new Comparator<Object>() {
			public int compare(Object o1, Object o2) {
				mxGeometry geo1 = ((mxCell) o1).getGeometry();
				mxGeometry geo2 = ((mxCell) o2).getGeometry();
				return (int) (geo1.getY() - geo2.getY());
			}

		});
		Iterator<Object> it = partList.iterator();
		Object upper = it.next();
		while (it.hasNext()) {
			Object part = it.next();
			mxGeometry tmp = model.getGeometry(part);
			tmp.setY(model.getGeometry(upper).getY() + model.getGeometry(upper).getHeight());
			model.setGeometry(part, tmp);
			upper = part;
		}

	}

	public static void rotateSwimlane(final BPMNGraphComponent graphComponent) {
		final BPMNGraph graph = graphComponent.getGraph();
		final BPMNGraphModel model = graph.getModel();
		List<Object> pools = GraphUtils.getAllPools(graphComponent, true);
		if (pools.isEmpty()) {
			return;
		}

		List<Object> swimlanes = new ArrayList<Object>(pools);
		List<Object> children = new ArrayList<Object>();
		for (Object pool : pools) {
			swimlanes.addAll(mxGraphModel.filterDescendants(model, new mxGraphModel.Filter() {
				public boolean filter(Object cell) {
					return model.isLane(cell);
				}
			}, pool));
			children.addAll(mxGraphModel.filterDescendants(model, new mxGraphModel.Filter() {
				public boolean filter(Object cell) {
					return !graph.isSwimlane(cell);
				}
			}, pool));
		}

		double tmp = 0;
		for (Object swimlane : swimlanes) {
			mxGeometry geo = ((mxCell) swimlane).getGeometry();
			tmp = geo.getHeight();
			geo.setHeight(geo.getWidth());
			geo.setWidth(tmp);

			boolean vertical = graph.isVerticalSwimlane(swimlane);
			if (vertical) {
				geo.setY(geo.getX());
				model.setStyle(swimlane, (model.isPool(swimlane) ? "p" : "l") + model.getStyle(swimlane).substring(9));
			} else {
				geo.setX(geo.getY());
				model.setStyle(swimlane, "vertical" + (model.isPool(swimlane) ? "P" : "L") + model.getStyle(swimlane).substring(1));
			}
		}

		Set<Object> edges = new HashSet<Object>();
		for (Object child : children) {
			mxGeometry geo = ((mxCell) child).getGeometry();
			if (model.isEdge(child)) {
				edges.add(child);
				List<mxPoint> points = geo.getPoints();
				if (points != null && !points.isEmpty()) {
					geo.setPoints(null);
				}
			} else {
				tmp = geo.getX();
				geo.setX(geo.getY());
				geo.setY(tmp);
			}
			graph.extendParent(child);
		}

		for (Object pool : pools) {
			GraphUtils.arrangeSwimlaneLength(graphComponent, pool, true, false);
		}
		GraphUtils.arrangeSwimlanePosition(graphComponent);

		for (Object e : edges) {
			mxGeometry geo = ((mxCell) e).getGeometry();
			geo.setX(0);
			geo.setY(0);
		}

		graph.clearSelection();
		graph.refresh();
	}

	public static void arrangeAllSwimlaneLength(BPMNGraphComponent graphComponent, boolean auto) {
		List<Object> pools = getAllPools(graphComponent, auto);
		for (Object pool : pools) {
			arrangeSwimlaneLength(graphComponent, pool, true, false);
		}
	}

	public static void arrangeSwimlaneLength(final BPMNGraphComponent graphComponent, Object cell, boolean child, boolean fold) {
		final BPMNGraphModel model = graphComponent.getGraph().getModel();
		mxCell swimlane = (mxCell) cell;
		mxGeometry geo = swimlane.getGeometry();
		double width = 0;

		// arrange parent swimlanes
		Object parent = model.getParent(swimlane);
		while (graphComponent.getGraph().isSwimlane(parent)) {
			if (!fold) {
				arrangeSwimlaneLength(graphComponent, parent, false, false);
			}
			parent = model.getParent(parent);
		}
		parent = model.getParent(swimlane);
		if (graphComponent.getGraph().isSwimlane(parent) || model.isSubProcess(parent)) {
			if (graphComponent.getGraph().isVerticalSwimlane(swimlane)) {
				width = model.getGeometry(parent).getHeight() - mxConstants.DEFAULT_STARTSIZE - 1;
				if (model.isSubProcess(parent)) {
					width -= Constants.SWIMLANE_START_POINT - 20;
				}
				geo.setHeight(width);
			} else {
				width = model.getGeometry(parent).getWidth() - mxConstants.DEFAULT_STARTSIZE - 1;
				if (model.isSubProcess(parent)) {
					width -= Constants.SWIMLANE_START_POINT - 20;
				}
				geo.setWidth(width);
			}
		} else {
			if (graphComponent.getGraph().isVerticalSwimlane(swimlane)) {
				geo.setHeight(graphComponent.getSwimlaneMaxHeight());
			} else {
				geo.setWidth(graphComponent.getSwimlaneMaxWidth());
			}
		}

		if (graphComponent.getGraph().isPlane(model.getParent(swimlane))) {
			if (graphComponent.getGraph().isVerticalSwimlane(swimlane)) {
				geo.setY(Constants.SWIMLANE_START_POINT);
			} else {
				geo.setX(Constants.SWIMLANE_START_POINT);
			}
		} else {
			if (graphComponent.getGraph().isVerticalSwimlane(swimlane)) {
				geo.setY(mxConstants.DEFAULT_STARTSIZE + 1);
			} else {
				geo.setX(mxConstants.DEFAULT_STARTSIZE + 1);
			}
		}
		model.setGeometry(swimlane, geo);

		// arrange child swimlanes
		if (child) {
			Collection<Object> childlanes = mxGraphModel.filterDescendants(model, new mxGraphModel.Filter() {
				public boolean filter(Object cell) {
					return graphComponent.getGraph().isSwimlane(cell) && !model.isSubProcess(model.getParent(cell));
				}
			}, swimlane);

			if (childlanes.size() > 1) {
				childlanes.remove(swimlane);
				for (Object lane : childlanes) {
					arrangeSwimlaneLength(graphComponent, lane, false, false);
				}
			}
		}
	}

	public static void arrangeSwimlaneSize(final BPMNGraph graph, Object cell, boolean other, boolean fold, boolean remove) {
		final BPMNGraphModel model = graph.getModel();
		mxCell swimlane = (mxCell) cell;
		Set<Object> movedlanes = new HashSet<Object>();
		movedlanes.add(swimlane);

		// arrange folded swimlanes
		if (graph.isCollapsedSwimlane(swimlane)) {
			mxGeometry geo = model.getGeometry(swimlane);
			if (graph.isVerticalSwimlane(cell)) {
				geo.setWidth(Constants.SWIMLANE_SIZE / 3);
			} else {
				geo.setHeight(Constants.SWIMLANE_SIZE / 3);
			}
			model.setGeometry(swimlane, geo);
		}

		// arrange moved swimlanes
		Object parent = model.getParent(swimlane);
		if (other && !fold) {
			parent = swimlane;
		}

		while (graph.isSwimlane(parent)) {
			double size = 0;
			Object[] cells = mxGraphModel.getChildVertices(model, parent);
			for (int i = 0; i < cells.length; i++) {
				if (other && !graph.isSwimlane(cells[i]))
					break;
				if (graph.isVerticalSwimlane(cell)) {
					size += model.getGeometry(cells[i]).getWidth();
				} else {
					size += model.getGeometry(cells[i]).getHeight();
				}
				movedlanes.add(cells[i]);
			}

			mxGeometry geo = model.getGeometry(parent);

			if (size > 0) {
				if (graph.isVerticalSwimlane(cell)) {
					geo.setWidth(size);
				} else {
					geo.setHeight(size);
				}
			}

			model.setGeometry(parent, geo);

			movedlanes.add(parent);
			parent = model.getParent(parent);
		}

		// arrange other swimlanes
		if (!other && !fold && !remove) {
			Collection<Object> swimlanes = mxGraphModel.filterDescendants(model, new mxGraphModel.Filter() {
				public boolean filter(Object cell) {
					return !model.isCollapsed(model.getParentPool(cell)) && (graph.hasChildNonLane(cell) || graph.isEmptySwimlane(cell));
				}
			});
			swimlanes.removeAll(movedlanes);

			for (Object lane : swimlanes) {
				arrangeSwimlaneSize(graph, lane, true, false, false);
			}
		}
	}

	public static void arrangeSwimlanePosition(final BPMNGraphComponent graphComponent) {
		final BPMNGraph graph = graphComponent.getGraph();
		Collection<Object> pools = mxGraphModel.filterDescendants(graph.getModel(), new mxGraphModel.Filter() {
			public boolean filter(Object cell) {
				return graph.getModel().isPool(cell);
			}
		});

		List<Object> poolList = new ArrayList<Object>();
		poolList.addAll(pools);
		Collections.sort(poolList, new Comparator<Object>() {
			public int compare(Object o1, Object o2) {
				mxGeometry geo1 = ((mxCell) o1).getGeometry();
				mxGeometry geo2 = ((mxCell) o2).getGeometry();
				if (graph.isVerticalSwimlane(o1)) {
					return (int) (geo1.getX() - geo2.getX());
				} else {
					return (int) (geo1.getY() - geo2.getY());
				}
			}

		});

		for (Object pool : poolList) {
			if (graph.isVerticalSwimlane(pool)) {
				arrangePoolXOffset(graphComponent, pool);
				arrangeLaneXOffset(graph, pool);
			} else {
				arrangePoolYOffset(graphComponent, pool);
				arrangeLaneYOffset(graph, pool);
			}
		}
	}

	public static void arrangePoolYOffset(final BPMNGraphComponent graphComponent, Object cell) {
		final BPMNGraph graph = graphComponent.getGraph();
		BPMNGraphModel model = graph.getModel();
		mxGeometry geo = model.getGeometry(cell);
		mxCellState state = graph.getView().getState(cell);
		Rectangle rect = state == null ? geo.getRectangle() : state.getRectangle();
		double yOffset = Constants.POOL_SPACING;
		Object pool = graphComponent.getCellAt(graphComponent.getSwimlaneMaxWidth() / 4, rect.y - Constants.POOL_SPACING / 2);
		if (pool == null) {
			pool = graphComponent.getCellAt(graphComponent.getSwimlaneMaxWidth() / 4, rect.y - 1);
		}
		if (pool == null) {
			pool = graphComponent.getCellAt(graphComponent.getSwimlaneMaxWidth() / 4, rect.y - Constants.POOL_SPACING);
		}
		if (model.isLane(pool)) {
			pool = model.getParentPool(pool);
		}
		if (pool != cell && model.isPool(pool)) {
			mxGeometry tmp = model.getGeometry(pool);
			yOffset += tmp.getY() + tmp.getHeight();
			geo.setY(yOffset);
			model.setGeometry(cell, geo);
		} else if (pool == null && model.isPool(cell)) {
			mxGeometry tmp = model.getGeometry(cell);
			if (tmp.getY() < 50) {
				geo.setY(Constants.SWIMLANE_START_POINT);
			}
			model.setGeometry(cell, geo);
		}

	}

	public static void arrangePoolXOffset(final BPMNGraphComponent graphComponent, Object cell) {
		final BPMNGraph graph = graphComponent.getGraph();
		BPMNGraphModel model = graph.getModel();
		mxGeometry geo = model.getGeometry(cell);
		mxCellState state = graph.getView().getState(cell);
		Rectangle rect = state == null ? geo.getRectangle() : state.getRectangle();
		double xOffset = Constants.POOL_SPACING;
		Object pool = graphComponent.getCellAt(rect.x - Constants.POOL_SPACING / 2, graphComponent.getSwimlaneMaxWidth() / 4);
		if (pool == null) {
			pool = graphComponent.getCellAt(rect.x - 1, graphComponent.getSwimlaneMaxWidth() / 4);
		}
		if (pool == null) {
			pool = graphComponent.getCellAt(rect.x - Constants.POOL_SPACING, graphComponent.getSwimlaneMaxWidth() / 4);
		}
		if (model.isLane(pool)) {
			pool = model.getParentPool(pool);
		}
		if (pool != cell && model.isPool(pool)) {
			mxGeometry tmp = model.getGeometry(pool);
			xOffset += tmp.getX() + tmp.getWidth();
			geo.setX(xOffset);
			model.setGeometry(cell, geo);
		} else if (pool == null && model.isPool(cell)) {
			mxGeometry tmp = model.getGeometry(cell);
			if (tmp.getX() < 50) {
				geo.setX(Constants.SWIMLANE_START_POINT);
			}
			model.setGeometry(cell, geo);
		}

	}

	public static void arrangeLaneYOffset(final BPMNGraph graph, Object cell) {
		if (graph.hasChildLane(cell)) {
			BPMNGraphModel model = graph.getModel();
			double yOffset = 0;
			int laneCount = model.getChildCount(cell);

			for (int i = 0; i < laneCount; i++) {
				Object lane = model.getChildAt(cell, i);
				if (model.isLane(lane)) {
					mxGeometry geo = model.getGeometry(lane);
					geo.setY(yOffset);
					model.setGeometry(lane, geo);
					yOffset += model.getGeometry(lane).getHeight();
					arrangeLaneYOffset(graph, lane);
				}
			}
		}
	}

	public static void arrangeLaneXOffset(final BPMNGraph graph, Object cell) {
		if (graph.hasChildLane(cell)) {
			BPMNGraphModel model = graph.getModel();
			double xOffset = 0;
			int laneCount = model.getChildCount(cell);

			for (int i = 0; i < laneCount; i++) {
				Object lane = model.getChildAt(cell, i);
				if (model.isLane(lane)) {
					mxGeometry geo = model.getGeometry(lane);
					geo.setX(xOffset);
					model.setGeometry(lane, geo);
					xOffset += model.getGeometry(lane).getWidth();
					arrangeLaneXOffset(graph, lane);
				}
			}
		}
	}

	public static void arrangeChildLanesInOrder(BPMNGraph graph, Object parent) {
		double yOffset = 0;
		BPMNGraphModel model = graph.getModel();
		for (Object lane : model.getChildLanesInOrder(parent)) {
			if (yOffset == 0 && !model.isLane(parent) && !model.isPool(parent)) {
				yOffset = Constants.SWIMLANE_START_POINT;
			}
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
	}

	public static String setEdgeStyle(Graph graph, Object cell) {
		Object src = graph.getModel().getTerminal(cell, true);
		Object tgt = graph.getModel().getTerminal(cell, false);
		String style = graph.adjustEdgeStyle(src, tgt, cell);
		graph.getModel().setStyle(cell, style);
		return style;
	}

	public static void moveLableToBottomLeft(Graph graph, Object[] cells) {
		graph.setCellStyles(mxConstants.STYLE_LABEL_POSITION, mxConstants.ALIGN_LEFT, cells);
		graph.setCellStyles(mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.ALIGN_BOTTOM, cells);
		graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_RIGHT, cells);
		graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_MIDDLE, cells);
		graph.setSelectionCells(cells);
		GraphUtils.setElementStyles(graph, mxConstants.STYLE_LABEL_POSITION, mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.STYLE_ALIGN,
				mxConstants.STYLE_VERTICAL_ALIGN);
	}

	public static void moveLableToTopLeft(Graph graph, Object[] cells) {
		graph.setCellStyles(mxConstants.STYLE_LABEL_POSITION, mxConstants.ALIGN_LEFT, cells);
		graph.setCellStyles(mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.ALIGN_TOP, cells);
		graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_RIGHT, cells);
		graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_MIDDLE, cells);
		graph.setSelectionCells(cells);
		GraphUtils.setElementStyles(graph, mxConstants.STYLE_LABEL_POSITION, mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.STYLE_ALIGN,
				mxConstants.STYLE_VERTICAL_ALIGN);
	}

	public static void moveLableToLeftTop(Graph graph, Object[] cells) {
		graph.setCellStyles(mxConstants.STYLE_LABEL_POSITION, mxConstants.ALIGN_LEFT, cells);
		graph.setCellStyles(mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.ALIGN_TOP, cells);
		graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_RIGHT, cells);
		graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_MIDDLE, cells);
		graph.setSelectionCells(cells);
		GraphUtils.setElementStyles(graph, mxConstants.STYLE_LABEL_POSITION, mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.STYLE_ALIGN,
				mxConstants.STYLE_VERTICAL_ALIGN);
	}

	public static void moveLableToRightTop(Graph graph, Object[] cells) {
		graph.setCellStyles(mxConstants.STYLE_LABEL_POSITION, mxConstants.ALIGN_RIGHT, cells);
		graph.setCellStyles(mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.ALIGN_TOP, cells);
		graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_LEFT, cells);
		graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_MIDDLE, cells);
		graph.setSelectionCells(cells);
		GraphUtils.setElementStyles(graph, mxConstants.STYLE_LABEL_POSITION, mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.STYLE_ALIGN,
				mxConstants.STYLE_VERTICAL_ALIGN);
	}

	public static boolean hasAttachments(Object cell) {
		boolean hasAttachments = false;
		BaseElement el = (BaseElement) ((mxCell) cell).getValue();
		for (XMLElement doc : el.getDocumentations().getXMLElements()) {
			String format = ((Documentation) doc).getTextFormat();
			if (format.length() != 0 && !format.equals("text/plain") && !format.equals("text/url")) {
				return true;
			}
		}
		return hasAttachments;
	}

	public static void export(String bpmnFile, String file) {
		String ext = ".png";
		if (file.length() > 0 && file.endsWith(".bpmn")) {
			System.out.println("Generating BPMN XML file...");
			ext = ".bpmn";
		} else if (file.length() > 0 && file.endsWith(".svg")) {
			System.out.println("Generating BPMN SVG file...");
			ext = ".svg";
		} else {
			System.out.println("Generating BPMN diagram...");
			if (file.length() > 0) {
				if (!file.endsWith(ext)) {
					int index = file.lastIndexOf(".");
					if (index > 0) {
						file = file.substring(0, file.lastIndexOf(".")) + ext;
					} else {
						file = file + ext;
					}
				}
			} else {
				int index = bpmnFile.lastIndexOf(".");
				if (index > 0) {
					file = bpmnFile.substring(0, index) + ext;
				} else {
					file = bpmnFile + ext;
				}
			}
		}

		if (new File(file).exists()) {
			String tmpFile = file;
			int num = 0;
			while (new File(tmpFile).exists()) {
				num++;
				tmpFile = file.substring(0, file.lastIndexOf(".")) + num + ext;
			}
			file = tmpFile;
		}

		BPMNGraph graph = new BPMNGraph(new BPMNGraphModel());
		BPMNGraphComponent graphComponent = new BPMNGraphComponent(graph);
		BPMNCodec codec = new BPMNCodec(graph);
		codec.decode(bpmnFile);
		if (codec.isAutolayout()) {
			for (Object pool : graph.getAllPools()) {
				GraphUtils.arrangeSwimlaneSize(graph, pool, false, false, false);
			}
			GraphUtils.arrangeSwimlanePosition(graphComponent);
		}

		if (".png".equalsIgnoreCase(ext)) {
			BufferedImage image = GraphUtils.generateDiagram(graphComponent);
			if (image != null) {
				try {
					ImageIO.write(image, ext.substring(1), new File(file));
				} catch (IOException e) {
					e.printStackTrace();
				}
				System.out.println("The BPMN diagram is exported to an image file : " + file);
			}
		} else if (".svg".equalsIgnoreCase(ext)) {
			SvgCanvas canvas = (SvgCanvas) mxCellRenderer.drawCells(graph, null, 1, null, true, false, new CanvasFactory() {
				public mxICanvas createCanvas(int width, int height) {
					SvgCanvas canvas = new SvgCanvas(SvgUtils.createSvgDocument(width, height));
					canvas.setEmbedded(true);
					return canvas;
				}
			});
			try {
				mxUtils.writeFile(XMLModelUtils.getXml(canvas.getDocument()), file);
			} catch (IOException e) {
				e.printStackTrace();
			}
			System.out.println("The BPMN diagram is exported to an svg file : " + file);
		} else {
			graph.getBpmnModel().setExporter("Yaoqiang BPMN Editor");
			graph.getBpmnModel().setExporterVersion("6.2");
			try {
				mxUtils.writeFile(XMLModelUtils.getXml(codec.encode().getDocumentElement()), file);
			} catch (IOException e) {
				e.printStackTrace();
			}
			System.out.println("The BPMN Definitions is exported to an xml file : " + file);
		}
	}

	public static BufferedImage generateDiagram(BPMNGraphComponent graphComponent) {
		return generateDiagram(graphComponent.getGraph(), null, 1, null, null, null);
	}

	public static BufferedImage generateDiagram(BPMNGraphComponent graphComponent, Color background) {
		return generateDiagram(graphComponent.getGraph(), background, 1, null, null, null);
	}

	public static BufferedImage generateDiagram(BPMNGraphComponent graphComponent, List<String> highLightedActivityIds) {
		return generateDiagram(graphComponent.getGraph(), null, 1, highLightedActivityIds, "#00FF00", "#FFFF00");
	}

	public static BufferedImage generateDiagram(BPMNGraph graph, Color background, double scale, List<String> highLightedActivityIds,
			String highlightStrokeColor, String highlightFillColor) {
		mxImageCanvas canvas = null;
		BPMNGraphModel model = graph.getModel();
		mxGraphView view = graph.getView();

		boolean eventsEnabled = view.isEventsEnabled();
		view.setEventsEnabled(false);

		if (highLightedActivityIds != null) {
			for (String id : highLightedActivityIds) {
				Object cell = model.getCell(id);
				if (cell != null) {
					if (highlightStrokeColor != null) {
						model.setStyle(cell, model.getStyle(cell) + ";strokeWidth=3;strokeColor=" + highlightStrokeColor);
					}
					if (highlightFillColor != null) {
						Color tmp = mxUtils.parseColor(highlightFillColor);
						String gradientColor = "#" + mxUtils
								.getHexColorString(new Color(Math.max(tmp.getRed() - 48, 0), Math.max(tmp.getGreen() - 48, 0), Math.max(tmp.getBlue() - 48, 0)))
								.substring(2);
						model.setStyle(cell, model.getStyle(cell) + ";fillColor=" + highlightFillColor + ";gradientColor=" + gradientColor);
					}
				}
			}
		}

		Object[] cells = new Object[] { graph.getDefaultParent() };

		try {
			mxRectangle clip = graph.getBoundsForCells(cells, false, true, true);
			if (clip != null && clip.getWidth() > 0 && clip.getHeight() > 0) {
				clip.grow(1);
				Rectangle rect = clip.getRectangle();
				canvas = new mxImageCanvas(new mxInteractiveCanvas(), rect.width + 1, rect.height + 1, background, true);
				if (canvas != null) {
					double previousScale = canvas.getScale();
					mxPoint previousTranslate = canvas.getTranslate();

					try {
						canvas.setTranslate(-rect.x, -rect.y);
						canvas.setScale(view.getScale());

						for (int i = 0; i < cells.length; i++) {
							graph.drawCell(canvas, cells[i]);
						}
					} finally {
						canvas.setScale(previousScale);
						canvas.setTranslate(previousTranslate.getX(), previousTranslate.getY());
					}
				}
			}
		} finally {
			view.setEventsEnabled(eventsEnabled);
		}

		return (canvas != null) ? canvas.destroy() : null;
	}

	public static List<String> saveProcessImages(BPMNGraphComponent graphComponent, String filename, String ext, double scale, Color bg,
			boolean saveSubProcess) {
		List<String> imageFileNames = new ArrayList<String>();
		Graph graph = graphComponent.getGraph();
		String imageFileName = filename.substring(0, filename.lastIndexOf('.'));
		System.setProperty(Constants.MAIN_FILE_NAME, imageFileName);
		for (Object cell : mxGraphModel.getChildren(graph.getModel(), graph.getModel().getRoot())) {
			mxCell diagramCell = (mxCell) cell;
			String id = diagramCell.getId();
			String diagramName = ((org.w3c.dom.Element) diagramCell.getValue()).getAttribute("name");

			if (!id.equals("_1")) {
				filename = imageFileName + "_" + diagramName + "(" + id + ")." + ext;
			}
			imageFileNames.add(filename);

			if (ext.equals("svg")) {
				SvgCanvas canvas = (SvgCanvas) mxCellRenderer.drawCells(graph, new Object[] { diagramCell }, 1, null, true, false, new CanvasFactory() {
					public mxICanvas createCanvas(int width, int height) {
						SvgCanvas canvas = new SvgCanvas(SvgUtils.createSvgDocument(width, height));
						canvas.setEmbedded(true);
						return canvas;
					}
				});
				try {
					mxUtils.writeFile(XMLModelUtils.getXml(canvas.getDocument()), filename);
				} catch (IOException e) {
					e.printStackTrace();
				}
			} else {
				BufferedImage image = mxCellRenderer.createBufferedImage(graph, new Object[] { diagramCell }, scale, bg, graphComponent.isAntiAlias(), null,
						true, false, graphComponent.getCanvas());
				if (image != null) {
					try {
						ImageIO.write(image, ext, new File(filename));
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
			}

			if (saveSubProcess) {
				imageFileNames.addAll(saveSubProcessImages(graphComponent, imageFileName, ext, id, diagramName, scale, bg));
			}
		}
		System.setProperty(Constants.MAIN_FILE_NAME, "");
		return imageFileNames;
	}

	private static List<String> saveSubProcessImages(BPMNGraphComponent graphComponent, String imageFileName, String ext, String id, String diagramName,
			double scale, Color bg) {
		List<String> imageFileNames = new ArrayList<String>();
		BPMNGraph graph = graphComponent.getGraph();
		Object currentRoot = graph.getCurrentRoot();
		XMLElement container = null;
		if (id.equals("_1")) {
			container = BPMNModelUtils.getDefaultFlowElementsContainer(graph.getBpmnModel());
		} else {
			container = graph.getBpmnModel().getProcess(id);
		}
		for (XMLElement el : BPMNModelUtils.getFlowElements(container, null, SubProcess.class)) {
			SubProcess subProcess = (SubProcess) el;
			String filename = imageFileName + "_" + diagramName + "(" + id + ")_" + subProcess.getName() + "(" + subProcess.getId() + ")." + ext;
			imageFileNames.add(filename);
			Object subProcessCell = graph.getModel().getCell(subProcess.getId());
			graph.getView().setCurrentRoot(subProcessCell);

			if (ext.equals("svg")) {
				SvgCanvas canvas = (SvgCanvas) mxCellRenderer.drawCells(graph, new Object[] { subProcessCell }, 1, null, true, false, new CanvasFactory() {
					public mxICanvas createCanvas(int width, int height) {
						SvgCanvas canvas = new SvgCanvas(SvgUtils.createSvgDocument(width, height));
						canvas.setEmbedded(true);
						return canvas;
					}
				});
				try {
					mxUtils.writeFile(XMLModelUtils.getXml(canvas.getDocument()), filename);
				} catch (IOException e) {
					e.printStackTrace();
				}
			} else {
				BufferedImage subProcessImage = mxCellRenderer.createBufferedImage(graph, new Object[] { subProcessCell }, scale, bg,
						graphComponent.isAntiAlias(), null, true, false, graphComponent.getCanvas());
				if (subProcessImage != null) {
					try {
						ImageIO.write(subProcessImage, ext, new File(filename));
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
			}

		}
		graph.getView().setCurrentRoot(currentRoot);
		return imageFileNames;
	}

	public static mxCell generateDiagramCell() {
		return generateDiagramCell(null, ResourceMap.getString("untitledDiagram.title"));
	}

	public static mxCell generateDiagramCell(String id, String name) {
		Document doc = mxDomUtils.createDocument();
		Element value = doc.createElement("diagram");
		Map<String, String> attrs = new HashMap<String, String>();
		attrs.put("name", name);
		attrs.put("background", "#FFFFFF");
		attrs.put("horizontalCount", Constants.SETTINGS.getProperty("pageNumH", "1"));
		attrs.put("verticalCount", Constants.SETTINGS.getProperty("pageNumV", "1"));
		for (Entry<String, String> e : attrs.entrySet()) {
			value.setAttribute(e.getKey(), e.getValue());
		}
		mxCell cell = new mxCell(value);
		if (id != null) {
			cell.setId(id);
		}
		return cell;
	}

	public static mxCell generateOrganizationCell(String style, String name) {
		mxCell orgCell = null;
		List<String> objectClass = null;
		Map<String, String> attrs = new HashMap<String, String>();

		if ("organizationRoot".equals(style)) {
			objectClass = Arrays.asList("dcObject", "organization");
			attrs.put("dc", name);
			attrs.put("o", name);
		} else if ("organization".equals(style)) {
			objectClass = Arrays.asList("organization", "top");
			attrs.put("o", name);
		} else if ("organizationalUnit".equals(style)) {
			objectClass = Arrays.asList("organizationalUnit", "top");
			attrs.put("ou", name);
		} else if ("organizationalRole".equals(style)) {
			objectClass = Arrays.asList("organizationalRole", "top");
			attrs.put("cn", name);
		} else if ("organizationalPerson".equals(style)) {
			objectClass = Arrays.asList("inetOrgPerson", "organizationalPerson", "person", "top");
			attrs.put("cn", name);
			attrs.put("sn", name);
		} else if ("groupOfNames".equals(style)) {
			objectClass = Arrays.asList("groupOfNames", "top");
			attrs.put("cn", name);
		}

		Document doc = mxDomUtils.createDocument();
		Element value = doc.createElement("entry");
		for (Entry<String, String> e : attrs.entrySet()) {
			value.setAttribute(e.getKey(), e.getValue());
		}
		Element el = null;
		for (String c : objectClass) {
			el = doc.createElement("objectClass");
			el.setAttribute("name", c);
			value.appendChild(el);
		}

		orgCell = new mxCell(value, new mxGeometry(), style);
		orgCell.setVertex(true);

		return orgCell;
	}

	public static void resetElementStyles(BPMNGraph graph, List<mxUndoableChange> changes) {
		for (mxUndoableChange c : changes) {
			if (c instanceof mxStyleChange) {
				mxStyleChange styleChange = (mxStyleChange) c;
				Object cell = styleChange.getCell();
				String style = styleChange.getStyle();
				if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
					cell = GraphUtils.getChoreographyActivity(graph.getModel(), cell);
				}
				BaseElement el = (BaseElement) graph.getModel().getValue(cell);
				XMLExtensionElement parent = el.getExtensionElements();
				XMLExtensionElement styleElement = parent.getChildElement("yaoqiang:style");
				if (styleElement != null) {
					parent.removeChildElement(styleElement);
				}
				styleElement = new XMLExtensionElement(parent, "yaoqiang:style");
				styleElement.setPrefix("yaoqiang");
				parent.addChildElement(styleElement);
				String[] styles = style.split(";");
				for (String s : styles) {
					String[] attr = s.split("=");
					if (attr.length == 2) {
						styleElement.setAttribute(attr[0], attr[1]);
					}
				}
			}
		}
	}

	public static void setElementStyles(Graph graph, String... attrs) {
		setElementStyles(graph, null, attrs);
	}

	public static void setElementStyles(Graph graph, Object cell, String... attrs) {
		Object el = null;
		Object[] cells = null;
		if (cell != null) {
			cells = new Object[] { cell };
		} else {
			cells = graph.getSelectionCells();
		}
		for (Object c : cells) {
			if (graph.isChoreography(c) || graph.isSubChoreography(c)) {
				c = GraphUtils.getChoreographyActivity(graph.getModel(), c);
			}
			el = graph.getModel().getValue(c);
			if (el != null) {
				XMLExtensionElement parent = null;
				if (el instanceof BaseElement) {
					parent = ((BaseElement) el).getExtensionElements();
				} else if (el instanceof DMNElement) {
					parent = ((DMNElement) el).getExtensionElements();
				}
				XMLExtensionElement styleElement = parent.getChildElement("yaoqiang:style");
				if (attrs.length == 0) {
					if (styleElement != null) {
						parent.removeChildElement(styleElement);
					}
				} else {
					if (styleElement == null) {
						styleElement = new XMLExtensionElement(parent, "yaoqiang:style");
						styleElement.setPrefix("yaoqiang");
						parent.addChildElement(styleElement);
					}
					for (String attr : attrs) {
						styleElement.setAttribute(attr, (String) graph.getCellStyle(c).get(attr));
					}
				}
			}
		}
	}

	public static void removeElementStyles(Graph graph, String... attrs) {
		Object el = null;
		for (Object c : graph.getSelectionCells()) {
			if (graph.isChoreography(c) || graph.isSubChoreography(c)) {
				c = GraphUtils.getChoreographyActivity(graph.getModel(), c);
			}
			el = graph.getModel().getValue(c);
			if (el != null) {
				XMLExtensionElement parent = null;
				if (el instanceof BaseElement) {
					parent = ((BaseElement) el).getExtensionElements();
				} else if (el instanceof DMNElement) {
					parent = ((DMNElement) el).getExtensionElements();
				}
				XMLExtensionElement styleElement = parent.getChildElement("yaoqiang:style");
				if (styleElement != null) {
					if (attrs.length == 0) {
						parent.removeChildElement(styleElement);
					} else {
						for (String attr : attrs) {
							styleElement.removeAttribute(attr);
						}
					}
				}
			}
		}
	}

	public static void setElementLabel(Graph graph, Object cell) {
		GraphModel model = graph.getModel();
		mxGeometry geo = model.getGeometry(cell);
		mxPoint offset = geo.getOffset();
		Object value = model.getValue(cell);
		if (offset != null && value instanceof BaseElement) {
			BaseElement el = (BaseElement) value;
			XMLExtensionElement parent = el.getExtensionElements();
			XMLExtensionElement labelElement = parent.getChildElement("yaoqiang:label");
			if (labelElement == null) {
				labelElement = new XMLExtensionElement(parent, "yaoqiang:label");
				labelElement.setPrefix("yaoqiang");
				parent.addChildElement(labelElement);
			}
			if (geo.isRelative()) {
				labelElement.setAttribute("x", Double.toString(geo.getX()));
				labelElement.setAttribute("y", Double.toString(geo.getY()));
			}
			labelElement.setAttribute("offset-x", Double.toString(offset.getX()));
			labelElement.setAttribute("offset-y", Double.toString(offset.getY()));
		}
	}

	public static String validateEdge(BPMNGraph graph, Object edge, Object source, Object target) {
		StringBuffer error = new StringBuffer();
		String style = graph.adjustEdgeStyle(source, target, edge);
		BPMNGraphModel model = graph.getModel();

		if (model.isSequenceFlow(edge) && !"defaultEdge".equals(style) || model.isMessageFlow(edge) && !style.startsWith("messageFlow")
				|| model.isDataAssociation(edge) && !"dataAssociation".equals(style)
				|| model.getStyle(edge).startsWith("association") && !"association".equals(style)
				|| model.getStyle(edge).startsWith("compensationAssociation") && !"compensationAssociation".equals(style)) {
			error.append(Resources.getString("WarningInvalidConnection.text") + "\n");
		}

		Object srcParent = model.getParent(source);
		if (graph.isSwimlane(source)) {
			srcParent = source;
		}
		if (model.isBoundaryEvent(source) || graph.isChoreography(srcParent) || graph.isSubChoreography(srcParent)) {
			srcParent = model.getParent(srcParent);
		}
		Object tgtParent = model.getParent(target);
		if (graph.isSwimlane(target)) {
			tgtParent = target;
		}
		if (model.isBoundaryEvent(target) || graph.isChoreography(tgtParent) || graph.isSubChoreography(tgtParent)) {
			tgtParent = model.getParent(tgtParent);
		}

		if (model.isAncestor(source, target) || model.isAncestor(target, source) && !model.isExpandedSubProcess(target)) {
			error.append(Resources.getString("WarningInvalidConnection.text") + "\n");
		}

		if (model.isEdge(source)) {
			if (!style.equals(Constants.EDGE_TYPE_ASSOCIATION) && !style.equals(Constants.EDGE_TYPE_DATA_ASSOCIATION)
					|| model.getTerminal(source, true) == target || model.getTerminal(source, false) == target) {
				error.append(Resources.getString("WarningInvalidConnection.text") + "\n");
			}
		}
		if (model.isEdge(target)) {
			if (!style.equals(Constants.EDGE_TYPE_ASSOCIATION) && !style.equals(Constants.EDGE_TYPE_DATA_ASSOCIATION)
					|| model.getTerminal(target, true) == source || model.getTerminal(target, false) == source) {
				error.append(Resources.getString("WarningInvalidConnection.text") + "\n");
			}
		}

		if (model.isBoundaryEvent(target) && model.isNoneEvent(target)) {
			error.append(Resources.getString("WarningInvalidConnection.text") + "\n");
		}

		if (graph.isOrganizationRoot(target)) {
			error.append(Resources.getString("WarningInvalidConnection.text") + "\n");
		}

		if ((model.isGroupArtifact(source) || model.isGroupArtifact(target)) && (!model.isAnnotation(source) && !model.isAnnotation(target))) {
			error.append(Resources.getString("WarningInvalidConnection.text") + "\n");
		}
		// for (Object e: graph.getOutgoingEdges(target)) {
		// if (graph.isSequenceFlow(e)) {
		// if (model.getTerminal(e, false) == source) {
		// error.append(mxResources.get("WarningInvalidConnection") + "\n");
		// }
		// }
		// }

		if ((model.isLane(source) || model.isLane(target)) && style.startsWith(Constants.EDGE_TYPE_MESSAGE_FLOW)) {
			error.append(Resources.getString("WarningInvalidConnection.text") + "\n");
		}

		if (model.isSubProcess(srcParent) && srcParent != target || model.isSubProcess(tgtParent)) {
			if (model.hasSameParentPool(srcParent, tgtParent) && srcParent != tgtParent && tgtParent != null && !style.equals(Constants.EDGE_TYPE_ASSOCIATION)
					&& !style.equals(Constants.EDGE_TYPE_DATA_ASSOCIATION)) {
				error.append(Resources.getString("WarningInvalidConnection.text") + "\n");
			}
		}

		// Choreography Participant
		if (model.isChoreographyParticipant(source)) {
			if (model.isEvent(target) || model.isGateway(target) || model.isChoreographyParticipant(target) || model.isChoreographyTask(target)
					|| model.isChoreographySubprocess(target)) {
				error.append(Resources.getString("WarningInvalidConnection.text") + "\n");
			}
		}
		if (model.isChoreographyParticipant(target)) {
			if (model.isEvent(source) || model.isGateway(source) || model.isChoreographyParticipant(source) || model.isChoreographyTask(source)
					|| model.isChoreographySubprocess(source)) {
				error.append(Resources.getString("WarningInvalidConnection.text") + "\n");
			}
		}
		if (style.startsWith(Constants.EDGE_TYPE_MESSAGE_FLOW) && (model.isChoreographyTask(source) || model.isChoreographySubprocess(source)
				|| model.isChoreographyTask(target) || model.isChoreographySubprocess(target))) {
			error.append(Resources.getString("WarningInvalidConnection.text") + "\n");
		}

		// Start/Link Event P283, Intermediate Event P297 ,Instantiate Event
		// Gateway P337
		if ((model.isTargetLinkEvent(target) || model.isBoundaryEvent(target) || model.isInstantiateReceiveTask(target)
				|| model.isInstantiateEventGateway(target) || model.isStartEvent(target)) && style.equals(Constants.EDGE_TYPE_SEQUENCE_FLOW)) {
			if (model.isStartEvent(target)) {
				error.append(Resources.getString("WarningStartEventMustNotHaveAnyIncomingSequenceFlows.text") + "\n");
			} else if (model.isTargetLinkEvent(target)) {
				error.append(Resources.getString("WarningTargetLinkEventMustNotHaveAnyIncomingSequenceFlows.text") + "\n");
			} else if (model.isBoundaryEvent(target)) {
				error.append(Resources.getString("WarningAttachedIntermediateEventMustNotHaveAnyIncomingSequenceFlows.text") + "\n");
			} else if (model.isInstantiateEventGateway(target)) {
				error.append(Resources.getString("WarningInstantiateEventGatewayMustNotHaveAnyIncomingSequenceFlows.text") + "\n");
			} else if (model.isInstantiateReceiveTask(target)) {
				error.append(Resources.getString("WarningInstantiateReceiveTaskMustNotHaveAnyIncomingSequenceFlows.text") + "\n");
			}
		}

		// Start Event P283
		if (model.isStartEvent(source) && style.startsWith(Constants.EDGE_TYPE_MESSAGE_FLOW)) {
			error.append(Resources.getString("WarningStartEventMustNotHaveAnyOutgoingMessageFlows.text") + "\n");
		}

		// End Event P287
		if (model.isEndEvent(target) && style.startsWith(Constants.EDGE_TYPE_MESSAGE_FLOW)) {
			error.append(Resources.getString("WarningEndEventMustNotHaveAnyIncomingMessageFlows.text") + "\n");
		}
		if (model.isEndEvent(source) && !model.isMessageEvent(source) && style.startsWith(Constants.EDGE_TYPE_MESSAGE_FLOW)) {
			error.append(Resources.getString("WarningOnlyMessageEndEventMayHaveOutgoingMessageFlows.text") + "\n");
		}

		if (model.isReceiveTask(source) && style.startsWith(Constants.EDGE_TYPE_MESSAGE_FLOW)) {
			error.append(Resources.getString("WarningReceiveTaskMustNotHaveAnyOutgoingMessageFlows.text") + "\n");
		}
		if (model.isSendTask(target) && style.startsWith(Constants.EDGE_TYPE_MESSAGE_FLOW)) {
			error.append(Resources.getString("WarningSendTaskMustNotHaveAnyIncomingMessageFlows.text") + "\n");
		}

		// Intermediate Event P298
		if ((model.isIntermediateEvent(source) && !model.isMessageIntermediateEvent(source)
				|| model.isIntermediateEvent(target) && !model.isMessageIntermediateEvent(target)) && style.startsWith(Constants.EDGE_TYPE_MESSAGE_FLOW)) {
			error.append(Resources.getString("WarningOnlyMessageIntermediateEventMayHaveOneIncomingOrOutgoingMessageFlow.text") + "\n");
		}

		// End/Link Event P287
		if ((model.isSourceLinkEvent(source) || model.isEndEvent(source)) && style.equals(Constants.EDGE_TYPE_SEQUENCE_FLOW)) {
			if (model.isEndEvent(source)) {
				error.append(Resources.getString("WarningEndEventMustNotHaveAnyOutgoingSequenceFlows.text") + "\n");
			} else if (model.isSourceLinkEvent(source)) {
				error.append(Resources.getString("WarningSourceLinkEventMustNotHaveAnyOutgoingSequenceFlows.text") + "\n");
			}
		}

		// Event Sub-Process P212
		if ((model.isEventSubProcess(source) || model.isEventSubProcess(target)
				&& !model.isAncestor(target, source)/* create start event target inside Sub-Process */) && style.equals(Constants.EDGE_TYPE_SEQUENCE_FLOW)) {
			error.append(Resources.getString("WarningEventSubProcessMustNotHaveAnyIncomingOrOutgoingSequenceFlows.text") + "\n");
		}

		// Gateway P74
		if ((model.isGateway(source) || model.isGateway(target)) && style.startsWith(Constants.EDGE_TYPE_MESSAGE_FLOW)) {
			error.append(Resources.getString("WarningGatewayMustNotHaveAnyIncomingOrOutgoingMessageFlows.text") + "\n");
		}

		// Event Gateway P336
		if (model.isEventGateway(source)) {
			if (!model.isIntermediateEvent(target) && !model.isReceiveTask(target) && !model.isChoreographyTask(target)
					&& !model.isChoreographySubprocess(target)) {
				error.append(Resources.getString("WarningEventGatewayOutgoingSequenceFlowTargetMustBeAnIntermediateEventOrAReceiveTask.text") + "\n");
			}
		}

		if (model.isCompensationActivity(source) || model.isCompensationActivity(target)) {
			if (style.equals(Constants.EDGE_TYPE_SEQUENCE_FLOW)) {
				error.append(Resources.getString("WarningCompensationActivityMustNotHaveAnyIncomingOrOutgoingSequenceFlow.text") + "\n");
			}
		}

		// Data Object
		if (model.isItemAwareElement(source) && model.isItemAwareElement(target)) {
			error.append(Resources.getString("WarningADataAssociationMustNotConnectTwoDataObjectsOrDataStores.text") + "\n");
		}
		if (style.equals(Constants.EDGE_TYPE_DATA_ASSOCIATION) && !model.hasSameParentPool(source, target) && !model.isDataStore(source)
				&& !model.isDataStore(target)) {
			error.append(Resources.getString("WarningInvalidConnection.text") + "\n");
		}

		// if ((model.isSubProcess(source) || model.isSubProcess(target)) &&
		// style.equals(Constants.EDGE_TYPE_DATA_ASSOCIATION)) {
		// error.append(Resources.get("WarningSubProcessMustNotHaveAnyIncomingOrOutgoingDataAssociations.text")
		// + "\n");
		// }
		if (model.isDataOutput(source) && style.equals(Constants.EDGE_TYPE_DATA_ASSOCIATION)) {
			error.append(Resources.getString("WarningDataOutputMustNotHaveAnyOutgoingDataAssociations.text") + "\n");
		}
		if (model.isDataInput(target) && style.equals(Constants.EDGE_TYPE_DATA_ASSOCIATION)) {
			error.append(Resources.getString("WarningDataInputMustNotHaveAnyIncomingDataAssociations.text") + "\n");
		}

		if (model.isEvent(source) && model.isDataStore(target) || model.isEvent(target) && model.isDataStore(source)) {
			error.append(Resources.getString("WarningSourceOrTargetOfDataAssociationToDataStoreMustBeActivity.text") + "\n");
		}

		if (model.isCatchEvent(target) && (model.isDataObject(source) || model.isDataInput(source))) {
			error.append(Resources.getString("WarningCatchEventMustNotHaveAnyIncomingDataAssociations.text") + "\n");
		}
		if (model.isThrowEvent(source) && (model.isDataObject(target) || model.isDataOutput(target))) {
			error.append(Resources.getString("WarningThrowEventMustNotHaveAnyOutgoingDataAssociations.text") + "\n");
		}

		if (model.isGateway(source) && (model.isDataObject(target) || model.isDataStore(target)) && style.equals(Constants.EDGE_TYPE_DATA_ASSOCIATION)) {
			error.append(Resources.getString("WarningGatewayMustNotBeTheSourceOfADataAssociation.text") + "\n");
		}
		if (model.isGateway(target) && (model.isDataObject(source) || model.isDataStore(source)) && style.equals(Constants.EDGE_TYPE_DATA_ASSOCIATION)) {
			error.append(Resources.getString("WarningGatewayMustNotBeTheTargetOfADataAssociation.text") + "\n");
		}
		if ((model.isChoreographyTask(source) || model.isChoreographySubprocess(source)) && (model.isDataOutput(target) || model.isDataStore(target))
				&& style.equals(Constants.EDGE_TYPE_DATA_ASSOCIATION)) {
			error.append(Resources.getString("WarningChoreographyActivityMustNotBeTheSourceOfADataAssociation.text") + "\n");
		}
		if ((model.isChoreographyTask(target) || model.isChoreographySubprocess(target)) && (model.isDataInput(source) || model.isDataStore(source))
				&& style.equals(Constants.EDGE_TYPE_DATA_ASSOCIATION)) {
			error.append(Resources.getString("WarningChoreographyActivityMustNotBeTheTargetOfADataAssociation.text") + "\n");
		}
		return (error.length() > 0) ? error.toString() : null;
	}

	public static String validateCell(BPMNGraph graph, Object cell) {
		StringBuffer error = new StringBuffer("<html>");
		BPMNGraphModel model = graph.getModel();
		Object parent = model.getParent(cell);

		// Gateway
		if (model.isGateway(cell)) {
			int outEdgeCount = 0;
			for (Object edge : graph.getOutgoingEdges(cell)) {
				if (model.isSequenceFlow(edge)) {
					outEdgeCount++;
				}
			}
			int inEdgeCount = 0;
			for (Object edge : graph.getIncomingEdges(cell)) {
				if (model.isSequenceFlow(edge)) {
					inEdgeCount++;
				}
			}
			if (outEdgeCount < 2 && inEdgeCount < 2) {
				error.append(Resources.getString("WarningGatewayMustHaveEitherMultipleOSFsOrMultipleISFs.text") + "\n");
			}
		}
		// Conditional Sequence Flow P127
		if (model.hasConditionalSequenceFlow(cell)) {
			boolean otherEdge = false;
			for (Object edge : graph.getOutgoingEdges(cell)) {
				if (!model.isConditionalSequenceFlow(edge)) {
					otherEdge = true;
					break;
				}
			}
			if (!otherEdge) {
				error.append(Resources.getString("WarningActivityMustHaveOtherOutgoingSequenceFlow.text") + "\n");
			}
		}

		if (model.isCompensationActivity(cell)) {
			for (Object edge : graph.getConnections(cell)) {
				if (!graph.isCompensationAssociation(edge)) {
					error.append(Resources.getString("WarningCompensationActivityMustNotHaveAnyIncomingOrOutgoingSequenceFlow.text") + "\n");
					break;
				}
			}
		}

		// Start/Link Event
		if (model.isTargetLinkEvent(cell) || model.isIntermediateEvent(cell) && !model.isSourceLinkEvent(cell) || model.isStartEvent(cell)) {
			Object[] edges = graph.getOutgoingEdges(cell);
			boolean hasEdge = false;
			for (int i = 0; i < edges.length; i++) {
				if (model.isSequenceFlow(edges[i])) {
					hasEdge = true;
					break;
				}
			}
			if (!hasEdge) {
				if (model.isStartEvent(cell)) {
					error.append(Resources.getString("WarningStartEventMustHaveOutgoingSequenceFlows.text") + "\n");
				} else if (model.isTargetLinkEvent(cell)) {
					error.append(Resources.getString("WarningTargetLinkEventMustHaveOutgoingSequenceFlows.text") + "\n");
				} else if (model.isIntermediateEvent(cell)) {
					if (model.isCompensationIntermediateEvent(cell) && model.isBoundaryEvent(cell)) {
						if (graph.getOutgoingEdges(cell).length == 0) {
							error.append(Resources.getString("WarningAttachedCompensationIntermediateEventMustHaveOutgoingAssociation.text") + "\n");
						}
					} else {
						error.append(Resources.getString("WarningIntermediateEventMustHaveOutgoingSequenceFlows.text") + "\n");
					}
				}
			}
		}

		// End/Link Event , Intermediate Event P297
		if (model.isSourceLinkEvent(cell) || model.isIntermediateEvent(cell) && !model.isBoundaryEvent(cell) && !model.isTargetLinkEvent(cell)
				|| model.isEndEvent(cell)) {
			Object[] edges = graph.getIncomingEdges(cell);
			boolean hasEdge = false;
			for (int i = 0; i < edges.length; i++) {
				if (model.isSequenceFlow(edges[i])) {
					hasEdge = true;
					break;
				}
			}
			if (!hasEdge) {
				if (model.isEndEvent(cell)) {
					error.append(Resources.getString("WarningEndEventMustHaveIncomingSequenceFlows.text") + "\n");
				} else if (model.isSourceLinkEvent(cell)) {
					error.append(Resources.getString("WarningSourceLinkEventMustHaveIncomingSequenceFlows.text") + "\n");
				} else if (model.isIntermediateEvent(cell)) {
					error.append(Resources.getString("WarningIntermediateEventMustHaveIncomingSequenceFlows.text") + "\n");
				}
			}
		}

		// Data Object
		if (model.isDataObject(cell) || model.isDataStore(cell)) {
			Object[] edges = graph.getEdges(cell);
			boolean hasEdge = false;
			for (int i = 0; i < edges.length; i++) {
				if (model.isDataAssociation(edges[i])) {
					hasEdge = true;
					break;
				}
			}
			if (!hasEdge) {
				error.append(Resources.getString("WarningADataObjectOrDataStoreMustHaveAtLeastOneConnectedDataAssociation.text") + "\n");
			}
		}

		// Start Event P276 , Link Event P298
		if (graph.isPlane(cell) || model.isSubProcess(cell)) {
			if (graph.hasEndEvent(cell) && !graph.hasStartEvent(cell)) {
				error.append(Resources.getString("WarningIfThereIsAnEndEventThenThereMustBeAtLeastOneStartEvent.text") + "\n");
			}
			Object[] srcLinks = graph.getLinkEvent(cell, true, null);
			if (srcLinks != null && srcLinks.length > 0) {
				for (int i = 0; i < srcLinks.length; i++) {
					String srcName = model.getLinkEventName(srcLinks[i]);
					Object[] tgtLinks = graph.getLinkEvent(cell, false, srcName);
					if (tgtLinks == null || tgtLinks.length <= 0) {
						error.append(Resources.getString("WarningIfThereIsASourceLinkThereMustBeAMatchingTargetLink.text") + "\n");
					} else if (tgtLinks.length > 1) {
						error.append(Resources.getString("WarningThereMustNotBeMultipleTargetLinksForASingleSourceLink.text") + "\n");
					}
				}
			}
		}

		// End Event P284
		if (graph.isPlane(cell) || model.isSubProcess(cell)) {
			if (graph.hasStartEvent(cell) && !graph.hasEndEvent(cell)) {
				error.append(Resources.getString("WarningIfThereIsAStartEventThenThereMustBeAtLeastOneEndEvent.text") + "\n");
			}
		}

		// Intermediate Event
		if (model.isMessageIntermediateEvent(cell)) {
			Object[] edges = graph.getEdges(cell);

			boolean hasMessageFlow = false;
			for (int i = 0; i < edges.length; i++) {
				if (model.isMessageFlow(edges[i])) {
					if (hasMessageFlow) {
						error.append(Resources.getString("WarningMessageIntermediateEventMayHaveOnlyOneIncomingOrOutgoingMessageFlow.text") + "\n");
						break;
					} else {
						hasMessageFlow = true;
					}
				}
			}
		}

		// Event Sub-Process P212
		if (model.isEventSubProcess(cell)) {
			if (!graph.hasStartEvent(cell)) {
				error.append(Resources.getString("WarningEventSubProcessMustHaveOneAndOnlyOneStartEvent.text") + "\n");
			}
		}

		if (model.isStartEvent(cell) && model.isEventSubProcess(parent)) {
			if (model.isNoneEvent(cell)) {
				error.append(Resources.getString("WarningStartEventOfEventSubProcessMustHaveTrigger.text") + "\n");
			}
		}

		if (model.isAdhocSubProcess(parent)) {
			if (model.isStartEvent(cell)) {
				error.append(Resources.getString("WarningStartEventMustNotBeUsedInAdHocSubProcess.text") + "\n");
			}
			if (model.isEndEvent(cell)) {
				error.append(Resources.getString("WarningEndEventMustNotBeUsedInAdHocSubProcess.text") + "\n");
			}
		}

		if (model.isStartEvent(cell) && model.isSubProcess(parent) && !model.isAdhocSubProcess(parent) && !model.isEventSubProcess(parent)) {
			if (!model.isNoneEvent(cell)) {
				error.append(Resources.getString("WarningASubProcessMustNotHaveAnyNonEmptyStartEvents.text") + "\n");
			}
		}

		if (model.isBoundaryEvent(cell) && model.isNoneEvent(cell)) {
			error.append(Resources.getString("WarningNoneIntermediateEventMayNotBeUsedOnBoundaryOfActivity.text") + "\n");
		}

		// Attached Cancel Intermediate Event P297
		if (model.isCancelBoundaryEvent(cell) && !model.isTransactionSubProcess(parent)) {
			error.append(Resources.getString("WarningCancelIntermediateEventMustBeAttachedToATransactionSubProcess.text") + "\n");
		}
		if (model.isCancelEndEvent(cell) && !model.isTransactionSubProcess(parent)) {
			error.append(Resources.getString("WarningCancelEndEventCanOnlyBeUsedWithinTranSubProcess.text") + "\n");
		}

		// Event Gateway P335
		if (model.isEventGateway(cell)) {
			Object[] edges = graph.getOutgoingEdges(cell);
			int count = 0;
			boolean hasEvent = false;
			boolean hasTask = false;

			for (int i = 0; i < edges.length; i++) {
				if (model.isSequenceFlow(edges[i])) {
					Object targetCell = model.getTerminal(edges[i], false);
					if (model.isMessageIntermediateEvent(targetCell)) {
						hasEvent = true;
					} else if (model.isReceiveTask(targetCell)) {
						hasTask = true;
					}
					count++;
				}
			}
			if (count < 2) {
				error.append(Resources.getString("WarningEventGatewayMustHaveTwoOrMoreOutgoingSequenceFlows.text") + "\n");
			}
			if (hasEvent && hasTask) {
				error.append(Resources.getString("WarningEventGatewayOutgoingSequenceFlowTargetMayHaveOnlyMessageIntermediateEventOrReceiveTask.text") + "\n");
			}
		}

		if (model.isReceiveTask(cell) || model.isIntermediateEvent(cell)) {
			Object[] edges = graph.getIncomingEdges(cell);
			if (edges.length > 1) {
				boolean isEventGatewayTarget = false;
				int eventGatewayCount = 0;
				boolean hasAdditionalIncomingSequenceFlows = false;
				for (int i = 0; i < edges.length; i++) {
					if (model.isSequenceFlow(edges[i])) {
						if (model.isEventGateway(model.getTerminal(edges[i], true))) {
							isEventGatewayTarget = true;
							eventGatewayCount++;
						} else {
							hasAdditionalIncomingSequenceFlows = true;
						}
					}
				}
				if (isEventGatewayTarget && (hasAdditionalIncomingSequenceFlows || eventGatewayCount > 1)) {
					error.append(Resources.getString("WarningEventGatewayTargetMustNotHaveAnyAdditionalIncomingSequenceFlows.text") + "\n");
				}
			} else if (edges.length == 1 && model.isEventGateway(model.getTerminal(edges[0], true)) && model.isReceiveTask(cell)) {
				if (model.getChildCount(cell) > 0 && model.isBoundaryEvent(mxGraphModel.getChildVertices(model, cell)[0])) {
					error.append(Resources.getString("WarningReceiveTasksUsedInEventGatewayMustNotHaveAnyAttachedIntermediateEvents.text") + "\n");
				}
			}
		}

		// Call Activity P185
		if (model.isCallActivity(cell)) {
			CallActivity callActivity = (CallActivity) model.getValue(cell);
			BPMNProcess process = graph.getBpmnModel().getProcess(callActivity.getCalledElement());
			if (process != null) {
				for (XMLElement el : process.getDataInOuts()) {
					DataElement data = (DataElement) el;
					if (callActivity.getDataInputByName(data.getName()) == null && callActivity.getDataOutputByName(data.getName()) == null) {
						error.append(Resources.getString("WarningCallActivityMustFulfillDataRequirements.text") + "\n");
						break;
					}
				}
			}
		}

		if (error.length() > 6)

		{
			return error.append("</html>").toString();
		} else {
			return null;
		}

	}

}
