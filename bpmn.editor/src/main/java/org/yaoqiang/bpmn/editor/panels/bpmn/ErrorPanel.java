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

import javax.swing.BoxLayout;

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.BPMNError;

/**
 * ErrorPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ErrorPanel extends XMLPanel {

	private static final long serialVersionUID = -3092842838607385052L;
	protected XMLComboPanel structureRefPanel;
	protected XMLPanel namePanel;
	protected XMLPanel errorCodePanel;
	
	public ErrorPanel(PanelContainer pc, BPMNError owner) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		
		namePanel = new XMLTextPanel(pc, owner.get("name"), true);
		errorCodePanel = new XMLTextPanel(pc, owner.get("errorCode"), true);
		structureRefPanel = new XMLComboPanel(pc, owner.get("structureRef"), null, BPMNModelUtils.getAllItemDefinitions(owner), true, false, true);
		this.add(new XMLTextPanel(pc, owner.get("id"), false));
		this.add(namePanel);		
		this.add(errorCodePanel);		
		this.add(structureRefPanel);
	}

	public void saveObjects() {
		namePanel.saveObjects();
		errorCodePanel.saveObjects();
		structureRefPanel.saveObjects();
		super.saveObjects();
	}

}
