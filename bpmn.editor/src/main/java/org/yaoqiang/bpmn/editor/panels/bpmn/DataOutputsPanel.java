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

import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.model.bpmn.elements.events.CatchEvent;

/**
 * DataOutputsPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DataOutputsPanel extends XMLPanel {

	private static final long serialVersionUID = 1L;

	public DataOutputsPanel(PanelContainer pc, CatchEvent owner) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("id");
		columnsToShow.add("name");
		columnsToShow.add("isCollection");
		columnsToShow.add("itemSubjectRef");
		this.add(new TablePanel(getPanelContainer(), owner, new BPMNTableGenerator(), "dataOutputs", null, columnsToShow, owner.getDataOutputList(), 500, 100,
				true, false));

		columnsToShow = new ArrayList<String>();
		columnsToShow.add("id");
		columnsToShow.add("targetRef");
		columnsToShow.add("sourceRef");
		this.add(new TablePanel(getPanelContainer(), owner, new BPMNTableGenerator(), "dataOutputAssociations", "dataOutputAssociations", columnsToShow, owner
				.getDataOutputAssociationList(), 500, 100, true, false));

	}

	public void saveObjects() {

	}

}
