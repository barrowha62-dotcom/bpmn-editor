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

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLMultiLineTextPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.elements.process.GlobalTask;
import org.yaoqiang.model.bpmn.elements.process.activities.GlobalScriptTask;

/**
 * GlobalTaskPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class GlobalTaskPanel extends XMLPanel {

	private static final long serialVersionUID = -209563641044102281L;

	protected String type;

	protected XMLPanel namePanel;

	protected XMLComboPanel comboPanel;

	protected XMLPanel mtp;

	protected XMLTextPanel uriPanel;

	public GlobalTaskPanel(PanelContainer pc, GlobalTask owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		JPanel topPanel = new JPanel();
		topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

		type = owner.toName();
		namePanel = new XMLTextPanel(pc, owner.get("name"));

		topPanel.add(new XMLTextPanel(pc, owner.get("id"), false));
		topPanel.add(namePanel);

		if (type.equals("globalScriptTask")) {
			List<String> choices = new ArrayList<String>();
			choices.add("text/javascript");
			choices.add("text/x-groovy");
			comboPanel = new XMLComboPanel(pc, owner.get("scriptLanguage"), choices, 120, false, true, true);
			mtp = new XMLMultiLineTextPanel(pc, ((GlobalScriptTask) owner).getScriptElement(), "script", 350, 150);
			topPanel.add(comboPanel);
			add(mtp, BorderLayout.CENTER);
		} else if (type.equals("globalUserTask") || type.equals("globalBusinessRuleTask")) {
			final Component emptyPanel = Box.createVerticalStrut(38);
			List<String> choices = new ArrayList<String>();
			choices.add("unspecified");
			choices.add("WebService");
			choices.add("URI");
			comboPanel = new XMLComboPanel(pc, owner.get("implementation"), "implementation", choices, false, false, true);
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

			topPanel.add(comboPanel);
			topPanel.add(uriPanel);
			topPanel.add(emptyPanel);
		}
		add(topPanel, BorderLayout.NORTH);

		DataInOutPanel dataIOPanel = new DataInOutPanel(panelContainer, owner);
		dataIOPanel.setBorder(BorderFactory.createTitledBorder(ResourceMap.getString("dataInputOutputs.Dialog.title")));
		add(dataIOPanel, BorderLayout.SOUTH);
	}

	public void saveObjects() {
		namePanel.saveObjects();
		if (type.equals("globalScriptTask")) {
			comboPanel.saveObjects();
			mtp.saveObjects();
		} else if (type.equals("globalUserTask") || type.equals("globalBusinessRuleTask")) {
			String impl = "##unspecified";
			Object sel = comboPanel.getSelectedItem();
			if (sel.equals("URI")) {
				impl = uriPanel.getText();
			} else if (sel.equals("WebService")) {
				impl = "##WebService";
			}
			((GlobalTask) owner).get("implementation").setValue(impl);
		}
		super.saveObjects();
	}

}
