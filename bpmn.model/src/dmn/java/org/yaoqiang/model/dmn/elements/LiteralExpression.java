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

public class LiteralExpression extends Expression {

	private static final long serialVersionUID = 2633666680340267376L;

	public LiteralExpression(XMLElement parent) {
		super(parent, "literalExpression");
	}

	public LiteralExpression(XMLElement parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();

		add(new XMLAttribute(this, "expressionLanguage"));

		add(new ExpressionTypes(this));
	}

	public final XMLElement getExpression() {
		return ((ExpressionTypes) get("ExpressionTypes")).getChoosen();
	}

	public final String getExpressionString() {
		return ((ExpressionTypes) get("ExpressionTypes")).getExpression();
	}

	public final void setExpression(String expression) {
		((ExpressionTypes) get("ExpressionTypes")).setExpression(expression);
	}
	
	public String toString() {
		return getExpressionString().isEmpty() ? super.toString() : getExpressionString();
	}

}
