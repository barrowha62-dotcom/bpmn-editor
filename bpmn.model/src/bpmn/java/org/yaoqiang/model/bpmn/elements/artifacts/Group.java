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
package org.yaoqiang.model.bpmn.elements.artifacts;

import org.yaoqiang.model.XMLAttribute;

/**
 * Group
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Group extends Artifact {

	private static final long serialVersionUID = -6736173377709697906L;

	public Group() {
		this((Artifacts) null);
	}
	
	public Group(Artifacts parent) {
		super(parent, "group");
	}

	protected void fillStructure() {
		XMLAttribute attrCategoryValueRef = new XMLAttribute(this, "categoryValueRef");

		super.fillStructure();
		add(attrCategoryValueRef);
	}

	public Artifacts getParent() {
		return (Artifacts) parent;
	}
	
	public final String getCategoryValueRef() {
		return get("categoryValueRef").toValue();
	}

	public final void setCategoryValueRef(String id) {
		set("categoryValueRef", id);
	}
	
}
