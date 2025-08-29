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

import java.io.Serializable;

/**
 * XMLElement
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public abstract class XMLElement implements Sortable, Cloneable, Serializable {

	private static final long serialVersionUID = 3445823614167230275L;

	protected String prefix;

	protected String name;

	protected String value;

	protected XMLElement parent;

	protected XMLElement elementType;

	protected boolean required = true;

	protected int order = -1;

	public XMLElement() {
		this(null, null, null);
	}

	public XMLElement(XMLElement parent) {
		this(parent, null, null);
	}

	public XMLElement(XMLElement parent, String name) {
		this(parent, name, null);
	}

	public XMLElement(XMLElement parent, String name, String value) {
		this.parent = parent;

		if (name == null) {
			this.name = getClass().getSimpleName();
		} else {
			this.name = name;
		}

		if (value == null) {
			this.value = new String();
		} else {
			this.value = value;
		}

	}

	public boolean isEmpty() {
		return !(value != null && value.trim().length() > 0);
	}

	public boolean isRequired() {
		return required;
	}

	public void setRequired(boolean required) {
		this.required = required;
	}

	public String getPrefix() {
		return prefix;
	}

	public void setPrefix(String prefix) {
		this.prefix = prefix;
	}

	public XMLElement getParent() {
		return parent;
	}

	public void setParent(XMLElement el) {
		this.parent = el;
	}

	public void setElementName(String name) {
		this.name = name;
	}

	public String toName() {
		return name;
	}

	public XMLElement getElementType() {
		return elementType;
	}

	public void setElementType(XMLElement elementType) {
		this.elementType = elementType;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String toValue() {
		return value;
	}

	public int getOrder() {
		return order;
	}

	public void setOrder(int order) {
		this.order = order;
	}

	public boolean equals(Object e) {
		if (this == e) {
			return true;
		}
		boolean equals = false;
		if (e != null && e instanceof XMLElement && e.getClass().equals(this.getClass())) {
			XMLElement el = (XMLElement) e;
			equals = this.name.equals(el.name);
			equals = equals && this.value.equals(el.value);
		}
		return equals;
	}

	public Object clone() {
		XMLElement d = null;
		try {
			d = (XMLElement) super.clone();
			d.name = new String(this.name);
			d.value = new String(this.value);
			d.parent = null;
		} catch (CloneNotSupportedException ex) {
		}
		return d;
	}
}
