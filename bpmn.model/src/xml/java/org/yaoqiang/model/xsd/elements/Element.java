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
import org.yaoqiang.model.util.XMLModelUtils;

/**
 * Element
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Element extends XMLComplexElement {

	private static final long serialVersionUID = 6075947508360501110L;

	public Element(XMLElement parent) {
		super(parent, "element");
	}

	protected void fillStructure() {
		add(new XMLAttribute(this, "name"));
		add(new XMLAttribute(this, "type"));
		add(new XMLAttribute(this, "minOccurs"));
		add(new XMLAttribute(this, "maxOccurs"));
		add(new ComplexType(this));
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final String getType() {
		return get("type").toValue();
	}

	public final String getMinOccurs() {
		return get("minOccurs").toValue();
	}

	public final boolean isCollectionElement() {
		return get("maxOccurs").toValue().equals("unbounded");
	}

	public final boolean isSingleElement() {
		return !get("maxOccurs").toValue().equals("unbounded");
	}

	public final boolean isSimpleElement() {
		String type = getType();
		if (type.isEmpty()) {
			return getComplexType().isEmpty();
		} else {
			Schema schema = XMLModelUtils.getSchema(this);
			ComplexType complexType = schema.getComplexType(type);
			return complexType == null;
		}
	}

	public final boolean isCollectionContainer() {
		ComplexType type = XMLModelUtils.getSchemaComplexType(this);
		return type == null ? false : type.isCollectionContainer();
	}

	public final Element getCollectionElement() {
		if (isCollectionContainer()) {
			ComplexType type = XMLModelUtils.getSchemaComplexType(this);
			return type.getElements().get(0);
		}
		return null;
	}

	public final ComplexType getComplexType() {
		return (ComplexType) get("complexType");
	}

	public String toString() {
		return getName();
	}

}
