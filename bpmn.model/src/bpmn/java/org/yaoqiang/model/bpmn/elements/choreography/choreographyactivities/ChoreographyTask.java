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
package org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities;

import java.util.List;

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElements;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;

/**
 * ChoreographyTask
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ChoreographyTask extends ChoreographyActivity {

	private static final long serialVersionUID = 4460476928419342628L;

	public ChoreographyTask(String name) {
		this((FlowElements) null);
		setName(name);
	}

	public ChoreographyTask(FlowElements parent) {
		super(parent, "choreographyTask");
	}

	protected void fillStructure() {
		XMLTextElements refMessageFlowRef = new XMLTextElements(this, "messageFlowRef");

		super.fillStructure();
		add(refMessageFlowRef);
	}

	public final XMLTextElements getMessageFlowRefs() {
		return (XMLTextElements) get("messageFlowRef");
	}

	public final List<XMLElement> getMessageFlowRefList() {
		return getMessageFlowRefs().getXMLElements();
	}

	public final void addMessageFlowRef(String messageFlowId) {
		XMLElement messageFlowRef = getMessageFlowRefs().generateNewElement();
		messageFlowRef.setValue(messageFlowId);
		getMessageFlowRefs().add(messageFlowRef);
	}

	public final void clearMessageFlowRefs() {
		getMessageFlowRefs().clear();
	}

}
