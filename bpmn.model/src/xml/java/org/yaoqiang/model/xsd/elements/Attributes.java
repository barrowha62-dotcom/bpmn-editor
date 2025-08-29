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

import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLElement;

/**
 * Attributes
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Attributes extends XMLCollectionElement {

	private static final long serialVersionUID = 1013316787970583392L;

	public Attributes(XMLElement parent) {
		super(parent);
	}

	public XMLElement generateNewElement() {
		return new Attribute(this);
	}

	public String getElementName() {
		return "attribute";
	}

	public List<Attribute> getAttributes() {
		List<Attribute> attrs = new ArrayList<Attribute>();
		for (XMLElement el : getXMLElements()) {
			attrs.add((Attribute) el);
		}
		return attrs;
	}
}
