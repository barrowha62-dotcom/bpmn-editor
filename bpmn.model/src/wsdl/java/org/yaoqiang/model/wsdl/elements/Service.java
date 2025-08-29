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

public class Service extends WSDLBaseElement {

	private static final long serialVersionUID = 9149301918771027654L;

	public Service(XMLElement parent) {
		super(parent, "service");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new Ports(this));
	}

	public final Ports getPorts() {
		return (Ports) get("Ports");
	}

	public final List<XMLElement> getPortList() {
		return getPorts().getXMLElements();
	}

	public final Port getPortByBinding(String binding) {
		int index = binding.indexOf(":");
		if (index != -1) {
			binding = binding.substring(index + 1);
		}
		for (XMLElement p : getPortList()) {
			Port port = (Port) p;
			String bindingName = port.getBinding();
			index = bindingName.indexOf(":");
			if (index != -1) {
				bindingName = bindingName.substring(index + 1);
			}
			if (bindingName.equals(binding)) {
				return port;
			}
		}
		return null;
	}

}
