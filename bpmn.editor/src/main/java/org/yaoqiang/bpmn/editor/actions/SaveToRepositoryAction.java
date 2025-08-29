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
package org.yaoqiang.bpmn.editor.actions;

import java.awt.event.ActionEvent;

import javax.swing.JOptionPane;

import org.osgi.service.component.annotations.Component;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.AppAction;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.editor.action.SaveAsAction;
import org.yaoqiang.asaf.task.Task;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorDialog;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorPanelFactory;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;

@Component(property = { "action.name:String=saveToRepo", "action.group:String=file", "action.menu.priority:Integer=460", "action.menu.path:String=file#100",
		"action.toolbar.priority:Integer=250" }, service = AppAction.class)
public class SaveToRepositoryAction extends SaveAsAction {

	private static final long serialVersionUID = -2574094751005040942L;

	@Override
	public boolean isEnabled() {
		int mode = Integer.getInteger(ASAF.SHUTDOWN_MODE, -1);
		if (mode == ASAF.SHUTDOWN_MODE_EXIT || mode == ASAF.SHUTDOWN_MODE_RESTART || mode == ASAF.SHUTDOWN_MODE_UPDATE) {
			return false;
		}
		return ASAF.getSelectedFileTab() instanceof BPMNFileTab;
	}

	@Override
	public Task<?, ?> processAction(ActionEvent ae) {
		if (ASAF.getDBConnection() == null) {
			JOptionPane.showMessageDialog(null, ResourceMap.getString("connectRepoFirst.text"), ResourceMap.getString("repoNotConnected.text"), JOptionPane.WARNING_MESSAGE);
			return null;
		}
		FileTab fileTab = ASAF.getSelectedFileTab();
		if (fileTab instanceof BPMNFileTab) {
			BPMNEditorDialog.getInstance().show(false, "save.Button.text", ((BPMNFileTab) fileTab).getBpmnModel(), BPMNEditorPanelFactory.SAVE_TO_REPOSITORY);
			return null;
		}
		return null;
	}

}
