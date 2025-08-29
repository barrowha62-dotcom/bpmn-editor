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
package org.yaoqiang.bpmn.editor.panels.editor;

import java.awt.Component;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.ComboPanel;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TextPanel;
import org.yaoqiang.asaf.task.Task;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorPanelFactory;
import org.yaoqiang.bpmn.editor.tasks.CreateArtifactsTask;
import org.yaoqiang.bpmn.editor.views.palette.ArtifactsPalette;
import org.yaoqiang.graph.util.Constants;

import com.l2fprod.common.swing.JTaskPaneGroup;

/**
 * SelectCategoryPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class SelectCategoryPanel extends Panel {

	private static final long serialVersionUID = 5079438710778782951L;

	private ArtifactsPalette palettePane;
	private ComboPanel categoryPanel;
	private TextPanel namePanel;
	private String type;

	public SelectCategoryPanel(PanelContainer pc, Object owner, String type) {
		super(pc, owner);
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		this.palettePane = (ArtifactsPalette) owner;
		this.type = type;
		List<String> choices = new ArrayList<String>();
		for (Component com : palettePane.getTaskPane().getComponents()) {
			choices.add(((JTaskPaneGroup) com).getTitle());
		}
		choices.remove(ResourceMap.getString("artifact.title"));
		choices.remove(ResourceMap.getString("customArtifact.title"));
		if (choices.isEmpty() && BPMNEditorPanelFactory.CREATE_CATEGORY.equals(type)) {
			choices.add(ResourceMap.getString("myArtifact.title"));
		}
		categoryPanel = new ComboPanel(pc, owner, "category", choices, false, BPMNEditorPanelFactory.CREATE_CATEGORY.equals(type), true);
		add(categoryPanel);
		if (BPMNEditorPanelFactory.RENAME_CATEGORY.equals(type)) {
			namePanel = new TextPanel(pc, owner, "to", ResourceMap.getString("newCategory.title"), 60, true);
			add(namePanel);
		}
	}

	public void saveObjects() {
		String category = categoryPanel.getSelectedItem().toString();
		if (BPMNEditorPanelFactory.CREATE_CATEGORY.equals(type)) {
			if (category.length() == 0 || "customArtifact".equals(category) || "artifact".equals(category)) {
				category = ResourceMap.getString("myArtifact.title");
			}
			Task<Void, Void> task = new CreateArtifactsTask(palettePane, category);
			ASAF.getTaskService().execute(task);
		} else if (BPMNEditorPanelFactory.REMOVE_CATEGORY.equals(type)) {
			removeArtifacts(category);
		} else if (BPMNEditorPanelFactory.RENAME_CATEGORY.equals(type)) {
			String newName = namePanel.getText();
			if (newName.length() > 0 && !"customArtifact".equals(newName) && !"artifact".equals(newName) && !palettePane.getCategories().containsKey(newName)) {
				JTaskPaneGroup group = palettePane.getCategories().remove(category);
				palettePane.getCategories().put(newName, group);
				if (!newName.equals(group.getTitle())) {
					group.setTitle(newName);
					File categoryDir = new File(Constants.YAOQIANG_ARTIFACTS_DIR + File.separator + category);
					categoryDir.renameTo(new File(Constants.YAOQIANG_ARTIFACTS_DIR + File.separator + newName));
				}
			}
		}
	}

	private void removeArtifacts(String category) {
		palettePane.removeCategory(category);
		palettePane.setNoCustomCategory(palettePane.getTaskPane().getComponentCount() == 2);
		ASAF.refreshState("artifact");
		File artifactsDir = new File(Constants.YAOQIANG_ARTIFACTS_DIR + File.separator + category);
		if (artifactsDir.exists()) {
			for (File f : artifactsDir.listFiles()) {
				f.delete();
			}
			artifactsDir.delete();
		}
	}

}
