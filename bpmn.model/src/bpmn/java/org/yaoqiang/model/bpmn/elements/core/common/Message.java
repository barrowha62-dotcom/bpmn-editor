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

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElements;

/**
 * Message
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Message extends BaseElement implements RootElement {

	private static final long serialVersionUID = 7469115946905538730L;

	public Message() {
		this((RootElements) null);
	}

	public Message(RootElements parent) {
		super(parent, "message");
	}

	protected void fillStructure() {
		XMLAttribute attrName = new XMLAttribute(this, "name");
		XMLAttribute attrItemRef = new XMLAttribute(this, "itemRef");

		super.fillStructure();
		add(attrName);
		add(attrItemRef);
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final String getItemRef() {
		return get("itemRef").toValue();
	}

	public final String getItemStructureRef() {
		ItemDefinition itemDefinition = (ItemDefinition) BPMNModelUtils.getDefinitions(this).getRootElement(getItemRef());
		if (itemDefinition == null) {
			return getItemRef();
		}
		return itemDefinition.getStructureRef();
	}

	public final void setName(String name) {
		set("name", name);
	}

	public final void setItemRef(String itemRef) {
		set("itemRef", itemRef);
	}

	public boolean isGraphicalElement() {
		return getId().startsWith("_");
	}

}
