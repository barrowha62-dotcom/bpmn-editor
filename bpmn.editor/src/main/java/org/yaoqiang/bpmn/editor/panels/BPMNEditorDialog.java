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

import java.util.HashSet;
import java.util.Map;

import org.fife.rsta.ac.LanguageSupportFactory;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.Dialog;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.ls.XMLLanguageSupport;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.common.PartnerEntity;
import org.yaoqiang.model.bpmn.elements.core.common.PartnerRole;
import org.yaoqiang.model.bpmn.elements.events.EventDefinition;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceParameterBinding;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceRole;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceRoles;
import org.yaoqiang.model.bpmn.elements.process.data.Assignment;
import org.yaoqiang.model.bpmn.elements.process.data.DataAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;

public class BPMNEditorDialog extends Dialog {

	private static final long serialVersionUID = 5132524069327154777L;

	private static Dialog dialog;

	protected void init() {
		this.panelContainer = new PanelContainer(this, new BPMNEditorPanelFactory());
	}

	public static Dialog getInstance() {
		if (dialog == null) {
			dialog = createDialog();
		}
		return dialog;
	}

	public static Dialog createDialog() {
		return new BPMNEditorDialog();
	}

	public void editObject(Object el, String type) {
		panelContainer.setPanel(el, type);
		String title = "";
		if (el instanceof Map.Entry<?, ?>) {
			title = ResourceMap.getString("namespace.Dialog.title");
		} else if (el instanceof ResourceRoles) {
			title = ResourceMap.getString("resourceAssignment.Dialog.title");
		} else if (el instanceof ResourceRole) {
			title = ResourceMap.getString("resource.Dialog.title");
		} else if (el instanceof ResourceParameterBinding) {
			title = ResourceMap.getString("resourceParameterBinding.Dialog.title");
		} else if (el instanceof CallActivity) {
			title = ResourceMap.getString("callActivityOrProcess.Dialog.title");
		} else {
			if (el instanceof EventDefinition || el instanceof DataAssociation || el instanceof Assignment || el instanceof PartnerEntity
					|| el instanceof PartnerRole) {
				title = ResourceMap.getString(((XMLElement) el).toName() + ".Element.text");
			} else {
				if ((type == null || type.length() == 0 || type.startsWith("addon")) && el instanceof XMLElement
						|| !type.equals("predefinedProp") && el instanceof ItemAwareElement) {
					title = ResourceMap.getString(((XMLElement) el).toName() + ".Element.text");
				} else {
					if (type.equals("predefinedProp")) {
						title = ResourceMap.getString(((XMLElement) el).toName() + ".Element.text") + " " + ResourceMap.getString(type);
					} else {
						title = ResourceMap.getString(type + ".Dialog.title");
					}
				}
			}
		}
		setTitle(title);

		setDialogVisible();
	}

	public void setVisible(boolean b) {
		super.setVisible(b);
		if (!"plugin".equals(System.getProperty("asaf.app.name", "")) && !b) {
			XMLLanguageSupport support = (XMLLanguageSupport) LanguageSupportFactory.get().getSupportFor(SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT);
			if (support != null) {
				for (RSyntaxTextArea rsta : new HashSet<RSyntaxTextArea>(support.getTextAreas())) {
					if (!rsta.isShowing()) {
						support.uninstall(rsta);
					}
				}
			}
		}
	}

}
