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

import java.awt.Insets;
import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorDialog;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceAssignmentExpression;

/**
 * ResourceAssignmentPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ResourceAssignmentPanel extends XMLPanel {

	private static final long serialVersionUID = 1L;

	protected ExpressionPanel expressionPanel;

	public ResourceAssignmentPanel(final PanelContainer pc, ResourceAssignmentExpression owner) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
		this.setBorder(BorderFactory.createTitledBorder(ResourceMap.getString("resourceAssignmentExpression.title")));
		expressionPanel = new ExpressionPanel(getPanelContainer(), owner.getExpressionElement(), null, 260, 100);

		JPanel buttonPanel = new JPanel();
		buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));

		JButton editButton = new JButton(ResourceMap.getImageIcon("addPerformer.Action.icon"));
		editButton.setMargin(new Insets(2, 2, 2, 2));
		editButton.addActionListener(new AbstractAction("insert") {
			private static final long serialVersionUID = -7280888682524007956L;

			public void actionPerformed(ActionEvent e) {
				BPMNEditorDialog.createDialog().show(ResourceAssignmentPanel.this, ASAF.getDBConnection(), "selectPerformer");
			}

		});
		buttonPanel.add(editButton);
		buttonPanel.add(Box.createVerticalGlue());
		this.add(expressionPanel);
		this.add(buttonPanel);
	}

	public void insertPerformer(String performer) {
		expressionPanel.getMtp().appendText(performer);
	}

	public void saveObjects() {
		expressionPanel.saveObjects();
	}

}
