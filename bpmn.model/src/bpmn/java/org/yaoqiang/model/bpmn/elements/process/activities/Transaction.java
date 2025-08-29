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
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;

/**
 * Transaction
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Transaction extends SubProcess {

	private static final long serialVersionUID = 5728943115540481916L;

	public Transaction(String name) {
		this((FlowElements) null);
		setName(name);
	}

	public Transaction(FlowElements parent) {
		super(parent, "transaction");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "method", "##Compensate"));
	}

	public final String getMethod() {
		return getMethodAttribute().toValue();
	}

	public final XMLAttribute getMethodAttribute() {
		return (XMLAttribute) get("method");
	}

	public final void setMethod(String method) {
		getMethodAttribute().setValue(method);
	}

}
