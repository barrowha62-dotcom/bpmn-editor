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

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.XMLTextElements;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.BPMNError;
import org.yaoqiang.model.bpmn.elements.core.common.Message;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;

/**
 * Operation
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Operation extends BaseElement {

	private static final long serialVersionUID = 6382089128000564602L;

	public Operation(Operations parent) {
		super(parent, "operation");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "name"));
		add(new XMLAttribute(this, "implementationRef"));
		add(new XMLTextElement(this, "inMessageRef"));
		add(new XMLTextElement(this, "outMessageRef"));
		add(new XMLTextElements(this, "errorRef"));
	}

	public Operations getParent() {
		return (Operations) parent;
	}

	public Interface getInterface() {
		return getParent().getParent();
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final String getImplementationRef() {
		return get("implementationRef").toValue();
	}

	public final XMLTextElements getErrorRefs() {
		return (XMLTextElements) get("errorRef");
	}

	public final List<XMLElement> getErrorRefList() {
		return getErrorRefs().getXMLElements();
	}

	public final List<XMLElement> getRefErrorList() {
		List<XMLElement> els = new ArrayList<XMLElement>();
		if (parent != null) {
			for (XMLElement erRef : getErrorRefList()) {
				BPMNError er = BPMNModelUtils.getDefinitions(parent).getError(erRef.toValue());
				if (er != null) {
					els.add(er);
				}
			}
		}
		return els;
	}

	public final void setName(String name) {
		set("name", name);
	}

	public final void setImplementationRef(String implementationRef) {
		set("implementationRef", implementationRef);
	}

	public final void setInMessageRef(String inMessageRef) {
		set("inMessageRef", inMessageRef);
	}

	public final String getInMessageRef() {
		return get("inMessageRef").toValue();
	}

	public final Message getInMessage() {
		if (parent != null) {
			return BPMNModelUtils.getDefinitions(parent).getMessage(getInMessageRef());
		}
		return null;
	}

	public final void setOutMessageRef(String outMessageRef) {
		set("outMessageRef", outMessageRef);
	}

	public final String getOutMessageRef() {
		return get("outMessageRef").toValue();
	}

	public final Message getOutMessage() {
		if (parent != null) {
			return BPMNModelUtils.getDefinitions(parent).getMessage(getOutMessageRef());
		}
		return null;
	}

	public final void addErrorRef(String errorRef) {
		XMLElement error = getErrorRefs().generateNewElement();
		error.setValue(errorRef);
		getErrorRefs().add(error);
	}

}
