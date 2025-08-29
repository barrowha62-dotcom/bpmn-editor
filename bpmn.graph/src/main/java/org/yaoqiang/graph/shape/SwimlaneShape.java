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

import java.awt.Color;
import java.awt.Rectangle;

import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.process.Lane;

import com.mxgraph.canvas.mxGraphics2DCanvas;
import com.mxgraph.model.mxIGraphModel;
import com.mxgraph.shape.mxBasicShape;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxRectangle;
import com.mxgraph.util.mxUtils;
import com.mxgraph.view.mxCellState;

/**
 * SwimlaneShape
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class SwimlaneShape extends mxBasicShape {

	public void paintShape(mxGraphics2DCanvas canvas, mxCellState state) {
		mxIGraphModel model = state.getView().getGraph().getModel();
		String fillColor = mxUtils.getString(state.getStyle(), mxConstants.STYLE_FILLCOLOR);

		int start = (int) Math.round(mxUtils.getInt(state.getStyle(), mxConstants.STYLE_STARTSIZE, mxConstants.DEFAULT_STARTSIZE) * canvas.getScale());
		Rectangle tmp = state.getRectangle();
		if (mxUtils.isTrue(state.getStyle(), mxConstants.STYLE_HORIZONTAL, true)) {
			state.getStyle().put(mxConstants.STYLE_GRADIENT_DIRECTION, mxConstants.DIRECTION_WEST);
			if (configureGraphics(canvas, state, true)) {
				if (isPool(model, state.getCell())) {
					canvas.fillShape(new Rectangle(tmp.x, tmp.y, tmp.width, Math.min(tmp.height, start)));
				} else if (!"#FFFFFF".equalsIgnoreCase(fillColor)) {
					canvas.fillShape(new Rectangle(tmp.x, tmp.y, tmp.width, tmp.height));
				}
			}

			Color swimlaneFillColor = mxUtils.getColor(state.getStyle(), mxConstants.STYLE_SWIMLANE_FILLCOLOR);

			if (swimlaneFillColor != null) {
				canvas.getGraphics().setColor(swimlaneFillColor);
				canvas.fillShape(new Rectangle(tmp.x, tmp.y + start, tmp.width, tmp.height - start));
			}

			if (configureGraphics(canvas, state, false)) {
				if (isLane(model, state.getCell())) {
					canvas.getGraphics().drawRect(tmp.x, tmp.y, tmp.width, tmp.height);
				} else {
					canvas.getGraphics().drawRect(tmp.x, tmp.y, tmp.width, Math.min(tmp.height, start));
					canvas.getGraphics().drawRect(tmp.x, tmp.y + start, tmp.width, tmp.height - start);
				}
			}
		} else {
			state.getStyle().put(mxConstants.STYLE_GRADIENT_DIRECTION, mxConstants.DIRECTION_SOUTH);
			if (configureGraphics(canvas, state, true)) {
				if (isPool(model, state.getCell())) {
					canvas.fillShape(new Rectangle(tmp.x, tmp.y, Math.min(tmp.width, start), tmp.height));
				} else if (!"#FFFFFF".equalsIgnoreCase(fillColor)) {
					canvas.fillShape(new Rectangle(tmp.x, tmp.y, tmp.width, tmp.height));
				}
			}

			Color swimlaneFillColor = mxUtils.getColor(state.getStyle(), mxConstants.STYLE_SWIMLANE_FILLCOLOR);

			if (swimlaneFillColor != null) {
				canvas.getGraphics().setColor(swimlaneFillColor);
				canvas.fillShape(new Rectangle(tmp.x + start, tmp.y, tmp.width - start, tmp.height));
			}

			if (configureGraphics(canvas, state, false)) {
				if (isLane(model, state.getCell())) {
					canvas.getGraphics().drawRect(tmp.x, tmp.y, tmp.width, tmp.height);
				} else {
					canvas.getGraphics().drawRect(tmp.x, tmp.y, Math.min(tmp.width, start), tmp.height);
					canvas.getGraphics().drawRect(tmp.x + start, tmp.y, tmp.width - start, tmp.height);
				}
			}
		}

		if (isPool(model, state.getCell()) && ((Participant) model.getValue(state.getCell())).getMultiplicity() > 1) {
			double scale = canvas.getScale();
			double imgWidth = 16 * scale;
			double imgHeight = 16 * scale;

			Rectangle imageBounds = state.getRectangle();
			imageBounds.setRect(imageBounds.getX() + (imageBounds.getWidth() - imgWidth) / 2, imageBounds.getY() + imageBounds.getHeight() - imgHeight,
					imgWidth, imgHeight);
			canvas.drawImage(imageBounds, Constants.SHAPE_MARKER + "loop_multiple.png");
		}

	}

	private boolean isPool(mxIGraphModel model, Object cell) {
		return model.getValue(cell) instanceof Participant && (model.getStyle(cell).startsWith("pool") || model.getStyle(cell).startsWith("verticalPool"));
	}

	private boolean isLane(mxIGraphModel model, Object cell) {
		return model.getValue(cell) instanceof Lane || "Lane".equals(model.getValue(cell));
	}

	protected mxRectangle getGradientBounds(mxGraphics2DCanvas canvas, mxCellState state) {
		int start = (int) Math.round(mxUtils.getInt(state.getStyle(), mxConstants.STYLE_STARTSIZE, mxConstants.DEFAULT_STARTSIZE) * canvas.getScale());
		mxRectangle result = new mxRectangle(state);

		if (mxUtils.isTrue(state.getStyle(), mxConstants.STYLE_HORIZONTAL, true)) {
			result.setHeight(Math.min(result.getHeight(), start));
		} else {
			result.setWidth(Math.min(result.getWidth(), start));
		}

		return result;
	}

}
