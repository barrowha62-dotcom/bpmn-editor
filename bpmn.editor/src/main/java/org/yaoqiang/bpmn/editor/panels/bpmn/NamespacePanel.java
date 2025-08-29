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

import java.util.Map;

import javax.swing.Box;
import javax.swing.BoxLayout;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.BPMNModelConstants;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;

/**
 * NamespacePanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class NamespacePanel extends XMLPanel {

	private static final long serialVersionUID = 5406799610325646837L;

	protected String previouskey;

	protected XMLTextPanel namePanel;

	protected XMLTextPanel locationPanel;

	public NamespacePanel(PanelContainer pc, Definitions owner, Map.Entry<?, ?> el) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		previouskey = el.getKey().toString();
		namePanel = new XMLTextPanel(pc, owner, "name", el.getValue().toString(), 80, 300, 26,
				!BPMNModelConstants.READONLY_ELEMENT.contains(el.getKey()) && !el.getKey().toString().startsWith(BPMNModelConstants.BPMN_TARGET_MODEL_NS));
		namePanel.addValidation(this);
		locationPanel = new XMLTextPanel(pc, owner, "location", el.getKey().toString(), 80, 300, 26,
				!BPMNModelConstants.READONLY_ELEMENT.contains(el.getKey()) && !el.getKey().toString().startsWith(BPMNModelConstants.BPMN_TARGET_MODEL_NS));
		locationPanel.addValidation(this);

		this.add(namePanel);
		this.add(locationPanel);
		this.add(Box.createVerticalGlue());
		validateInput();
	}

	public void validateInput() {
		if (namePanel.getText().isEmpty()) {
			getPanelContainer().setErrorMessage(ResourceMap.getString("nameCanNotBeEmpty.text"));
			getPanelContainer().getParentDialog().setHasValidationError(true);
			return;
		}
		if (locationPanel.getText().isEmpty()) {
			getPanelContainer().setErrorMessage(ResourceMap.getString("locationCanNotBeEmpty.text"));
			getPanelContainer().getParentDialog().setHasValidationError(true);
			return;
		}
		getPanelContainer().clearMessage();
		getPanelContainer().getParentDialog().setHasValidationError(false);
	}

	public void saveObjects() {
		((Definitions) owner).getNamespaces().remove(previouskey);
		((Definitions) owner).getNamespaces().put(locationPanel.getText(), namePanel.getText());

		Panel targetPanel = getParentPanel();
		((TablePanel) targetPanel).fillTableContent(((Definitions) owner).getNamespaces());
	}

}
