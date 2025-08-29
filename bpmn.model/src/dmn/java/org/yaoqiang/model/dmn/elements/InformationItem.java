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
package org.yaoqiang.model.dmn.elements;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;

public class InformationItem extends NamedElement {

	private static final long serialVersionUID = 5898823667295182088L;

	private Object data = "";

	public InformationItem(XMLElement parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "typeRef"));
	}

	public final String getTypeRef() {
		return get("typeRef").toValue();
	}

	public final void setTypeRef(String typeRef) {
		set("typeRef", typeRef);
	}

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		if (data != null) {
			if (data instanceof String && data.toString().startsWith("\"") && data.toString().endsWith("\"")) {
				this.data = data.toString().substring(1, data.toString().length() - 1);
			} else {
				this.data = data;
			}
		}
	}

}
