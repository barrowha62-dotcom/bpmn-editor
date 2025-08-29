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

import com.mxgraph.canvas.mxGraphics2DCanvas;
import com.mxgraph.shape.mxBasicShape;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxPoint;
import com.mxgraph.view.mxCellState;

/**
 * PolylineShape
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class AnnotationShape extends mxBasicShape {

	public void paintShape(mxGraphics2DCanvas canvas, mxCellState state) {

		Rectangle bounds = state.getRectangle();

		if (configureGraphics(canvas, state, true)) {
			if (!"#E8EEF7".equals(state.getStyle().get(mxConstants.STYLE_FILLCOLOR))) {
				canvas.getGraphics().fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
			}
		}

		if (configureGraphics(canvas, state, false)) {
			mxPoint p0, p1, p2, p3;
			double width = 20 * canvas.getScale();
			p0 = new mxPoint(bounds.getX() + width, bounds.getY());
			p1 = new mxPoint(bounds.getX(), bounds.getY());
			p2 = new mxPoint(bounds.getX(), bounds.getY() + bounds.getHeight());
			p3 = new mxPoint(bounds.getX() + width, bounds.getY() + bounds.getHeight());

			mxPoint[] points = new mxPoint[4];
			points[0] = p0;
			points[1] = p1;
			points[2] = p2;
			points[3] = p3;

			Color color = getStrokeColor(canvas, state);
			canvas.getGraphics().setColor(color);
			canvas.paintPolyline(points, false);
		}
	}

}
