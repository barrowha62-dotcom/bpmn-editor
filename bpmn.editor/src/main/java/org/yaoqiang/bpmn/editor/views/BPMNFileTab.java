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
package org.yaoqiang.bpmn.editor.views;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JToolBar;
import javax.swing.JTree;
import javax.swing.TransferHandler;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.diagram.DiagramTabbedPane;
import org.yaoqiang.bpmn.editor.panels.DBTableGenerator;
import org.yaoqiang.bpmn.editor.utils.BPMNEditorUtils;
import org.yaoqiang.bpmn.editor.views.navigator.BPMNTreeCellRenderer;
import org.yaoqiang.bpmn.editor.views.navigator.BPMNTreeNode;
import org.yaoqiang.bpmn.editor.views.navigator.DefinitionsNavigatorTreeModel;
import org.yaoqiang.bpmn.editor.views.palette.ArtifactsPalette;
import org.yaoqiang.bpmn.graph.io.BPMNCodec;
import org.yaoqiang.bpmn.graph.model.BPMNGraphModel;
import org.yaoqiang.bpmn.graph.swing.BPMNGraphComponent;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.graph.model.GraphModel;
import org.yaoqiang.graph.swing.AlignToolBar;
import org.yaoqiang.graph.swing.DiagramFileTab;
import org.yaoqiang.graph.swing.GraphComponent;
import org.yaoqiang.graph.swing.StyleToolBar;
import org.yaoqiang.graph.swing.ViewToolBar;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.graph.util.Resources;
import org.yaoqiang.graph.view.ArtifactMap;
import org.yaoqiang.graph.view.Graph;
import org.yaoqiang.model.XMLParsingErrors.ErrorMessage;
import org.yaoqiang.model.bpmn.BPMNModelConstants;
import org.yaoqiang.model.bpmn.BPMNModelEntityResolver;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.util.XMLModelUtils;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGraphModel.mxValueChange;
import com.mxgraph.swing.util.mxGraphTransferable;
import com.mxgraph.util.mxEvent;
import com.mxgraph.util.mxEventObject;
import com.mxgraph.util.mxEventSource.mxIEventListener;
import com.mxgraph.util.mxUndoManager;
import com.mxgraph.util.mxUtils;

/**
 * BPMNFileTab
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BPMNFileTab extends FileTab implements DiagramFileTab {

	protected JPanel workspace;

	protected DiagramTabbedPane diagramPane;

	protected JPanel diagramParentPanel;

	private JPanel bpmnSource;

	private JSplitPane bpmnHistory;

	private JButton diagramBtn;

	private JButton sourceBtn;

	private JButton historyBtn;

	private Map<Integer, GraphComponent> histories = new HashMap<Integer, GraphComponent>();

	private StyleToolBar diagramToolBar;

	protected ViewToolBar viewToolBar;

	private AlignToolBar alignToolBar;

	private JToolBar sourceToolBar;

	protected JToolBar buttonBar;

	protected BPMNGraph graph;

	public static InputStream historyFile;

	private String okXmlString;

	private mxIEventListener listener;

	private mxIEventListener selectHandler;

	private mxIEventListener groupHandler;

	private boolean dirty = false;

	private boolean ignoreChange = false;

	protected JTree diagramTree;

	protected DefinitionsNavigatorTreeModel diagramTreeModel;

	protected BPMNTreeNode lastNode;

	private void validateModel() {
		List<ErrorMessage> errorMessages = new ArrayList<ErrorMessage>();
		BPMNCodec codec = new BPMNCodec(graph);
		String xml = XMLModelUtils.getXml(codec.encode().getDocumentElement());
		XMLModelUtils.parseXML(xml, false, new BPMNModelEntityResolver(), new String[] { "BPMN20.xsd" }, errorMessages);
		if (errorMessages.size() > 0) {
			String bugfile = getFile().getAbsolutePath() + ".err";
			String contents = okXmlString + "\n============================\n" + xml;
			try {
				mxUtils.writeFile(contents, bugfile);
			} catch (IOException e) {
			}
			JOptionPane.showMessageDialog(null,
					"<html>Please submit this BUG with a brief description of what you did and the following file:<br>" + bugfile + "</html>",
					"Invalid Operation", JOptionPane.WARNING_MESSAGE);
			graph.getModel().setRoot(graph.getModel().createRoot());
			graph.clearBpmnModel();
			codec.decode(okXmlString);
			graph.getBpmnModel().initImportedElements(getFile().getParent());
			graph.refresh();
		} else {
			okXmlString = xml;
		}
	}

	private mxIEventListener scaleTracker;

	public BPMNFileTab(File file) {
		this(file, null);
	}

	public BPMNFileTab(File file, boolean newFile, boolean hasSourceTab) {
		super(file, null, true, newFile, hasSourceTab);
	}

	public BPMNFileTab(File file, File project) {
		super(file, project);
	}

	public BPMNFileTab(File file, File project, boolean hasSearchPanel) {
		super(file, project, hasSearchPanel);
	}

	protected void initMainPane(boolean hasSearchPanel) {
		setLayout(new BorderLayout());

		createCenterPane();

		add(createToolBar(), BorderLayout.NORTH);

		CardLayout cl = (CardLayout) (workspace.getLayout());
		cl.show(workspace, "Diagram");

		diagramBtn.setSelected(true);
		diagramBtn.putClientProperty("Nimbus.State", "MouseOver");
		diagramBtn.putClientProperty("JButton.buttonType", "recessed");
		sourceBtn.putClientProperty("JButton.buttonType", "roundRect");
		historyBtn.putClientProperty("JButton.buttonType", "roundRect");

		viewToolBar.getEditModeBtn().setSelected(true);
		viewToolBar.getEditModeBtn().putClientProperty("Nimbus.State", "MouseOver");
	}

	protected JPanel createToolBar() {
		JPanel topPanel = new JPanel();
		topPanel.setLayout(new BorderLayout());

		buttonBar = new JToolBar();
		buttonBar.setFloatable(false);
		topPanel.add(buttonBar, BorderLayout.WEST);

		final JPanel toolBarPane = new JPanel(new CardLayout());
		topPanel.add(toolBarPane, BorderLayout.CENTER);

		toolBarPane.add(new StyleToolBar(this), "Diagram");

		sourceToolBar = new JToolBar();
		sourceToolBar.setFloatable(false);
		sourceToolBar.add(createSearchPanel());
		toolBarPane.add(sourceToolBar, "Source");

		JToolBar historyToolBar = new JToolBar();
		historyToolBar.setFloatable(false);
		toolBarPane.add(historyToolBar, "History");
		Action reloadHistoryAction = new AbstractAction(ResourceMap.getString("refresh.Action.text"), ResourceMap.getImageIcon("refresh.Action.icon")) {
			private static final long serialVersionUID = 4620518411707531388L;

			public void actionPerformed(ActionEvent e) {
				if (ASAF.getDBConnection() == null) {
					JOptionPane.showMessageDialog(null, ResourceMap.getString("connectRepoFirst.text"), ResourceMap.getString("repoNotConnected.text"),
							JOptionPane.WARNING_MESSAGE);
					return;
				}
				refreshHistoryTablePane();
			}
		};
		reloadHistoryAction.putValue(Action.SHORT_DESCRIPTION, ResourceMap.getString("refresh.Action.text"));
		JButton btn = historyToolBar.add(reloadHistoryAction);
		btn.setFocusable(false);

		diagramBtn = addNoFacusButtonAction(ResourceMap.getString("diagramView.Button.text"), new AbstractAction("Diagram") {
			private static final long serialVersionUID = -4389132331229976489L;

			public void actionPerformed(ActionEvent e) {
				if (diagramBtn.isSelected()) {
					return;
				}
				if (dirty) {
					refreshDiagramPane();
				}
				dirty = false;

				sourceBtn.setSelected(false);
				sourceBtn.putClientProperty("Nimbus.State", null);
				sourceBtn.putClientProperty("JButton.buttonType", "roundRect");
				historyBtn.setSelected(false);
				historyBtn.putClientProperty("Nimbus.State", null);
				historyBtn.putClientProperty("JButton.buttonType", "roundRect");
				CardLayout cl = (CardLayout) (toolBarPane.getLayout());
				cl.show(toolBarPane, "Diagram");
				cl = (CardLayout) (workspace.getLayout());
				cl.show(workspace, "Diagram");
				diagramBtn.setSelected(true);
				diagramBtn.putClientProperty("Nimbus.State", "MouseOver");
				diagramBtn.putClientProperty("JButton.buttonType", "recessed");
				ASAF.refreshState("edit");
				ASAF.fireViewEvent("selectFile", getFile());
			}
		});

		sourceBtn = addNoFacusButtonAction(ResourceMap.getString("sourceView.Button.text"), new AbstractAction("Source") {
			private static final long serialVersionUID = -4389132331229976489L;

			public void actionPerformed(ActionEvent e) {
				if (sourceBtn.isSelected()) {
					return;
				}
				if (dirty) {
					try {
						refreshSourcePane();
					} catch (IOException e1) {
					}
				}
				dirty = false;

				diagramBtn.setSelected(false);
				diagramBtn.putClientProperty("Nimbus.State", null);
				diagramBtn.putClientProperty("JButton.buttonType", "roundRect");
				historyBtn.setSelected(false);
				historyBtn.putClientProperty("Nimbus.State", null);
				historyBtn.putClientProperty("JButton.buttonType", "roundRect");
				CardLayout cl = (CardLayout) (toolBarPane.getLayout());
				cl.show(toolBarPane, "Source");
				cl = (CardLayout) (workspace.getLayout());
				cl.show(workspace, "Source");
				sourceBtn.setSelected(true);
				sourceBtn.putClientProperty("Nimbus.State", "MouseOver");
				sourceBtn.putClientProperty("JButton.buttonType", "recessed");
				ASAF.refreshState("edit");
				ASAF.fireViewEvent("selectFile", getFile());
			}
		});

		historyBtn = addNoFacusButtonAction(ResourceMap.getString("historyView.Button.text"), new AbstractAction("History") {
			private static final long serialVersionUID = -4389132331229976489L;

			public void actionPerformed(ActionEvent e) {
				if (ASAF.getDBConnection() == null) {
					JOptionPane.showMessageDialog(null, ResourceMap.getString("connectRepoFirst.text"), ResourceMap.getString("repoNotConnected.text"),
							JOptionPane.WARNING_MESSAGE);
					return;
				}
				if (historyBtn.isSelected()) {
					return;
				}

				diagramBtn.setSelected(false);
				diagramBtn.putClientProperty("Nimbus.State", null);
				diagramBtn.putClientProperty("JButton.buttonType", "roundRect");
				sourceBtn.setSelected(false);
				sourceBtn.putClientProperty("Nimbus.State", null);
				sourceBtn.putClientProperty("JButton.buttonType", "roundRect");
				CardLayout cl = (CardLayout) (toolBarPane.getLayout());
				cl.show(toolBarPane, "History");
				cl = (CardLayout) (workspace.getLayout());
				cl.show(workspace, "History");
				historyBtn.setSelected(true);
				historyBtn.putClientProperty("Nimbus.State", "MouseOver");
				historyBtn.putClientProperty("JButton.buttonType", "recessed");
				refreshHistoryTablePane();

				ASAF.refreshState("edit");
				ASAF.fireViewEvent("selectFile", getFile());
			}
		});

		buttonBar.addSeparator(new Dimension(6, 24));

		return topPanel;
	}

	protected void createCenterPane() {
		workspace = new JPanel(new CardLayout());
		add(workspace, BorderLayout.CENTER);
		graph = new BPMNGraph(new BPMNGraphModel((Definitions) null));
		BPMNCodec bpmnCodec = new BPMNCodec(graph);
		boolean autolayout = false;
		String parentLocation = getFile().getParent();
		if (parentLocation == null) {
			parentLocation = "";
		}
		if (historyFile == null) {
			if (getFile().length() > 1000) {
				bpmnCodec.decode(getFile().getAbsolutePath());
				graph.getBpmnModel().initImportedElements(parentLocation);
				autolayout = bpmnCodec.isAutolayout();
			}
		} else {
			bpmnCodec.decode(historyFile);
			graph.getBpmnModel().initImportedElements(parentLocation);
			historyFile = null;
		}

		diagramParentPanel = new JPanel(new BorderLayout());
		createDiagramPane();
		createDiagramTree();
		viewToolBar = new ViewToolBar();
		diagramParentPanel.add(viewToolBar, BorderLayout.EAST);
		workspace.add(diagramParentPanel, "Diagram");

		if (hasSourceTab) {
			bpmnSource = new JPanel(new BorderLayout());
			bpmnSource.add(createTextPane());
			bpmnSource.add(createErrorStrip(), BorderLayout.LINE_END);
			workspace.add(bpmnSource, "Source");
		}

		bpmnHistory = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JLabel(), new JLabel());

		workspace.add(bpmnHistory, "History");

		if (autolayout) {
			for (Object pool : graph.getAllPools()) {
				GraphUtils.arrangeSwimlaneSize(graph, pool, false, false, false);
			}
			GraphUtils.arrangeSwimlanePosition(getMainGraphComponent());
			try {
				refreshSourcePane();
			} catch (IOException e) {
				e.printStackTrace();
			}
			super.setModified(true);
		}
		if (hasSourceTab) {
			okXmlString = pane.getText();
		}
		createGraphListener();
		graph.getSelectionModel().addListener(mxEvent.CHANGE, selectHandler);
		graph.getModel().addListener(mxEvent.CHANGE, listener);
		graph.addListener(Constants.ENTER_GROUP, groupHandler);
		graph.addListener(Constants.EXIT_GROUP, groupHandler);
		graph.getView().addListener(mxEvent.SCALE, scaleTracker);
		graph.getView().addListener(mxEvent.SCALE_AND_TRANSLATE, scaleTracker);

		alignToolBar = new AlignToolBar();
		diagramParentPanel.add(alignToolBar, BorderLayout.WEST);

		JSplitPane bpmnHistory = getBpmnHistory();

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("revision");
		columnsToShow.add("date");
		columnsToShow.add("author");
		columnsToShow.add("comment");
		final TablePanel historyTable = new TablePanel(new PanelContainer(), this, DBTableGenerator.getInstance(), "history", null, columnsToShow,
				Collections.EMPTY_LIST, 500, 150, false, true);
		historyTable.setBorder(null);
		historyTable.setMinimumSize(new Dimension(200, 100));
		historyTable.addTableListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (ASAF.getDBConnection() == null) {
					JOptionPane.showMessageDialog(null, ResourceMap.getString("connectRepoFirst.text"), ResourceMap.getString("repoNotConnected.text"),
							JOptionPane.WARNING_MESSAGE);
					return;
				}
				TablePanel tablePanle = (TablePanel) getBpmnHistory().getTopComponent();
				Map<?, ?> history = (Map<?, ?>) tablePanle.getSelectedObject();
				if (history == null) {
					getBpmnHistory().setBottomComponent(null);
					return;
				}
				int rev = (Integer) history.get("revision");
				GraphComponent graphComponent = histories.get(rev);
				if (graphComponent == null) {
					InputStream inputStream = BPMNEditorUtils.getBPMNModelContent(ASAF.getDBConnection(), graph.getBpmnModel().getId(), rev);
					graphComponent = createDiagram(inputStream);
					histories.put(rev, graphComponent);
				}
				getBpmnHistory().setBottomComponent(graphComponent);
			}

		});
		historyTable.getTable().addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent me) {
				if (ASAF.getDBConnection() == null) {
					JOptionPane.showMessageDialog(null, ResourceMap.getString("connectRepoFirst.text"), ResourceMap.getString("repoNotConnected.text"),
							JOptionPane.WARNING_MESSAGE);
					return;
				}
				if (me.getClickCount() > 1) {
					Map<?, ?> history = (Map<?, ?>) historyTable.getSelectedObject();
					File file = null;
					String name = getAbsolutePath();
					int i = name.lastIndexOf("_rev");
					if (i > 0 && !getFile().exists()) {
						file = new File(name.substring(0, i) + "_rev" + history.get("revision") + name.substring(name.lastIndexOf(".")));
					} else {
						file = new File(name.substring(0, name.lastIndexOf(".")) + "_rev" + history.get("revision") + name.substring(name.lastIndexOf(".")));
					}
					FileTab fileTab = ASAF.getFileTab(file);
					if (fileTab == null) {
						boolean exist = false;
						if (file.exists()) {
							if (isFileExists(file)) {
								JOptionPane.showMessageDialog(null, ResourceMap.getString("cannotOverwrite.text", file.getAbsolutePath()),
										ResourceMap.getString("warning.Dialog.title"), JOptionPane.WARNING_MESSAGE);
								return;
							}
							if (JOptionPane.showConfirmDialog(null, ResourceMap.getString("replaceExistingFile.text", file.getAbsolutePath()), ASAF.getTitle(),
									JOptionPane.YES_NO_CANCEL_OPTION) != JOptionPane.YES_OPTION) {
								return;
							}
							exist = true;
						}
						historyFile = BPMNEditorUtils.getBPMNModelContent(ASAF.getDBConnection(), graph.getBpmnModel().getId(),
								(Integer) history.get("revision"));
						BPMNFileTab bpmnFileTab = new BPMNFileTab(file, getProject());
						if (exist) {
							bpmnFileTab.setModified(true);
						} else {
							try {
								bpmnFileTab.refreshSourcePane();
							} catch (IOException e) {
								e.printStackTrace();
							}
							bpmnFileTab.getTextEditorPane().setEditable(false);
							bpmnFileTab.getTextEditorPane().setReadOnly(true);
							bpmnFileTab.getGraph().setMode(Graph.MODE_NAVIGATION);
							bpmnFileTab.getGraphComponent().setNavigationMode(true);
							bpmnFileTab.getEditModeBtn().setEnabled(false);
							bpmnFileTab.getSelectModeBtn().setEnabled(false);
							bpmnFileTab.getNavModeBtn().setEnabled(false);
							bpmnFileTab.getHistoryBtn().setEnabled(false);
							bpmnFileTab.getPageSetupBtn().setEnabled(false);
							bpmnFileTab.removeAlignToolBar();
						}
						fileTab = bpmnFileTab;
						ASAF.showFileTab(bpmnFileTab);
					}

					fileTab.toFront();
					ASAF.setFrameTitle(fileTab.getFilePath(), file);
				}
			}
		});
		if (ASAF.getDBConnection() != null) {
			historyTable.fillTableContent(BPMNEditorUtils.getBPMNModelHistories(ASAF.getDBConnection(), graph.getBpmnModel().getId()));
		}
		bpmnHistory.setTopComponent(historyTable);

		if (!ArtifactMap.getNewArtifacts().isEmpty()) {
			addNewArtifacts();
		}
	}

	public void refreshHistoryTablePane() {
		TablePanel tablePanle = (TablePanel) getBpmnHistory().getTopComponent();
		tablePanle.fillTableContent(BPMNEditorUtils.getBPMNModelHistories(ASAF.getDBConnection(), graph.getBpmnModel().getId()));
	}

	public void setStyleToolBar(StyleToolBar styleToolBar) {
		diagramToolBar = styleToolBar;
	}

	public ViewToolBar getViewToolBar() {
		return viewToolBar;
	}

	public AlignToolBar getAlignToolBar() {
		return alignToolBar;
	}

	public void removeAlignToolBar() {
		diagramParentPanel.remove(alignToolBar);
	}

	private void addNewArtifacts() {
		String importedArtifactsDir = Constants.YAOQIANG_ARTIFACTS_DIR + File.separator + ArtifactsPalette.CATEGORY_IMPORTED_ARTIFACT;
		File adir = new File(importedArtifactsDir);
		if (!adir.exists()) {
			try {
				adir.mkdir();
			} catch (Exception exc) {
			}
		}
		PaletteView paletteView = (PaletteView) ASAF.getDockController().getSingleDockable("palette");
		ArtifactsPalette artifactsPalette = paletteView.getArtifactsPalette();
		for (Map.Entry<String, String> a : ArtifactMap.getNewArtifacts().entrySet()) {
			String name = a.getKey();
			BufferedImage image = mxUtils.loadImage(a.getValue());
			ImageIcon icon = new ImageIcon(image);
			try {
				ImageIO.write(image, "png", new File(importedArtifactsDir + File.separator + name + ".png"));
			} catch (IOException e) {
				e.printStackTrace();
			}
			artifactsPalette.addArtifactToPalette(ArtifactsPalette.CATEGORY_IMPORTED_ARTIFACT, name, icon);
		}
		artifactsPalette.revalidate();
	}

	private BPMNGraphComponent createDiagram(InputStream inputStream) {
		BPMNGraph graph = new BPMNGraph(new BPMNGraphModel((Definitions) null));
		graph.setMode(Graph.MODE_NAVIGATION);
		final BPMNGraphComponent graphComponent = new BPMNGraphComponent(graph);
		graphComponent.setToolTips(false);
		graphComponent.setColumnHeader(null);
		graphComponent.setRowHeader(null);
		graphComponent.setNavigationMode(true);
		BPMNCodec codec = new BPMNCodec(graph);
		codec.decode(inputStream);
		graphComponent.setPageFormat(graph.getModel().getPageFormat());
		Element value = (Element) ((mxCell) graph.getDefaultParent()).getValue();
		graphComponent.setHorizontalPageCount(Integer.parseInt(value.getAttribute("horizontalCount")));
		graphComponent.setVerticalPageCount(Integer.parseInt(value.getAttribute("verticalCount")));
		graphComponent.getViewport().setOpaque(false);
		graphComponent.setBackground(mxUtils.parseColor(value.getAttribute("background")));
		MouseWheelListener wheelTracker = new MouseWheelListener() {
			public void mouseWheelMoved(MouseWheelEvent e) {
				GraphModel model = graphComponent.getGraph().getModel();
				if (model.getChildCount(model.getRoot()) > 0 && (mxUtils.IS_MAC ? e.isMetaDown() : e.isControlDown())) {
					if (e.getWheelRotation() < 0) {
						graphComponent.zoomIn();
					} else {
						graphComponent.zoomOut();
					}
				}
			}

		};
		graphComponent.addMouseWheelListener(wheelTracker);
		return graphComponent;
	}

	protected void createDiagramPane() {
		diagramPane = new DiagramTabbedPane(this, graph);
		diagramParentPanel.add(diagramPane, BorderLayout.CENTER);
	}

	protected void createDiagramTree() {
		diagramTreeModel = new DefinitionsNavigatorTreeModel(graph.getBpmnModel());
		diagramTree = new JTree(diagramTreeModel);

		diagramTree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
		diagramTree.setCellRenderer(new BPMNTreeCellRenderer());
		diagramTree.setRootVisible(false);
		diagramTree.setShowsRootHandles(true);
		diagramTree.setRowHeight(20);
		diagramTree.addTreeSelectionListener(new TreeSelectionListener() {
			public void valueChanged(TreeSelectionEvent e) {
				if (ignoreChange) {
					return;
				}
				BPMNTreeNode node = (BPMNTreeNode) e.getPath().getLastPathComponent();
				if (node.getXMLElement() instanceof BPMNProcess) {
					openDiagramTab(node.getXMLElement().getId());
				} else {
					BPMNProcess process = BPMNModelUtils.getParentProcess(node.getXMLElement());
					if (process != null) {
						openDiagramTab(process.getId());
					}
					graph.setSelectionCell(graph.getModel().getCell(node.getXMLElement().getId()));
				}
			}
		});

		refreshDiagramTree(null);
	}

	private void selectNode(Object el) {
		BPMNTreeNode node = diagramTreeModel.findNode(el);
		TreePath tp = null;
		if (node != null) {
			tp = new TreePath(node.getPath());
		}
		diagramTree.setSelectionPath(tp);
		if (tp != null) {
			if (lastNode == null || lastNode != null && el != lastNode.getUserObject()) {
				lastNode = tp.getParentPath() != null ? (BPMNTreeNode) tp.getParentPath().getLastPathComponent() : null;
			}
			diagramTree.expandPath(tp);
			diagramTree.scrollPathToVisible(tp);
		} else if (lastNode != null && el != lastNode.getUserObject()) {
			selectNode(lastNode.getUserObject());
			diagramTree.clearSelection();
		}
	}

	public void refreshDiagramTree(Object element) {
		ignoreChange = true;
		diagramTreeModel.clearTree();
		diagramTreeModel.createTree();
		diagramTree.expandRow(0);
		selectNode(element);
		ignoreChange = false;
	}

	private void createGraphListener() {
		selectHandler = new mxIEventListener() {
			public void invoke(Object source, mxEventObject evt) {
				diagramToolBar.refreshButtonState(BPMNFileTab.this);
				Object element = graph.getModel().getValue(graph.getSelectionCell());
				refreshDiagramTree(element);
				ASAF.refreshState("edit");
				ASAF.fireViewEvent("selectElement", element);
			}
		};

		listener = new mxIEventListener() {
			public void invoke(Object source, mxEventObject evt) {
				Object changes = evt.getProperties().get("changes");
				if (changes instanceof List && ((List<?>) changes).size() == 1 && ((List<?>) changes).get(0) instanceof mxValueChange) {
					mxValueChange change = (mxValueChange) ((List<?>) changes).get(0);
					Object cell = change.getCell();
					if (graph.getModel().getParent(cell) == graph.getModel().getRoot()) {
						Element value = (Element) change.getValue();
						String newName = value.getAttribute("name");

						String oldName = diagramPane.getSelectedDiagramName();
						int index = oldName.indexOf(" -> SubProcess: ");
						if (index > 0) {
							newName += oldName.substring(index);
						}

						diagramPane.setSelectedDiagramName(newName);
					}
				}
				setModified(true);
				if (Constants.SETTINGS.getProperty("validation", "1").equals("1")) {
					validateModel();
				}
				getGraphComponent().validateGraph();
				diagramToolBar.refreshButtonState(BPMNFileTab.this);
			}
		};

		groupHandler = new mxIEventListener() {
			public void invoke(Object source, mxEventObject evt) {
				String eventName = evt.getName();
				mxCell cell = (mxCell) graph.getSelectionCell();
				if (cell == null) {
					cell = (mxCell) evt.getProperty("cell");
				}
				if (eventName.equals(Constants.ENTER_GROUP)) {
					String name = getDiagramName();
					if (graph.getModel().isSubProcess(cell)) {
						name += " -> SubProcess: " + cell.getValue();
						setDiagramName(name);
						getGraphComponent().setLastViewRoot(cell);
					}
				} else if (eventName.equals(Constants.EXIT_GROUP)) {
					mxCell root = (mxCell) graph.getCurrentRoot();
					getGraphComponent().setLastViewRoot(root);

					Object rootCell = graph.getModel().getCell(getGraphComponent().getName());
					if (root == rootCell) {
						resetDiagramName();
						return;
					} else {
						String name = getDiagramName();
						if (graph.getModel().isSubProcess(cell)) {
							int index = name.lastIndexOf(" -> SubProcess: ");
							if (index > 0) {
								name = name.substring(0, index);
							}
						}
						if (graph.getModel().isSubProcess(root)) {
							int index = name.lastIndexOf(" -> SubProcess: ");
							if (index == -1 || !name.substring(index + 16).equals(((SubProcess) root.getValue()).toString())) {
								name += " -> SubProcess: " + root.getValue();
							}
						}
						setDiagramName(name);
					}

				}
			}
		};
		scaleTracker = new mxIEventListener() {
			public void invoke(Object sender, mxEventObject evt) {
				diagramToolBar.setIgnoreComboChange(true);
				try {
					diagramToolBar.getZoomCombo().setSelectedItem((int) Math.round(100 * BPMNFileTab.this.getGraph().getView().getScale()) + "%");
				} finally {
					diagramToolBar.setIgnoreComboChange(false);
				}
			}
		};
	}

	public void changeId() {
		graph.getBpmnModel().getNamespaces().remove(graph.getBpmnModel().getTargetNamespace());
		graph.getBpmnModel().setId("_" + System.currentTimeMillis());
		graph.getBpmnModel().setTargetNamespace(BPMNModelConstants.BPMN_TARGET_MODEL_NS + graph.getBpmnModel().getId());
		graph.getBpmnModel().getNamespaces().put(graph.getBpmnModel().getTargetNamespace(), "tns");
		try {
			refreshSourcePane();
		} catch (IOException e) {
		}
	}

	public JComponent getOutline() {
		return diagramPane.getGraphOutline();
	}

	public JTree getNavigator() {
		if (sourceBtn.isSelected()) {
			return sourceTree;
		} else if (diagramBtn.isSelected()) {
			return diagramTree;
		} else {
			return null;
		}
	}

	public mxIEventListener getModelListener() {
		return listener;
	}

	public Definitions getBpmnModel() {
		return diagramPane.getGraph().getBpmnModel();
	}

	public BPMNGraph getGraph() {
		return diagramPane.getGraph();
	}

	public GraphComponent getGraphComponent() {
		return diagramPane.getSelectedGraphComponent();
	}

	public BPMNGraphComponent getMainGraphComponent() {
		return (BPMNGraphComponent) diagramPane.getMainGraphComponent();
	}

	public Collection<BPMNGraphComponent> getGraphComponents() {
		return diagramPane.getGraphComponents();
	}

	public int getGraphComponentCount() {
		return diagramPane.getGraphComponents().size();
	}

	public void deleteSelectedGraphComponent() {
		diagramPane.deleteSelectedGraphComponent();
		refreshDiagramTree(null);
	}

	public String getDiagramName() {
		return diagramPane.getSelectedDiagramName();
	}

	public void setDiagramName(String name) {
		diagramPane.setSelectedDiagramName(name);
	}

	public void resetDiagramName() {
		diagramPane.resetSelectedDiagramName();
	}

	public void openDiagramTab(String id) {
		diagramPane.selectDiagramTab(id);
	}

	public void openNewDiagramTab() {
		diagramPane.openNewDiagramTab();
	}

	public Collection<String> getDiagramIds() {
		return diagramPane.getDiagramIds();
	}

	public void changeDiagramId(String oldId, String newId) {
		diagramPane.changeDiagramId(oldId, newId);
	}

	public DiagramTabbedPane getDiagramPane() {
		return diagramPane;
	}

	public JPanel getBpmnSource() {
		return bpmnSource;
	}

	public JSplitPane getBpmnHistory() {
		return bpmnHistory;
	}

	public mxUndoManager getUndoManager() {
		return diagramPane.getUndoManager();
	}

	public JButton getDiagramBtn() {
		return diagramBtn;
	}

	public JButton getSourceBtn() {
		return sourceBtn;
	}

	public JButton getHistoryBtn() {
		return historyBtn;
	}

	public JButton getEditModeBtn() {
		return viewToolBar.getEditModeBtn();
	}

	public JButton getSelectModeBtn() {
		return viewToolBar.getSelectModeBtn();
	}

	public JButton getNavModeBtn() {
		return viewToolBar.getNavModeBtn();
	}

	public JButton getRulersBtn() {
		return viewToolBar.getRulersBtn();
	}

	public JButton getGridBtn() {
		return viewToolBar.getGridBtn();
	}

	public JButton getValidateBtn() {
		return viewToolBar.getValidateBtn();
	}

	public JButton getPageSetupBtn() {
		return viewToolBar.getPageSetupBtn();
	}

	public boolean isCuttable() {
		if (sourceBtn.isSelected()) {
			return super.isCuttable();
		} else {
			return graph.getSelectionCount() > 0 && graph.isCellEditable(graph.getSelectionCell());
		}
	}

	public boolean isCopyable() {
		if (sourceBtn.isSelected()) {
			return super.isCopyable();
		} else {
			return graph.getSelectionCount() > 0 && graph.isCellEditable(graph.getSelectionCell());
		}
	}

	public boolean isPastable() {
		if (sourceBtn.isSelected()) {
			return super.isPastable();
		} else {
			return ASAF.getClipboard().isDataFlavorAvailable(mxGraphTransferable.dataFlavor);
		}
	}

	public boolean isDeletable() {
		if (sourceBtn.isSelected()) {
			return super.isDeletable();
		} else {
			return graph.getSelectionCount() > 0 && (graph.getModel().isDataAssociation(graph.getSelectionCell())
					|| graph.getModel().isAssociation(graph.getSelectionCell()) || graph.isCellEditable(graph.getSelectionCell()));
		}
	}

	@Override
	public void cut(ActionEvent e) {
		if (sourceBtn.isSelected()) {
			super.cut(e);
		} else {
			ActionEvent event = new ActionEvent(getGraphComponent(), e.getID(), e.getActionCommand());
			TransferHandler.getCutAction().actionPerformed(event);
		}
	}

	@Override
	public void copy(ActionEvent e) {
		if (sourceBtn.isSelected()) {
			super.copy(e);
		} else {
			ActionEvent event = new ActionEvent(getGraphComponent(), e.getID(), e.getActionCommand());
			TransferHandler.getCopyAction().actionPerformed(event);
		}
	}

	@Override
	public void paste(ActionEvent e) {
		if (sourceBtn.isSelected()) {
			super.paste(e);
		} else {
			GraphComponent graphComponent = getGraphComponent();
			ActionEvent event = new ActionEvent(graphComponent, e.getID(), e.getActionCommand());
			graphComponent.setPasteToPoint(graphComponent.getPopupPoint());
			TransferHandler.getPasteAction().actionPerformed(event);
			graphComponent.setPopupPoint(null);
			graphComponent.setPasteToPoint(null);
		}
	}

	@Override
	public void delete(ActionEvent e) {
		if (sourceBtn.isSelected()) {
			super.delete(e);
		} else {
			GraphComponent graphComponent = getGraphComponent();
			if (graphComponent == getMainGraphComponent() && getGraphComponents().size() > 1) {
				Graph graph = graphComponent.getGraph();
				List<Object> vertices = new ArrayList<Object>();
				GraphUtils.getAllVerticesInOrder(graph.getModel(), graph.getDefaultParent(), vertices);
				if (vertices.size() == graph.getSelectionCount()) {
					JOptionPane.showMessageDialog(null, Resources.getString("WarningMainDiagramEmpty.text"), ASAF.getTitle(), JOptionPane.WARNING_MESSAGE);
					return;
				}
			}
			graphComponent.getGraph().removeCells();
		}
	}

	public boolean isValid() {
		return graph.isValid();
	}

	public boolean canUndo() {
		if (sourceBtn.isSelected()) {
			return super.canUndo();
		} else {
			if (diagramPane.getSelectedGraphComponent().isEditing()) {
				return false;
			}
			return diagramPane.getUndoManager().canUndo();
		}
	}

	public boolean canRedo() {
		if (sourceBtn.isSelected()) {
			return super.canRedo();
		} else {
			if (diagramPane.getSelectedGraphComponent().isEditing()) {
				return false;
			}
			return diagramPane.getUndoManager().canRedo();
		}
	}

	public void undo() {
		if (sourceBtn.isSelected()) {
			super.undo();
		} else {
			diagramPane.getUndoManager().undo();
		}
	}

	public void redo() {
		if (sourceBtn.isSelected()) {
			super.redo();
		} else {
			diagramPane.getUndoManager().redo();
		}
	}

	public boolean setModified(boolean modified) {
		if (modified) {
			dirty = true;
			ASAF.fireViewEvent("modelChanged", graph.getModel().getValue(graph.getSelectionCell()));
			ASAF.fireViewEvent("selectElement", graph.getModel().getValue(graph.getSelectionCell()));
		} else {
			if (dirty) {
				if (diagramBtn.isSelected()) {
					try {
						refreshSourcePane();
					} catch (IOException e) {
					}
				} else if (sourceBtn.isSelected()) {
					if (!refreshDiagramPane()) {
						return false;
					}
				}
				dirty = false;
			}
		}
		return super.setModified(modified);
	}

	public boolean reload() {
		if (super.reload()) {
			return refreshDiagramPane();
		}
		return false;
	}

	@Override
	protected void save() {
		if (diagramBtn.isSelected()) {
			try {
				refreshSourcePane();
			} catch (IOException e) {
			}
		}
		super.save();
	}

	public boolean refreshDiagramPane() {
		if (pane.getText().length() > 0) {
			List<ErrorMessage> errorMessages = new ArrayList<ErrorMessage>();
			Document document = XMLModelUtils.parseXML(pane.getText(), false, new BPMNModelEntityResolver(), new String[] { "BPMN20.xsd" }, errorMessages);
			if (document == null) {
				JOptionPane.showMessageDialog(null, Resources.getString("WarningNotAValidBPMNFileHTML.text"), ResourceMap.getString("warning.Dialog.title"),
						JOptionPane.WARNING_MESSAGE);
				return false;
			}

			graph.getModel().removeListener(listener);
			graph.getModel().clear();
			graph.clearBpmnModel();
			new BPMNCodec(graph).decode(pane.getText());
			graph.getBpmnModel().initImportedElements(getFile().getParent());
			// TODO: need improve
			graph.getView().setCurrentRoot(graph.getModel().getCell(((mxCell) graph.getCurrentRoot()).getId()));
			for (GraphComponent graphComponent : getGraphComponents()) {
				graphComponent.setLastViewRoot(graph.getModel().getCell(((mxCell) graphComponent.getLastViewRoot()).getId()));
			}
			graph.repaint();
			graph.getModel().addListener(mxEvent.CHANGE, listener);
		}
		diagramPane.getUndoManager().clear();
		return true;
	}

	public void refreshSourcePane() throws IOException {
		pane.getDocument().removeDocumentListener(documentListener);
		pane.getDocument().removeDocumentListener(pane);
		BufferedReader in = new BufferedReader(new StringReader(XMLModelUtils.getXml(new BPMNCodec(graph).encode().getDocumentElement())));
		try {
			pane.read(in, null);
		} finally {
			in.close();
		}
		pane.setCaretPosition(0);
		pane.getDocument().addDocumentListener(pane);
		pane.getDocument().addDocumentListener(documentListener);
		pane.discardAllEdits();
	}

	protected JButton addNoFacusButtonAction(String toolTip, AbstractAction action) {
		JButton btn = buttonBar.add(action);
		btn.setFont(btn.getFont().deriveFont(11f));
		btn.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
		btn.setToolTipText(toolTip);
		btn.setFocusable(false);
		return btn;
	}

}
