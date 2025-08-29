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

import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.common.PartnerEntity;
import org.yaoqiang.model.bpmn.elements.core.common.PartnerRole;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;

/**
 * PartnerPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class PartnerPanel extends XMLPanel {

	private static final long serialVersionUID = 2326044212900476426L;

	protected XMLPanel namePanel;

	protected TablePanel flowElementsPanel;

	public PartnerPanel(PanelContainer pc, BaseElement owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		JPanel northPanel = new JPanel();
		northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

		namePanel = new XMLTextPanel(pc, owner.get("name"));

		northPanel.add(new XMLTextPanel(pc, owner.get("id"), false));
		northPanel.add(namePanel);

		add(northPanel, BorderLayout.NORTH);

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("participant");
		XMLElement el = null;
		List<XMLElement> elList = null;
		if (owner instanceof PartnerEntity) {
			el = ((PartnerEntity) owner).getParticipantRefs();
			elList = ((PartnerEntity) owner).getParticipantRefList();
		} else if (owner instanceof PartnerRole) {
			el = ((PartnerRole) owner).getParticipantRefs();
			elList = ((PartnerRole) owner).getParticipantRefList();
		}
		add(new TablePanel(getPanelContainer(), el, new BPMNTableGenerator(), "", "participantRefs", columnsToShow, elList, 300, 120, true, false),
				BorderLayout.CENTER);

	}

	public void saveObjects() {
		namePanel.saveObjects();
		super.saveObjects();
	}

}
