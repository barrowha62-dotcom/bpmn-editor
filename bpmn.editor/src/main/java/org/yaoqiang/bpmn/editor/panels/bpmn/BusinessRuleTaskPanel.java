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
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorDialog;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorPanelFactory;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.process.activities.BusinessRuleTask;

/**
 * BusinessRuleTaskPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BusinessRuleTaskPanel extends XMLPanel {

	private static final long serialVersionUID = -668005088918048501L;

	protected XMLTextPanel idPanel;

	protected XMLComboPanel businessRuleURIPanel;

	protected String businessRuleURI;

	public BusinessRuleTaskPanel(PanelContainer pc, BusinessRuleTask owner) {
		super(pc, owner);
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		add(new XMLTextPanel(pc, owner.get("id"), false));

		final Definitions defs = BPMNModelUtils.getDefinitions(owner);
		businessRuleURI = owner.getImplementation();
		List<Object> choices = new ArrayList<Object>();
		Map<String, String> decisions = defs.getDecisions();
		if (!businessRuleURI.isEmpty() && !decisions.keySet().contains(businessRuleURI)) {
			decisions.put(businessRuleURI, businessRuleURI);
		}
		choices = new ArrayList<Object>(decisions.entrySet());

		businessRuleURIPanel = new XMLComboPanel(pc, owner.get("implementation"), "implementation", choices, true, false, true);

		final JButton previewButton = new JButton(ResourceMap.getImageIcon("businessRule.Action.icon"));
		previewButton.setMargin(new Insets(2, 2, 2, 2));
		previewButton.addActionListener(new AbstractAction("preview") {
			private static final long serialVersionUID = -7280888882524007956L;

			public void actionPerformed(ActionEvent e) {
				String selectedDecision = businessRuleURIPanel.getSavedItemValue();
				int index = selectedDecision.indexOf(":");
				if (index != -1) {
					String prefix = selectedDecision.substring(0, index);
					String id = selectedDecision.substring(index + 1);
					org.yaoqiang.model.dmn.elements.Definitions dmnModel = defs.getImportedDMNModel(prefix);
					BPMNEditorDialog.createDialog().show(null, false, null, "saveAsImage", dmnModel.getDecision(id), BPMNEditorPanelFactory.PREVIEW_DECISION);
				}
			}

		});
		previewButton.setToolTipText(ResourceMap.getString("preview.Button.text"));
		previewButton.setEnabled(!businessRuleURIPanel.getSavedItemValue().isEmpty());

		businessRuleURIPanel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				previewButton.setEnabled(!businessRuleURIPanel.getSavedItemValue().isEmpty());
			}
		});

		JPanel rulePanel = new JPanel();
		rulePanel.setLayout(new BoxLayout(rulePanel, BoxLayout.X_AXIS));
		rulePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 5));
		rulePanel.add(businessRuleURIPanel);
		rulePanel.add(previewButton);
		add(rulePanel);
	}

	public void saveObjects() {
		String newBusinessRuleURI = businessRuleURIPanel.getSavedItemValue();
		if (!newBusinessRuleURI.equals(businessRuleURI)) {
			businessRuleURIPanel.saveObjects();
		}
	}

}
