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

import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JFileChooser;

import org.osgi.service.component.annotations.Component;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.AppAction;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.SystemInfo;
import org.yaoqiang.asaf.editor.action.SaveAsAction;
import org.yaoqiang.asaf.frame.DefaultFileFilter;
import org.yaoqiang.asaf.task.Task;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;
import org.yaoqiang.bpmn.graph.swing.BPMNGraphComponent;
import org.yaoqiang.graph.util.GraphUtils;

@Component(property = { "action.name:String=saveAsSVG", "action.group:String=file", "action.menu.priority:Integer=430", "action.menu.path:String=file#100",
		"action.toolbar.priority:Integer=230" }, service = AppAction.class)
public class SaveAsSVGAction extends SaveAsAction {

	private static final long serialVersionUID = -2574094751005040942L;

	public SaveAsSVGAction() {
		Map<String, Object> props = new HashMap<String, Object>();
		props.put("action.name", "saveAsSVG");
		props.put("action.group", "file");
		props.put("action.menu.path", "file#100");
		props.put("action.menu.priority", 430);
		props.put("action.toolbar.priority", 230);
		activate(null, props);
	}
	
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
			String filename = null;
			if (SystemInfo.isMacOS()) {
				String name = fileTab.getFile().getName();
				if (name.endsWith(".bpmn20.xml")) {
					name = name.substring(0, name.lastIndexOf(".bpmn20.xml"));
				} else {
					name = name.substring(0, name.lastIndexOf("."));
				}
				name += ".svg";

				FileDialog fd = new FileDialog((Frame) null, ResourceMap.getString("saveAs.Dialog.title"), FileDialog.SAVE);
				fd.setDirectory(fileTab.getFile().getParent());
				fd.setFile(name);
				fd.setVisible(true);
				String dir = fd.getDirectory();
				String selectfilename = fd.getFile();
				File file = (dir != null && selectfilename != null) ? new File(dir + System.getProperty("file.separator") + selectfilename) : null;
				if (file == null) {
					return null;
				}
				ASAF.setLastOpenDir(dir);
				file = new File(dir + System.getProperty("file.separator") + selectfilename);
				if (file.exists()) {
					if (showFileExistsDialog(fileTab, file) == null) {
						return null;
					}
				}
				filename = file.getAbsolutePath();
			} else {
				String name = fileTab.getAbsolutePath();
				if (name.endsWith(".bpmn20.xml")) {
					name = name.substring(0, name.lastIndexOf(".bpmn20.xml"));
				} else {
					name = name.substring(0, name.lastIndexOf("."));
				}
				JFileChooser fc = new JFileChooser(fileTab.getFile().getParentFile());
				fc.setAcceptAllFileFilterUsed(false);
				fc.setSelectedFile(new File(name));
				fc.setFileFilter(new DefaultFileFilter(".svg", "SVG " + ResourceMap.getString("file.Label.text") + " (.svg)"));

				int rc = fc.showSaveDialog(null);
				if (rc != JFileChooser.APPROVE_OPTION) {
					return null;
				}
				ASAF.setLastOpenDir(fc.getSelectedFile().getParent());

				if ((filename = getValidFileName(fileTab, fc)) == null) {
					return null;
				}
			}
			// //////////////////////////////////////////////
			GraphUtils.saveProcessImages(graphComponent, filename, "svg", 1, null,
					"1".equals(org.yaoqiang.graph.util.Constants.SETTINGS.getProperty("exportSubProcessImage", "1")));
		}
		return null;
	}

}
