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
package org.yaoqiang.model.bpmn.elements.artifacts;

import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLElement;

/**
 * CategoryValues
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class CategoryValues extends XMLCollectionElement {

	private static final long serialVersionUID = 4967110588087051460L;

	public CategoryValues(Category parent) {
		super(parent, "categoryValues");
	}

	public Category getParent() {
		return (Category) parent;
	}

	public XMLElement generateNewElement() {
		CategoryValue categoryValue = new CategoryValue(this);
		categoryValue.setId(createId(getParent().getId()));
		return categoryValue;
	}

	public String getElementName() {
		return "categoryValue";
	}

}
