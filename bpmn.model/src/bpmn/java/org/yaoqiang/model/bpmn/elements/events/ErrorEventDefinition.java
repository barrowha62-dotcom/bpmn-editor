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
import org.yaoqiang.model.bpmn.elements.core.common.BPMNError;

/**
 * ErrorEventDefinition
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ErrorEventDefinition extends EventDefinition {

	private static final long serialVersionUID = 6022698592026953116L;

	public ErrorEventDefinition(XMLElement parent) {
		super(parent, "errorEventDefinition");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "errorRef"));
	}

	public final String getErrorRef() {
		return get("errorRef").toValue();
	}

	public final BPMNError getError() {
		if (parent != null) {
			return BPMNModelUtils.getDefinitions(parent).getError(getErrorRef());
		}
		return null;
	}

	public final void setErrorRef(String errorRef) {
		set("errorRef", errorRef);
	}

}
