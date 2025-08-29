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

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLCheckboxPanel;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;

import com.mxgraph.model.mxCell;

/**
 * ProcessPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ProcessPanel extends XMLPanel {

	private static final long serialVersionUID = 6268656792855268655L;
	protected XMLTextPanel idPanel;
	protected XMLPanel namePanel;
	protected XMLComboPanel processTypePanel;
	protected XMLCheckboxPanel isExecutablePanel;
	protected XMLCheckboxPanel isClosedPanel;

	public ProcessPanel(PanelContainer pc, BPMNProcess owner) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		namePanel = new XMLTextPanel(pc, owner.get("name"));
		idPanel = new XMLTextPanel(pc, owner.get("id"));
		List<String> choices = new ArrayList<String>();
		choices.add(BPMNProcess.Type.NONE);
		choices.add(BPMNProcess.Type.PRIVATE);
		choices.add(BPMNProcess.Type.PUBLIC);
		processTypePanel = new XMLComboPanel(pc, owner.get("processType"), null, choices, false, false, true);
		isExecutablePanel = new XMLCheckboxPanel(pc, owner.get("isExecutable"), false);
		isClosedPanel = new XMLCheckboxPanel(pc, owner.get("isClosed"), false);

		JPanel exeClosePanel = new JPanel();
		exeClosePanel.setLayout(new BoxLayout(exeClosePanel, BoxLayout.X_AXIS));
		exeClosePanel.add(isExecutablePanel);
		exeClosePanel.add(Box.createHorizontalGlue());
		exeClosePanel.add(isClosedPanel);

		this.add(idPanel);
		this.add(namePanel);
		this.add(processTypePanel);
		this.add(exeClosePanel);
	}

	public void saveObjects() {
		BPMNGraph graph = (BPMNGraph) getGraphComponent().getGraph();
		Definitions definitions = graph.getBpmnModel();

		String oldId = ((BaseElement) owner).getId();
		String newId = idPanel.getText();

		boolean idvalid = newId.length() == 0 ? false : newId.indexOf(" ") == -1;
		if (idvalid) {
			try {
				Integer.parseInt(newId.substring(0, 1));
				idvalid = false;
			} catch (NumberFormatException e) {
				idvalid = true && idvalid;
			}
		}
		if (idvalid) {
			if (!oldId.equals(newId) && graph.getModel().getCell(newId) == null && definitions.getProcess(newId) == null) {
				Participant participant = BPMNModelUtils.getParticipantByProcessId(oldId, definitions);
				if (participant != null) {
					participant.setProcessRef(newId);
				}
				mxCell cell = (mxCell) graph.getModel().getCell(oldId);
				if (cell != null) {
					graph.getModel().getCells().remove(oldId);
					cell.setId(newId);
					graph.getModel().getCells().put(newId, cell);
					FileTab fileTab = ASAF.getSelectedFileTab();
					if (fileTab instanceof BPMNFileTab) {
						((BPMNFileTab) fileTab).changeDiagramId(oldId, newId);
					}
				}
				idPanel.saveObjects();
			} else if (!oldId.equals(newId) && graph.getModel().getCell(newId) != null) {
				JOptionPane.showMessageDialog(null, ResourceMap.getString("warningElementWithTheSameIdAlreadyExists.text"),
						ResourceMap.getString("warningConflict.Dialog.title"), JOptionPane.WARNING_MESSAGE);
			}
		} else {
			JOptionPane.showMessageDialog(null, "Invalid id value", ResourceMap.getString("warning.Dialog.title"), JOptionPane.WARNING_MESSAGE);
		}

		namePanel.saveObjects();
		processTypePanel.saveObjects();
		isExecutablePanel.saveObjects();
		isClosedPanel.saveObjects();
	}

}
