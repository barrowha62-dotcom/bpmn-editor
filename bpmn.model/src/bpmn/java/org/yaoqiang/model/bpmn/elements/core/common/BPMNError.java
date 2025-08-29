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
package org.yaoqiang.model.bpmn.elements.core.common;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElements;

/**
 * BPMNError
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BPMNError extends BaseElement implements RootElement {

	private static final long serialVersionUID = 4326190910729857586L;

	public BPMNError(RootElements parent) {
		super(parent, "error");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "name"));
		add(new XMLAttribute(this, "errorCode"));
		add(new XMLAttribute(this, "structureRef"));
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final String getErrorCode() {
		return get("errorCode").toValue();
	}

	public final String getStructureRef() {
		return get("structureRef").toValue();
	}

	public final String getErrorStructureRef() {
		ItemDefinition itemDefinition = (ItemDefinition) BPMNModelUtils.getDefinitions(this).getRootElement(getStructureRef());
		if (itemDefinition == null) {
			return getStructureRef();
		}
		return itemDefinition.getStructureRef();
	}

	public final XMLComplexElement getStructure() {
		ItemDefinition itemDefinition = (ItemDefinition) BPMNModelUtils.getDefinitions(this).getRootElement(getStructureRef());
		if (itemDefinition == null) {
			return null;
		}
		return itemDefinition.getRefStructure();
	}

	public final void setName(String name) {
		set("name", name);
	}

	public final void setErrorCode(String errorCode) {
		set("errorCode", errorCode);
	}

	public final void setStructureRef(String structureRef) {
		set("structureRef", structureRef);
	}

}
