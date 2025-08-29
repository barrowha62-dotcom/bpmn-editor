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

import java.util.List;
import java.util.Map.Entry;

/**
 * XMLTextElements
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class XMLTextElements extends XMLCollectionElement {

	private static final long serialVersionUID = -6521651237387856152L;

	protected String textElement = "";

	public XMLTextElements(XMLComplexElement parent, String name) {
		super(parent, name);
		this.textElement = name;
	}

	public XMLElement generateNewElement() {
		return new XMLTextElement(this, textElement);
	}

	public void addValues(List<XMLElement> values) {
		if (values != null && values.size() > 0) {
			for (XMLElement value : values) {
				XMLElement el = generateNewElement();
				if (value instanceof XMLComplexElement && ((XMLComplexElement) value).get("id") != null) {
					el.setValue(((XMLComplexElement) value).get("id").toValue());
				} else {
					el.setValue(value.toValue());
				}
				add(el);
			}
		}
	}

	public void add(XMLElement el) {
		if (el == null || contains(el.toValue())) {
			return;
		}
		elements.put(el.toValue(), el);
	}

	public XMLElement remove(String value) {
		for (Entry<String, XMLElement> e : elements.entrySet()) {
			if (e.getKey().equals(value)) {
				return elements.remove(e.getKey());
			}
		}
		return null;
	}

	public String getElementName() {
		return textElement;
	}

}
