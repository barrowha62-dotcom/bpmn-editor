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

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;

/**
 * SignalEventDefinition
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class SignalEventDefinition extends EventDefinition {

	private static final long serialVersionUID = -3597321933482505580L;

	public SignalEventDefinition(XMLElement parent) {
		super(parent, "signalEventDefinition");
	}

	protected void fillStructure() {
		XMLAttribute attrSignalRef = new XMLAttribute(this, "signalRef");

		super.fillStructure();
		add(attrSignalRef);
	}

	public final String getSignalRef() {
		return get("signalRef").toValue();
	}

	public final Signal getSignal() {
		if (parent != null) {
			return BPMNModelUtils.getDefinitions(parent).getSignal(getSignalRef());
		}
		return null;
	}

	public final void setSignalRef(String signalRef) {
		set("signalRef", signalRef);
	}

}
