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

import java.awt.AlphaComposite;
import java.awt.Rectangle;

import org.yaoqiang.graph.util.Constants;

import com.mxgraph.canvas.mxGraphics2DCanvas;
import com.mxgraph.shape.mxBasicShape;
import com.mxgraph.view.mxCellState;

/**
 * GroupShape
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class GroupShape extends mxBasicShape {

	public void paintShape(mxGraphics2DCanvas canvas, mxCellState state) {

		Rectangle tmp = state.getRectangle();

		int x = tmp.x;
		int y = tmp.y;
		int w = tmp.width;
		int h = tmp.height;
		int radius = getArcSize(w, h);

		if (canvas.getGraphics().hitClip(x, y, w, h)) {

			// Paints the background
			if (configureGraphics(canvas, state, true)) {
				canvas.getGraphics().setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0));
				canvas.getGraphics().fillRoundRect(x, y, w, h, radius, radius);
			}

			// Paints the foreground
			if (configureGraphics(canvas, state, false)) {
				canvas.getGraphics().setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1));
				canvas.getGraphics().drawRoundRect(x, y, w, h, radius, radius);
			}
		}
	}

	public int getArcSize(int w, int h) {
		return Constants.RECTANGLE_ARCSIZE + 7;
	}

}
