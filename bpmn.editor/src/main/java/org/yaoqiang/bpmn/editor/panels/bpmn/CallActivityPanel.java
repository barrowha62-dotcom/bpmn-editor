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
package org.yaoqiang.bpmn.editor.panels.bpmn;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BoxLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.graph.model.GraphModel;
import org.yaoqiang.graph.util.Resources;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElements;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;

/**
 * CallActivityPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class CallActivityPanel extends XMLPanel {

	private static final long serialVersionUID = 8989845568318370263L;

	protected GraphModel model = null;

	protected XMLTextPanel idPanel;

	protected XMLComboPanel calledElementPanel;

	protected String calledElement;

	public CallActivityPanel(PanelContainer pc, CallActivity owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		JPanel northPanel = new JPanel();
		northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

		idPanel = new XMLTextPanel(pc, owner.get("id"), false);
		northPanel.add(idPanel);

		model = getGraphComponent().getGraph().getModel();

		Definitions defs = BPMNModelUtils.getDefinitions(owner);
		calledElement = owner.getCalledElement();
		List<Object> choices = new ArrayList<Object>();
		Object cell = model.getCell(owner.getId());
		if (model.isCallProcess(cell)) {
			Map<String, String> processeMap = defs.getCallableProcesses();
			if (!processeMap.keySet().contains(calledElement) && !"callProcess".equals(calledElement)) {
				processeMap.put(calledElement, calledElement);
			}
			choices = new ArrayList<Object>(processeMap.entrySet());
		} else {
			Map<String, String> globalTaskMap = defs.getGlobalTaskMap(getGlobalTaskType(cell));
			if (!globalTaskMap.keySet().contains(calledElement)) {
				globalTaskMap.put(calledElement, calledElement);
			}
			choices = new ArrayList<Object>(globalTaskMap.entrySet());
		}

		calledElementPanel = new XMLComboPanel(pc, owner.get("calledElement"), "calledElement", choices, false, false, true);
		northPanel.add(calledElementPanel);

		JPanel generalPanel = new JPanel();
		generalPanel.setLayout(new BorderLayout());
		generalPanel.add(northPanel, BorderLayout.NORTH);

		JPanel extPanel = new JPanel();
		extPanel.setLayout(new BorderLayout());

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("id");
		columnsToShow.add("name");
		columnsToShow.add("type");
		extPanel.add(new TablePanel(panelContainer, owner.getExtensionElements(), new BPMNTableGenerator(), "extensionElement", null, columnsToShow,
				owner.getExtensionElements().getCustomChildElements(), 300, 100, true, false), BorderLayout.CENTER);

		JTabbedPane contentPanel = new JTabbedPane();
		add(contentPanel, BorderLayout.CENTER);
		contentPanel.add(ResourceMap.getString("general.Tab.title"), generalPanel);
		contentPanel.add(ResourceMap.getString("extensionElements.Tab.title"), extPanel);

	}

	public void saveObjects() {
		String newCalledElement = calledElementPanel.getSelectedItem().toString();
		if (newCalledElement.length() > 0) {
			if (newCalledElement.equals(idPanel.getText())) {
				JOptionPane.showMessageDialog(null, Resources.getString("WarningCallActivityCannotCallItself.text"),
						ResourceMap.getString("warning.Dialog.title"), JOptionPane.WARNING_MESSAGE);
				return;
			}
			if (!newCalledElement.equals(calledElement)) {
				calledElementPanel.saveObjects();
			}
		}
	}

	public String getGlobalTaskType(Object cell) {
		XMLElement globalTask = BPMNModelUtils.getDefinitions(getOwner()).getRootElement(calledElement);
		if (globalTask != null) {
			return globalTask.toName();
		}
		return RootElements.TYPE_GLOBAL_TASK;
	}

}
