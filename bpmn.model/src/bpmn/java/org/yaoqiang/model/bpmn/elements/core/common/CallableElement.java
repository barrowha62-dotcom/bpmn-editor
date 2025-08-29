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

import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElements;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElement;
import org.yaoqiang.model.bpmn.elements.process.data.DataInput;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutput;
import org.yaoqiang.model.bpmn.elements.process.data.InputOutputBindings;
import org.yaoqiang.model.bpmn.elements.process.data.InputOutputSpecification;
import org.yaoqiang.model.bpmn.elements.process.data.InputSet;
import org.yaoqiang.model.bpmn.elements.process.data.OutputSet;

/**
 * CallableElement
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public abstract class CallableElement extends BaseElement implements RootElement {

	private static final long serialVersionUID = 5883369679384088404L;

	public CallableElement(XMLElement parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "name"));
		add(new XMLTextElements(this, "supportedInterfaceRef"));
		add(new InputOutputSpecification(this));
		add(new InputOutputBindings(this));
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final InputOutputSpecification getIoSpecification() {
		return (InputOutputSpecification) get("ioSpecification");
	}

	public final List<XMLElement> getDataInOuts() {
		List<XMLElement> dio = getDataInputs();
		dio.addAll(getDataOutputs());
		return dio;
	}

	public final List<XMLElement> getDataInputs() {
		return getIoSpecification().getDataInputList();
	}

	public final List<XMLElement> getDataOutputs() {
		return getIoSpecification().getDataOutputList();
	}

	public final InputSet getInputSet() {
		return getIoSpecification().getInputSet();
	}

	public final OutputSet getOutputSet() {
		return getIoSpecification().getOutputSet();
	}

	public final DataInput getDataInput(String id) {
		return getIoSpecification().getDataInput(id);
	}

	public final DataInput getDataInputByName(String name) {
		return getIoSpecification().getDataInputByName(name);
	}

	public final DataOutput getDataOutput(String id) {
		return getIoSpecification().getDataOutput(id);
	}

	public final DataOutput getDataOutputByName(String name) {
		return getIoSpecification().getDataOutputByName(name);
	}

	public final void setName(String name) {
		set("name", name);
	}

}
