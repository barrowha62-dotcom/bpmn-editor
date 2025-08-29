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
package org.yaoqiang.model.bpmn.elements.events;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.Message;
import org.yaoqiang.model.bpmn.elements.core.service.Operation;

/**
 * MessageEventDefinition
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class MessageEventDefinition extends EventDefinition {

	private static final long serialVersionUID = -3062601632201356149L;

	public MessageEventDefinition(XMLElement parent) {
		super(parent, "messageEventDefinition");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "messageRef"));
		add(new XMLTextElement(this, "operationRef"));
	}

	public final String getMessageRef() {
		return get("messageRef").toValue();
	}

	public final String getOperationRef() {
		return get("operationRef").toValue();
	}

	public final Message getMessage() {
		if (parent != null) {
			return BPMNModelUtils.getDefinitions(parent).getMessage(getMessageRef());
		}
		return null;
	}

	public final Operation getOperation() {
		if (parent != null) {
			return BPMNModelUtils.getDefinitions(parent).getOperation(getOperationRef());
		}
		return null;
	}

	public final void setMessageRef(String messageRef) {
		set("messageRef", messageRef);
	}

	public final void setOperationRef(String operationRef) {
		set("operationRef", operationRef);
	}

}
