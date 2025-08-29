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
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.util.List;
import java.util.Map;

import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.events.BoundaryEvent;
import org.yaoqiang.model.bpmn.elements.events.EndEvent;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.events.IntermediateCatchEvent;
import org.yaoqiang.model.bpmn.elements.events.StartEvent;
import org.yaoqiang.model.bpmn.elements.events.ThrowEvent;

import com.mxgraph.canvas.mxGraphics2DCanvas;
import com.mxgraph.model.mxICell;
import com.mxgraph.shape.mxBasicShape;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxUtils;
import com.mxgraph.view.mxCellState;

/**
 * EventShape
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class EventShape extends mxBasicShape {

	public void paintShape(mxGraphics2DCanvas canvas, mxCellState state) {
		Map<String, Object> style = state.getStyle();
		String styleName = ((mxICell) state.getCell()).getStyle();
		Event event = null;
		Object value = ((mxICell) state.getCell()).getValue();
		if (value instanceof String) {
			if (styleName.startsWith("start")) {
				event = new StartEvent((String) value);
			} else if (styleName.startsWith("end")) {
				event = new EndEvent((String) value);
			} else if (styleName.startsWith("intermediate")) {
				event = new IntermediateCatchEvent((String) value);
			}
		} else if (value instanceof Event) {
			event = (Event) value;
		}
		if (event == null) {
			return;
		}
		List<XMLElement> eventDefinitions = event.getAllEventDefinitionList();
		if (isNonInterruptingEvent(event)) {
			style.put(mxConstants.STYLE_DASHED, "1");
			canvas.getGraphics().setStroke(canvas.createStroke(style));
		}
		super.paintShape(canvas, state);

		double scale = canvas.getScale();
		int imgWidth = (int) (mxUtils.getInt(style, mxConstants.STYLE_IMAGE_WIDTH, mxConstants.DEFAULT_IMAGESIZE) * scale);
		int imgHeight = (int) (mxUtils.getInt(style, mxConstants.STYLE_IMAGE_HEIGHT, mxConstants.DEFAULT_IMAGESIZE) * scale);
		Rectangle imageBounds = state.getRectangle();
		imageBounds.setRect(imageBounds.getX() + (imageBounds.getWidth() - imgWidth) / 2, imageBounds.getY() + (imageBounds.getHeight() - imgHeight) / 2,
				imgWidth, imgHeight);

		String image = null;
		if (styleName.startsWith("startMultipleEvent") || styleName.startsWith("intermediateMultipleEvent")) {
			image = Constants.SHAPE_MARKER + "event_multiple.png";
		} else if (styleName.startsWith("intermediateMultipleThrowEvent") || styleName.startsWith("endMultipleEvent")) {
			image = Constants.SHAPE_MARKER + "event_multiple_throwing.png";
		} else if (styleName.startsWith("startParallelMultipleEvent") || styleName.startsWith("intermediateParallelMultipleEvent")) {
			image = Constants.SHAPE_MARKER + "event_parallel_multiple.png";
		} else {
			if (eventDefinitions.size() == 1) {
				String suffix = "";
				if (event instanceof ThrowEvent) {
					suffix = "_throwing";
				}
				String eventDef = event.getEventDefinition().toName();
				image = Constants.SHAPE_MARKER + "event_" + eventDef.substring(0, eventDef.indexOf("EventDefinition")) + suffix + ".png";
			}
		}
		canvas.drawImage(imageBounds, image);

		if (styleName.startsWith("intermediate")) {
			int inset = (int) Math.round((mxUtils.getFloat(style, mxConstants.STYLE_STROKEWIDTH, 1) + 3) * canvas.getScale());

			Rectangle rect = state.getRectangle();
			int x = rect.x + inset;
			int y = rect.y + inset;
			int w = rect.width - 2 * inset;
			int h = rect.height - 2 * inset;

			canvas.getGraphics().drawOval(x, y, w, h);
		}
	}

	private boolean isNonInterruptingEvent(Event event) {
		return (event instanceof StartEvent && !((StartEvent) event).isInterrupting()
				|| event instanceof BoundaryEvent && !((BoundaryEvent) event).cancelActivity());
	}

	public Shape createShape(mxGraphics2DCanvas canvas, mxCellState state) {
		Rectangle rect = state.getRectangle();
		return new Ellipse2D.Float(rect.x, rect.y, rect.width, rect.height);
	}
}
