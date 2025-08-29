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
package org.yaoqiang.bpmn.editor.panels.ls;

import java.util.ArrayList;
import java.util.List;

import org.fife.ui.autocomplete.CompletionProvider;
import org.fife.ui.autocomplete.FunctionCompletion;
import org.yaoqiang.model.XMLElement;

public class XMLMethodCompletion extends FunctionCompletion {

	public XMLMethodCompletion(CompletionProvider provider, XMLElement xml, String name, String returnType) {
		super(provider, name, returnType);
		List<Parameter> params = new ArrayList<Parameter>();
		if (name.equals("get")) {
			params.add(new XMLParameter(xml, "String", "elementName"));
		} else if (name.equals("set")) {
			params.add(new XMLParameter(xml, "String", "elementName"));
			params.add(new XMLParameter(xml, "XMLElement", "element"));
		} else if (name.equals("add")) {
			params.add(new XMLParameter(xml, "XMLElement", "element"));
		}
		setParams(params);
	}

	public String toString() {
		StringBuilder sb = new StringBuilder();

		sb.append(getName());

		sb.append("(");
		for (int i = 0; i < getParamCount(); i++) {
			if (i > 0) {
				sb.append(", ");
			}
			Parameter param = getParam(i);
			sb.append(param.toString());
		}
		sb.append(")");

		if (getType() != null) {
			sb.append(" : ").append(getType());
		}

		return sb.toString();
	}
}
