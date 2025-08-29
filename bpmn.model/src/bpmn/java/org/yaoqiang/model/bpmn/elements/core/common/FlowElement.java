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
package org.yaoqiang.model.bpmn.elements.core.common;

import java.util.HashSet;
import java.util.Set;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElements;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.process.Auditing;
import org.yaoqiang.model.bpmn.elements.process.Monitoring;

/**
 * FlowElement
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public abstract class FlowElement extends BaseElement {

	private static final long serialVersionUID = -7253844312084888055L;

	public FlowElement(FlowElements parent) {
		super(parent);
	}

	public FlowElement(FlowElements parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "name"));
		add(new Auditing(this));
		add(new Monitoring(this));
		add(new XMLTextElements(this, "categoryValueRef"));
	}

	public FlowElements getParent() {
		return (FlowElements) parent;
	}

	public String getName() {
		return get("name").toValue();
	}

	public final XMLTextElements getCategoryValueRefs() {
		return (XMLTextElements) get("categoryValueRef");
	}

	public final Set<String> getCategoryValueRefSet() {
		Set<String> refs = new HashSet<String>();
		for (XMLElement element : getCategoryValueRefs().getXMLElements()) {
			refs.add(element.toValue());
		}
		return refs;
	}

	public final void setName(String name) {
		set("name", name);
	}

	public final XMLTextElements setCategoryValueRefs(XMLTextElements categoryValueRefs) {
		getCategoryValueRefs().clear();
		if (categoryValueRefs != null) {
			getCategoryValueRefs().addAll(categoryValueRefs.getXMLElements());
		}
		return categoryValueRefs;
	}

	public final void addCategoryValueRef(String categoryValueId) {
		XMLElement categoryValueRef = getCategoryValueRefs().generateNewElement();
		categoryValueRef.setValue(categoryValueId);
		getCategoryValueRefs().add(categoryValueRef);
	}

	public void removeCategoryValueRef(String categoryValueId) {
		getCategoryValueRefs().remove(categoryValueId);
	}

	public boolean isGraphicalElement() {
		return true;
	}

}
