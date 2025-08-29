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

import java.util.List;

import org.yaoqiang.model.XMLElement;

public class BindingOperation extends WSDLBaseElement {

	private static final long serialVersionUID = 7034436544412423591L;

	public BindingOperation(XMLElement parent) {
		super(parent, "operation");
	}

	protected void fillStructure() {
		super.fillStructure();
		OperationOperation refOperation = new OperationOperation(this);
		BindingInput refInput = new BindingInput(this);
		BindingOutput refOutput = new BindingOutput(this);
		BindingFaults refFaults = new BindingFaults(this);
		add(refOperation);
		add(refInput);
		add(refOutput);
		add(refFaults);
	}

	public final OperationOperation getOperation() {
		return (OperationOperation) get("operation");
	}

	public final BindingInput getBindingInput() {
		return (BindingInput) get("input");
	}

	public final BindingOutput getBindingOutput() {
		return (BindingOutput) get("output");
	}

	public final BindingFaults getBindingFaults() {
		return (BindingFaults) get("BindingFaults");
	}

	public final List<XMLElement> getBindingFaultList() {
		return getBindingFaults().getXMLElements();
	}

	public final BindingFault addBindingFault(String name, String prefix) {
		BindingFault bf = (BindingFault) getBindingFaults().generateNewElement();
		bf.setName(name);
		bf.getFault().setPrefix(prefix);
		bf.getFault().setName(name);
		getBindingFaults().add(bf);
		return bf;
	}

}
