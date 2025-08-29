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
package org.yaoqiang.model.bpmn.elements.events;

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.common.Expression;

/**
 * ConditionalEventDefinition
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ConditionalEventDefinition extends EventDefinition {

	private static final long serialVersionUID = -1330595032707835365L;

	public ConditionalEventDefinition(XMLElement parent) {
		super(parent, "conditionalEventDefinition");
	}

	protected void fillStructure() {
		Expression refExpression = new Expression(this, "condition");

		super.fillStructure();
		add(refExpression);
	}
	
	public final String getConditionString() {
		return getConditionExpression().toValue();
	}
	
	public final Expression getConditionExpression() {
		return (Expression) get("condition");
	}
	
	public final void setConditionExpression(String expression) {
		getConditionExpression().setValue(expression);
	}
	
}
