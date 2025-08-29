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

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLFactoryElement;

/**
 * Conversations
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ConversationNodes extends XMLFactoryElement {

	private static final long serialVersionUID = -508174063359255374L;
	
	public static final String TYPE_CONVERSATION = "conversation";
	public static final String TYPE_CALL_CONVERSATION = "callConversation";
	public static final String TYPE_SUBCONVERSATION = "subConversation";
	
	public ConversationNodes(XMLElement parent) {
		super(parent, "conversationNodes");
	}

	public XMLElement generateNewElement() {
		if (type.equals(TYPE_CONVERSATION)) {
			return new Conversation(this);
		} else if (type.equals(TYPE_CALL_CONVERSATION)) {
			return new CallConversation(this);
		} else if (type.equals(TYPE_SUBCONVERSATION)) {
			return new SubConversation(this);
		}
		return null;
	}
	
}
