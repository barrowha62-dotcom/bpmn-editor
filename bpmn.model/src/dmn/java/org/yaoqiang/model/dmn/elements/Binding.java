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

import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.dmn.DMNModelUtils;

public class Binding extends XMLComplexElement {

	private static final long serialVersionUID = 1820499608053793232L;

	private Object data = "";

	public Binding(Bindings parent) {
		super(parent, "binding");
	}

	protected void fillStructure() {
		add(new InformationItem(this, "parameter"));
		add(new Expressions(this));
	}

	public final Bindings getParent() {
		return (Bindings) parent;
	}

	public final String getParameter() {
		return ((InformationItem) get("parameter")).getName();
	}

	public final void setParameter(String parameter) {
		((InformationItem) get("parameter")).setName(parameter);
	}

	public final Expression getExpression() {
		return (Expression) ((Expressions) get("expressions")).getFirstCollectionElement();
	}

	public final String getExpressionString() {
		Expression expression = getExpression();
		if (expression instanceof LiteralExpression) {
			return ((LiteralExpression) expression).getExpressionString();
		}
		return null;
	}

	public String getParameterType() {
		return getParent().getParent().getBindingParameterType(getParameter());
	}

	public final Decision getBindingDecision() {
		Expression expression = getExpression();
		if (expression instanceof LiteralExpression) {
			String name = ((LiteralExpression) expression).getExpressionString();
			for (Decision d : DMNModelUtils.getParentDecision(this).getRequiredDecisions()) {
				if (d.getName().equals(name)) {
					return d;
				}
			}
		}
		return null;
	}

	public final Expression createExpression() {
		Expressions expressions = (Expressions) get("expressions");
		expressions.setType(Expressions.TYPE_LITERAL_EXPRESSION);
		Expression expression = (Expression) expressions.generateNewElement();
		expressions.add(expression);
		return expression;
	}

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
	}

}
