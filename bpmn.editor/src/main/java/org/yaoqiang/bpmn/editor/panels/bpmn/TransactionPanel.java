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

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.elements.process.activities.Transaction;

/**
 * TransactionPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class TransactionPanel extends XMLPanel {

	private static final long serialVersionUID = -2102537804224194552L;

	protected XMLComboPanel methodPanel;

	protected XMLTextPanel uriPanel;

	public TransactionPanel(PanelContainer pc, Transaction owner) {
		super(pc, owner);
		this.setLayout(new BorderLayout());

		final Component emptyPanel = Box.createVerticalStrut(38);
		List<String> choices = new ArrayList<String>();
		choices.add("Compensate");
		choices.add("Image");
		choices.add("Store");
		choices.add("URI");
		methodPanel = new XMLComboPanel(pc, owner.getMethodAttribute(), "tranMethod", choices, 150, false, false, true);
		methodPanel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				Object sel = methodPanel.getSelectedItem();
				if (sel.equals("URI")) {
					emptyPanel.setVisible(false);
					uriPanel.setVisible(true);
				} else {
					uriPanel.setVisible(false);
					emptyPanel.setVisible(true);
				}
			}
		});

		uriPanel = new XMLTextPanel(pc, owner.getMethodAttribute(), "uri", "");
		if (methodPanel.getSelectedItem().equals("URI")) {
			emptyPanel.setVisible(false);
			uriPanel.setVisible(true);
			uriPanel.setText(owner.getMethod());
		} else {
			uriPanel.setVisible(false);
			emptyPanel.setVisible(true);
		}

		this.add(methodPanel, BorderLayout.NORTH);
		this.add(uriPanel, BorderLayout.CENTER);
		this.add(emptyPanel, BorderLayout.SOUTH);
	}

	public void saveObjects() {
		String method = "##Compensate";
		Object sel = methodPanel.getSelectedItem();
		if (sel.equals("URI")) {
			method = uriPanel.getText();
		} else if (sel.equals("Image")) {
			method = "##Image";
		} else if (sel.equals("Store")) {
			method = "##Store";
		}
		((Transaction) owner).setMethod(method);
	}

}
