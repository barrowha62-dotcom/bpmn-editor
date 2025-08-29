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
package org.yaoqiang.model.bpmn.elements.process.activities;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.bpmn.elements.core.common.Expression;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;

/**
 * AdHocSubProcess
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class AdHocSubProcess extends SubProcess {

	private static final long serialVersionUID = -5004402258221006492L;

	public class Ordering {
		public static final String PARALLEL = "Parallel";
		public static final String SEQUENTIAL = "Sequential";
	}

	public AdHocSubProcess(String name) {
		this((FlowElements) null);
		setName(name);
	}

	public AdHocSubProcess(FlowElements parent) {
		super(parent, "adHocSubProcess");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "cancelRemainingInstances", Boolean.TRUE.toString()));
		add(new XMLAttribute(this, "ordering", AdHocSubProcess.Ordering.PARALLEL));
		add(new Expression(this, "completionCondition"));
	}

	public final String getOrdering() {
		return getOrderingAttribute().toValue();
	}

	public final XMLAttribute getOrderingAttribute() {
		return (XMLAttribute) get("ordering");
	}

	public final boolean isCancelRemainingInstances() {
		return Boolean.parseBoolean(get("cancelRemainingInstances").toValue());
	}

	public final String getConditionString() {
		return getCompletionCondition().toValue();
	}

	public final Expression getCompletionCondition() {
		return (Expression) get("completionCondition");
	}

	public final void setCompletionCondition(String expression) {
		getCompletionCondition().setValue(expression);
	}

}
