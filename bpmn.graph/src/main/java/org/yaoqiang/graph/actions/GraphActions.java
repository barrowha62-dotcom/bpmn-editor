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
package org.yaoqiang.graph.actions;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.print.PageFormat;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JOptionPane;
import javax.swing.TransferHandler;

import org.w3c.dom.Element;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.StaticActions;
import org.yaoqiang.bpmn.graph.swing.BPMNGraphComponent;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.dmn.graph.swing.DMNGraphComponent;
import org.yaoqiang.dmn.graph.view.DMNGraph;
import org.yaoqiang.graph.layout.TreeLayout;
import org.yaoqiang.graph.model.GraphModel;
import org.yaoqiang.graph.swing.DiagramFileTab;
import org.yaoqiang.graph.swing.GraphComponent;
import org.yaoqiang.graph.swing.Ruler;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.graph.view.Graph;

import com.mxgraph.layout.mxIGraphLayout;
import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.swing.util.mxMorphing;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxEvent;
import com.mxgraph.util.mxEventObject;
import com.mxgraph.util.mxEventSource.mxIEventListener;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxUtils;
import com.mxgraph.view.mxCellState;

public class GraphActions implements StaticActions {

	public void autoLayoutAction() {
		GraphComponent graphComponent = getGraphComponent();
		if (graphComponent instanceof DMNGraphComponent) {
			dmnAutoLayoutAction((DMNGraphComponent) graphComponent);
		} else if (graphComponent instanceof BPMNGraphComponent) {
			bpmnAutoLayoutAction((BPMNGraphComponent) graphComponent);
		}
	}

	private void dmnAutoLayoutAction(DMNGraphComponent graphComponent) {
		DMNGraph graph = graphComponent.getGraph();
		final GraphModel model = graph.getModel();
		final mxIGraphLayout layout = new TreeLayout(graph, false, true);

		model.beginUpdate();
		try {
			layout.execute(graph.getDefaultParent());
		} finally {
			mxMorphing morph = new mxMorphing(graphComponent, 20, 1.2, 20);
			morph.addListener(mxEvent.DONE, new mxIEventListener() {
				public void invoke(Object sender, mxEventObject evt) {
					model.endUpdate();
				}
			});
			morph.startAnimation();
		}
	}

	private void bpmnAutoLayoutAction(BPMNGraphComponent graphComponent) {
		BPMNGraph graph = graphComponent.getGraph();
		final GraphModel model = graph.getModel();
		final mxIGraphLayout layout = new TreeLayout(graph);
		if (layout instanceof TreeLayout) {
			int nodeDistance = Integer.parseInt(Constants.SETTINGS.getProperty("nodeDistance", "20"));
			int levelDistance = Integer.parseInt(Constants.SETTINGS.getProperty("levelDistance", "40"));
			((TreeLayout) layout).setNodeDistance(nodeDistance);
			((TreeLayout) layout).setLevelDistance(levelDistance);
		}

		List<Object> lanesAndSubprocesses = graph.getAllLanesAndSubprocesses();
		// if (stringValue != null) {
		// lanesAndSubprocesses = Arrays.asList(graph.getSelectionCells());
		// }
		for (Object container : lanesAndSubprocesses) {
			model.beginUpdate();
			try {
				if (graph.isSwimlane(container)) {
					if (graph.isVerticalSwimlane(container)) {
						((TreeLayout) layout).setHorizontal(false);
					} else {
						((TreeLayout) layout).setHorizontal(true);
					}
				} else {
					((TreeLayout) layout).setHorizontal("1".equals(Constants.SETTINGS.getProperty("orientation", "1")));
				}
				layout.execute(container);
			} finally {
				mxMorphing morph = new mxMorphing(graphComponent, 20, 1.2, 20);
				morph.addListener(mxEvent.DONE, new mxIEventListener() {
					public void invoke(Object sender, mxEventObject evt) {
						model.endUpdate();
					}
				});
				morph.startAnimation();
			}
		}

		for (Object container : lanesAndSubprocesses) {
			if (graph.isSwimlane(container)) {
				double size = graph.getMinSwimlaneSize(container) + 10;
				mxGeometry geo = model.getGeometry(container);
				if (graph.isVerticalSwimlane(container)) {
					geo.setWidth(size);
				} else {
					geo.setHeight(size);
				}
				GraphUtils.arrangeSwimlaneSize(graph, container, false, true, false);
			}
		}
	}

	public void rotateSwimlaneAction() {
		GraphComponent graphComponent = getGraphComponent();
		if (!(graphComponent instanceof BPMNGraphComponent)) {
			return;
		}
		GraphUtils.rotateSwimlane((BPMNGraphComponent) getGraphComponent());
	}

	public void alignLeftAction() {
		alignCells(mxConstants.ALIGN_LEFT);
	}

	public void alignCenterAction() {
		alignCells(mxConstants.ALIGN_CENTER);
	}

	public void alignRightAction() {
		alignCells(mxConstants.ALIGN_RIGHT);
	}

	public void alignTopAction() {
		alignCells(mxConstants.ALIGN_TOP);
	}

	public void alignMiddleAction() {
		alignCells(mxConstants.ALIGN_MIDDLE);
	}

	public void alignBottomAction() {
		alignCells(mxConstants.ALIGN_BOTTOM);
	}

	public void sameSizeAction() {
		getGraphComponent().getGraph().sameCells("");
	}

	public void sameHeightAction() {
		getGraphComponent().getGraph().sameCells(Constants.HEIGHT);
	}

	public void sameWidthAction() {
		getGraphComponent().getGraph().sameCells(Constants.WIDTH);
	}

	public void distributeHorizontallyAction() {
		getGraphComponent().getGraph().distributeCells(mxConstants.ALIGN_CENTER);
	}

	public void distributeVerticallyAction() {
		getGraphComponent().getGraph().distributeCells(mxConstants.ALIGN_MIDDLE);
	}

	public void rulersAction() {
		DiagramFileTab fileTab = getDiagramFileTab();
		mxGraphComponent graphComponent = fileTab.getGraphComponent();
		JButton rulersBtn = fileTab.getRulersBtn();
		if (graphComponent.getColumnHeader() != null) {
			rulersBtn.setSelected(false);
			rulersBtn.putClientProperty("Nimbus.State", null);
			graphComponent.setColumnHeader(null);
			graphComponent.setRowHeader(null);
		} else {
			rulersBtn.setSelected(true);
			rulersBtn.putClientProperty("Nimbus.State", "MouseOver");
			graphComponent.setColumnHeaderView(new Ruler(graphComponent, Ruler.ORIENTATION_HORIZONTAL));
			graphComponent.setRowHeaderView(new Ruler(graphComponent, Ruler.ORIENTATION_VERTICAL));
		}
	}

	public void gridAction() {
		DiagramFileTab fileTab = getDiagramFileTab();
		mxGraphComponent graphComponent = fileTab.getGraphComponent();
		JButton gridBtn = fileTab.getGridBtn();
		boolean enabled = !graphComponent.isGridVisible();
		if (enabled) {
			gridBtn.setSelected(true);
			gridBtn.putClientProperty("Nimbus.State", "MouseOver");
		} else {
			gridBtn.setSelected(false);
			gridBtn.putClientProperty("Nimbus.State", null);
		}
		graphComponent.setGridVisible(enabled);
		graphComponent.getGraph().setGridEnabled(enabled ? Constants.SETTINGS.getProperty("snapToGrid", "0").equals("1") : enabled);
		graphComponent.repaint();
	}

	public void validateAction() {
		DiagramFileTab fileTab = getDiagramFileTab();
		mxGraphComponent graphComponent = fileTab.getGraphComponent();
		JButton validateBtn = fileTab.getValidateBtn();
		boolean enabled = !Constants.SETTINGS.getProperty("showWarning", "0").equals("1");
		if (enabled) {
			validateBtn.setSelected(true);
			validateBtn.putClientProperty("Nimbus.State", "MouseOver");
		} else {
			validateBtn.setSelected(false);
			validateBtn.putClientProperty("Nimbus.State", null);
		}
		Constants.SETTINGS.put("showWarning", enabled ? "1" : "0");
		graphComponent.validateGraph();
	}

	public void zoomInAction() {
		getGraphComponent().zoomIn();
	}

	public void zoomActualAction() {
		getGraphComponent().zoomActual();
	}

	public void zoomOutAction() {
		getGraphComponent().zoomOut();
	}

	public void fitPageAction() {
		getGraphComponent().setZoomPolicy(GraphComponent.ZOOM_POLICY_PAGE);
	}

	public void fitWidthAction() {
		getGraphComponent().setZoomPolicy(GraphComponent.ZOOM_POLICY_WIDTH);
	}

	public void fitHeightAction() {
		getGraphComponent().setZoomPolicy(GraphComponent.ZOOM_POLICY_HEIGHT);
	}

	public void pageSetupAction() {
		Graph graph = getGraphComponent().getGraph();
		GraphModel model = graph.getModel();

		PrinterJob pj = PrinterJob.getPrinterJob();
		PageFormat format = pj.pageDialog(model.getPageFormat());
		if (format != model.getPageFormat()) {
			model.setPageFormat(format);
			for (GraphComponent graphComponent : getDiagramFileTab().getGraphComponents()) {
				graphComponent.setPageFormat(format);

				graphComponent.setSwimlaneMaxWidth((int) (format.getWidth() * graphComponent.getPageScale() * graphComponent.getHorizontalPageCount())
						- 2 * Constants.SWIMLANE_START_POINT);
				graphComponent.setSwimlaneMaxHeight((int) (format.getHeight() * graphComponent.getPageScale() * graphComponent.getVerticalPageCount())
						- 2 * Constants.SWIMLANE_START_POINT);

				// GraphUtils.arrangeAllSwimlaneLength(graphComponent, true);
				graphComponent.zoomAndCenter();
			}
			((FileTab) getDiagramFileTab()).setModified(true);
		}
	}

	public void printDiagramAction() {
		GraphComponent graphComponent = getGraphComponent();
		PrinterJob pj = PrinterJob.getPrinterJob();
		if (pj.printDialog()) {
			PageFormat pf = graphComponent.getPageFormat();
			pj.setPrintable(graphComponent, pf);

			try {
				pj.print();
			} catch (PrinterException e2) {
				System.out.println(e2);
			}
		}
	}

	public void fontStyleBoldAction() {
		setFontStyle(mxConstants.FONT_BOLD);
	}

	public void fontStyleItalicAction() {
		setFontStyle(mxConstants.FONT_ITALIC);
	}

	public void taskLabelLeftAction() {
		setStyle(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_LEFT);
	}

	public void taskLabelCenterAction() {
		setStyle(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_CENTER);
	}

	public void taskLabelRightAction() {
		setStyle(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_RIGHT);
	}

	public void fontColorAction() {
		setColor(ResourceMap.getString("fontColor.Dialog.title"), mxConstants.STYLE_FONTCOLOR);
	}

	public void gradientAction() {
		setColor(ResourceMap.getString("gradient.Dialog.title"), mxConstants.STYLE_GRADIENTCOLOR);
	}

	public void opacityAction() {
		promptValue(mxConstants.STYLE_OPACITY, "Opacity (0-100)");
	}

	private void promptValue(String key, String message) {
		Graph graph = getGraphComponent().getGraph();
		String value = (String) JOptionPane.showInputDialog(null, ResourceMap.getString("value.Label.text"), message, JOptionPane.PLAIN_MESSAGE, null, null,
				"");

		if (value != null) {
			if (value.equals(mxConstants.NONE)) {
				value = null;
			}
			graph.setCellStyles(key, value);
			GraphUtils.setElementStyles(graph, key);
		}
	}

	public void strokeAction() {
		setColor(ResourceMap.getString("stroke.Dialog.title"), mxConstants.STYLE_STROKECOLOR);
	}

	public void fillColorAction() {
		setColor(ResourceMap.getString("fillColor.Dialog.title"), mxConstants.STYLE_FILLCOLOR);
	}

	public void labelFillAction() {
		setColor(ResourceMap.getString("labelFill.Dialog.title"), mxConstants.STYLE_LABEL_BACKGROUNDCOLOR);
	}

	public void rotateLabelAction() {
		toggleStyle(mxConstants.STYLE_HORIZONTAL, true);
	}

	public void showLabelAction() {
		toggleStyle(mxConstants.STYLE_NOLABEL, true);
	}

	public void hideLabelAction() {
		toggleStyle(mxConstants.STYLE_NOLABEL, false);
	}

	public void noLabelWrapAction() {
		setStyle(mxConstants.STYLE_WHITE_SPACE, "nowrap");
	}

	public void labelWrapAction() {
		setStyle(mxConstants.STYLE_WHITE_SPACE, "wrap");
	}

	public void resetBackgroundAction() {
		Graph graph = getGraphComponent().getGraph();
		graph.setCellStyles(mxConstants.STYLE_FILLCOLOR, null);
		graph.setCellStyles(mxConstants.STYLE_GRADIENTCOLOR, null);
		graph.setCellStyles(mxConstants.STYLE_OPACITY, null);
		GraphUtils.removeElementStyles(graph, mxConstants.STYLE_FILLCOLOR, mxConstants.STYLE_GRADIENTCOLOR, mxConstants.STYLE_OPACITY);
	}

	public void backgroundAction() {
		GraphComponent graphComponent = getGraphComponent();
		Color newColor = JColorChooser.showDialog(null, ResourceMap.getString("background.Dialog.title"), null);
		if (newColor != null) {
			graphComponent.getViewport().setOpaque(true);
			graphComponent.getViewport().setBackground(newColor);
			mxCell root = (mxCell) graphComponent.getGraph().getModel().getCell(graphComponent.getName());
			((Element) root.getValue()).setAttribute("background", "#" + mxUtils.getHexColorString(newColor).substring(2));
		}
		graphComponent.repaint();
		((FileTab) getDiagramFileTab()).setModified(true);
	}

	public void addRemovePageAction(ActionEvent e) {
		Object[] params = (Object[]) e.getSource();
		boolean add = (Boolean) params[0];
		boolean horizontal = (Boolean) params[1];
		GraphComponent graphComponent = getGraphComponent();
		Graph graph = graphComponent.getGraph();
		GraphModel model = graph.getModel();

		int verticalCount = graphComponent.getVerticalPageCount();
		int horizontalCount = graphComponent.getHorizontalPageCount();
		if (add) {
			if (horizontal) {
				graphComponent.setHorizontalPageCount(horizontalCount + 1);
			} else {
				graphComponent.setVerticalPageCount(verticalCount + 1);
			}
		} else {
			if (horizontal) {
				if (horizontalCount > 1)
					graphComponent.setHorizontalPageCount(horizontalCount - 1);
			} else {
				if (verticalCount > 1)
					graphComponent.setVerticalPageCount(verticalCount - 1);
			}
		}

		mxCell root = (mxCell) model.getCell(graphComponent.getName());
		if (horizontal) {
			((Element) root.getValue()).setAttribute("horizontalCount", String.valueOf(graphComponent.getHorizontalPageCount()));
		} else {
			((Element) root.getValue()).setAttribute("verticalCount", String.valueOf(graphComponent.getVerticalPageCount()));
		}

		if (getDiagramFileTab().getMainGraphComponent() == graphComponent) {
			PageFormat format = model.getPageFormat();
			graphComponent.setSwimlaneMaxWidth(
					(int) (format.getWidth() * graphComponent.getPageScale() * graphComponent.getHorizontalPageCount()) - 2 * Constants.SWIMLANE_START_POINT);
			graphComponent.setSwimlaneMaxHeight(
					(int) (format.getHeight() * graphComponent.getPageScale() * graphComponent.getVerticalPageCount()) - 2 * Constants.SWIMLANE_START_POINT);

			// GraphUtils.arrangeAllSwimlaneLength(graphComponent, true);
		}

		if (horizontal) {
			graphComponent.setZoomPolicy(GraphComponent.ZOOM_POLICY_HEIGHT);
		} else {
			graphComponent.setZoomPolicy(GraphComponent.ZOOM_POLICY_WIDTH);
		}

		((FileTab) getDiagramFileTab()).setModified(true);
	}

	public void editLabelAction() {
		getGraphComponent().startEditing();
	}

	public void homeViewAction() {
		Graph graph = getGraphComponent().getGraph();
		Object cell = graph.getSelectionCell();
		graph.home();
		graph.fireEvent(new mxEventObject(Constants.EXIT_GROUP, "cell", cell));
	}

	public void enterSubprocessAction() {
		Graph graph = getGraphComponent().getGraph();
		Object cell = graph.getSelectionCell();
		graph.enterGroup();
		graph.fireEvent(new mxEventObject(Constants.ENTER_GROUP, "cell", cell));
	}

	public void exitSubprocessAction() {
		Graph graph = getGraphComponent().getGraph();
		Object cell = graph.getSelectionCell();
		graph.exitGroup();
		graph.fireEvent(new mxEventObject(Constants.EXIT_GROUP, "cell", cell));
	}

	public void assembleSubprocessAction() {
		GraphComponent graphComponent = getGraphComponent();
		if (graphComponent instanceof BPMNGraphComponent) {
			BPMNGraph graph = ((BPMNGraphComponent) graphComponent).getGraph();
			GraphModel model = graph.getModel();
			Object[] cells = graph.getCellsForGroup(mxUtils.sortCells(graph.getSelectionCells(), true));
			if (cells.length == 0) {
				return;
			}
			model.beginUpdate();
			model.beginUpdate();
			graph.setSelectionCells(cells);
			Object subprocessCell = graph.groupCells(null, 20, cells);
			model.endUpdate();
			mxCellState bounds = graph.getView().getState(subprocessCell, true);
			graph.getView().updateCellState(bounds);
			model.beginUpdate();
			TransferHandler.getCutAction().actionPerformed(new ActionEvent(graphComponent, 0, ""));
			graphComponent.setPasteToPoint(new mxPoint(bounds.getCenterX(), bounds.getCenterY()).getPoint());
			TransferHandler.getPasteAction().actionPerformed(new ActionEvent(graphComponent, 0, ""));
			graphComponent.setPasteToPoint(null);
			graph.setSelectionCell(subprocessCell);
			model.endUpdate();
			model.endUpdate();
			ASAF.refreshState("edit");
		}
	}

	public void disassembleSubprocessAction() {
		GraphComponent graphComponent = getGraphComponent();
		if (graphComponent instanceof BPMNGraphComponent) {
			BPMNGraph graph = ((BPMNGraphComponent) graphComponent).getGraph();
			GraphModel model = graph.getModel();
			if (graph.getSelectionCells().length == 0) {
				return;
			}
			model.beginUpdate();
			mxCellState bounds = graph.getView().getState(graph.getSelectionCell(), true);
			Object[] cells = graph.ungroupCells(graph.getSelectionCells());
			graph.setSelectionCells(cells);
			TransferHandler.getCutAction().actionPerformed(new ActionEvent(graphComponent, 0, ""));
			graphComponent.setPasteToPoint(new mxPoint(bounds.getCenterX(), bounds.getCenterY()).getPoint());
			TransferHandler.getPasteAction().actionPerformed(new ActionEvent(graphComponent, 0, ""));
			model.endUpdate();
			ASAF.refreshState("edit");
		}
	}

	public void duplicateAction(ActionEvent e) {
		TransferHandler.getCopyAction().actionPerformed(e);
		TransferHandler.getPasteAction().actionPerformed(e);
	}

	public void moveCellAction(ActionEvent e) {
		GraphComponent graphComponent = getGraphComponent();
		if (!graphComponent.isEditing()) {
			Object[] params = (Object[]) e.getSource();
			String dir = (String) params[0];
			boolean slow = (Boolean) params[1];
			graphComponent.getGraph().moveCells(dir, slow);
		}
	}

	public void folderCellAction() {
		Graph graph = getGraphComponent().getGraph();
		GraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		if (model.isSubProcess(cell)) {
			graph.orderCells(false);
		}
		if (graph != null && graph.getSelectionCount() == 1) {
			if (graph.isSubChoreography(cell)) {
				cell = GraphUtils.getChoreographyActivity(model, cell);
				graph.foldCells(!graph.isCellCollapsed(cell), false, new Object[] { cell });
			} else {
				graph.foldCells(!graph.isCellCollapsed(cell));
			}
		}
	}

	public void selectAllAction() {
		getGraphComponent().getGraph().selectAll();
	}

	public void selectNoneAction() {
		getGraphComponent().getGraph().clearSelection();
	}

	public void selectVerticesAction() {
		getGraphComponent().getGraph().selectVertices();
	}

	public void selectEdgesAction() {
		getGraphComponent().getGraph().selectEdges();
	}

	private void alignCells(String align) {
		getGraphComponent().getGraph().alignCells(align);
	}

	private void setColor(String name, String key) {
		Graph graph = getGraphComponent().getGraph();
		if (!graph.isSelectionEmpty()) {
			Color newColor = JColorChooser.showDialog(null, name, null);
			if (newColor != null) {
				int index = Constants.LAST_FILLCOLOR.indexOf(newColor);
				if (index > -1) {
					Constants.LAST_FILLCOLOR.remove(index);
				} else if (Constants.LAST_FILLCOLOR.size() > 0) {
					Constants.LAST_FILLCOLOR.remove(Constants.LAST_FILLCOLOR.size() - 1);
				}
				Constants.LAST_FILLCOLOR.add(0, newColor);
				// TODO: ASAF
				// bpmnEditor.getMainToolBar().getColorCombo().setModel(new
				// DefaultComboBoxModel(Constants.LAST_FILLCOLOR.toArray()));
				if (newColor.getAlpha() < 255) {
					int opacity = (int) (((double) newColor.getAlpha() / 255) * 100);
					graph.setCellStyles(mxConstants.STYLE_OPACITY, Integer.toString(opacity));
					GraphUtils.setElementStyles(graph, mxConstants.STYLE_OPACITY);
				}

				graph.setCellStyles(key, mxUtils.hexString(newColor));
				GraphUtils.setElementStyles(graph, key);
			}
		}
	}

	private void setStyle(String key, String value) {
		Graph graph = getGraphComponent().getGraph();
		graph.setCellStyles(key, value, graph.getSelectionCells());
		GraphUtils.setElementStyles(graph, key);
	}

	private void toggleStyle(String key, boolean defaultValue) {
		Graph graph = getGraphComponent().getGraph();
		graph.toggleCellStyles(key, defaultValue);
		GraphUtils.setElementStyles(graph, key);
	}

	private void setFontStyle(int style) {
		GraphComponent graphComponent = getGraphComponent();
		Graph graph = graphComponent.getGraph();
		GraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();

		model.beginUpdate();
		try {
			if (cell != null) {
				graphComponent.stopEditing(false);
				graphComponent.getGraph().toggleCellStyleFlags(mxConstants.STYLE_FONTSTYLE, style);
				GraphUtils.setElementStyles(graph, mxConstants.STYLE_FONTSTYLE);
			}
		} finally {
			model.endUpdate();
		}
	}

	private DiagramFileTab getDiagramFileTab() {
		FileTab fileTab = ASAF.getSelectedFileTab();
		if (fileTab instanceof DiagramFileTab) {
			return (DiagramFileTab) fileTab;
		}
		return null;
	}

	private GraphComponent getGraphComponent() {
		GraphComponent graphComponent = null;
		FileTab fileTab = ASAF.getSelectedFileTab();
		if (fileTab instanceof DiagramFileTab) {
			graphComponent = ((DiagramFileTab) fileTab).getGraphComponent();
		}
		return graphComponent;
	}
}
