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
package org.yaoqiang.model.wsdl.elements.http;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.wsdl.elements.Binding;

public class MimeContent extends XMLComplexElement {

	private static final long serialVersionUID = -6258639211303477177L;

	public MimeContent(XMLElement parent) {
		super(parent, "content");
	}

	protected void fillStructure() {
		XMLAttribute attrType = new XMLAttribute(this, "type");
		add(attrType);
	}

	public final String getType() {
		return get("type").toValue();
	}

	public final void setType(String type) {
		set("type", type);
	}

	public Binding getBinding() {
		XMLElement parent = getParent();
		while (!(parent instanceof Binding)) {
			parent = parent.getParent();
		}
		return (Binding) parent;
	}

}
