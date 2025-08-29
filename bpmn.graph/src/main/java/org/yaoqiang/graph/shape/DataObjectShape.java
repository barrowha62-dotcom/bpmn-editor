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

import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;

import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.process.data.DataInput;
import org.yaoqiang.model.bpmn.elements.process.data.DataObject;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutput;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;

import com.mxgraph.canvas.mxGraphics2DCanvas;
import com.mxgraph.model.mxICell;
import com.mxgraph.model.mxIGraphModel;
import com.mxgraph.shape.mxBasicShape;
import com.mxgraph.view.mxCellState;

/**
 * DataObjectShape
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DataObjectShape extends mxBasicShape {

	public void paintShape(mxGraphics2DCanvas canvas, mxCellState state) {
		super.paintShape(canvas, state);

		ItemAwareElement dataObject = null;
		Object value = ((mxICell) state.getCell()).getValue();
		if (value instanceof String) {
			dataObject = new DataObject((String) value, false);
		} else if (value instanceof ItemAwareElement) {
			dataObject = (ItemAwareElement) value;
		}
		mxIGraphModel model = state.getView().getGraph().getModel();

		double scale = canvas.getScale();
		double imgWidth = 16 * scale;
		double imgHeight = 16 * scale;

		Rectangle imageBounds = state.getRectangle();
		imageBounds.setRect(imageBounds.getX() + (imageBounds.getWidth() - imgWidth) / 4, imageBounds.getY(), imgWidth, imgHeight);

		String image = null;
		if (dataObject instanceof DataInput) {
			image = Constants.SHAPE_MARKER + "event_link.png";
		} else if (dataObject instanceof DataOutput) {
			image = Constants.SHAPE_MARKER + "event_link_throwing.png";
		}
		canvas.drawImage(imageBounds, image);

		if (isCollectionDataObject(model, state.getCell())) {
			Rectangle markerImageBounds = state.getRectangle();
			markerImageBounds.setRect(markerImageBounds.getX() + (markerImageBounds.getWidth() - imgWidth) / 2,
					markerImageBounds.getY() + markerImageBounds.getHeight() - imgHeight, imgWidth, imgHeight);
			canvas.drawImage(markerImageBounds, Constants.SHAPE_MARKER + "loop_multiple.png");
		}

		Rectangle rec = state.getRectangle();
		int x = rec.x;
		int y = rec.y;
		int w = rec.width;
		int a = rec.width / 3;

		canvas.getGraphics().drawLine(x + w - a, y, x + w - a, y + a);
		canvas.getGraphics().drawLine(x + w - a, y + a, x + w, y + a);

	}

	private boolean isCollectionDataObject(mxIGraphModel model, Object cell) {
		if (model.getValue(cell) instanceof DataInput || model.getValue(cell) instanceof DataOutput || model.getValue(cell) instanceof DataObject) {
			return Boolean.parseBoolean(((BaseElement) model.getValue(cell)).get("isCollection").toValue());
		} else if (model.getValue(cell) instanceof DataObjectReference) {
			DataObject dataObject = ((DataObjectReference) model.getValue(cell)).getRefDataObject();
			if (dataObject != null) {
				return dataObject.isCollection();
			}
		}
		return false;
	}

	public Shape createShape(mxGraphics2DCanvas canvas, mxCellState state) {
		Rectangle rec = state.getRectangle();
		int x = rec.x;
		int y = rec.y;
		int w = rec.width;
		int h = rec.height;
		int a = rec.width / 3;

		Polygon dataObject = new Polygon();
		dataObject.addPoint(x, y);
		dataObject.addPoint(x, y + h);
		dataObject.addPoint(x + w, y + h);
		dataObject.addPoint(x + w, y + a);
		dataObject.addPoint(x + w - a, y);

		return dataObject;
	}
}
