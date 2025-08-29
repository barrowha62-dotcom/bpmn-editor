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
package org.yaoqiang.model.wsdl.elements.soap;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;

public class Fault extends XMLComplexElement {

	private static final long serialVersionUID = -6258639211303477177L;

	public Fault(XMLElement parent) {
		super(parent, "fault");
	}

	protected void fillStructure() {
		XMLAttribute attrName = new XMLAttribute(this, "name");
		XMLAttribute attrUse = new XMLAttribute(this, "use");
		XMLAttribute attrEncodingStyle = new XMLAttribute(this, "encodingStyle");
		XMLAttribute attrNamespace = new XMLAttribute(this, "namespace");

		add(attrName);
		add(attrUse);
		add(attrEncodingStyle);
		add(attrNamespace);
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final String getUse() {
		return get("use").toValue();
	}

	public final void setName(String name) {
		set("name", name);
	}

	public final void setUse(String use) {
		set("use", use);
	}
}
