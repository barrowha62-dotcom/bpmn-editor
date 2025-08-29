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
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLMultiLineTextPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.process.activities.ScriptTask;
import org.yaoqiang.model.bpmn.elements.process.activities.Task;

/**
 * TaskPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class TaskPanel extends XMLPanel {

	private static final long serialVersionUID = 3087558751972189978L;

	protected String type;

	protected XMLComboPanel comboPanel;

	protected XMLComboPanel operationPanel;

	protected XMLComboPanel messagePanel;

	protected XMLPanel mtp;

	protected XMLTextPanel uriPanel;

	public TaskPanel(PanelContainer pc, Task owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		JPanel generalPanel = new JPanel();
		generalPanel.setLayout(new BorderLayout());

		type = owner.toName();
		if (type.equals("scriptTask")) {
			List<String> choices = new ArrayList<String>();
			choices.add("text/javascript");
			choices.add("text/x-groovy");
			choices.add("http://www.java.com/java");
			choices.add("http://www.mvel.org/2.0");
			comboPanel = new XMLComboPanel(pc, owner.get("scriptFormat"), choices, false, true, true);
			mtp = new XMLMultiLineTextPanel(pc, ((ScriptTask) owner).getScriptElement(), "script", 350, 150);
			generalPanel.add(comboPanel, BorderLayout.NORTH);
			generalPanel.add(mtp, BorderLayout.CENTER);
			generalPanel.add(Box.createVerticalGlue(), BorderLayout.SOUTH);
		} else {
			final Component emptyPanel = Box.createVerticalStrut(38);
			List<String> choices = new ArrayList<String>();
			choices.add("unspecified");
			choices.add("WebService");
			choices.add("URI");
			comboPanel = new XMLComboPanel(pc, owner.get("implementation"), "implementation", choices, 120, false, false, true);
			comboPanel.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent ae) {
					Object sel = comboPanel.getSelectedItem();
					if (sel.equals("URI")) {
						emptyPanel.setVisible(false);
						uriPanel.setVisible(true);
					} else {
						uriPanel.setVisible(false);
						emptyPanel.setVisible(true);
					}
				}
			});

			uriPanel = new XMLTextPanel(pc, owner.get("implementation"), "uri", "");
			if (comboPanel.getSelectedItem().equals("URI")) {
				emptyPanel.setVisible(false);
				uriPanel.setVisible(true);
				uriPanel.setText(owner.get("implementation").toValue());
			} else {
				uriPanel.setVisible(false);
				emptyPanel.setVisible(true);
			}

			JPanel implPanel = new JPanel();
			implPanel.setLayout(new BoxLayout(implPanel, BoxLayout.Y_AXIS));
			implPanel.add(comboPanel);
			implPanel.add(uriPanel);
			implPanel.add(emptyPanel);
			generalPanel.add(implPanel, BorderLayout.NORTH);

			if (type.equals("serviceTask") || type.equals("sendTask") || type.equals("receiveTask")) {
				if (!type.equals("serviceTask")) {
					messagePanel = new XMLComboPanel(pc, owner.get("messageRef"), "messageRef", BPMNModelUtils.getDefinitions(owner).getMessages(), true, false,
							true);
					generalPanel.add(messagePanel, BorderLayout.CENTER);
				}
				operationPanel = new XMLComboPanel(pc, owner.get("operationRef"), "operationRef", BPMNModelUtils.getDefinitions(owner).getOperations(), true,
						false, true);
				generalPanel.add(operationPanel, BorderLayout.SOUTH);
			}
		}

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
		if (type.equals("scriptTask")) {
			comboPanel.saveObjects();
			mtp.saveObjects();
		} else {
			String impl = "##unspecified";
			Object sel = comboPanel.getSelectedItem();
			if (sel.equals("URI")) {
				impl = uriPanel.getText();
			} else if (sel.equals("WebService")) {
				impl = "##WebService";
			}
			((Task) owner).get("implementation").setValue(impl);
			if (type.equals("serviceTask") || type.equals("sendTask") || type.equals("receiveTask")) {
				if (!type.equals("serviceTask")) {
					messagePanel.saveObjects();
				}
				operationPanel.saveObjects();
			}
		}
	}

}
