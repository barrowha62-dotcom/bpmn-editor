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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.yaoqiang.model.util.XMLModelUtils;
import org.yaoqiang.model.xsd.elements.Element;
import org.yaoqiang.model.xsd.elements.Schema;
import org.yaoqiang.model.xsd.elements.SimpleType;

/**
 * XMLComplexElement
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public abstract class XMLComplexElement extends XMLElement {

	private static final long serialVersionUID = 1186875544836671116L;

	private String namespace;

	protected LinkedHashMap<String, XMLElement> elements = new LinkedHashMap<String, XMLElement>();

	public XMLComplexElement(XMLElement parent) {
		super(parent);
		fillStructure();
	}

	public XMLComplexElement(XMLElement parent, String name) {
		super(parent, name);
		fillStructure();
	}

	protected abstract void fillStructure();

	public void set(String name, String value) {
		XMLElement el = get(name);
		if (el != null) {
			el.setValue(value);
		} else {
			throw new RuntimeException("No such element!");
		}
	}

	public void set(String name, XMLElement value) {
		value.setElementName(name);
		add(value);
	}

	public void add(XMLElement el) {
		if (el != null) {
			elements.put(el.toName(), el);
		}
	}

	public XMLElement remove(String name) {
		return elements.remove(name);
	}

	public boolean isEmpty() {
		boolean isEmpty = true;
		for (XMLElement el : elements.values()) {
			isEmpty = isEmpty && el.isEmpty();
		}
		isEmpty = isEmpty && (value == null || value.trim().length() == 0);
		return isEmpty;
	}

	public List<XMLElement> toElements() {
		return new ArrayList<XMLElement>(elements.values());
	}

	public List<XMLElement> getXMLElements() {
		List<XMLElement> els = new ArrayList<XMLElement>();
		for (XMLElement el : elements.values()) {
			if (!(el instanceof XMLAttribute)) {
				els.add(el);
			}
		}
		return els;
	}

	public List<XMLElement> getXMLAttributes() {
		List<XMLElement> attrs = new ArrayList<XMLElement>();
		for (XMLElement el : elements.values()) {
			if (el instanceof XMLAttribute) {
				attrs.add(el);
			}
		}
		return attrs;
	}

	public Map<String, String> getElementNames() {
		Map<String, String> names = new HashMap<String, String>();
		List<XMLElement> els = getXMLElements();
		for (XMLElement el : els) {
			String type = "";
			XMLElement typeEl = el.getElementType();
			if (typeEl instanceof Element) {
				Schema schema = XMLModelUtils.getSchema(typeEl);
				type = ((Element) typeEl).getType();
				SimpleType simpleType = schema.getSimpleType(type);
				if (simpleType != null) {
					type = simpleType.getRestriction().getBase();
				}
			}
			if (el instanceof XMLComplexElement) {
				Map<String, String> elns = ((XMLComplexElement) el).getElementNames();
				if (elns.isEmpty()) {
					names.put(el.toName(), type);
				} else {
					for (Entry<String, String> child : elns.entrySet()) {
						names.put(el.toName() + "." + child.getKey(), child.getValue());
					}
				}
			} else {
				names.put(el.toName(), type);
			}
		}
		return names;
	}

	public String getNamespace() {
		return namespace;
	}

	public void setNamespace(String namespace) {
		this.namespace = namespace;
	}

	public XMLElement get(String name) {
		return elements.get(name);
	}

	public boolean containsName(String name) {
		return elements.containsKey(name);
	}

	public Object clone() {
		XMLComplexElement d = (XMLComplexElement) super.clone();
		d.elements = new LinkedHashMap<String, XMLElement>();
		for (Map.Entry<String, XMLElement> entry : elements.entrySet()) {
			String key = new String(entry.getKey());
			XMLElement value = (XMLElement) entry.getValue().clone();
			value.setParent(d);
			d.elements.put(key, value);
		}
		return d;
	}

}
