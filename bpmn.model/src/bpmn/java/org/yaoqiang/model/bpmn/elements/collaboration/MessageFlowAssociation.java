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
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;

/**
 * MessageFlowAssociation
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class MessageFlowAssociation extends BaseElement {

	private static final long serialVersionUID = 2934306729168807597L;

	public MessageFlowAssociation(MessageFlowAssociations parent) {
		super(parent, "messageFlowAssociation");
	}

	protected void fillStructure() {
		XMLAttribute attrInnerMessageFlowRef = new XMLAttribute(this, "innerMessageFlowRef");
		XMLAttribute attrOuterMessageFlowRef = new XMLAttribute(this, "outerMessageFlowRef");

		super.fillStructure();
		add(attrInnerMessageFlowRef);
		add(attrOuterMessageFlowRef);
	}

	public MessageFlowAssociations getParent() {
		return (MessageFlowAssociations) parent;
	}

}
