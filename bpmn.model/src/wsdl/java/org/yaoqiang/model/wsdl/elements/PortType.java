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

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLElement;

public class PortType extends WSDLBaseElement {

	private static final long serialVersionUID = 3682619613884554942L;

	public PortType(XMLElement parent) {
		super(parent, "portType");
	}

	protected void fillStructure() {
		super.fillStructure();
		Operations refOperations = new Operations(this);
		add(refOperations);
	}

	public final Operations getOperations() {
		return (Operations) get("Operations");
	}

	public final List<XMLElement> getOperationList() {
		return getOperations().getXMLElements();
	}

	public final List<String> getOperationNameList() {
		List<String> opList = new ArrayList<String>();
		for (XMLElement op : getOperationList()) {
			opList.add(((Operation) op).getName());
		}
		return opList;
	}

	public Operation getOperation(String name) {
		int index = name.indexOf(":");
		if (index != -1) {
			name = name.substring(index + 1);
		}
		for (XMLElement o : getOperationList()) {
			Operation operation = (Operation) o;
			if (operation.getName().equals(name)) {
				return operation;
			}
		}
		return null;
	}
}
