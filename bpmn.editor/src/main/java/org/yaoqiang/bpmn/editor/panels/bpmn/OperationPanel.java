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

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.service.Operation;

/**
 * OperationPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class OperationPanel extends XMLPanel {

	private static final long serialVersionUID = 1L;

	protected XMLPanel namePanel;
	protected XMLPanel implPanel;
	protected XMLComboPanel inMsgPanel;
	protected XMLComboPanel outMsgPanel;

	public OperationPanel(PanelContainer pc, Operation owner) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		namePanel = new XMLTextPanel(pc, owner.get("name"), 110);
		implPanel = new XMLTextPanel(pc, owner.get("implementationRef"), 150);
		inMsgPanel = new XMLComboPanel(pc, owner.get("inMessageRef"), null, BPMNModelUtils.getDefinitions(owner).getMessages(), 150, false, false, true);
		outMsgPanel = new XMLComboPanel(pc, owner.get("outMessageRef"), null, BPMNModelUtils.getDefinitions(owner).getMessages(), 150, true, false, true);

		this.add(new XMLTextPanel(pc, owner.get("id"), 110, false));
		this.add(namePanel);
		this.add(implPanel);
		this.add(inMsgPanel);
		this.add(outMsgPanel);
		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("error");
		this.add(new TablePanel(getPanelContainer(), owner.getErrorRefs(), new BPMNTableGenerator(), "", "errorRefs", columnsToShow, owner.getErrorRefList(), 300, 120, true,
				false));
	}

	public void saveObjects() {
		if (inMsgPanel.getSelectedItem() == null) {
			JOptionPane.showMessageDialog(null, "Operation MUST have one input Message!", ResourceMap.getString("warning.Dialog.title"), JOptionPane.WARNING_MESSAGE);
			return;
		}
		namePanel.saveObjects();
		implPanel.saveObjects();
		inMsgPanel.saveObjects();
		outMsgPanel.saveObjects();
		super.saveObjects();
	}

}
