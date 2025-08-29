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

import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.artifacts.CategoryValue;

/**
 * FlowElementsPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class FlowElementsPanel extends XMLPanel {

	private static final long serialVersionUID = 1L;

	protected TablePanel flowElementsPanel;

	public FlowElementsPanel(PanelContainer pc, CategoryValue owner) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		this.add(Box.createVerticalStrut(5));
		JPanel buttonPanel = new JPanel();
		buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
		buttonPanel.add(Box.createHorizontalStrut(10));
		buttonPanel.add(createToolbarButton(selectAction));
		buttonPanel.add(createToolbarButton(deselectAction));
		buttonPanel.add(Box.createHorizontalGlue());
		this.add(buttonPanel);

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("");
		columnsToShow.add("id");
		columnsToShow.add("type");
		columnsToShow.add("name");
		flowElementsPanel = new TablePanel(getPanelContainer(), owner, new BPMNTableGenerator(), "", null, columnsToShow, BPMNModelUtils.getAllFlowElements(owner), 350, 300, false,
				true);
		this.add(flowElementsPanel);

	}

	public void saveObjects() {
		Panel targetPanel = getParentPanel();
		((TablePanel) targetPanel).fillTableContent(flowElementsPanel.getCheckedElements());
	}

	public JButton createToolbarButton(Action a) {
		String actionName = (String) a.getValue(Action.NAME);

		JButton b = new JButton(ResourceMap.getString(actionName + ".Action.shortDescription"));

		b.setName(actionName);
		b.addActionListener(a);
		b.setToolTipText(ResourceMap.getString(actionName + ".Action.shortDescription"));

		return b;
	}

	protected Action selectAction = new AbstractAction("selectAll") {
		private static final long serialVersionUID = 1L;

		public void actionPerformed(ActionEvent ae) {
			flowElementsPanel.selectAllElements(true);
		}
	};

	protected Action deselectAction = new AbstractAction("deselectAll") {
		private static final long serialVersionUID = 1L;

		public void actionPerformed(ActionEvent ae) {
			flowElementsPanel.selectAllElements(false);
		}
	};
}
