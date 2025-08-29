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
package org.yaoqiang.model.elements;

import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;

/**
 * Imports
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Imports extends XMLCollectionElement {

	private static final long serialVersionUID = 6145917051239297281L;

	public Imports(XMLComplexElement parent) {
		super(parent, "imports");
	}

	public XMLElement generateNewElement() {
		return new Import(this);
	}

	public String getElementName() {
		return "import";
	}

	public void add(XMLElement el) {
		if (el == null) {
			return;
		}
		elements.put(((Import) el).getLocation(), el);
		el.setParent(this);
	}

	public XMLElement getCollectionElement(String location) {
		for (XMLElement ce : elements.values()) {
			if (((Import) ce).getLocation().equals(location)) {
				return ce;
			}
		}
		return null;
	}
}
