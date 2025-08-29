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
package org.yaoqiang.model.dmn.elements;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.XMLTextElement;

public abstract class DMNElement extends XMLComplexElement {

	private static final long serialVersionUID = 4476916151885053944L;

	public DMNElement(XMLElement parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		add(new XMLAttribute(this, "id"));
		add(new XMLAttribute(this, "label"));
		add(new XMLTextElement(this, "description"));
		add(new XMLExtensionElement(this, "extensionElements"));
	}

	public final String getId() {
		return get("id").toValue();
	}

	public final String getLabel() {
		return get("label").toValue();
	}

	public final String getDescription() {
		return get("description").toValue();
	}

	public final XMLExtensionElement getExtensionElements() {
		return (XMLExtensionElement) get("extensionElements");
	}

	public final void setId(String id) {
		set("id", id);
	}

	public boolean equals(Object e) {
		boolean equals = super.equals(e);
		if (equals) {
			DRGElement el = (DRGElement) e;
			equals = getId().equals(el.getId());
		}
		return equals;
	}

	public String toString() {
		return getLabel().isEmpty() ? getId() : getLabel();
	}
}
