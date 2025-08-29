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

import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLElement;

/**
 * ResourceParameters
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ResourceParameters extends XMLCollectionElement {

	private static final long serialVersionUID = -350524650469673239L;

	public ResourceParameters(Resource parent) {
		super(parent, "resourceParameters");
	}

	public XMLElement generateNewElement() {
		ResourceParameter resourceParameter = new ResourceParameter(this);
		resourceParameter.setId(createId(((Resource) getParent()).getId() + "_P"));
		return resourceParameter;
	}
	
	public String getElementName() {
		return "resourceParameter";
	}
	
}
