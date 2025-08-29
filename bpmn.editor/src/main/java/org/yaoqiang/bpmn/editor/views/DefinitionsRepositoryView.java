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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import org.osgi.service.component.annotations.Component;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.AppView;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.asaf.panel.TextPanel;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorDialog;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorPanelFactory;
import org.yaoqiang.bpmn.editor.panels.DBTableGenerator;
import org.yaoqiang.bpmn.editor.utils.BPMNEditorUtils;
import org.yaoqiang.graph.view.Graph;

import bibliothek.gui.dock.action.DefaultDockActionSource;
import bibliothek.gui.dock.action.LocationHint;
import bibliothek.gui.dock.action.actions.SimpleButtonAction;

@Component(service = AppView.class)
public class DefinitionsRepositoryView extends AppView {

	private boolean connected = false;

	private TextPanel urlPanel;

	private SimpleButtonAction connectButton;

	private SimpleButtonAction deleteButton;

	private SimpleButtonAction refreshButton;

	private TablePanel repositoryTable;

	public DefinitionsRepositoryView() {
		super("bpmnRepo");
	}

	public void processEvent(PropertyChangeEvent e) {
		Object type = e.getOldValue();
		if (type != null && "repoChange".equals(type.toString())) {
			refreshRepositoryTable();
			Object state = e.getNewValue();
			if (state != null && state instanceof Boolean) {
				connected = (Boolean) state;
				if (connected) {
					urlPanel.setText(ASAF.getJdbcURL());
				}
			}
		}
	}

	public void initView() {
		getContentPane().removeAll();
		DefaultDockActionSource actions = new DefaultDockActionSource(new LocationHint(LocationHint.DOCKABLE, LocationHint.LEFT));
		connectButton = createButtonAction("connectRepo");
		connectButton.setEnabled(true);
		actions.add(connectButton);
		deleteButton = createButtonAction("delete");
		actions.add(deleteButton);
		refreshButton = createButtonAction("refresh");
		refreshButton.setEnabled(true);
		actions.add(refreshButton);
		actions.addSeparator();
		intern().setActionOffers(actions);

		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new BorderLayout());
		add(mainPanel);

		urlPanel = new TextPanel(new PanelContainer(), null, "url", ResourceMap.getString("repoNotConnected.text"), 35, false);
		mainPanel.add(urlPanel, BorderLayout.NORTH);

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("name");
		columnsToShow.add("version");
		repositoryTable = new TablePanel(new PanelContainer(), bundleContext, DBTableGenerator.getInstance(), "definitions", null, columnsToShow,
				Collections.EMPTY_LIST, 260, 1, false, true);
		repositoryTable.getTable().getSelectionModel().addListSelectionListener(tableListener);
		repositoryTable.getTable().addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent me) {
				if (me.getClickCount() > 1) {
					Map<?, ?> definition = (Map<?, ?>) repositoryTable.getSelectedObject();
					String name = (String) definition.get("name");
					File file = new File(name + " (Ver " + definition.get("version") + ").bpmn");
					FileTab fileTab = ASAF.getFileTab(file);
					if (fileTab == null) {
						BPMNFileTab.historyFile = BPMNEditorUtils.getBPMNModelContent(ASAF.getDBConnection(), (String) definition.get("def_id"),
								(Integer) definition.get("version"));
						BPMNFileTab bpmnFileTab = new BPMNFileTab(file);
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
						fileTab = bpmnFileTab;
						ASAF.showFileTab(bpmnFileTab);
					}

					fileTab.toFront();
					ASAF.setFrameTitle(fileTab.getFilePath(), null);
				}
			}
		});

		mainPanel.add(repositoryTable, BorderLayout.CENTER);
	}

	private SimpleButtonAction createButtonAction(final String type) {
		SimpleButtonAction button = new SimpleButtonAction();
		if (type.equals("delete")) {
			button.setText(ResourceMap.getString(type + ".Action.shortDescription"));
		} else {
			button.setText(ResourceMap.getString(type + ".Action.text"));
		}
		button.setIcon(ResourceMap.getImageIcon(type + ".Action.icon"));
		button.setEnabled(false);
		button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				@SuppressWarnings("unchecked")
				Map<String, Object> definition = (Map<String, Object>) repositoryTable.getSelectedObject();
				if ("delete".equals(type)) {
					int o = JOptionPane.showConfirmDialog(null, ResourceMap.getString("deleteRepo.text", (String) definition.get("name")),
							ResourceMap.getString("confirmDelete.Dialog.title"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
					if (o == JOptionPane.OK_OPTION) {
						String name = (String) definition.get("name");
						File file = new File(name + " (Ver " + definition.get("version") + ").bpmn");
						FileTab fileTab = ASAF.getFileTab(file);
						if (fileTab != null) {
							fileTab.closeTab();
						}
						BPMNEditorUtils.deleteBPMNDefinitions(ASAF.getDBConnection(), (String) definition.get("def_id"));
						refreshRepositoryTable();
					}
				} else if ("connectRepo".equals(type)) {
					if (connected) {
						int o = JOptionPane.showConfirmDialog(null, ResourceMap.getString("confirmDisconnectRepo.text"),
								ResourceMap.getString("confirmDisconnect.Dialog.title"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
						if (o == JOptionPane.OK_OPTION) {
							connected = !connected;
							repositoryTable.removeAllRows();
							ASAF.closeDBConnection();
							urlPanel.setText(ResourceMap.getString("repoNotConnected.text"));
						}
					} else {
						BPMNEditorDialog.createDialog().show(false, "connect.Button.text", (Object) null, BPMNEditorPanelFactory.CONNECT_TO_REPO);
					}
					connectButton.setIcon(ResourceMap.getImageIcon((connected ? "dis" : "") + "connectRepo.Action.icon"));
					connectButton.setText(ResourceMap.getString((connected ? "dis" : "") + "connectRepo.Action.text"));
				} else if ("refresh".equals(type)) {
					if (ASAF.getDBConnection() != null) {
						refreshRepositoryTable();
					} else {
						JOptionPane.showMessageDialog(null, ResourceMap.getString("connectRepoFirst.text"), ResourceMap.getString("repoNotConnected.text"),
								JOptionPane.WARNING_MESSAGE);
					}
				} else {
				}
			}
		});
		return button;
	}

	private void refreshRepositoryTable() {
		repositoryTable.fillTableContent(BPMNEditorUtils.getBPMNDefinitions(ASAF.getDBConnection()));
	}

	private ListSelectionListener tableListener = new ListSelectionListener() {

		public void valueChanged(ListSelectionEvent e) {
			@SuppressWarnings("unchecked")
			Map<String, Object> definition = (Map<String, Object>) repositoryTable.getSelectedObject();
			if (definition != null) {
				deleteButton.setEnabled(true);
			} else {
				deleteButton.setEnabled(false);
			}
		}
	};

}
