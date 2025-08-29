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

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;

public class Binding extends WSDLBaseElement {

	private static final long serialVersionUID = 479457004500463176L;

	public static final String RPC_STYLE = "rpc";

	public Binding(XMLElement parent) {
		super(parent, "binding");
	}

	protected void fillStructure() {
		super.fillStructure();
		XMLAttribute attrType = new XMLAttribute(this, "type");
		add(attrType);

		BindingBinding refBinding = new BindingBinding(this);
		BindingOperations refOperations = new BindingOperations(this);
		add(refBinding);
		add(refOperations);
	}

	public final String getPortType() {
		return get("type").toValue();
	}

	public final void setPortType(String type) {
		set("type", type);
	}

	public final String getBindingType() {
		return get("binding").getPrefix();
	}

	public final void setBindingType(String bindingType) {
		get("binding").setPrefix(bindingType);
	}

	public final String getBindingStyle() {
		return ((BindingBinding) get("binding")).getStyle();
	}

	public final BindingOperations getOperations() {
		return (BindingOperations) get("BindingOperations");
	}

	public final List<XMLElement> getOperationList() {
		return getOperations().getXMLElements();
	}

	public final BindingOperation getOperation(String name) {
		for (XMLElement op : getOperationList()) {
			BindingOperation bop = (BindingOperation) op;
			if (bop.getName().equals(name)) {
				return bop;
			}
		}
		return null;
	}

	public final BindingOperation addOperation(Operation op, String prefix) {
		BindingOperation bop = (BindingOperation) getOperations().generateNewElement();
		bop.setName(op.getName());
		for (XMLElement f : op.getFaultList()) {
			bop.addBindingFault(((Fault) f).getName(), prefix);
		}
		getOperations().add(bop);
		return bop;
	}

}
