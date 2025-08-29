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
package org.yaoqiang.model;

import java.util.Arrays;
import java.util.List;

/**
 * XMLConstants
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class XMLConstants {

	public static final String YAOQIANG_NS = "http://bpmn.sourceforge.net";

	public final static String XMLNS_XSD = "http://www.w3.org/2001/XMLSchema";
	public final static String XMLNS_XSI = "http://www.w3.org/2001/XMLSchema-instance";

	public final static List<String> XML_TYPES = Arrays.asList(new String[] { "anyURI", "base64Binary", "boolean", "byte", "date", "dayTimeDuration", "double",
			"float", "int", "integer", "long", "string", "yearMonthDuration" });
}
