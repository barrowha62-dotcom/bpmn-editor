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

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;

/**
 * MessageFlow
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class MessageFlow extends BaseElement {

	private static final long serialVersionUID = -4531890796143930465L;

	public MessageFlow(MessageFlows parent) {
		super(parent, "messageFlow");
	}

	protected void fillStructure() {
		XMLAttribute attrName = new XMLAttribute(this, "name");
		XMLAttribute attrSourceRef = new XMLAttribute(this, "sourceRef");
		XMLAttribute refTargetRef = new XMLAttribute(this, "targetRef");
		XMLAttribute refMessageRef = new XMLAttribute(this, "messageRef");

		super.fillStructure();
		add(attrName);
		add(attrSourceRef);
		add(refTargetRef);
		add(refMessageRef);
	}

	public MessageFlows getParent() {
		return (MessageFlows) parent;
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final String getSourceRef() {
		return get("sourceRef").toValue();
	}

	public final String getTargetRef() {
		return get("targetRef").toValue();
	}

	public final String getMessageRef() {
		return get("messageRef").toValue();
	}

	public final XMLElement getSourceElement() {
		if (parent != null) {
			Definitions definitions = BPMNModelUtils.getDefinitions(parent);
			XMLElement source = definitions.getParticipant(getSourceRef());
			if (source != null) {
				return source;
			}
			for (BPMNProcess p : definitions.getProcesses()) {
				source = BPMNModelUtils.getFlowElement(p, getSourceRef());
				if (source != null) {
					return source;
				}
			}
		}
		return null;
	}

	public final XMLElement getTargetElement() {
		if (parent != null) {
			Definitions definitions = BPMNModelUtils.getDefinitions(parent);
			XMLElement target = definitions.getParticipant(getTargetRef());
			if (target != null) {
				return target;
			}
			for (BPMNProcess p : definitions.getProcesses()) {
				target = BPMNModelUtils.getFlowElement(p, getTargetRef());
				if (target != null) {
					return target;
				}
			}
		}
		return null;
	}

	public final void setName(String name) {
		set("name", name);
	}

	public final void setSourceRef(String sourceRef) {
		set("sourceRef", sourceRef);
	}

	public final void setTargetRef(String targetRef) {
		set("targetRef", targetRef);
	}

	public final void setMessageRef(String messageRef) {
		set("messageRef", messageRef);
	}

	public String toString() {
		return "[" + getSourceElement() + " --> " + getTargetElement() + "]";
	}

}
