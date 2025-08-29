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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JOptionPane;

import org.osgi.service.component.annotations.Component;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.AppAction;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.editor.action.SaveAsAction;
import org.yaoqiang.asaf.task.Task;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;
import org.yaoqiang.bpmn.graph.swing.BPMNGraphComponent;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.graph.view.Graph;

@Component(property = { "action.name:String=saveAsPNG", "action.group:String=file", "action.toolbar.priority:Integer=220" }, service = AppAction.class)
public class SaveAsPNGAction extends SaveAsAction {

	private static final long serialVersionUID = -2574094751005040942L;

	public SaveAsPNGAction() {
		Map<String, Object> props = new HashMap<String, Object>();
		props.put("action.name", "saveAsPNG");
		props.put("action.group", "file");
		props.put("action.toolbar.priority", 220);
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

			String filename = fileTab.getAbsolutePath();
			if (filename.lastIndexOf(".") > 0) {
				if (filename.endsWith(".bpmn20.xml")) {
					filename = filename.substring(0, filename.lastIndexOf(".bpmn20.xml")) + ".png";
				} else {
					filename = filename.substring(0, filename.lastIndexOf(".")) + ".png";
				}

				if (new File(filename).exists()) {
					if (showFileExistsDialog(fileTab, new File(filename)) == null) {
						return null;
					}
				}
			}

			Graph graph = graphComponent.getGraph();
			double scale = 1;
			if ("1".equals(org.yaoqiang.graph.util.Constants.SETTINGS.getProperty("exportImageResolution", "0"))) {
				scale = graph.getView().getScale();
			}
			List<String> imageFileNames = GraphUtils.saveProcessImages(graphComponent, filename, "png", scale, null,
					"1".equals(org.yaoqiang.graph.util.Constants.SETTINGS.getProperty("exportSubProcessImage", "1")));
			if (imageFileNames.size() > 1) {
				String fileNames = "";
				for (String file : imageFileNames) {
					fileNames += "[" + file + "]\n";
				}
				fileNames = fileNames.substring(0, fileNames.length() - 1);
				JOptionPane.showMessageDialog(graphComponent, "The png files are saved! \n" + fileNames);
			} else {
				JOptionPane.showMessageDialog(graphComponent, "The png file is saved! \n [" + filename + "]");
			}
		}
		return null;
	}

}
