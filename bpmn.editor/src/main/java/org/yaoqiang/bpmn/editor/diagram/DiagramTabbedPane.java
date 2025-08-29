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
package org.yaoqiang.bpmn.editor.diagram;

import java.awt.Component;
import java.awt.IllegalComponentStateException;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JCheckBoxMenuItem;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.plaf.TabbedPaneUI;

import org.w3c.dom.Element;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.StaticActionMap;
import org.yaoqiang.bpmn.editor.menus.PopupMenu;
import org.yaoqiang.bpmn.editor.panels.DiagramTabbedPaneUI;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;
import org.yaoqiang.bpmn.graph.swing.BPMNGraphComponent;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.bpmn.graph.view.GraphManager;
import org.yaoqiang.bpmn.graph.view.SwimlaneManager;
import org.yaoqiang.graph.handler.GraphTransferHandler;
import org.yaoqiang.graph.handler.KeyboardHandler;
import org.yaoqiang.graph.model.GraphModel;
import org.yaoqiang.graph.swing.GraphComponent;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.graph.util.Resources;
import org.yaoqiang.graph.view.Graph;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.collaboration.Collaboration;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.swing.mxGraphOutline;
import com.mxgraph.swing.handler.mxRubberband;
import com.mxgraph.util.mxEvent;
import com.mxgraph.util.mxEventObject;
import com.mxgraph.util.mxEventSource.mxIEventListener;
import com.mxgraph.util.mxUndoManager;
import com.mxgraph.util.mxUndoableEdit;
import com.mxgraph.util.mxUndoableEdit.mxUndoableChange;
import com.mxgraph.util.mxUtils;

/**
 * DiagramTabbedPane
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DiagramTabbedPane extends JTabbedPane implements ChangeListener {

	private static final long serialVersionUID = 3727286144581977503L;

	protected Map<String, BPMNGraphComponent> graphComponentMap = new HashMap<String, BPMNGraphComponent>();

	protected Map<String, mxGraphOutline> graphOutlineMap = new HashMap<String, mxGraphOutline>();

	private BPMNGraphComponent mainGraphComponent;

	protected BPMNGraph graph;

	private BPMNFileTab fileTab;

	private mxUndoManager undoManager;

	private TabbedPaneUI tabbedPaneUI;

	private MouseListener mouseListener = new MouseAdapter() {
		public void mouseClicked(MouseEvent e) {
			if (e.getID() == MouseEvent.MOUSE_CLICKED && e.getClickCount() == 2) {
				mxCell root = getSelectedDiagramCell();
				Element value = (Element) ((Element) root.getValue()).cloneNode(true);
				String name = (String) JOptionPane.showInputDialog(null, ResourceMap.getString("diagramName.Label.text"), ASAF.getTitle(),
						JOptionPane.PLAIN_MESSAGE, null, null, value.getAttribute("name"));
				if (name != null && name.length() > 0) {
					graph.clearSelection();
					value.setAttribute("name", name);
					graph.getModel().beginUpdate();
					try {
						graph.getModel().setValue(root, value);
					} finally {
						graph.getModel().endUpdate();
					}
				}
				e.consume();
			}
		}

		public void mouseReleased(MouseEvent e) {
			if (e.isPopupTrigger()) {
				JTabbedPane centerPane = (JTabbedPane) e.getSource();
				Component c = centerPane.getSelectedComponent();
				if (c != getMainGraphComponent()) {
					Point pt = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), c);
					JPopupMenu popup = new JPopupMenu();
					popup.add(StaticActionMap.getAction("deleteDiagram"));
					try {
						popup.show(c, pt.x, pt.y);
					} catch (IllegalComponentStateException ex) {
					}
				}
				e.consume();
			}
		}

		public void mousePressed(MouseEvent e) {
			mouseReleased(e);
		}

	};

	public DiagramTabbedPane(BPMNFileTab fileTab, BPMNGraph graph) {
		setTabPlacement(BOTTOM);
		this.fileTab = fileTab;
		this.graph = graph;
		createDiagramTabs();
		addChangeListener(this);

		tabbedPaneUI = new DiagramTabbedPaneUI();
		setUI(tabbedPaneUI);
		addMouseListener(mouseListener);

		addTab("", new JLabel());
		setIconAt(getTabCount() - 1, ResourceMap.getImageIcon("newDiagram.Tab.icon"));
		setToolTipTextAt(getTabCount() - 1, ResourceMap.getString("newDiagram.Tab.title"));
	}

	public void updateUI() {
		setUI(tabbedPaneUI);
	}

	public void stateChanged(ChangeEvent e) {
		if (((DiagramTabbedPane) e.getSource()).getSelectedComponent() instanceof JLabel) {
			setSelectedIndex(0);
			String name = (String) JOptionPane.showInputDialog(null, ResourceMap.getString("diagramName.Label.text"),
					ResourceMap.getString("newDiagram.Dialog.title"), JOptionPane.PLAIN_MESSAGE, null, null, Resources.getString("untitledDiagram.title"));
			if (name != null && name.length() > 0) {
				createNewDiagramTab(name);
			}
		} else if (((DiagramTabbedPane) e.getSource()).getSelectedComponent() instanceof GraphComponent) {
			GraphComponent graphComponent = ((DiagramTabbedPane) e.getSource()).getSelectedGraphComponent();
			graph.getView().setCurrentRoot(graphComponent.getLastViewRoot());
			ASAF.fireViewEvent("selectFile", fileTab.getFile());
			graphComponent.validateGraph();
		}
		graph.clearSelection();
		graph.refresh();
	}

	public void createDiagramTabs() {
		this.undoManager = new mxUndoManager();
		graph.setUndoManager(undoManager);

		mxIEventListener handler = new mxIEventListener() {
			public void invoke(Object source, mxEventObject evt) {
				undoManager.undoableEditHappened((mxUndoableEdit) evt.getProperty("edit"));
				ASAF.refreshState("edit");
			}
		};
		graph.getModel().addListener(mxEvent.UNDO, handler);
		graph.getView().addListener(mxEvent.UNDO, handler);

		// Keeps the selection in sync with the command history
		mxIEventListener undoHandler = new mxIEventListener() {
			public void invoke(Object source, mxEventObject evt) {
				List<mxUndoableChange> changes = ((mxUndoableEdit) evt.getProperty("edit")).getChanges();
				graph.clearSelection();
				// graph.setSelectionCells(graph.getSelectionCellsForChanges(changes));
				GraphUtils.resetElementStyles(graph, changes);
				ASAF.refreshState("edit");
			}
		};
		undoManager.addListener(mxEvent.UNDO, undoHandler);
		undoManager.addListener(mxEvent.REDO, undoHandler);

		for (Object root : mxGraphModel.getChildren(graph.getModel(), graph.getModel().getRoot())) {
			registSwimlaneManager(createGraphComponent(graph, (mxCell) root));
		}
		setSelectedIndex(0);
		graph.getView().setCurrentRoot(graph.getDefaultParent());

		GraphManager graphManager = new GraphManager(graph);
		undoManager.addListener(mxEvent.UNDO, graphManager.getHandler());
		undoManager.addListener(mxEvent.REDO, graphManager.getHandler());

		graph.refresh();

		getMainGraphComponent().validateGraph();
	}

	private void registSwimlaneManager(BPMNGraphComponent graphComponent) {
		SwimlaneManager swimlaneManager = new SwimlaneManager(graphComponent);
		undoManager.addListener(mxEvent.UNDO, swimlaneManager.getHandler());
		undoManager.addListener(mxEvent.REDO, swimlaneManager.getHandler());
	}

	public void openNewDiagramTab() {
		XMLElement container = (XMLElement) graph.getModel().getValue(graph.getSelectionCell());
		String id = null;
		String name = null;
		if (container instanceof CallActivity) {
			id = ((CallActivity) container).getCalledElement();
			int index = id.indexOf(":");
			if (id.equals("callProcess")) {
				BPMNProcess process = graph.getBpmnModel().createProcess(false);
				id = process.getId();
				((CallActivity) container).setCalledElement(id);
			} else if (index > 0) {
				id = id.substring(index + 1);
			}
			name = ((CallActivity) container).getName();
		}

		BPMNGraphComponent graphComponent = graphComponentMap.get(id);
		if (graphComponent == null) {
			mxCell root = GraphUtils.generateDiagramCell(id, name);
			graph.addCell(root, graph.getModel().getRoot());
			graphComponent = createGraphComponent(graph, root);
			registSwimlaneManager(graphComponent);
		}

		setSelectedComponent(graphComponent);
	}

	public void createNewDiagramTab(String name) {
		BPMNProcess process = graph.getModel().getBpmnModel().createProcess(false);
		mxCell root = GraphUtils.generateDiagramCell(process.getId(), name);
		graph.addCell(root, graph.getModel().getRoot());
		BPMNGraphComponent graphComponent = createGraphComponent(graph, root);
		registSwimlaneManager(graphComponent);
		setSelectedComponent(graphComponent);
	}

	public void deleteSelectedGraphComponent() {
		GraphComponent graphComponent = getSelectedGraphComponent();
		String id = graphComponent.getName();
		graphComponentMap.remove(id);
		graphOutlineMap.remove(id);
		setSelectedIndex(0);
		remove(graphComponent);
		XMLElement deletedElement = graph.getBpmnModel().removeRootElement(id);
		if (deletedElement instanceof BPMNProcess) {
			removeProcessReferences(id);
		} else if (deletedElement instanceof Collaboration) {
			for (XMLElement p : ((Collaboration) deletedElement).getParticipantList()) {
				BPMNProcess process = ((Participant) p).getRefProcess();
				if (process != null) {
					graph.getBpmnModel().removeRootElement(process.getId());
					removeProcessReferences(process.getId());
				}
			}
		}
		graph.getModel().remove(graph.getModel().getCell(id));
	}

	private void removeProcessReferences(String processId) {
		String idWithPrefix = graph.getBpmnModel().getTargetNamespacePrefix() + ":" + processId;
		for (XMLElement el : BPMNModelUtils.getAllCallActivities(graph.getBpmnModel())) {
			CallActivity ca = (CallActivity) el;
			if (processId.equals(ca.getCalledElement()) || idWithPrefix.equals(ca.getCalledElement())) {
				ca.setCalledElement("callProcess");
			}
		}
	}

	protected BPMNGraphComponent createGraphComponent(final BPMNGraph graph, mxCell cell) {
		final BPMNGraphComponent graphComponent = new BPMNGraphComponent(graph);
		graphComponent.setTransferHandler(new GraphTransferHandler());
		Element value = (Element) cell.getValue();
		graphComponent.setPageFormat(graph.getModel().getPageFormat());
		graphComponent.setHorizontalPageCount(Integer.parseInt(value.getAttribute("horizontalCount")));
		graphComponent.setVerticalPageCount(Integer.parseInt(value.getAttribute("verticalCount")));
		graphComponent.getViewport().setOpaque(false);
		graphComponent.setBackground(mxUtils.parseColor(value.getAttribute("background")));
		graphComponent.setName(cell.getId());

		graphComponent
				.setSwimlaneMaxWidth((int) (graphComponent.getPageFormat().getWidth() * graphComponent.getPageScale() * graphComponent.getHorizontalPageCount())
						- 2 * Constants.SWIMLANE_START_POINT);
		graphComponent
				.setSwimlaneMaxHeight((int) (graphComponent.getPageFormat().getHeight() * graphComponent.getPageScale() * graphComponent.getVerticalPageCount())
						- 2 * Constants.SWIMLANE_START_POINT);

		MouseWheelListener wheelTracker = new MouseWheelListener() {
			public void mouseWheelMoved(MouseWheelEvent e) {
				GraphModel model = graphComponent.getGraph().getModel();
				if (model.getChildCount(model.getRoot()) > 0
						&& (e.getSource() instanceof mxGraphOutline || (mxUtils.IS_MAC ? e.isMetaDown() : e.isControlDown()))) {
					if (e.getWheelRotation() < 0) {
						graphComponent.zoomIn();
					} else {
						graphComponent.zoomOut();
					}
					// TODO: ASAF
					// App.getInstance(BPMNEditor.class).getStatusBar().setScale(Math.round(100
					// *
					// graphComponent.getGraph().getView().getScale()));
				}
			}

		};

		graphComponent.addMouseWheelListener(wheelTracker);

		graphComponent.getConnectionHandler().addListener(mxEvent.CONNECT, new mxIEventListener() {
			public void invoke(Object sender, mxEventObject evt) {
				GraphModel model = graph.getModel();
				String eventName = evt.getName();
				mxCell cell = (mxCell) graph.getSelectionCell();
				if (cell == null) {
					Object[] cells = (Object[]) evt.getProperty("cells");
					if (cells != null && cells.length > 0) {
						cell = (mxCell) cells[0];
					}
				}

				model.beginUpdate();
				try {
					if (eventName.equals(mxEvent.CONNECT)) {
						cell = (mxCell) evt.getProperty("cell");
						if (model.isEdge(cell) && model.getStyle(cell).length() == 0) {
							String style = GraphUtils.setEdgeStyle(graph, cell);
							if (style.equals("messageFlow;elbow=vertical")) {
								GraphUtils.setElementStyles(graph, cell, "elbow");
							}
						}
					}
					graph.refresh();
				} finally {
					model.endUpdate();
				}
			}
		});

		// graphComponent.getGraphControl().addMouseMotionListener(new
		// MouseMotionListener() {
		// public void mouseDragged(MouseEvent e) {
		// GraphView view = getGraph().getView();
		// mxPoint translate = view.getTranslate();
		// double scale = view.getScale();
		// App.getInstance(BPMNEditor.class)
		// .getStatusBar()
		// .setStatus(
		// ResourceMap.getString("scale") + ": " + Math.round(100 * scale) + "%"
		// + ", " +
		// ResourceMap.getString("location") + ": x="
		// + (int) (e.getX() / scale - translate.getX()) + ", y=" + (int)
		// (e.getY() / scale - translate.getY()));
		// }
		//
		// public void mouseMoved(MouseEvent e) {
		// mouseDragged(e);
		// }
		// });

		graphComponent.addKeyListener(new KeyListener() {
			public void keyTyped(KeyEvent e) {
				if (e.getKeyChar() == '-') {
					graphComponent.zoomOut();
				} else if (e.getKeyChar() == '=' || e.getKeyChar() == '+') {
					graphComponent.zoomIn();
				} else if (e.getKeyChar() == '0') {
					graphComponent.setZoomPolicy(GraphComponent.ZOOM_POLICY_PAGE);
				} else if (e.getKeyChar() == '1') {
					graphComponent.zoomTo(1, graphComponent.isCenterZoom());
				} else if (e.getKeyChar() == '2') {
					graphComponent.zoomTo(2, graphComponent.isCenterZoom());
				} else if (e.getKeyChar() == '3') {
					graphComponent.zoomTo(3, graphComponent.isCenterZoom());
				} else if (e.getKeyChar() == '4') {
					graphComponent.zoomTo(4, graphComponent.isCenterZoom());
				} else if (e.getKeyChar() == '5') {
					graphComponent.zoomTo(0.5, graphComponent.isCenterZoom());
				}
				// TODO: ASAF
				// App.getInstance(BPMNEditor.class).getStatusBar().setScale(Math.round(100
				// *
				// graphComponent.getGraph().getView().getScale()));
			}

			public void keyPressed(KeyEvent e) {
			}

			public void keyReleased(KeyEvent e) {
			}
		});

		graphComponent.setLastViewRoot(cell);
		if (mainGraphComponent == null) {
			mainGraphComponent = graphComponent;
		}
		graphComponentMap.put(cell.getId(), graphComponent);

		createGraphOutline(graphComponent, wheelTracker);

		int index = getTabCount();
		if (index > 0 && getComponentAt(index - 1) instanceof JLabel) {
			index--;
		}
		add(graphComponent, index);
		setTitleAt(index, value.getAttribute("name"));

		new mxRubberband(graphComponent);
		new KeyboardHandler(graphComponent);
		graphComponent.getGraphControl().addMouseListener(new MouseAdapter() {
			public void mousePressed(MouseEvent e) {
				mouseReleased(e);
			}

			public void mouseReleased(MouseEvent e) {
				GraphModel model = graphComponent.getGraph().getModel();
				if (e.isPopupTrigger() && model.getChildCount(model.getRoot()) > 0
						&& (graph.getMode().equals(Graph.MODE_EDIT) || graph.getMode().equals(Graph.MODE_SELECT))) {
					showPopupMenu(graphComponent, e);
				}
			}
		});
		return graphComponent;
	}

	private void showPopupMenu(GraphComponent graphComponent, MouseEvent e) {
		Point pt = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), graphComponent);
		JPopupMenu popupMenu = new PopupMenu(this, e);
		graphComponent.setPopupPoint(e.getPoint());
		popupMenu.show(graphComponent, pt.x, pt.y);
		e.consume();
	}

	public Collection<BPMNGraphComponent> getGraphComponents() {
		return graphComponentMap.values();
	}

	public Collection<String> getDiagramIds() {
		return graphComponentMap.keySet();
	}

	public mxCell getSelectedDiagramCell() {
		for (int i = 0; i < getTabCount(); i++) {
			Component com = getComponentAt(i);
			if (com == getSelectedComponent()) {
				return (mxCell) graph.getModel().getCell(com.getName());
			}
		}
		return null;
	}

	public String getSelectedDiagramName() {
		for (int i = 0; i < getTabCount(); i++) {
			Component com = getComponentAt(i);
			if (com == getSelectedComponent()) {
				return getTitleAt(i);
			}
		}
		return "";
	}

	public void setSelectedDiagramName(String title) {
		for (int i = 0; i < getTabCount(); i++) {
			Component com = getComponentAt(i);
			if (com == getSelectedComponent()) {
				setTitleAt(i, title);
				return;
			}
		}
	}

	public void resetSelectedDiagramName() {
		for (int i = 0; i < getTabCount(); i++) {
			Component com = getComponentAt(i);
			if (com == getSelectedComponent()) {
				mxCell rootcell = (mxCell) graph.getModel().getCell(com.getName());
				Element value = (Element) rootcell.getValue();
				setTitleAt(i, value.getAttribute("name"));
				return;
			}
		}
	}

	public void selectDiagramTab(String id) {
		GraphComponent graphComponent = graphComponentMap.get(id);
		if (graphComponent != null) {
			setSelectedComponent(graphComponent);
		} else {
			setSelectedIndex(0);
		}
	}

	public void changeDiagramId(String oldId, String newId) {
		BPMNGraphComponent graphComponent = graphComponentMap.remove(oldId);
		if (graphComponent != null) {
			graphComponent.setName(newId);
			graphComponentMap.put(newId, graphComponent);
		}
	}

	public mxGraphOutline createGraphOutline(final GraphComponent graphComponent, MouseWheelListener wheelTracker) {
		mxGraphOutline graphOutline = new mxGraphOutline(graphComponent);

		graphOutline.addMouseWheelListener(wheelTracker);

		graphOutline.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				if (e.getID() == MouseEvent.MOUSE_CLICKED && e.getClickCount() == 2) {
					graphComponent.setZoomPolicy(GraphComponent.ZOOM_POLICY_PAGE);
				}
			}

			public void mousePressed(MouseEvent e) {
				mouseReleased(e);
			}

			public void mouseReleased(MouseEvent e) {
				if (e.isPopupTrigger()) {
					showOutlinePopupMenu(graphComponent, e);
				}
			}

		});
		graphOutlineMap.put(graphComponent.getName(), graphOutline);
		return graphOutline;
	}

	protected void showOutlinePopupMenu(final GraphComponent graphComponent, MouseEvent e) {
		Point pt = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), e.getComponent());

		JCheckBoxMenuItem item = new JCheckBoxMenuItem(ResourceMap.getString("showLabels.Action.text"));
		item.setSelected(graphOutlineMap.get(graphComponent.getName()).isDrawLabels());

		item.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				graphOutlineMap.get(graphComponent.getName()).setDrawLabels(!graphOutlineMap.get(graphComponent.getName()).isDrawLabels());
				graphOutlineMap.get(graphComponent.getName()).repaint();
			}
		});

		JPopupMenu menu = new JPopupMenu();
		menu.add(item);
		menu.show(e.getComponent(), pt.x, pt.y);

		e.consume();
	}

	public GraphComponent getMainGraphComponent() {
		return mainGraphComponent;
	}

	public GraphComponent getSelectedGraphComponent() {
		return (GraphComponent) getSelectedComponent();
	}

	public BPMNGraph getGraph() {
		return graph;
	}

	public mxGraphOutline getGraphOutline() {
		return graphOutlineMap.get(getSelectedGraphComponent().getName());
	}

	public mxUndoManager getUndoManager() {
		return undoManager;
	}

}
