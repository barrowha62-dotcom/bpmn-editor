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
import org.yaoqiang.model.XMLExtensionElement;

/**
 * ComplexType
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ComplexType extends XMLComplexElement {

	private static final long serialVersionUID = -630807109952152134L;

	public ComplexType(XMLElement parent) {
		super(parent, "complexType");
	}

	protected void fillStructure() {
		add(new XMLAttribute(this, "name"));
		add(new Annotations(this));
		add(new GroupElement(this));
		add(new Attributes(this));
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final Annotations getAnnotations() {
		return (Annotations) get("annotations");
	}

	public final XMLExtensionElement getAppInfo() {
		Annotation annotation = (Annotation) getAnnotations().getFirstCollectionElement();
		if (annotation != null) {
			return annotation.getAppInfo();
		}
		return null;
	}

	public final String getPropertyEditor(String element) {
		XMLExtensionElement appInfo = getAppInfo();
		if (appInfo != null) {
			XMLExtensionElement propertyEditorEl = appInfo.getChildElement("propertyEditor");
			if (propertyEditorEl != null) {
				String editorName = propertyEditorEl.getAttribute("name").toValue();
				for (String el : propertyEditorEl.toValue().split(",")) {
					if (el.trim().equals(element)) {
						return editorName;
					}
				}
			}
		}
		return "";
	}

	public List<Element> getElements() {
		List<Element> els = new ArrayList<Element>();
		for (XMLElement el : getXMLElements()) {
			if (el instanceof GroupElement) {
				els.addAll(((GroupElement) el).getElements());
			}
		}
		return els;
	}

	public List<Attribute> getAttributes() {
		List<Attribute> attrs = new ArrayList<Attribute>();
		for (XMLElement attr : getXMLElements()) {
			if (attr instanceof Attributes) {
				attrs.addAll(((Attributes) attr).getAttributes());
			}
		}
		return attrs;
	}

	public final boolean isCollectionElement() {
		return false;
	}

	public final boolean isCollectionContainer() {
		return getElements().size() == 1 ? getElements().get(0).isCollectionElement() : false;
	}

	public final Element getCollectionElement() {
		if (isCollectionContainer()) {
			return getElements().get(0);
		}
		return null;
	}

	public String toString() {
		return getName();
	}

}
