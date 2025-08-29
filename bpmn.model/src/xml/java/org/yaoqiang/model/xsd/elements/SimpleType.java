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
 * SimpleType
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class SimpleType extends XMLComplexElement {

	private static final long serialVersionUID = -630807109952352134L;

	public SimpleType(XMLElement parent) {
		super(parent, "simpleType");
	}

	protected void fillStructure() {
		add(new XMLAttribute(this, "name"));
		add(new Restriction(this));
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final Restriction getRestriction() {
		return (Restriction) get("restriction");
	}

	public String toString() {
		return getName();
	}

}
