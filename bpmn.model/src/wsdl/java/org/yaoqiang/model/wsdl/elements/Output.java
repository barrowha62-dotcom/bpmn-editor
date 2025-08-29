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
package org.yaoqiang.model.wsdl.elements;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.wsdl.WSDLModelUtils;

public class Output extends WSDLBaseElement {

	private static final long serialVersionUID = -3953222821312331466L;

	public Output(XMLElement parent) {
		super(parent, "output");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "message"));
	}

	public final String getMessageName() {
		return get("message").toValue();
	}

	public final Message getMessage() {
		return WSDLModelUtils.getDefinitions(parent).getMessage(getMessageName());
	}

	public final void setMessage(String message) {
		set("message", message);
	}

}
