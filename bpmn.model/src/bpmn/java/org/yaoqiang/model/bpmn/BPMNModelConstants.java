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
package org.yaoqiang.model.bpmn;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.yaoqiang.model.XMLConstants;

/**
 * BPMNModelConstants
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public final class BPMNModelConstants {

	public static final Set<String> READONLY_ELEMENT = new HashSet<String>();

	public static final Map<String, String> ADDITIONAL_NAMESPACES = new HashMap<String, String>();

	public static final String BPMN_SCHEMA_BASEURI = "/org/yaoqiang/model/bpmn/resources/";

	public static final String BPMN_SYSTEM_ID = "BPMN20.xsd";
	public static final String BPMNDI_SYSTEM_ID = "BPMNDI.xsd";
	public static final String DI_SYSTEM_ID = "DI.xsd";
	public static final String DC_SYSTEM_ID = "DC.xsd";
	public static final String SEMANTIC_SYSTEM_ID = "Semantic.xsd";

	public final static String XSI_SCHEMA_LOCATION = "http://www.omg.org/spec/BPMN/20100524/MODEL http://bpmn.sourceforge.net/schemas/BPMN20.xsd";

	public static final String BPMN_SEMANTIC_MODEL_NS = "http://www.omg.org/spec/BPMN/20100524/MODEL";
	public static final String BPMN_DI_NS = "http://www.omg.org/spec/BPMN/20100524/DI";
	public static final String DI_NS = "http://www.omg.org/spec/DD/20100524/DI";
	public static final String DC_NS = "http://www.omg.org/spec/DD/20100524/DC";
	public static final String BPMN_TARGET_MODEL_NS = "http://sourceforge.net/bpmn/definitions/";

	static {
		READONLY_ELEMENT.add(BPMNModelConstants.BPMN_SEMANTIC_MODEL_NS);
		READONLY_ELEMENT.add(BPMNModelConstants.BPMN_DI_NS);
		READONLY_ELEMENT.add(BPMNModelConstants.DI_NS);
		READONLY_ELEMENT.add(BPMNModelConstants.DC_NS);
		READONLY_ELEMENT.add(XMLConstants.XMLNS_XSI);
		READONLY_ELEMENT.add(XMLConstants.XMLNS_XSD);
		READONLY_ELEMENT.add(XMLConstants.YAOQIANG_NS);

		ADDITIONAL_NAMESPACES.put("activiti", "http://activiti.org/bpmn");
		ADDITIONAL_NAMESPACES.put("adonis", "http://www.boc-group.com");
		ADDITIONAL_NAMESPACES.put("bpsim", "http://www.bpsim.org/schemas/1.0");
		ADDITIONAL_NAMESPACES.put("color", "http://www.omg.org/spec/BPMN/non-normative/color/1.0");
		ADDITIONAL_NAMESPACES.put("inspire", "http://bpminspire.com/bpmn2/extension/inspire");
		ADDITIONAL_NAMESPACES.put("itp", "http://www.itp-commerce.com/BPMN2.0");
		ADDITIONAL_NAMESPACES.put("signavio", "http://www.signavio.com");
		ADDITIONAL_NAMESPACES.put("trisobpmn", "http://www.trisotech.com/2014/triso/bpmn");
		ADDITIONAL_NAMESPACES.put("trisofeed", "http://trisotech.com/feed");
		ADDITIONAL_NAMESPACES.put("triso", "http://www.trisotech.com/2015/triso/modeling");
		ADDITIONAL_NAMESPACES.put("w4graph", "http://www.w4.eu/spec/BPMN/20110930/GRAPH");
		ADDITIONAL_NAMESPACES.put("w4", "http://www.w4.eu/spec/BPMN/20110701/MODEL");
	}

}
