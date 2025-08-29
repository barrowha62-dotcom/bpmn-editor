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
package org.yaoqiang.model.xsd.elements;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;

/**
 * Enumeration
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Enumeration extends XMLComplexElement {

	private static final long serialVersionUID = 4286134851314728588L;

	public Enumeration(XMLElement parent) {
		super(parent, "enumeration");
	}

	protected void fillStructure() {
		add(new XMLAttribute(this, "value"));
	}

	public final String getValue() {
		return get("value").toValue();
	}

}
