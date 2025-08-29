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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.Map;

import org.yaoqiang.model.bpmn.elements.gateways.ComplexGateway;
import org.yaoqiang.model.bpmn.elements.gateways.EventBasedGateway;
import org.yaoqiang.model.bpmn.elements.gateways.ExclusiveGateway;
import org.yaoqiang.model.bpmn.elements.gateways.Gateway;
import org.yaoqiang.model.bpmn.elements.gateways.InclusiveGateway;
import org.yaoqiang.model.bpmn.elements.gateways.ParallelGateway;

import com.mxgraph.canvas.mxGraphics2DCanvas;
import com.mxgraph.model.mxICell;
import com.mxgraph.model.mxIGraphModel;
import com.mxgraph.shape.mxBasicShape;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxUtils;
import com.mxgraph.view.mxCellState;

/**
 * GatewayShape
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class GatewayShape extends mxBasicShape {

	public void paintShape(mxGraphics2DCanvas canvas, mxCellState state) {
		super.paintShape(canvas, state);
		Map<String, Object> style = state.getStyle();
		mxIGraphModel model = state.getView().getGraph().getModel();
		Gateway gateway = null;
		Object value = ((mxICell) state.getCell()).getValue();
		if (value instanceof String) {
			gateway = new ExclusiveGateway((String) value);
		} else if (value instanceof Gateway) {
			gateway = (Gateway) value;
		}
		Rectangle rect = state.getRectangle();
		double scale = canvas.getScale();
		Graphics2D g = canvas.getGraphics();
		float pw = (float) (mxUtils.getFloat(style, mxConstants.STYLE_STROKEWIDTH, 1) * scale);

		if (model.getValue(state.getCell()) instanceof InclusiveGateway) {
			int inset = (int) Math.round(11 * scale);
			int x = rect.x + inset;
			int y = rect.y + inset;
			int w = rect.width - 2 * inset;
			int h = rect.height - 2 * inset;

			g.setStroke(new BasicStroke(pw * 3));
			g.drawOval(x, y, w, h);
		} else if (isExclusiveEventGateway(model, state.getCell())) {
			g.setStroke(new BasicStroke(pw));
			int inset = (int) Math.round(10 * scale);
			int x = rect.x + inset;
			int y = rect.y + inset;
			int w = rect.width - 2 * inset;
			int h = rect.height - 2 * inset;
			g.drawOval(x, y, w, h);

			if (!((EventBasedGateway) gateway).isInstantiate()) {
				inset = (int) Math.round(12 * scale);
				x = rect.x + inset;
				y = rect.y + inset;
				w = rect.width - 2 * inset;
				h = rect.height - 2 * inset;
				g.drawOval(x, y, w, h);
			}

			int px = Math.round(rect.x + rect.width / 2);
			int py = (int) Math.round(rect.y + rect.width * 0.34);
			int p2x = (int) Math.round(rect.x + rect.width * 0.65);
			int p2y = (int) Math.round(rect.y + rect.width * 0.45);
			int p3x = (int) Math.round(rect.x + rect.width * 0.6);
			int p3y = (int) Math.round(rect.y + rect.width * 0.63);
			int p4x = (int) Math.round(rect.x + rect.width * 0.4);
			int p5x = (int) Math.round(rect.x + rect.width * 0.35);

			int[] sx = { px, p2x, p3x, p4x, p5x };
			int[] sy = { py, p2y, p3y, p3y, p2y };
			g.drawPolygon(sx, sy, 5);

		} else if (model.getValue(state.getCell()) instanceof ParallelGateway || isParallelEventGateway(model, state.getCell())) {
			int px = (int) Math.round(rect.x + rect.width * 0.3);
			int py = (int) Math.round(rect.y + rect.width * 0.3);
			int p2x = (int) Math.round(rect.x + rect.width * 0.5);
			int p2y = (int) Math.round(rect.y + rect.width * 0.5);
			int p3x = (int) Math.round(rect.x + rect.width * 0.7);
			int p3y = (int) Math.round(rect.y + rect.width * 0.7);

			g.setStroke(new BasicStroke(pw * 5));
			g.drawLine(px, p2y, p3x, p2y);
			g.drawLine(p2x, py, p2x, p3y);

			if (isParallelEventGateway(model, state.getCell())) {
				g.setStroke(new BasicStroke(pw));
				int inset = (int) Math.round(9 * scale);
				int x = rect.x + inset;
				int y = rect.y + inset;
				int w = rect.width - 2 * inset;
				int h = rect.height - 2 * inset;
				g.drawOval(x, y, w, h);

				Color fillColor = mxUtils.getColor(style, mxConstants.STYLE_FILLCOLOR);
				g.setColor(fillColor);
				g.setStroke(new BasicStroke(pw * 2));
				g.drawLine(px, p2y, p3x, p2y);
				g.drawLine(p2x, py, p2x, p3y);
			}

		} else if (model.getValue(state.getCell()) instanceof ComplexGateway) {
			int px = (int) Math.round(rect.x + rect.width * 0.66);
			int py = (int) Math.round(rect.y + rect.width * 0.34);
			int p2x = (int) Math.round(rect.x + rect.width * 0.34);
			int p2y = (int) Math.round(rect.y + rect.width * 0.66);
			int p3x = (int) Math.round(rect.x + rect.width * 0.26);
			int p3y = (int) Math.round(rect.y + rect.width * 0.74);
			int p4x = (int) Math.round(rect.x + rect.width * 0.74);
			int p4y = (int) Math.round(rect.y + rect.width * 0.5);
			int p5x = (int) Math.round(rect.x + rect.width * 0.5);
			int p5y = (int) Math.round(rect.y + rect.width * 0.26);

			g.setStroke(new BasicStroke(pw * 4));
			g.drawLine(px, py, p2x, p2y);
			g.drawLine(p2x, py, px, p2y);

			g.drawLine(p3x, p4y, p4x, p4y);
			g.drawLine(p5x, p5y, p5x, p3y);
		} else if (isExclusiveGatewayWithIndicator(model, state.getCell())) {
			int px = (int) Math.round(rect.x + rect.width * 0.63);
			int py = (int) Math.round(rect.y + rect.width * 0.3);
			int p2x = (int) Math.round(rect.x + rect.width * 0.37);
			int p2y = (int) Math.round(rect.y + rect.width * 0.7);

			g.setStroke(new BasicStroke(pw * 3));
			g.drawLine(px, py, p2x, p2y);
			g.drawLine(p2x, py, px, p2y);
		}
	}

	private boolean isExclusiveEventGateway(mxIGraphModel model, Object cell) {
		return isEventGateway(model, cell) && ((EventBasedGateway) model.getValue(cell)).getEventGatewayType().equals("Exclusive");
	}

	private boolean isParallelEventGateway(mxIGraphModel model, Object cell) {
		return isEventGateway(model, cell) && ((EventBasedGateway) model.getValue(cell)).getEventGatewayType().equals("Parallel");
	}

	private boolean isEventGateway(mxIGraphModel model, Object cell) {
		return model.getValue(cell) instanceof EventBasedGateway;
	}

	public boolean isExclusiveGatewayWithIndicator(mxIGraphModel model, Object cell) {
		return model.getValue(cell) instanceof ExclusiveGateway && model.getStyle(cell).startsWith("exclusiveGatewayWithIndicator");
	}

	public Shape createShape(mxGraphics2DCanvas canvas, mxCellState state) {
		Rectangle bounds = state.getRectangle();
		int x = bounds.x;
		int y = bounds.y;
		int w = bounds.width;
		int h = bounds.height;
		int halfWidth = w / 2;
		int halfHeight = h / 2;

		Polygon rhombus = new Polygon();
		rhombus.addPoint(x + halfWidth, y);
		rhombus.addPoint(x + w, y + halfHeight);
		rhombus.addPoint(x + halfWidth, y + h);
		rhombus.addPoint(x, y + halfHeight);

		return rhombus;
	}

}
