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

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.XMLChoosenPanel;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceRole;
import org.yaoqiang.model.bpmn.elements.process.humaninteraction.UserTask;

/**
 * ResourceRolePanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ResourceRolePanel extends XMLPanel {

	private static final long serialVersionUID = -1194848398982064088L;

	protected XMLPanel namePanel;
	protected XMLComboPanel typePanel;
	protected XMLComboPanel resourceRefPanel;
	protected XMLChoosenPanel expressionPanel;

	public ResourceRolePanel(PanelContainer pc, ResourceRole owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		JPanel northPanel = new JPanel();
		northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

		List<String> choices = new ArrayList<String>();
		if (owner.getParent().getParent() instanceof UserTask) {
			choices.add("humanPerformer");
			choices.add("potentialOwner");
		} else {
			choices.add("performer");
		}

		typePanel = new XMLComboPanel(pc, owner, "type", choices, false, false, true);
		JPanel idTypePanel = new JPanel();
		idTypePanel.setLayout(new BoxLayout(idTypePanel, BoxLayout.X_AXIS));
		idTypePanel.add(new XMLTextPanel(pc, owner.get("id"), false));
		idTypePanel.add(Box.createHorizontalGlue());
		idTypePanel.add(typePanel);
		northPanel.add(idTypePanel);

		namePanel = new XMLTextPanel(pc, owner.get("name"));
		resourceRefPanel = new XMLComboPanel(pc, owner.getResourceAssignTypes(), "resourceRef", BPMNModelUtils.getDefinitions(owner).getResources(), true, false, true);
		JPanel nameRefPanel = new JPanel();
		nameRefPanel.setLayout(new BoxLayout(nameRefPanel, BoxLayout.X_AXIS));
		nameRefPanel.add(namePanel);
		nameRefPanel.add(Box.createHorizontalGlue());
		nameRefPanel.add(resourceRefPanel);
		northPanel.add(nameRefPanel);

		add(northPanel, BorderLayout.NORTH);

		expressionPanel = new XMLChoosenPanel(pc, owner, owner.getResourceAssignTypes().getChoosen(), 360, 200);
		add(expressionPanel, BorderLayout.CENTER);

		Panel choosenPanel = expressionPanel.getChoosenPanel();
		if (choosenPanel instanceof TablePanel) {
			if (owner.getResourceAssignTypes().getResourceParameterBindings().size() > 0) {
				resourceRefPanel.setEnabled(false);
			}
		}
		ActionListener al = new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				Object sel = resourceRefPanel.getSelectedItem();
				XMLElement fn = null;
				if (sel instanceof XMLElement) {
					fn = (XMLElement) sel;
				}
				expressionPanel.setChoosen(fn);
				expressionPanel.repaint();
			}
		};
		resourceRefPanel.addActionListener(al);
	}

	public final XMLComboPanel getResourceRefPanel() {
		return resourceRefPanel;
	}

	public void saveObjects() {
		namePanel.saveObjects();
		resourceRefPanel.saveObjects();
		expressionPanel.saveObjects();
		String type = (String) typePanel.getSelectedItem();
		if (type.equals(ResourceMap.getString("potentialOwner"))) {
			((ResourceRole) owner).setElementName("potentialOwner");
		} else if (type.equals(ResourceMap.getString("humanPerformer"))) {
			((ResourceRole) owner).setElementName("humanPerformer");
		} else if (type.equals(ResourceMap.getString("performer"))) {
			((ResourceRole) owner).setElementName("performer");
		}
		super.saveObjects();
	}

}
