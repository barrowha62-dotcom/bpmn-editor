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

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.elements.core.common.Resource;

/**
 * ResourcePanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ResourcePanel extends XMLPanel {

	private static final long serialVersionUID = 3446964668538305568L;

	protected XMLTextPanel namePanel;

	public ResourcePanel(PanelContainer pc, Resource owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		namePanel = new XMLTextPanel(pc, owner.get("name"));
		namePanel.addValidation(this);

		JPanel northPanel = new JPanel();
		northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.X_AXIS));
		northPanel.add(new XMLTextPanel(pc, owner.get("id"), false));
		northPanel.add(namePanel);

		JPanel generalPanel = new JPanel();
		generalPanel.setLayout(new BorderLayout());
		generalPanel.add(northPanel, BorderLayout.NORTH);

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("id");
		columnsToShow.add("name");
		columnsToShow.add("type");
		columnsToShow.add("isRequired");
		generalPanel.add(new TablePanel(getPanelContainer(), owner.getResourceParameters(), new BPMNTableGenerator(), "", "resourceParameters", columnsToShow,
				owner.getResourceParameterList(), 400, 150, true, false), BorderLayout.CENTER);

		JPanel extPanel = new JPanel();
		extPanel.setLayout(new BorderLayout());

		columnsToShow = new ArrayList<String>();
		columnsToShow.add("id");
		columnsToShow.add("name");
		columnsToShow.add("type");
		extPanel.add(new TablePanel(panelContainer, owner.getExtensionElements(), new BPMNTableGenerator(), "extensionElement", null, columnsToShow,
				owner.getExtensionElements().getCustomChildElements(), 300, 100, true, false), BorderLayout.CENTER);

		JTabbedPane contentPanel = new JTabbedPane();
		add(contentPanel, BorderLayout.CENTER);
		contentPanel.add(ResourceMap.getString("general.Tab.title"), generalPanel);
		contentPanel.add(ResourceMap.getString("extensionElements.Tab.title"), extPanel);

		validateInput();
	}

	public void validateInput() {
		if (namePanel.getText().isEmpty()) {
			getPanelContainer().setErrorMessage(ResourceMap.getString("nameCanNotBeEmpty.text"));
			getPanelContainer().getParentDialog().setHasValidationError(true);
			return;
		}
		getPanelContainer().clearMessage();
		getPanelContainer().getParentDialog().setHasValidationError(false);
	}

	public void saveObjects() {
		namePanel.saveObjects();
		super.saveObjects();
	}

}
