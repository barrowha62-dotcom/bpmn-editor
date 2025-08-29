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
package org.yaoqiang.bpmn.editor.panels;

import java.awt.BorderLayout;
import java.awt.Dimension;

import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLEmptyElement;
import org.yaoqiang.model.bpmn.elements.core.common.Resource;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.Documentation;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceAssignmentExpression;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceRole;
import org.yaoqiang.model.dmn.elements.ItemDefinition;

/**
 * XMLChoosenPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class XMLChoosenPanel extends XMLPanel {

	private static final long serialVersionUID = 1L;

	protected Panel choosenPanel;

	public XMLChoosenPanel(PanelContainer pc, XMLElement owner, XMLElement choosen, int width, int height) {
		super(pc, owner);
		this.setLayout(new BorderLayout());
		setChoosen(choosen);
		setPreferredSize(new Dimension(width, height));
	}

	public void setChoosen(XMLElement choosen) {
		if (choosenPanel != null) {
			remove(0);
		}
		if (choosen != null) {
			String type = "";
			if (owner instanceof ResourceRole) {
				if (choosen instanceof XMLEmptyElement || choosen instanceof ResourceAssignmentExpression) {
					choosen = ((ResourceRole) owner).getResourceAssignTypes().getResourceAssignmentExpression();
				} else {
					if (choosen instanceof Resource) {
						type = ((BaseElement) choosen).getId();
					} else if (choosen.toName().equals("parameterAssignment")) {
						type = ((XMLComplexElement) choosen).get("resourceRef").toValue();
					}
					if (type.length() == 0) {
						choosen = ((ResourceRole) owner).getResourceAssignTypes().getResourceAssignmentExpression();
					} else {
						choosen = ((ResourceRole) owner).getResourceAssignTypes().getResourceParameterBindings();
					}
				}
			} else if (owner instanceof Documentation) {
				String format = ((Documentation) owner).getTextFormat();
				if (format.equals("text/plain")) {
					type = "text";
				} else if (format.equals("text/url")) {
					type = "url";
				} else {
					type = "file";
				}
			} else if (owner instanceof ItemDefinition) {
				if (choosen.toName().equals("allowedValuesType")) {
					choosen = ((ItemDefinition) owner).getItemDefinitionTypes().getAllowedValues();
					type = "allowedValues";
				} else if (choosen.toName().equals("allowedValues")) {
					type = "allowedValues";
				}
			}
			choosenPanel = getPanelContainer().getPanelFactory().createPanel(choosen, type);
		} else {
			if (owner instanceof Documentation) {
				String format = ((Documentation) owner).getTextFormat();
				if (format.length() == 0 || format.equals("text/plain")) {
					choosenPanel = new XMLMultiLineTextPanel(getPanelContainer(), getOwner(), "text", "text/plain", 350, 100);
				} else if (format.equals("text/url")) {
					choosenPanel = getPanelContainer().getPanelFactory().createPanel(owner, "url");
				} else {
					choosenPanel = new XMLLocationPanel(getPanelContainer(), getOwner(), "file");
				}
			} else {
				choosenPanel = new XMLPanel(getPanelContainer(), getOwner());
			}
		}
		add(choosenPanel);
		validate();
	}

	public final Panel getChoosenPanel() {
		return choosenPanel;
	}

	public void saveObjects() {
		choosenPanel.saveObjects();
	}

}
