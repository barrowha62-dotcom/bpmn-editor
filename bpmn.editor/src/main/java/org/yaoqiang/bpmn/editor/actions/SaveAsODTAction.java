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

import javax.swing.JFileChooser;

import org.osgi.service.component.annotations.Component;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.AppAction;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.editor.action.SaveAsAction;
import org.yaoqiang.asaf.frame.DefaultFileFilter;
import org.yaoqiang.asaf.task.Task;
import org.yaoqiang.bpmn.editor.utils.BPMNEditorUtils;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;
import org.yaoqiang.bpmn.graph.swing.BPMNGraphComponent;

@Component(property = { "action.name:String=saveAsODT", "action.group:String=file", "action.menu.priority:Integer=440", "action.menu.path:String=file#100",
		"action.toolbar.priority:Integer=240" }, service = AppAction.class)
public class SaveAsODTAction extends SaveAsAction {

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
		FileTab fileTab = ASAF.getSelectedFileTab();
		if (fileTab instanceof BPMNFileTab) {
			BPMNGraphComponent graphComponent = (BPMNGraphComponent) ((BPMNFileTab) fileTab).getGraphComponent();

			// ////////////////////////////////////
			JFileChooser fc = new JFileChooser(fileTab.getFile().getParentFile());
			fc.setAcceptAllFileFilterUsed(false);
			String name = fileTab.getAbsolutePath();
			if (name.endsWith(".bpmn20.xml")) {
				name = name.substring(0, name.lastIndexOf(".bpmn20.xml"));
			} else {
				name = name.substring(0, name.lastIndexOf("."));
			}
			fc.setSelectedFile(new File(name));
			fc.setFileFilter(new DefaultFileFilter(".odt", "OpenDocument Text " + ResourceMap.getString("file.Label.text") + " (.odt)"));

			// //////////////////////////////////////////
			int rc = fc.showSaveDialog(null);
			if (rc != JFileChooser.APPROVE_OPTION) {
				return null;
			}
			ASAF.setLastOpenDir(fc.getSelectedFile().getParent());

			String filename = null;
			if ((filename = getValidFileName(fileTab, fc)) == null) {
				return null;
			}
			// //////////////////////////////////////////////

			BPMNEditorUtils.createODTFile(graphComponent, filename);
		}
		return null;
	}

}
