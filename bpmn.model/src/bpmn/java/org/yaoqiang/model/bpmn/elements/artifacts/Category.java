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

import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElements;

/**
 * Category
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Category extends BaseElement implements RootElement {

	private static final long serialVersionUID = 2173333922826352726L;

	public Category(RootElements parent) {
		super(parent, "category");
	}

	protected void fillStructure() {
		XMLAttribute attrName = new XMLAttribute(this, "name");
		CategoryValues refCategoryValues = new CategoryValues(this);

		super.fillStructure();
		add(attrName);
		add(refCategoryValues);
	}

	public final String getName() {
		return get("name").toValue();
	}
	
	public final CategoryValues getCategoryValues() {
		return (CategoryValues) get("categoryValues");
	}

	public final List<XMLElement> getCategoryValueList() {
		return getCategoryValues().getXMLElements();
	}
	
	public final CategoryValue getCategoryValue(String id) {
		return (CategoryValue) getCategoryValues().getCollectionElement(id);
	}
	
	public final CategoryValue addCategoryValue(String value) {
		CategoryValue categoryValue = (CategoryValue) getCategoryValues().generateNewElement();
		categoryValue.setValue(value);
		getCategoryValues().add(categoryValue);
		return categoryValue;
	}
}
