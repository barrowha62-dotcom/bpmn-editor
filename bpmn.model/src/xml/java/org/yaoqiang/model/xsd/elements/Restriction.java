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

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;

/**
 * Restriction
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Restriction extends XMLComplexElement {

	private static final long serialVersionUID = 4286134851414728588L;

	public Restriction(XMLElement parent) {
		super(parent, "restriction");
	}

	protected void fillStructure() {
		add(new XMLAttribute(this, "base"));
		add(new Enumerations(this));
	}

	public final String getBase() {
		return get("base").toValue();
	}

	public final Enumerations getEnumerations() {
		return (Enumerations) get("Enumerations");
	}

	public final List<String> getEnumerationValues() {
		List<String> values = new ArrayList<String>();
		for (XMLElement el : getEnumerations().getXMLElements()) {
			Enumeration e = (Enumeration) el;
			values.add(e.getValue());
		}
		return values;
	}

}
