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
 * OutputSet
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class OutputSet extends BaseElement {

	private static final long serialVersionUID = 6181385034937225256L;

	public OutputSet(XMLElement parent) {
		super(parent, "outputSet");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "name"));
		add(new XMLTextElements(this, "dataOutputRefs"));
		add(new XMLTextElements(this, "optionalOutputRefs"));
		add(new XMLTextElements(this, "whileExecutingOutputRefs"));
		add(new XMLTextElements(this, "inputSetRefs"));
	}

	public final XMLTextElements getDataOutputRefs() {
		return (XMLTextElements) get("dataOutputRefs");
	}

	public final List<String> getDataOutputIds() {
		List<String> dos = new ArrayList<String>();
		for (XMLElement el : getDataOutputRefs().getXMLElements()) {
			dos.add(el.toValue());
		}
		return dos;
	}

	public final List<DataOutput> getRefDataOutputs() {
		List<DataOutput> dos = new ArrayList<DataOutput>();
		if (parent instanceof OutputSets) {
			InputOutputSpecification ioSpec = (InputOutputSpecification) parent.getParent();
			for (XMLElement el : getDataOutputRefs().getXMLElements()) {
				dos.add((DataOutput) ioSpec.getDataOutput(el.toValue()));
			}
		}
		return dos;
	}

	@Override
	public boolean isEmpty() {
		return false;
	}
}
