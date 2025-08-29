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

public class Operation extends WSDLBaseElement {

	private static final long serialVersionUID = 3682619613884554942L;

	/** In Only Operation pattern */
	public static final String IN_ONLY = "http://www.w3.org/2004/03/wsdl/in-only";
	/** Robust In Only Operation pattern */
	public static final String ROBUST_IN_ONLY = "http://www.w3.org/2004/03/wsdl/robust-in-only";
	/** In Out Operation pattern */
	public static final String IN_OUT = "http://www.w3.org/2004/03/wsdl/in-out";
	/** In Optional Out Operation pattern */
	public static final String IN_OPTIONAL_OUT = "http://www.w3.org/2004/03/wsdl/in-opt-out";

	public Operation(XMLElement parent) {
		super(parent, "operation");
	}

	protected void fillStructure() {
		super.fillStructure();
		Input refInput = new Input(this);
		Output refOutput = new Output(this);
		Faults refFaults = new Faults(this);

		add(refInput);
		add(refOutput);
		add(refFaults);

	}

	public final Input getInput() {
		return (Input) get("input");
	}

	public final Output getOutput() {
		return (Output) get("output");
	}

	public final Faults getFaults() {
		return (Faults) get("Faults");
	}

	public final List<XMLElement> getFaultList() {
		return getFaults().getXMLElements();
	}

	public String getPattern() {
		String pattern = IN_OUT;
		if (getOutput().isEmpty()) {
			pattern = IN_ONLY;
		}
		return pattern;
	}

	public String getPortType() {
		return ((PortType) getParent().getParent()).getName();
	}

}
