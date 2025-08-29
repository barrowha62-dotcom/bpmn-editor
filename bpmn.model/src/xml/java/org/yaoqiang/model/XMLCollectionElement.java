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
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * XMLCollectionElement
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public abstract class XMLCollectionElement extends XMLElement {

	private static final long serialVersionUID = 9160911581152577075L;

	protected LinkedHashMap<String, XMLElement> elements = new LinkedHashMap<String, XMLElement>();

	public XMLCollectionElement(XMLElement parent) {
		super(parent);
	}

	public XMLCollectionElement(XMLElement parent, String name) {
		super(parent, name);
	}

	public abstract XMLElement generateNewElement();

	public abstract String getElementName();

	public void set(String name, String value) {
		XMLElement el = get(name);
		if (el != null) {
			el.setValue(value);
		} else {
			throw new RuntimeException("No such element!");
		}
	}

	public void add(XMLElement el) {
		if (el == null) {
			return;
		}
		for (XMLElement e : elements.values()) {
			if (e == el) {
				return;
			}
		}
		if (el instanceof XMLComplexElement && ((XMLComplexElement) el).get("id") != null && !((XMLComplexElement) el).get("id").toValue().equals("")) {
			elements.put(((XMLComplexElement) el).get("id").toValue(), el);
		} else if (el instanceof XMLComplexElement && ((XMLComplexElement) el).get("name") != null
				&& !((XMLComplexElement) el).get("name").toValue().equals("")) {
			elements.put(((XMLComplexElement) el).get("name").toValue(), el);
		} else {
			int id = elements.size();
			while (contains(String.valueOf(id))) {
				id++;
			}
			elements.put(String.valueOf(id), el);
		}
		el.setParent(this);
		if (el.getOrder() > -1) {
			sortElements();
		}
	}

	public void addAll(List<XMLElement> els) {
		if (els != null && els.size() > 0) {
			for (XMLElement el : els) {
				add(el);
			}
		}
	}

	public XMLElement remove(String id) {
		return elements.remove(id);
	}

	public XMLElement removeCollectionElement(XMLElement el) {
		return elements.remove(getCollectionElementId(el));
	}

	public XMLElement getCollectionElement(String id) {
		for (XMLElement ce : elements.values()) {
			if (((XMLComplexElement) ce).get("id").toValue().equals(id)) {
				return ce;
			}
		}
		return null;
	}

	public XMLElement getCollectionElementByOrder(int order) {
		for (XMLElement ce : elements.values()) {
			if (ce.getOrder() == order) {
				return ce;
			}
		}
		return null;
	}

	public String getCollectionElementId(XMLElement el) {
		for (Entry<String, XMLElement> e : elements.entrySet()) {
			if (e.getValue() == el) {
				return e.getKey();
			}
		}
		return null;
	}

	public XMLElement getFirstCollectionElement() {
		for (XMLElement ce : elements.values()) {
			return ce;
		}
		return null;
	}

	public int size() {
		return elements.size();
	}

	public void clear() {
		elements.clear();
	}

	public boolean isEmpty() {
		boolean isEmpty = true;
		for (XMLElement el : elements.values()) {
			isEmpty = isEmpty && el.isEmpty();
		}
		return (elements.size() == 0) ? true : isEmpty;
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

	public List<XMLElement> getSortedXMLElements() {
		List<Map.Entry<String, XMLElement>> entries = new ArrayList<Map.Entry<String, XMLElement>>(elements.entrySet());
		Collections.sort(entries, new Comparator<Map.Entry<String, XMLElement>>() {
			public int compare(Map.Entry<String, XMLElement> el1, Map.Entry<String, XMLElement> el2) {
				if (el1.getValue() instanceof XMLAttribute || el2.getValue() instanceof XMLAttribute) {
					return 0;
				}
				if (el1.getValue().isEmpty()) {
					return 1;
				}
				if (el2.getValue().isEmpty()) {
					return -1;
				}
				return 0;
			}
		});
		elements.clear();
		for (Map.Entry<String, XMLElement> entry : entries) {
			elements.put(entry.getKey(), entry.getValue());
		}
		return getXMLElements();
	}

	public XMLCollectionElement sortElements() {
		if (size() > 0 && getFirstCollectionElement().getOrder() < 0) {
			setElementOrders();
			return this;
		}
		List<Map.Entry<String, XMLElement>> entries = new ArrayList<Map.Entry<String, XMLElement>>(elements.entrySet());
		Collections.sort(entries, new Comparator<Map.Entry<String, XMLElement>>() {
			public int compare(Map.Entry<String, XMLElement> el1, Map.Entry<String, XMLElement> el2) {
				return el1.getValue().getOrder() - el2.getValue().getOrder();
			}
		});
		elements.clear();
		for (Map.Entry<String, XMLElement> entry : entries) {
			elements.put(entry.getKey(), entry.getValue());
		}
		return this;
	}

	public void setElementOrders() {
		int order = 0;
		for (XMLElement el : elements.values()) {
			el.setOrder(order);
			order++;
		}
	}

	public String createId(String baseId) {
		int num = 1;
		String id = baseId + "_" + num;
		while (getCollectionElement(id) != null) {
			num++;
			id = baseId + "_" + num;
		}
		return id;
	}

	public XMLElement get(String name) {
		return elements.get(name);
	}

	public boolean contains(String id) {
		return elements.containsKey(id);
	}

	public Object clone() {
		XMLCollectionElement d = (XMLCollectionElement) super.clone();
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
