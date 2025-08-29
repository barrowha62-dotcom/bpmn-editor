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

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLFactoryElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;

/**
 * ResourceRoles
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ResourceRoles extends XMLFactoryElement {

	private static final long serialVersionUID = -7250808834281038332L;

	public ResourceRoles(XMLElement parent) {
		super(parent, "resources");
	}
	
	public XMLElement generateNewElement() {
		ResourceRole resource = new ResourceRole(this);
		resource.setId(createId(((BaseElement) getParent()).getId() + "_RES"));
		if (type.equals("performer")) {
			resource.setElementName("performer");
			return resource;
		} else if (type.equals("humanPerformer")) {
			resource.setElementName("humanPerformer");
			return resource;
		} else if (type.equals("potentialOwner")) {
			resource.setElementName("potentialOwner");
			return resource;
		} else if (type.equals("resourceRole")) {
			resource.setElementName("resourceRole");
			return resource;
		} else {
			return null;
		}
	}

}
