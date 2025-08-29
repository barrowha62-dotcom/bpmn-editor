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

import java.util.Map;

import org.yaoqiang.bpmn.graph.model.BPMNGraphModel;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.view.Graph;
import org.yaoqiang.graph.view.GraphView;

import com.mxgraph.model.mxIGraphModel;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxUtils;
import com.mxgraph.view.mxCellState;

public class BPMNGraphView extends GraphView {

	public BPMNGraphView(Graph graph) {
		super(graph);
	}

	public BPMNGraph getGraph() {
		return (BPMNGraph) graph;
	}

	public double getWordWrapWidth(mxCellState state) {
		Map<String, Object> style = state.getStyle();
		String shape = mxUtils.getString(style, mxConstants.STYLE_SHAPE, "label");
		if (shape.equals("event") || shape.equals("gateway") || shape.equals("dataobject") || shape.equals("datastore") || shape.equals("conversation")
				|| "message".equals(style.get(Constants.STYLE_TYPE))) {
			return 100;
		}
		return super.getWordWrapWidth(state);
	}

	/**
	 * Recursively creates the cell state for the given cell if visible is true and the given cell is visible. If the
	 * cell is not visible but the state exists then it is removed using removeState.
	 * 
	 * @param cell
	 *            Cell whose cell state should be created.
	 * @param visible
	 *            Boolean indicating if the cell should be visible.
	 */
	public Object validateCell(Object cell, boolean visible) {
		if (cell != null) {
			visible = visible && graph.isCellVisible(cell);
			mxCellState state = getState(cell, visible);

			if (state != null && !visible) {
				removeState(cell);
			} else {
				mxIGraphModel model = graph.getModel();
				int childCount = model.getChildCount(cell);

				for (int i = 0; i < childCount; i++) {
					Object child = model.getChildAt(cell, i);
					boolean collapsed = graph.isCellCollapsed(cell) || getGraph().getModel().isCollapsedSubProcess(cell)
							|| getGraph().isCollapsedSwimlane(cell);
					boolean boundaryEvent = getGraph().getModel().isBoundaryEvent(child);
					validateCell(child, visible && (cell == currentRoot ? !boundaryEvent : (collapsed ? boundaryEvent : true)));
				}
			}
		}

		return cell;
	}

	public Object getVisibleTerminal(Object edge, boolean source) {
		BPMNGraphModel model = getGraph().getModel();
		Object result = model.getTerminal(edge, source);
		Object best = result;

		while (result != null && result != currentRoot) {
			if (!graph.isCellVisible(best) || graph.isCellCollapsed(result)
					|| model.isCollapsedSubProcess(result) && !model.isBoundaryEvent(model.getTerminal(edge, source))) {
				best = result;
			}

			result = model.getParent(result);
		}

		// Checks if the result is not a layer
		if (model.getParent(best) == model.getRoot()) {
			best = null;
		}

		return best;
	}

	public Object setCurrentRoot(Object root) {
		if (currentRoot != root) {
			mxCurrentRootChange change = new mxCurrentRootChange(this, root);
			change.execute();
			// mxUndoableEdit edit = new mxUndoableEdit(this, false);
			// edit.add(change);
			// fireEvent(new mxEventObject(mxEvent.UNDO, "edit", edit));
		}
		return root;
	}

}
