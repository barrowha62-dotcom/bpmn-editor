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
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Map;

import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.ChoreographyActivity;
import org.yaoqiang.model.bpmn.elements.core.common.FlowNode;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;
import org.yaoqiang.model.bpmn.elements.process.activities.LoopCharacteristics;
import org.yaoqiang.model.bpmn.elements.process.activities.MultiInstanceLoopCharacteristics;
import org.yaoqiang.model.bpmn.elements.process.activities.ReceiveTask;
import org.yaoqiang.model.bpmn.elements.process.activities.StandardLoopCharacteristics;
import org.yaoqiang.model.bpmn.elements.process.activities.Task;

import com.mxgraph.canvas.mxGraphics2DCanvas;
import com.mxgraph.model.mxICell;
import com.mxgraph.shape.mxRectangleShape;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxUtils;
import com.mxgraph.view.mxCellState;

/**
 * TaskShape
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ActivityShape extends mxRectangleShape {

	public void paintShape(mxGraphics2DCanvas canvas, mxCellState state) {
		super.paintShape(canvas, state);

		Map<String, Object> style = state.getStyle();
		if (!(((mxICell) state.getCell()).getValue() instanceof FlowNode)) {
			return;
		}
		FlowNode flowNode = (FlowNode) ((mxICell) state.getCell()).getValue();

		double scale = canvas.getScale();
		double imgWidth = 16 * scale;
		double imgHeight = 16 * scale;
		int spacing = 4;
		Rectangle imageBounds = state.getRectangle();
		imageBounds.setRect(imageBounds.getX() + spacing, imageBounds.getY() + spacing - 1, imgWidth, imgHeight);

		if (flowNode instanceof CallActivity) {
			String image = "";
			String calledElement = ((CallActivity) flowNode).getCalledElement();
			if (flowNode.getParent() == null) {
				if (calledElement.startsWith("global") && !calledElement.equals("globalTask")) {
					image = Constants.SHAPE_MARKER + "task_" + calledElement.substring(6, calledElement.indexOf("Task")) + ".png";
				}
			} else {
				XMLElement globalTask = BPMNModelUtils.getDefinitions(flowNode).getRootElement(calledElement);
				if (globalTask != null && !globalTask.toName().equals("globalTask")) {
					image = Constants.SHAPE_MARKER + "task_" + globalTask.toName().substring(6, globalTask.toName().indexOf("Task")) + ".png";
				}
			}
			canvas.drawImage(imageBounds, image.toLowerCase());
		} else if (flowNode instanceof Task) {
			if (!flowNode.toName().equals("task")) {
				String image = Constants.SHAPE_MARKER + "task_" + flowNode.toName().substring(0, flowNode.toName().indexOf("Task")) + ".png";
				canvas.drawImage(imageBounds, image.toLowerCase());
			}
			if (flowNode.toName().equals("receiveTask")) {
				if (((ReceiveTask) flowNode).isInstantiate()) {
					Graphics2D g = canvas.getGraphics();
					float pw = (float) (mxUtils.getFloat(style, mxConstants.STYLE_STROKEWIDTH, 1) * scale);
					g.setStroke(new BasicStroke(pw));
					g.drawOval((int) imageBounds.getX() - 3, (int) imageBounds.getY() - 2, (int) (imgWidth * 1.29), (int) (imgHeight * 1.29));
				}
			}
		}

		String loopMarker = null;
		String compensationMarker = null;
		if (flowNode instanceof Activity) {
			Activity activity = (Activity) flowNode;
			LoopCharacteristics loopType = activity.getLoopCharacteristics();
			if (loopType instanceof StandardLoopCharacteristics) {
				loopMarker = Constants.SHAPE_MARKER + "loop_standard.png";
			} else if (loopType instanceof MultiInstanceLoopCharacteristics) {
				if (((MultiInstanceLoopCharacteristics) loopType).isSequential()) {
					loopMarker = Constants.SHAPE_MARKER + "loop_multiple_sequential.png";
				} else {
					loopMarker = Constants.SHAPE_MARKER + "loop_multiple.png";
				}
			}
			compensationMarker = activity.isForCompensation() ? Constants.SHAPE_MARKER + "compensation.png" : null;
		} else if (flowNode instanceof ChoreographyActivity) {
			ChoreographyActivity activity = (ChoreographyActivity) flowNode;
			if (activity.getLoopType().equals("Standard")) {
				loopMarker = Constants.SHAPE_MARKER + "loop_standard.png";
			} else if (activity.getLoopType().equals("MultiInstanceSequential")) {
				loopMarker = Constants.SHAPE_MARKER + "loop_multiple_sequential.png";
			} else if (activity.getLoopType().equals("MultiInstanceParallel")) {
				loopMarker = Constants.SHAPE_MARKER + "loop_multiple.png";
			}
		}

		if (loopMarker != null || compensationMarker != null) {
			Rectangle markerImageBounds = state.getRectangle();
			if (loopMarker != null && compensationMarker != null) {
				markerImageBounds.setRect(markerImageBounds.getX() + (markerImageBounds.getWidth() / 2 - imgWidth), markerImageBounds.getY()
						+ markerImageBounds.getHeight() - imgHeight, imgWidth, imgHeight);
				canvas.drawImage(markerImageBounds, loopMarker);
				markerImageBounds.setRect(markerImageBounds.getX() + (markerImageBounds.getWidth() + imgWidth) / 2, markerImageBounds.getY()
						+ markerImageBounds.getHeight() - imgHeight, imgWidth, imgHeight);
				canvas.drawImage(markerImageBounds, compensationMarker);
			} else {
				markerImageBounds.setRect(markerImageBounds.getX() + (markerImageBounds.getWidth() - imgWidth) / 2, markerImageBounds.getY()
						+ markerImageBounds.getHeight() - imgHeight, imgWidth, imgHeight);
				if (loopMarker != null) {
					canvas.drawImage(markerImageBounds, loopMarker);
				} else {
					canvas.drawImage(markerImageBounds, compensationMarker);
				}
			}
		}
	}

	public int getArcSize(int w, int h) {
		return Constants.RECTANGLE_ARCSIZE;
	}

}
