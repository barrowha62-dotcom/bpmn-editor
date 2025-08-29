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
import java.awt.event.ActionListener;

import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLCheckboxPanel;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.process.data.DataStore;

/**
 * DataStorePanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DataStorePanel extends XMLPanel {

	private static final long serialVersionUID = 1L;

	protected XMLComboPanel itemSubjectRefPanel;
	protected XMLPanel namePanel;
	protected XMLCheckboxPanel isUnlimitedPanel;
	protected XMLPanel capacityPanel;

	public DataStorePanel(PanelContainer pc, DataStore owner) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		itemSubjectRefPanel = new XMLComboPanel(pc, owner.get("itemSubjectRef"), null, BPMNModelUtils.getAllItemDefinitions(owner), true, false, true);
		namePanel = new XMLTextPanel(pc, owner.get("name"), true);
		isUnlimitedPanel = new XMLCheckboxPanel(pc, owner.get("isUnlimited"), false);
		isUnlimitedPanel.getCheckBox().addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				if (isUnlimitedPanel.isSelected()) {
					capacityPanel.setEnabled(false);
				} else {
					capacityPanel.setEnabled(true);
				}
			}
		});
		JPanel idItemPanel = new JPanel();
		idItemPanel.setLayout(new BoxLayout(idItemPanel, BoxLayout.X_AXIS));
		idItemPanel.add(new XMLTextPanel(pc, owner.get("id"), 120, 26, false));
		idItemPanel.add(itemSubjectRefPanel);
		this.add(idItemPanel);

		capacityPanel = new XMLTextPanel(pc, owner.get("capacity"), 60, 26, true);
		JPanel nameCapacityPanel = new JPanel();
		nameCapacityPanel.setLayout(new BoxLayout(nameCapacityPanel, BoxLayout.X_AXIS));
		nameCapacityPanel.add(namePanel);
		nameCapacityPanel.add(isUnlimitedPanel);
		nameCapacityPanel.add(capacityPanel);
		this.add(nameCapacityPanel);
		if (isUnlimitedPanel.isSelected()) {
			capacityPanel.setEnabled(false);
		}
	}

	public void saveObjects() {
		namePanel.saveObjects();
		isUnlimitedPanel.saveObjects();
		if (!isUnlimitedPanel.isSelected()) {
			capacityPanel.saveObjects();
		}
		itemSubjectRefPanel.saveObjects();
		super.saveObjects();
	}

}
