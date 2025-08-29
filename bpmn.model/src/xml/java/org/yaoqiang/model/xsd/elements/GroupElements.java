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

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLFactoryElement;

public class GroupElements extends XMLFactoryElement {

	private static final long serialVersionUID = -6708741937956527726L;

	public static final String TYPE_ANNOTATION = "annotation";

	public static final String TYPE_ELEMENT = "element";

	public GroupElements(XMLElement parent, String name) {
		super(parent, name);
	}

	@Override
	public XMLElement generateNewElement() {
		if (type.equals(TYPE_ANNOTATION)) {
			return new Annotation(this);
		} else if (type.equals(TYPE_ELEMENT)) {
			return new Element(this);
		} else {
			return new GroupElements(this, type);
		}
	}

	public List<Element> getElements() {
		List<Element> els = new ArrayList<Element>();
		for (XMLElement el : super.getXMLElements()) {
			if (el instanceof GroupElements) {
				els.addAll(((GroupElements) el).getElements());
			} else if (el instanceof Element) {
				els.add((Element) el);
			}
		}
		return els;
	}

}
