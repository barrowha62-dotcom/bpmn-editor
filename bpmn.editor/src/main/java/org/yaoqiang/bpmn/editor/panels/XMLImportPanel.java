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

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.model.elements.Import;

/**
 * XMLImportPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class XMLImportPanel extends XMLPanel {

	private static final long serialVersionUID = -6025009187221950745L;
	protected XMLComboPanel importTypePanel;
	protected XMLTextPanel namespacePanel;
	protected XMLLocationPanel locationPanel;

	public XMLImportPanel(PanelContainer pc, final Import owner) {
		super(pc, owner);
	}

	public final XMLComboPanel getImportTypePanel() {
		return importTypePanel;
	}

	public final XMLTextPanel getNamespacePanel() {
		return namespacePanel;
	}

	public void validateInput() {
		if (locationPanel.getText().isEmpty()) {
			getPanelContainer().setErrorMessage(ResourceMap.getString("locationCanNotBeEmpty.text"));
			getPanelContainer().getParentDialog().setHasValidationError(true);
			return;
		}
		if (namespacePanel.getText().isEmpty()) {
			getPanelContainer().setErrorMessage(ResourceMap.getString("namespaceCanNotBeEmpty.text"));
			getPanelContainer().getParentDialog().setHasValidationError(true);
			return;
		}
		getPanelContainer().clearMessage();
		getPanelContainer().getParentDialog().setHasValidationError(false);
	}

}
