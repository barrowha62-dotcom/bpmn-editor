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
package org.yaoqiang.model.bpmn.elements.collaboration.conversations;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.bpmn.elements.collaboration.ParticipantAssociations;

/**
 * CallConversation
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class CallConversation extends ConversationNode {

	private static final long serialVersionUID = -3412118398812145631L;

	public CallConversation(String name) {
		this((ConversationNodes) null);
		setName(name);
	}

	public CallConversation(ConversationNodes parent) {
		super(parent, "callConversation");
	}

	protected void fillStructure() {
		XMLAttribute attrCalledCollaboratioinRef = new XMLAttribute(this, "calledCollaboratioinRef");
		ParticipantAssociations refParticipantAssociations = new ParticipantAssociations(this);

		super.fillStructure();
		add(attrCalledCollaboratioinRef);
		add(refParticipantAssociations);
	}

	public final String getCalledCollaboratioinRef() {
		return get("calledCollaboratioinRef").toValue();
	}
}
