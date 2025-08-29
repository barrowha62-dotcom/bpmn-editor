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
package org.yaoqiang.dmn.graph.swing;

import java.awt.Point;

import org.yaoqiang.dmn.graph.handler.DMNConnectionHandler;
import org.yaoqiang.dmn.graph.model.DMNGraphModel;
import org.yaoqiang.dmn.graph.view.DMNGraph;
import org.yaoqiang.graph.swing.GraphComponent;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.dmn.elements.TextAnnotation;

import com.mxgraph.model.mxICell;

public class DMNGraphComponent extends GraphComponent {

	private static final long serialVersionUID = -8807801111312869793L;

	public DMNGraphComponent(DMNGraph graph) {
		super(graph);
	}

	public DMNGraph getGraph() {
		return (DMNGraph) graph;
	}

	public boolean canImportCell(Object cell) {
		if (!getGraph().isEditMode()) {
			return false;
		}
		if (cell == null) {
			return false;
		}
		DMNGraph graph = getGraph();
		DMNGraphModel model = graph.getModel();
		if (model.isBPMNElement(cell) && !model.isAnnotation(cell)) {
			return false;
		}
		return true;
	}

	public Object[] importCells(Object[] cells, double dx, double dy, Object target, Point location) {
		DMNGraphModel model = getGraph().getModel();
		if (cells.length > 0 && cells[0] instanceof mxICell) {
			mxICell dropCell = (mxICell) cells[0];
			if (model.isAnnotation(dropCell)) {
				org.yaoqiang.model.bpmn.elements.artifacts.TextAnnotation bpmnAnnotation = (org.yaoqiang.model.bpmn.elements.artifacts.TextAnnotation) dropCell
						.getValue();
				TextAnnotation dmnAnnotation = new TextAnnotation(bpmnAnnotation.getText(), bpmnAnnotation.getTextFormat());
				XMLElement nameEl = bpmnAnnotation.get("yaoqiang:name");
				if (nameEl != null) {
					dmnAnnotation.add(new XMLAttribute(dmnAnnotation, "yaoqiang:name", nameEl.toValue()));
				}
				dropCell.setValue(dmnAnnotation);
			}
		}
		return super.importCells(cells, dx, dy, target, location);
	}

	protected DMNConnectionHandler createConnectionHandler() {
		return new DMNConnectionHandler(this);
	}

}
