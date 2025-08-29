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

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.elements.artifacts.Category;

/**
 * CategoryPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class CategoryPanel extends XMLPanel {

	private static final long serialVersionUID = 2277245250080287108L;

	protected XMLPanel namePanel;

	public CategoryPanel(PanelContainer pc, Category owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		namePanel = new XMLTextPanel(pc, owner.get("name"), 50);

		JPanel idNamePanel = new JPanel();
		idNamePanel.setLayout(new BoxLayout(idNamePanel, BoxLayout.X_AXIS));
		idNamePanel.add(new XMLTextPanel(pc, owner.get("id"), 50, false));
		idNamePanel.add(Box.createHorizontalGlue());
		idNamePanel.add(namePanel);
		add(idNamePanel, BorderLayout.NORTH);

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("id");
		columnsToShow.add("value");
		add(new TablePanel(getPanelContainer(), owner.getCategoryValues(), new BPMNTableGenerator(), "", "categoryValues", columnsToShow,
				owner.getCategoryValueList(), 350, 150, true, false), BorderLayout.CENTER);
	}

	public void saveObjects() {
		namePanel.saveObjects();
		super.saveObjects();
	}

}
