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
package org.yaoqiang.model.bpmn.elements.core.common;

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElements;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElements;

/**
 * PartnerEntity
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class PartnerEntity extends BaseElement implements RootElement {

	private static final long serialVersionUID = 1577512599079863122L;

	public PartnerEntity(RootElements parent) {
		super(parent, "partnerEntity");
	}

	protected void fillStructure() {
		XMLAttribute attrName = new XMLAttribute(this, "name");
		XMLTextElements refParticipantRef = new XMLTextElements(this, "participantRef");

		super.fillStructure();
		add(attrName);
		add(refParticipantRef);
	}

	public final XMLTextElements getParticipantRefs() {
		return (XMLTextElements) get("participantRef");
	}

	public final List<XMLElement> getParticipantRefList() {
		return getParticipantRefs().getXMLElements();
	}

	public final List<XMLElement> getRefParticipantList() {
		List<XMLElement> els = new ArrayList<XMLElement>();
		if (parent != null) {
			for (XMLElement partRef : getParticipantRefList()) {
				Participant part = BPMNModelUtils.getDefinitions(parent).getParticipant(partRef.toValue());
				if (part != null) {
					els.add(part);
				}
			}
		}
		return els;
	}

}
