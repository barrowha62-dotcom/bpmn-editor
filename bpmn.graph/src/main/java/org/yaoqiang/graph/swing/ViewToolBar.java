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

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JToolBar;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.StaticActionMap;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.view.Graph;

public class ViewToolBar extends JToolBar {

	private static final long serialVersionUID = 164800671924450803L;

	private JButton editModeBtn;

	private JButton selectModeBtn;

	private JButton navModeBtn;

	private JButton rulersBtn;

	private JButton gridBtn;

	private JButton validateBtn;

	private JButton pageSetupBtn;

	public ViewToolBar() {
		setOrientation(JToolBar.VERTICAL);
		setFloatable(false);
		initToolBar();
	}

	private void initToolBar() {
		rulersBtn = addNoFacusAction(StaticActionMap.getAction("rulers"));
		gridBtn = addNoFacusAction(StaticActionMap.getAction("grid"));
		validateBtn = addNoFacusAction(StaticActionMap.getAction("validate"));

		if (Constants.SETTINGS.getProperty("showRulers", "1").equals("1")) {
			rulersBtn.setSelected(true);
			rulersBtn.putClientProperty("Nimbus.State", "MouseOver");
		} else {
			rulersBtn.setSelected(false);
			rulersBtn.putClientProperty("Nimbus.State", null);
		}
		if (Constants.SETTINGS.getProperty("showGrid", "1").equals("1")) {
			gridBtn.setSelected(true);
			gridBtn.putClientProperty("Nimbus.State", "MouseOver");
		} else {
			gridBtn.setSelected(false);
			gridBtn.putClientProperty("Nimbus.State", null);
		}
		if (Constants.SETTINGS.getProperty("showWarning", "0").equals("1")) {
			validateBtn.setSelected(true);
			validateBtn.putClientProperty("Nimbus.State", "MouseOver");
		} else {
			validateBtn.setSelected(false);
			validateBtn.putClientProperty("Nimbus.State", null);
		}
		addSeparator();

		AbstractAction editModeAction = new AbstractAction(ResourceMap.getString("editMode.Action.text"), ResourceMap.getImageIcon("editMode.Action.icon")) {
			private static final long serialVersionUID = -4389132331229976489L;

			public void actionPerformed(ActionEvent e) {
				if (editModeBtn.isSelected()) {
					return;
				}
				selectModeBtn.setSelected(false);
				selectModeBtn.putClientProperty("Nimbus.State", null);
				navModeBtn.setSelected(false);
				navModeBtn.putClientProperty("Nimbus.State", null);

				editModeBtn.setSelected(true);
				editModeBtn.putClientProperty("Nimbus.State", "MouseOver");
				getGraphComponent().getGraph().setMode(Graph.MODE_EDIT);
				getGraphComponent().setNavigationMode(false);
				// TODO: ASAF
				// App.getInstance(BPMNEditor.class).getStatusBar().setMode(graph.getMode());
				// App.getInstance(BPMNEditor.class).stopSimulation();
				// App.getInstance(BPMNEditor.class).getActions().refreshActionState("simulation");
			}
		};
		editModeAction.putValue(Action.SHORT_DESCRIPTION, editModeAction.getValue(Action.NAME));
		editModeBtn = addNoFacusAction(editModeAction);

		AbstractAction selectModeAction = new AbstractAction(ResourceMap.getString("selectMode.Action.text"),
				ResourceMap.getImageIcon("selectMode.Action.icon")) {
			private static final long serialVersionUID = -4389132331229976489L;

			public void actionPerformed(ActionEvent e) {
				if (selectModeBtn.isSelected()) {
					return;
				}
				editModeBtn.setSelected(false);
				editModeBtn.putClientProperty("Nimbus.State", null);
				navModeBtn.setSelected(false);
				navModeBtn.putClientProperty("Nimbus.State", null);

				selectModeBtn.setSelected(true);
				selectModeBtn.putClientProperty("Nimbus.State", "MouseOver");
				getGraphComponent().getGraph().setMode(Graph.MODE_SELECT);
				getGraphComponent().setNavigationMode(false);
				// TODO: ASAF
				// App.getInstance(BPMNEditor.class).getStatusBar().setMode(graph.getMode());
				// App.getInstance(BPMNEditor.class).stopSimulation();
				// App.getInstance(BPMNEditor.class).getActions().refreshActionState("simulation");
			}
		};
		selectModeAction.putValue(Action.SHORT_DESCRIPTION, selectModeAction.getValue(Action.NAME));
		selectModeBtn = addNoFacusAction(selectModeAction);

		AbstractAction navModeAction = new AbstractAction(ResourceMap.getString("navMode.Action.text"), ResourceMap.getImageIcon("navMode.Action.icon")) {
			private static final long serialVersionUID = -4389132331229976489L;

			public void actionPerformed(ActionEvent e) {
				if (navModeBtn.isSelected()) {
					return;
				}
				editModeBtn.setSelected(false);
				editModeBtn.putClientProperty("Nimbus.State", null);
				selectModeBtn.setSelected(false);
				selectModeBtn.putClientProperty("Nimbus.State", null);

				navModeBtn.setSelected(true);
				navModeBtn.putClientProperty("Nimbus.State", "MouseOver");
				getGraphComponent().getGraph().setMode(Graph.MODE_NAVIGATION);
				getGraphComponent().setNavigationMode(true);
				// TODO: ASAF
				// App.getInstance(BPMNEditor.class).getStatusBar().setMode(graph.getMode());
				// App.getInstance(BPMNEditor.class).getSimulationPane().resetPropertiesTable();
				// App.getInstance(BPMNEditor.class).getActions().refreshActionState("simulation");
			}
		};
		navModeAction.putValue(Action.SHORT_DESCRIPTION, navModeAction.getValue(Action.NAME));
		navModeBtn = addNoFacusAction(navModeAction);

		addSeparator();

		addNoFacusAction(StaticActionMap.getAction("zoomIn"));
		addNoFacusAction(StaticActionMap.getAction("zoomActual"));
		addNoFacusAction(StaticActionMap.getAction("zoomOut"));
		addNoFacusAction(StaticActionMap.getAction("fitPage"));
		addNoFacusAction(StaticActionMap.getAction("fitWidth"));
		addNoFacusAction(StaticActionMap.getAction("fitHeight"));

		addSeparator();

		pageSetupBtn = addNoFacusAction(StaticActionMap.getAction("pageSetup"));
		addNoFacusAction(StaticActionMap.getAction("printDiagram"));

	}

	public JButton getRulersBtn() {
		return rulersBtn;
	}

	public JButton getGridBtn() {
		return gridBtn;
	}

	public JButton getValidateBtn() {
		return validateBtn;
	}

	public JButton getEditModeBtn() {
		return editModeBtn;
	}

	public JButton getSelectModeBtn() {
		return selectModeBtn;
	}

	public JButton getNavModeBtn() {
		return navModeBtn;
	}

	public JButton getPageSetupBtn() {
		return pageSetupBtn;
	}

	private JButton addNoFacusAction(AbstractAction action) {
		JButton btn = add(action);
		btn.setFocusable(false);
		return btn;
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
