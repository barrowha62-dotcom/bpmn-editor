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
package org.yaoqiang.model.dmn;

import java.util.HashSet;
import java.util.Set;

import org.yaoqiang.model.XMLConstants;

public class DMNModelConstants {

	public static final Set<String> READONLY_ELEMENT = new HashSet<String>();

	public static final String DMN_SCHEMA_BASEURI = "/org/yaoqiang/model/dmn/resources/";

	public static final String DMN_MODEL_NS = "http://www.omg.org/spec/DMN/20151101/dmn.xsd";

	public static final String DMN_TARGET_NS = "http://bpmn.sourceforge.net/dmn/";

	public static final String DMN_SYSTEM_ID = "DMN.xsd";

	static {
		READONLY_ELEMENT.add(DMNModelConstants.DMN_MODEL_NS);
		READONLY_ELEMENT.add(XMLConstants.XMLNS_XSI);
		READONLY_ELEMENT.add(XMLConstants.XMLNS_XSD);
		READONLY_ELEMENT.add(XMLConstants.YAOQIANG_NS);
	}
}
