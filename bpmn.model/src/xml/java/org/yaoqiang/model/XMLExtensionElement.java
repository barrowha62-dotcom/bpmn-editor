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
package org.yaoqiang.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;

import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;

/**
 * XMLExtensionElement
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class XMLExtensionElement extends XMLElement {

	private static final long serialVersionUID = 5355227492229205290L;

	private String namespace;

	protected LinkedHashMap<String, XMLElement> elements = new LinkedHashMap<String, XMLElement>();

	public XMLExtensionElement(XMLElement parent) {
		super(parent);
	}

	public XMLExtensionElement(XMLElement parent, String name) {
		super(parent, name);
	}

	public XMLExtensionElement(XMLElement parent, String name, String value) {
		super(parent, name, value);
	}

	public XMLExtensionElement generateNewExtensionElement() {
		XMLExtensionElement extElement = new XMLExtensionElement(this);
		extElement.addAttribute(new XMLAttribute(extElement, "id", createId()));
		extElement.addAttribute(new XMLAttribute(extElement, "name", "Extension"));
		return extElement;
	}

	public String getNamespace() {
		return namespace;
	}

	public void setNamespace(String namespace) {
		this.namespace = namespace;
	}

	public void addAttribute(XMLAttribute el) {
		elements.put(el.toName(), el);
	}

	public void addElement(XMLElement el) {
		int id = elements.size();
		while (contains(String.valueOf(id))) {
			id++;
		}
		elements.put(String.valueOf(id), el);
		el.setParent(this);
	}

	public void addChildElement(XMLExtensionElement el) {
		int id = elements.size();
		while (contains(String.valueOf(id))) {
			id++;
		}
		elements.put(String.valueOf(id), el);
		el.setParent(this);
	}

	public void removeChildElement(XMLExtensionElement el) {
		for (Entry<String, XMLElement> e : elements.entrySet()) {
			if (e.getValue() == el) {
				elements.remove(e.getKey());
				break;
			}
		}
	}

	public XMLElement getAttribute(String name) {
		return elements.get(name);
	}

	public void setAttribute(String name, String value) {
		XMLElement el = getAttribute(name);
		if (el == null) {
			el = new XMLAttribute(this, name);
			this.addAttribute((XMLAttribute) el);
		}
		el.setValue(value);
	}

	public XMLElement removeAttribute(String name) {
		return elements.remove(name);
	}

	public boolean contains(XMLExtensionElement el) {
		for (Entry<String, XMLElement> e : elements.entrySet()) {
			if (e.getValue() == el) {
				return true;
			}
		}
		return false;
	}

	public boolean contains(String id) {
		return elements.containsKey(id);
	}

	public List<XMLExtensionElement> getCustomChildElements() {
		List<XMLExtensionElement> children = new ArrayList<XMLExtensionElement>();
		for (XMLElement el : elements.values()) {
			if (el instanceof XMLExtensionElement && !el.toName().startsWith("yaoqiang:")) {
				children.add((XMLExtensionElement) el);
			}
		}
		return children;
	}

	public List<XMLExtensionElement> getChildElements(String name) {
		List<XMLExtensionElement> children = new ArrayList<XMLExtensionElement>();
		for (XMLElement el : elements.values()) {
			if (el instanceof XMLExtensionElement && (name == null || name.length() == 0 || name.equals(el.toName()))) {
				children.add((XMLExtensionElement) el);
			}
		}
		return children;
	}

	public XMLExtensionElement getChildElement(String name) {
		for (XMLElement el : elements.values()) {
			if (el instanceof XMLExtensionElement && el.toName().equals(name)) {
				return (XMLExtensionElement) el;
			}
		}
		return null;
	}

	public XMLElement getChildElement() {
		for (XMLElement el : elements.values()) {
			if (el instanceof XMLComplexElement || el instanceof XMLExtensionElement && !el.toName().startsWith("#")) {
				return el;
			}
		}
		return null;
	}

	public void removeChildElement() {
		for (Entry<String, XMLElement> e : elements.entrySet()) {
			if (e.getValue() instanceof XMLComplexElement || e.getValue() instanceof XMLExtensionElement) {
				elements.remove(e.getKey());
				break;
			}
		}
	}

	public List<XMLElement> toElements() {
		return new ArrayList<XMLElement>(elements.values());
	}

	public String createId() {
		String baseId = "";
		if (getParent() != null && getParent() instanceof BaseElement) {
			baseId = ((BaseElement) getParent()).getId();
		}
		int num = 1;
		String id = baseId + "_EXT_" + num;
		while (containExtensionElement(id)) {
			num++;
			id = baseId + "_EXT_" + num;
		}
		return id;
	}

	public XMLExtensionElement getCustomChildElement(String id) {
		for (XMLExtensionElement ext : getCustomChildElements()) {
			XMLAttribute attrId = (XMLAttribute) ext.getAttribute("id");
			if (attrId != null && attrId.toValue().equals(id)) {
				return ext;
			}
		}
		return null;
	}

	public boolean containExtensionElement(String id) {
		for (XMLExtensionElement ext : getCustomChildElements()) {
			XMLAttribute attrId = (XMLAttribute) ext.getAttribute("id");
			if (attrId != null && attrId.toValue().equals(id)) {
				return true;
			}
		}
		return false;
	}

	public String toValue() {
		XMLExtensionElement el = getChildElement("#text");
		if (el == null) {
			el = getChildElement("#cdata-section");
		}
		if (el == null) {
			return super.toValue();
		}
		return el.toValue();
	}

	public void setValue(String value) {
		XMLExtensionElement el = getChildElement("#text");
		if (el == null) {
			el = getChildElement("#cdata-section");
		}
		if (el == null) {
			super.setValue(value);
		} else {
			el.setValue(value);
		}
	}

	public boolean isEmpty() {
		boolean isEmpty = true;
		for (XMLElement el : elements.values()) {
			isEmpty = isEmpty && el.isEmpty();
		}
		isEmpty = isEmpty && value.trim().length() == 0;
		return isEmpty;
	}
}
