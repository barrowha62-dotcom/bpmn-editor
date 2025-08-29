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

import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.elements.core.service.Interface;

/**
 * InterfacePanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class InterfacePanel extends XMLPanel {

	private static final long serialVersionUID = 794947078601705920L;

	protected XMLTextPanel namePanel;

	protected XMLPanel implPanel;

	public InterfacePanel(PanelContainer pc, Interface owner) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		namePanel = new XMLTextPanel(pc, owner.get("name"), 50);
		implPanel = new XMLTextPanel(pc, owner.get("implementationRef"), 150);
		JPanel idNamePanel = new JPanel();
		idNamePanel.setLayout(new BoxLayout(idNamePanel, BoxLayout.X_AXIS));
		idNamePanel.add(new XMLTextPanel(pc, owner.get("id"), 30, false));
		idNamePanel.add(namePanel);
		idNamePanel.add(implPanel);
		this.add(idNamePanel);

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("id");
		columnsToShow.add("name");
		columnsToShow.add("inMessageRef");
		columnsToShow.add("outMessageRef");
		this.add(new TablePanel(getPanelContainer(), owner.getOperations(), new BPMNTableGenerator(), "", "operations", columnsToShow, owner.getOperationList(),
				500, 120, true, false));
	}

	public void saveObjects() {
		if (namePanel.getText().trim().length() == 0) {
			JOptionPane.showMessageDialog(null, "Interface Name is required!", ResourceMap.getString("warning.Dialog.title"), JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (((Interface) owner).getOperationList().size() == 0) {
			JOptionPane.showMessageDialog(null, "Interface MUST have at least one Operation!", ResourceMap.getString("warning.Dialog.title"),
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		namePanel.saveObjects();
		implPanel.saveObjects();
		super.saveObjects();
	}

}
