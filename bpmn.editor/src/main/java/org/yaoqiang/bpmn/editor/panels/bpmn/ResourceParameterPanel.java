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

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLCheckboxPanel;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.ResourceParameter;

/**
 * ResourceParameterPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ResourceParameterPanel extends XMLPanel {

	private static final long serialVersionUID = 1L;

	protected XMLPanel namePanel;	
	protected XMLComboPanel typePanel;
	protected XMLPanel isRequiredPanel;
	
	public ResourceParameterPanel(PanelContainer pc, ResourceParameter owner) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		isRequiredPanel = new XMLCheckboxPanel(pc, owner.get("isRequired"), false);
		JPanel idRequiredPanel = new JPanel();
		idRequiredPanel.setLayout(new BoxLayout(idRequiredPanel, BoxLayout.X_AXIS));
		idRequiredPanel.add(new XMLTextPanel(pc, owner.get("id"), false));
		idRequiredPanel.add(Box.createHorizontalGlue());
		idRequiredPanel.add(isRequiredPanel);
		this.add(idRequiredPanel);
		
		namePanel = new XMLTextPanel(pc, owner.get("name"));
		typePanel = new XMLComboPanel(pc, owner.get("type"), null, BPMNModelUtils.getAllItemDefinitions(owner), true, false, true);
		JPanel nameTypePanel = new JPanel();
		nameTypePanel.setLayout(new BoxLayout(nameTypePanel, BoxLayout.X_AXIS));
		nameTypePanel.add(namePanel);
		nameTypePanel.add(Box.createHorizontalGlue());
		nameTypePanel.add(typePanel);
		this.add(nameTypePanel);
	}

	public void saveObjects() {
		isRequiredPanel.saveObjects();
		namePanel.saveObjects();
		typePanel.saveObjects();
		super.saveObjects();
	}

}
