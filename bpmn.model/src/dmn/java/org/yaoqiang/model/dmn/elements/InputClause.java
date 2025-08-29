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

import org.yaoqiang.model.XMLElement;

public class InputClause extends DMNElement {

	private static final long serialVersionUID = -2004906097188973519L;

	private Object data = "";

	public InputClause(Inputs parent) {
		super(parent, "input");
		setOrder(parent.size());
	}

	protected void fillStructure() {
		super.fillStructure();

		add(new LiteralExpression(this, "inputExpression"));
		add(new UnaryTests(this, "inputValues"));
	}

	public Inputs getParent() {
		return (Inputs) parent;
	}

	public final XMLElement getInputExpression() {
		return ((LiteralExpression) get("inputExpression")).getExpression();
	}

	public final String getInputExpressionString() {
		return ((LiteralExpression) get("inputExpression")).getExpressionString();
	}

	public final XMLElement getInputValues() {
		return ((UnaryTests) get("inputValues")).get("text");
	}

	public final String getInputValuesString() {
		return getInputValues().toValue();
	}

	public final String getTypeRef() {
		return getParent().getParent().getInputExpressionType(getInputExpressionString());
	}

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
	}

	public String toString() {
		return getLabel().isEmpty() ? getInputExpressionString() : getLabel();
	}

}
