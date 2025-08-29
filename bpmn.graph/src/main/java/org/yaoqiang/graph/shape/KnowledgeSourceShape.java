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

import java.awt.Rectangle;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.GeneralPath;

import com.mxgraph.canvas.mxGraphics2DCanvas;
import com.mxgraph.shape.mxBasicShape;
import com.mxgraph.view.mxCellState;

/**
 * KnowledgeSourceShape
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class KnowledgeSourceShape extends mxBasicShape {

	public void paintShape(mxGraphics2DCanvas canvas, mxCellState state) {
		Rectangle rect = state.getRectangle();
		int x = rect.x;
		int y = rect.y;
		int w = rect.width;
		int h = rect.height;
		h -= h/6;
		
		// Paints the background
		if (configureGraphics(canvas, state, true)) {
			GeneralPath path = new GeneralPath();
			path.moveTo(x, y + h);
			path.lineTo(x, y);
			path.lineTo(x + w, y);
			path.lineTo(x + w, y + h);
			path.curveTo(x + 2 * w / 3, y + h - h / 2, x + w / 3, y + h + h / 2, x, y + h);
			path.closePath();
			canvas.fillShape(path, hasShadow(canvas, state));
		}

		// Paints the foreground
		if (configureGraphics(canvas, state, false)) {
			canvas.getGraphics().drawLine(x, y + h, x, y);
			canvas.getGraphics().drawLine(x, y, x + w, y);
			canvas.getGraphics().drawLine(x + w, y, x + w, y + h);
			CubicCurve2D c = new CubicCurve2D.Double(x, y + h, x + w / 3, y + h + h / 2, x + 2 * w / 3, y + h - h / 2, x + w, y + h);
			canvas.getGraphics().draw(c);
		}
	}

}
