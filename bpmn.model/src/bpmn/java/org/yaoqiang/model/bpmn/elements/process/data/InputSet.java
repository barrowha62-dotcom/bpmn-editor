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
package org.yaoqiang.model.bpmn.elements.process.data;

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElements;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;

/**
 * InputSet
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class InputSet extends BaseElement {

	private static final long serialVersionUID = -6593414615600425263L;

	public InputSet(XMLElement parent) {
		super(parent, "inputSet");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "name"));
		add(new XMLTextElements(this, "dataInputRefs"));
		add(new XMLTextElements(this, "optionalInputRefs"));
		add(new XMLTextElements(this, "whileExecutingInputRefs"));
		add(new XMLTextElements(this, "outputSetRefs"));
	}

	public final XMLTextElements getDataInputRefs() {
		return (XMLTextElements) get("dataInputRefs");
	}

	public final List<String> getDataInputIds() {
		List<String> dis = new ArrayList<String>();
		for (XMLElement el : getDataInputRefs().getXMLElements()) {
			dis.add(el.toValue());
		}
		return dis;
	}

	public final List<DataInput> getRefDataInputs() {
		List<DataInput> dis = new ArrayList<DataInput>();
		if (parent instanceof InputSets) {
			InputOutputSpecification ioSpec = (InputOutputSpecification) parent.getParent();
			for (XMLElement el : getDataInputRefs().getXMLElements()) {
				dis.add((DataInput) ioSpec.getDataInput(el.toValue()));
			}
		}
		return dis;
	}

	@Override
	public boolean isEmpty() {
		return false;
	}

}
