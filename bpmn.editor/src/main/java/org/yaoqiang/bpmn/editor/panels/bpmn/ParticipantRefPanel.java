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

import java.util.List;

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.PartnerEntity;
import org.yaoqiang.model.bpmn.elements.core.common.PartnerRole;

/**
 * ParticipantRefPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ParticipantRefPanel extends XMLPanel {

	private static final long serialVersionUID = 1L;

	protected XMLComboPanel partPanel;

	public ParticipantRefPanel(PanelContainer pc, XMLTextElement owner) {
		super(pc, owner);
		XMLElement chn = BPMNModelUtils.getDefinitions(owner).getParticipant(owner.toValue());
		List<XMLElement> choices = BPMNModelUtils.getDefinitions(owner).getParticipants();
		List<XMLElement> refList = null;
		XMLElement parent = owner.getParent().getParent();
		if (parent instanceof PartnerEntity) {
			refList = ((PartnerEntity) parent).getRefParticipantList();
		} else if (parent instanceof PartnerRole) {
			refList = ((PartnerRole) parent).getRefParticipantList();
		}
		choices.removeAll(refList);
		if (refList.contains(chn)) {
			choices.add(chn);
		}
		partPanel = new XMLComboPanel(pc, owner, null, choices, false, false, true);
		this.add(partPanel);
	}

	public void saveObjects() {
		partPanel.saveObjects();
		if (!partPanel.isEmpty()) {
			super.saveObjects();
		}
	}

}
