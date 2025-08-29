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
package org.yaoqiang.graph.shape;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.yaoqiang.model.bpmn.elements.core.common.FlowNode;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.gateways.Gateway;

import com.mxgraph.canvas.mxGraphics2DCanvas;
import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxIGraphModel;
import com.mxgraph.shape.mxConnectorShape;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxUtils;
import com.mxgraph.view.mxCellState;

/**
 * ConnectorShape
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ConnectorShape extends mxConnectorShape {

	public void paintShape(mxGraphics2DCanvas canvas, mxCellState state) {
		if (state.getAbsolutePointCount() > 1 && configureGraphics(canvas, state, false)) {
			List<mxPoint> pts = new ArrayList<mxPoint>(state.getAbsolutePoints());
			Map<String, Object> style = state.getStyle();

			mxIGraphModel model = state.getView().getGraph().getModel();
			if (isConditionalSequenceFlow(model, state.getCell()) && !isGatewayTarget(model, state.getCell())) {
				style.put(mxConstants.STYLE_STARTARROW, "open_diamond");
			} else if (isDefaultSequenceFlow(model, state.getCell())) {
				style.put(mxConstants.STYLE_STARTARROW, "slash");
			}
			// Paints the markers and updates the points
			// Switch off any dash pattern for markers
			boolean dashed = mxUtils.isTrue(style, mxConstants.STYLE_DASHED);
			Object dashedValue = style.get(mxConstants.STYLE_DASHED);

			if (dashed) {
				style.remove(mxConstants.STYLE_DASHED);
				canvas.getGraphics().setStroke(canvas.createStroke(style));
			}

			translatePoint(pts, 0, paintMarker(canvas, state, true));
			translatePoint(pts, pts.size() - 1, paintMarker(canvas, state, false));

			if (dashed) {
				style.put(mxConstants.STYLE_DASHED, dashedValue);
				canvas.getGraphics().setStroke(canvas.createStroke(style));
			}

			paintPolyline(canvas, pts, state.getStyle());
		}
	}

	public boolean isGatewayTarget(mxIGraphModel model, Object edge) {
		return model.getValue(model.getTerminal(edge, true)) instanceof Gateway;
	}

	private boolean isConditionalSequenceFlow(mxIGraphModel model, Object edge) {
		if (model.getValue(edge) instanceof SequenceFlow) {
			String expression = ((SequenceFlow) model.getValue(edge)).getConditionExpression().toValue();
			return expression.trim().length() != 0;
		}
		return false;
	}

	public boolean isDefaultSequenceFlow(mxIGraphModel model, Object edge) {
		if (model.getValue(edge) instanceof SequenceFlow) {
			Object value = ((mxCell) edge).getSource().getValue();
			if (value instanceof FlowNode) {
				FlowNode source = (FlowNode) value;
				if (source.get("default") != null && ((mxCell) edge).getId().equals(source.get("default").toValue())) {
					return true;
				}
			}
		}
		return false;
	}

}
