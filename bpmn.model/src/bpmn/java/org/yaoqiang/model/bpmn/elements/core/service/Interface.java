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
package org.yaoqiang.model.bpmn.elements.core.service;

import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.CallableElements;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElements;
import org.yaoqiang.model.wsdl.elements.Definitions;
import org.yaoqiang.model.wsdl.elements.Port;

/**
 * Interface
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Interface extends BaseElement implements RootElement {

	private static final long serialVersionUID = 4536503106198516487L;

	public Interface(RootElements parent) {
		super(parent, "interface");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "name"));
		add(new XMLAttribute(this, "implementationRef"));
		add(new Operations(this));
		add(new CallableElements(this));
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final String getImplementationRef() {
		return get("implementationRef").toValue();
	}

	public final String getEndPointAddress() {
		if (parent != null) {
			String ref = getImplementationRef();
			int index = ref.indexOf(":");
			if (index != -1) {
				String prefix = ref.substring(0, index);
				String _ifName = ref.substring(index + 1);
				org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions definitions = BPMNModelUtils.getDefinitions(parent);
				for (XMLElement el : definitions.getImportedElement(prefix)) {
					if (el instanceof Definitions) {
						Port port = ((Definitions) el).getPortByPortType(_ifName);
						if (port != null) {
							return port.getAddress();
						}
					}
				}
			}
		}
		return "";
	}

	public final Operations getOperations() {
		return (Operations) get("operations");
	}

	public final Operation getOperationByName(String name) {
		for (XMLElement o : getOperationList()) {
			Operation operation = (Operation) o;
			if (operation.getName().equals(name)) {
				return operation;
			}
		}
		return null;
	}

	public final Operation addOperation(String prefix, String name) {
		Operation op = (Operation) getOperations().generateNewElement();
		op.setName(name);
		op.setImplementationRef(prefix + ":" + name);
		getOperations().add(op);
		return op;
	}

	public final List<XMLElement> getOperationList() {
		return getOperations().getXMLElements();
	}

	public final void setName(String name) {
		set("name", name);
	}

	public final void setImplementationRef(String implementationRef) {
		set("implementationRef", implementationRef);
	}

}
