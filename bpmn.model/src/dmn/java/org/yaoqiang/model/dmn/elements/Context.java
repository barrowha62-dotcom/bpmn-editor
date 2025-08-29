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

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLElement;

public class Context extends Expression {

	private static final long serialVersionUID = -7410003937672105111L;

	public Context(XMLElement parent) {
		super(parent, "context");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new ContextEntries(this));
	}

	public final ContextEntries getContextEntries() {
		return (ContextEntries) get("contextEntries");
	}

	public final List<XMLElement> getContextEntryList() {
		return getContextEntries().sortElements().getXMLElements();
	}

	public final List<String> getParameters() {
		List<String> params = new ArrayList<String>();
		XMLElement p = parent.getParent();
		if (p instanceof FunctionDefinition) {
			params.addAll(((FunctionDefinition) p).getFormalParameterNames());
		} else if (p instanceof ContextEntry) {
			params.addAll(((ContextEntry) p).getParent().getParent().getParameters());
		}
		return params;
	}

	public final DecisionTable getDecisionTable() {
		for (XMLElement e : getContextEntryList()) {
			ContextEntry entry = (ContextEntry) e;
			Expression expression = entry.getExpression();
			if (expression instanceof Invocation) {
				return ((Invocation) expression).getDecisionTable();
			}
		}
		return null;
	}

}
