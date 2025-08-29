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
package org.yaoqiang.model.bpmn.elements.process.activities;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;

/**
 * ResourceRole
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ResourceRole extends BaseElement {

	private static final long serialVersionUID = -8388038478904203285L;

	public ResourceRole(XMLElement parent) {
		super(parent, "resourceRole");
	}

	public ResourceRole(XMLElement parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "name"));
		add(new ResourceAssignTypes(this));
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final String getResourceRef() {
		if (getResourceAssignTypes().getChoosen().toName().equals("parameterAssignment")) {
			return ((XMLComplexElement) getResourceAssignTypes().getChoosen()).get("resourceRef").toValue();
		}
		return "";
	}

	public final ResourceAssignTypes getResourceAssignTypes() {
		return (ResourceAssignTypes) get("ResourceAssignTypes");
	}

	public final String getResourceAssignmentExpression() {
		XMLElement resource = getResourceAssignTypes().getChoosen();
		if (resource instanceof ResourceAssignmentExpression) {
			return ((ResourceAssignmentExpression) resource).getExpression();
		}
		return "";
	}

	public final void setName(String name) {
		set("name", name);
	}

}
