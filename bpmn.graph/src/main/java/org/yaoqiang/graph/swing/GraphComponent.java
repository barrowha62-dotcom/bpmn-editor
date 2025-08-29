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
package org.yaoqiang.graph.swing;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;

import javax.swing.SwingUtilities;

import org.w3c.dom.Document;
import org.yaoqiang.graph.model.GraphModel;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.view.Graph;

import com.mxgraph.io.mxCodec;
import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxUtils;
import com.mxgraph.view.mxGraph;
import com.mxgraph.view.mxGraphView;

/**
 * GraphComponent
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class GraphComponent extends mxGraphComponent {

	private static final long serialVersionUID = 5582918475032396064L;

	protected Object lastViewRoot;

	protected Point popupPoint;

	protected Point pasteToPoint;

	protected int swimlaneMaxWidth;

	protected int swimlaneMaxHeight;

	public GraphComponent(mxGraph graph) {
		super(graph);
		setGridVisible(Constants.SETTINGS.getProperty("showGrid", "1").equals("1"));
		setGridStyle(Integer.parseInt(Constants.SETTINGS.getProperty("gridstyle", "3")));
		setGridColor(mxUtils.parseColor(Constants.SETTINGS.getProperty("gridColor", "#c0c0c0")));
		setToolTips(Constants.SETTINGS.getProperty("showToolTips", "0").equals("1"));
		setZoomFactor(1.05);
		setTolerance(2);
		setZoomPolicy(mxGraphComponent.ZOOM_POLICY_HEIGHT);
		setKeepSelectionVisibleOnZoom(true);
		setEnterStopsCellEditing(true);
		if (!GraphicsEnvironment.isHeadless()) {
			getConnectionHandler().setHandleEnabled(true);
		}

		if (Constants.SETTINGS.getProperty("showRulers", "1").equals("1")) {
			setColumnHeaderView(new Ruler(this, Ruler.ORIENTATION_HORIZONTAL));
			setRowHeaderView(new Ruler(this, Ruler.ORIENTATION_VERTICAL));
		}

		mxCodec codec = new mxCodec();
		Document doc = mxUtils.loadDocument(GraphComponent.class.getResource(Constants.DEFAULT_STYLE_XML).toString());
		codec.decode(doc.getDocumentElement(), graph.getStylesheet());

		getViewport().setOpaque(true);
		getViewport().setBackground(Color.WHITE);

		setFocusTraversalKeysEnabled(false);
		addKeyListener(new KeyAdapter() {
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					startEditing();
				} else if (e.getKeyCode() == KeyEvent.VK_TAB) {
					if ((e.getModifiers() & KeyEvent.SHIFT_MASK) != 0) {
						getGraph().selectPreviousCell();
					} else {
						getGraph().selectNextCell();
					}
				}
			}
		});
	}

	public Graph getGraph() {
		return (Graph) graph;
	}

	public Object getLastViewRoot() {
		return lastViewRoot;
	}

	public void setLastViewRoot(Object lastViewRoot) {
		this.lastViewRoot = lastViewRoot;
	}

	public Point getPopupPoint() {
		return popupPoint;
	}

	public void setPopupPoint(Point popupPoint) {
		this.popupPoint = popupPoint;
	}

	public Point getPasteToPoint() {
		return pasteToPoint;
	}

	public void setPasteToPoint(Point pasteToPoint) {
		this.pasteToPoint = pasteToPoint;
	}

	public int getSwimlaneMaxWidth() {
		return swimlaneMaxWidth;
	}

	public void setSwimlaneMaxWidth(int swimlaneMaxWidth) {
		this.swimlaneMaxWidth = swimlaneMaxWidth;
	}

	public int getSwimlaneMaxHeight() {
		return swimlaneMaxHeight;
	}

	public void setSwimlaneMaxHeight(int swimlaneMaxHeight) {
		this.swimlaneMaxHeight = swimlaneMaxHeight;
	}

	public void setNavigationMode(boolean enabled) {
		getPanningHandler().setEnabled(enabled);
	}

	public void setZoomPolicy(int value) {
		int oldValue = zoomPolicy;
		zoomPolicy = value;

		if (zoomPolicy != ZOOM_POLICY_NONE) {
			zoom(zoomPolicy == ZOOM_POLICY_PAGE, zoomPolicy == ZOOM_POLICY_HEIGHT, true);
		}

		firePropertyChange("zoomPolicy", oldValue, zoomPolicy);
	}

	public void zoom(final boolean page, final boolean center) {
		zoom(page, false, center);
	}

	public void zoom(final boolean page, final boolean fitHeight, final boolean center) {
		if (pageVisible && !zooming) {
			zooming = true;

			try {
				int off = (getPageShadowColor() != null) ? 8 : 0;

				// Adds some extra space for the shadow and border
				double width = getViewport().getWidth() - off;
				double height = getViewport().getHeight() - off;

				Dimension d = getPreferredSizeForPage();
				double pageWidth = d.width;
				double pageHeight = d.height;
				// ==============start==============
				double scaleX = width / (fitHeight ? 1 : pageWidth);
				// ==============end================
				double scaleY = (page || fitHeight) ? height / pageHeight : scaleX;

				// Rounds the new scale to 5% steps
				final double newScale = (double) ((int) (Math.min(scaleX, scaleY) * 20)) / 20;

				if (newScale > 0) {
					mxGraphView graphView = graph.getView();
					final double scale = graphView.getScale();
					mxPoint translate = (centerPage) ? getPageTranslate(newScale) : new mxPoint();
					graphView.scaleAndTranslate(newScale, translate.getX(), translate.getY());

					// Causes two repaints, see zoomTo for more details
					final double factor = newScale / scale;

					SwingUtilities.invokeLater(new Runnable() {
						public void run() {
							if (center) {
								if (page || fitHeight) {
									scrollToCenter(true);
									scrollToCenter(false);
								} else {
									scrollToCenter(true);
									maintainScrollBar(false, factor, false);
								}
							} else if (factor != 1) {
								maintainScrollBar(true, factor, false);
								maintainScrollBar(false, factor, false);
							}
						}
					});
				}
			} finally {
				zooming = false;
			}
		}
	}

	protected mxGraphControl createGraphControl() {
		return new GraphControl();
	}

	public class GraphControl extends mxGraphControl {

		private static final long serialVersionUID = 1205950814453539640L;

		protected void drawChildren(Object cell, boolean edges, boolean others) {
			GraphModel model = getGraph().getModel();
			int childCount = model.getChildCount(cell);

			for (int i = 0; i < childCount; i++) {
				Object child = model.getChildAt(cell, i);
				boolean isEdge = model.isEdge(child);

				if ((others && (!isEdge || model.isMessageFlow(child))) || (edges && isEdge && !model.isMessageFlow(child))) {
					drawCell(canvas, model.getChildAt(cell, i));
				}
			}
		}

		public Point getToolTipLocation(MouseEvent event) {
			Point point = event.getPoint();
			point.translate(10, 10);
			return point;
		}

	}

}
