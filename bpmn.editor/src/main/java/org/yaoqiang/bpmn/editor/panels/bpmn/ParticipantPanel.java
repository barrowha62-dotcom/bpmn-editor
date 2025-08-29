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

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;

/**
 * ParticipantPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ParticipantPanel extends XMLPanel {

	private static final long serialVersionUID = 1219514822125393954L;

	public ParticipantPanel(PanelContainer pc, Participant owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("interface");
		add(new TablePanel(getPanelContainer(), owner.getInterfaceRefs(), new BPMNTableGenerator(), "", "interfaceRefs", columnsToShow,
				owner.getInterfaceRefList(), 300, 120, true, false));
	}

}
