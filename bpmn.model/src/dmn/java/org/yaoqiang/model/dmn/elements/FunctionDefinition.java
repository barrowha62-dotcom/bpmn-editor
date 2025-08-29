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

public class FunctionDefinition extends Expression {

	private static final long serialVersionUID = -7623378905949718893L;

	private Expression expression = null;

	public FunctionDefinition(BusinessKnowledgeModel parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();

		add(new FormalParameters(this));
		add(new Expressions(this));
	}

	public BusinessKnowledgeModel getParent() {
		return (BusinessKnowledgeModel) parent;
	}

	public final FormalParameters getFormalParameters() {
		return (FormalParameters) get("formalParameters");
	}

	public final List<XMLElement> getFormalParameterList() {
		return getFormalParameters().getXMLElements();
	}

	public final List<String> getFormalParameterNames() {
		List<String> params = new ArrayList<String>();
		for (XMLElement p : getFormalParameterList()) {
			params.add(((InformationItem) p).getName());
		}
		return params;
	}

	public final String getFormalParameterType(String name) {
		for (XMLElement p : getFormalParameterList()) {
			if (name.equals(((InformationItem) p).getName())) {
				return ((InformationItem) p).getTypeRef();
			}
		}
		return null;
	}

	public final Expressions getExpressions() {
		return (Expressions) get("expressions");
	}

	public final Expression getExpression() {
		return (Expression) getExpressions().getFirstCollectionElement();
	}

	public final Expression createExpression(String type) {
		if (getExpression() == null) {
			getExpressions().setType(type);
			Expression expression = (Expression) getExpressions().generateNewElement();
			getExpressions().add(expression);
			return expression;
		} else {
			if (getExpression().toName().equals(type)) {
				return getExpression();
			} else {
				if (expression != null && expression.toName().equals(type)) {
					getExpressions().clear();
					getExpressions().add(expression);
					return expression;
				} else {
					expression = getExpression();
					getExpressions().clear();

					getExpressions().setType(type);
					Expression expression = (Expression) getExpressions().generateNewElement();
					getExpressions().add(expression);
					return expression;
				}
			}
		}
	}

}
