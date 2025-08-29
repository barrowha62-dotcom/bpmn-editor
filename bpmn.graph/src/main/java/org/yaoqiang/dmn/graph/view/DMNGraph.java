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
package org.yaoqiang.dmn.graph.view;

import java.awt.Point;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.dmn.graph.model.DMNGraphModel;
import org.yaoqiang.graph.model.GraphModel;
import org.yaoqiang.graph.view.Graph;
import org.yaoqiang.model.dmn.elements.DMNElement;
import org.yaoqiang.model.dmn.elements.DRGElement;
import org.yaoqiang.model.dmn.elements.Definitions;
import org.yaoqiang.model.dmn.elements.InformationItem;
import org.yaoqiang.model.dmn.elements.TextAnnotation;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.util.mxEvent;
import com.mxgraph.util.mxEventObject;
import com.mxgraph.util.mxUndoManager;

public class DMNGraph extends Graph {

	private mxUndoManager undoManager;

	public DMNGraph(mxGraphModel model) {
		super(model, null);
		setSplitEnabled(false);
	}

	public DMNGraphModel getModel() {
		return (DMNGraphModel) model;
	}

	public final Definitions getDmnModel() {
		return getModel().getDmnModel();
	}

	public DMNGraphView getView() {
		return (DMNGraphView) view;
	}

	protected DMNGraphView createGraphView() {
		return new DMNGraphView(this);
	}

	public mxUndoManager getUndoManager() {
		return undoManager;
	}

	public void setUndoManager(mxUndoManager undoManager) {
		this.undoManager = undoManager;
	}

	public void clearDmnModel() {
		getDmnModel().clear();
		getDmnModel().setName("");
		getDmnModel().setExporter("");
		getDmnModel().setExporterVersion("");
	}

	public boolean isCellsDisconnectable() {
		return false;
	}

	public boolean isCellEditable(Object cell) {
		if (getModel().isEdge(cell)) {
			return false;
		}
		return super.isCellEditable(cell);
	}

	public String adjustEdgeStyle(Object source, Object target, Object edge) {
		String style = null;
		if (getModel().isDMNTextAnnotation(source) || getModel().isDMNTextAnnotation(target)) {
			style = "association";
		} else if (getModel().isDecision(target)) {
			if (getModel().isDecision(source) || getModel().isInputData(source)) {
				style = "informationRequirement";
			} else if (getModel().isBusinessKnowledgeModel(source)) {
				style = "knowledgeRequirement";
			} else if (getModel().isKnowledgeSource(source)) {
				style = "authorityRequirement";
			}
		} else if (getModel().isBusinessKnowledgeModel(target)) {
			if (getModel().isBusinessKnowledgeModel(source)) {
				style = "knowledgeRequirement";
			} else if (getModel().isKnowledgeSource(source)) {
				style = "authorityRequirement";
			}
		} else if (getModel().isKnowledgeSource(target)) {
			style = "authorityRequirement";
		}
		if (style == null) {
			style = super.adjustEdgeStyle(source, target, edge);
		}
		return style;
	}

	public String validateEdge(Object edge, Object source, Object target) {
		StringBuffer error = new StringBuffer();
		GraphModel model = getModel();
		if (model.isInputData(target) && !model.isDMNTextAnnotation(source)) {
			error.append(ResourceMap.getString("WarningInvalidConnection.text") + "\n");
		}
		if (model.isBusinessKnowledgeModel(target) && (model.isDecision(source) || model.isInputData(source))) {
			error.append(ResourceMap.getString("WarningInvalidConnection.text") + "\n");
		}
		if (model.isKnowledgeSource(target) && model.isBusinessKnowledgeModel(source)) {
			error.append(ResourceMap.getString("WarningInvalidConnection.text") + "\n");
		}
		return (error.length() > 0) ? error.toString() : null;
	}

	public String convertValueToString(Object cell) {
		if (model.isEdge(cell)) {
			return "";
		}
		return super.convertValueToString(cell);
	}

	public void cellLabelChanged(Object cell, Object newValue, boolean autoSize) {
		if (cell instanceof mxCell && newValue != null && !newValue.toString().isEmpty()) {
			Object value = ((mxCell) cell).getValue();

			if (value instanceof DMNElement && newValue instanceof String) {
				String label = newValue.toString();
				DMNElement dmnElement = (DMNElement) ((DMNElement) value).clone();
				dmnElement.setParent(((DMNElement) value).getParent());

				if (dmnElement instanceof DRGElement) {
					DRGElement drgElement = (DRGElement) dmnElement;
					drgElement.setName(label);
					InformationItem variable = drgElement.getVariable();
					if (variable != null) {
						variable.setName(label);
					}
				} else if (dmnElement instanceof TextAnnotation) {
					TextAnnotation textAnnotation = (TextAnnotation) dmnElement;
					textAnnotation.setText(label);
				}

				newValue = dmnElement;
			}

			if (value instanceof DRGElement && newValue instanceof DRGElement) {
				if (((DRGElement) value).getName().equals(((DRGElement) newValue).getName())) {
					return;
				}
			} else if (value instanceof TextAnnotation && newValue instanceof TextAnnotation) {
				if (((TextAnnotation) value).getText().equals(((TextAnnotation) newValue).getText())) {
					return;
				}
			} else if (value.equals(newValue)) {
				return;
			}

			model.beginUpdate();

			model.setValue(cell, newValue);

			model.endUpdate();
		}

		if (newValue != null) {
			fireEvent(new mxEventObject(mxEvent.LABEL_CHANGED, "cells", new Object[] { cell }));
		}
	}

	public Object[] moveCells(Object[] cells, double dx, double dy, boolean clone, Object target, Point location) {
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
		return super.moveCells(cells, dx, dy, clone, target, location);
	}
}
