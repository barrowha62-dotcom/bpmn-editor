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
package org.yaoqiang.model.bpmn.elements.collaboration;

import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;

/**
 * ParticipantAssociation
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ParticipantAssociation extends BaseElement {

	private static final long serialVersionUID = 6361001200953393791L;

	public ParticipantAssociation(ParticipantAssociations parent) {
		super(parent, "participantAssociation");
	}

	protected void fillStructure() {
		XMLTextElement attrInnerParticipantRef = new XMLTextElement(this, "innerParticipantRef");
		XMLTextElement attrOuterParticipantRef = new XMLTextElement(this, "outerParticipantRef");

		super.fillStructure();
		add(attrInnerParticipantRef);
		add(attrOuterParticipantRef);
	}

	public ParticipantAssociations getParent() {
		return (ParticipantAssociations) parent;
	}

}
