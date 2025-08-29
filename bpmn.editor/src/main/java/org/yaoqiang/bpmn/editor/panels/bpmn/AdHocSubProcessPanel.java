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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLCheckboxPanel;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLMultiLineTextPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.model.bpmn.elements.process.activities.AdHocSubProcess;

/**
 * AdHocSubProcessPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class AdHocSubProcessPanel extends XMLPanel {

	private static final long serialVersionUID = -2380380376052505809L;

	protected XMLComboPanel orderingPanel;

	protected XMLCheckboxPanel cancelRemainingPanel;

	protected XMLPanel expr;

	public AdHocSubProcessPanel(PanelContainer pc, AdHocSubProcess owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		List<String> choices = new ArrayList<String>();
		choices.add("Parallel");
		choices.add("Sequential");
		orderingPanel = new XMLComboPanel(pc, owner.getOrderingAttribute(), "ordering", choices, false, false, true);
		orderingPanel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				Object sel = orderingPanel.getSelectedItem();
				if (sel.equals("Sequential")) {
					cancelRemainingPanel.setSelected(false);
					cancelRemainingPanel.setEnabled(false);
				} else {
					cancelRemainingPanel.setEnabled(true);
					cancelRemainingPanel.setSelected(true);
				}
			}
		});
		cancelRemainingPanel = new XMLCheckboxPanel(pc, owner.get("cancelRemainingInstances"), true);
		if (orderingPanel.getSelectedItem().equals("Sequential")) {
			cancelRemainingPanel.setSelected(false);
			cancelRemainingPanel.setEnabled(false);
		}
		JPanel orderCancelPanel = new JPanel();
		orderCancelPanel.setLayout(new BoxLayout(orderCancelPanel, BoxLayout.X_AXIS));
		orderCancelPanel.add(orderingPanel);
		orderCancelPanel.add(Box.createHorizontalGlue());
		orderCancelPanel.add(cancelRemainingPanel);
		expr = new XMLMultiLineTextPanel(pc, owner.getCompletionCondition(), "completionCondition", 350, 90);
		add(orderCancelPanel, BorderLayout.NORTH);
		add(expr, BorderLayout.CENTER);
	}

	public void saveObjects() {
		orderingPanel.saveObjects();
		cancelRemainingPanel.saveObjects();
		expr.saveObjects();
	}

}
