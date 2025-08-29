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

import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElements;

/**
 * Resource
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Resource extends BaseElement implements RootElement {

	private static final long serialVersionUID = 7426848756771202611L;

	public Resource(RootElements parent) {
		super(parent, "resource");
	}

	protected void fillStructure() {
		XMLAttribute attrName = new XMLAttribute(this, "name");
		ResourceParameters refResourceParameters = new ResourceParameters(this);

		super.fillStructure();
		add(attrName);
		add(refResourceParameters);
	}
	
	public final String getName() {
		return get("name").toValue();
	}
	
	public final ResourceParameter getResourceParameter(String parameterId) {
		return (ResourceParameter) getResourceParameters().getCollectionElement(parameterId);
	}
	
	public final ResourceParameters getResourceParameters() {
		return (ResourceParameters) get("resourceParameters");
	}

	public final List<XMLElement> getResourceParameterList() {
		return getResourceParameters().getXMLElements();
	}
	
}
