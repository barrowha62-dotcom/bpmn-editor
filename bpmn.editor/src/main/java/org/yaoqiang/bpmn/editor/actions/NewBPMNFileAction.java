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
import java.io.File;

import org.osgi.service.component.annotations.Component;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.AppAction;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.Utils;
import org.yaoqiang.asaf.task.Task;

@Component(property = { "action.name:String=bpmnFile", "action.group:String=newFile", "action.menu.priority:Integer=600",
		"action.menu.path:String=file#100::new#100" }, service = AppAction.class)
public class NewBPMNFileAction extends AppAction {

	private static final long serialVersionUID = 3286844311379446571L;

	@Override
	public boolean isEnabled() {
		return true;
	}

	@Override
	public Task<?, ?> processAction(ActionEvent e) {
		String filename = "New Diagram";
		int n = 0;
		File newFile = new File(filename + ".bpmn");
		while (newFile.exists() || ASAF.getFileTab(newFile) != null) {
			newFile = new File(filename + " " + ++n + ".bpmn");
		}

		FileTab fileTab = null;
		Class<? extends FileTab> editor = Utils.getFileEditor(newFile);
		if (editor != null) {
			try {
				fileTab = editor.getConstructor(File.class, boolean.class, boolean.class).newInstance(newFile, true, true);
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		} else {
			fileTab = new FileTab(newFile, true);
		}

		ASAF.showFileTab(fileTab);
		ASAF.setFrameTitle(fileTab.getFilePath(), newFile);
		return null;
	}

}
