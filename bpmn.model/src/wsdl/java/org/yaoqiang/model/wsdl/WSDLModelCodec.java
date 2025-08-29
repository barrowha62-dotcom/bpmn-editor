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
package org.yaoqiang.model.wsdl;

import java.util.Arrays;
import java.util.Map;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLModelCodec;
import org.yaoqiang.model.util.XMLModelUtils;
import org.yaoqiang.model.wsdl.elements.Definitions;
import org.yaoqiang.model.wsdl.elements.Documentation;

/**
 * WSDLModelCodec
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class WSDLModelCodec extends XMLModelCodec {

	public WSDLModelCodec() {
		super(Arrays.asList("types", "sequence", "group", "choice", "all"));
	}

	protected void beforeEncodeComplexElement(Element parent, XMLElement el, String prefix) {
		if (el.toValue() != null && el.toValue().length() > 0) {
			if (el instanceof Documentation) {
				if (!el.toValue().equals("")) {
					Node textNode = parent.getOwnerDocument().createCDATASection(el.toValue());
					parent.appendChild(textNode);
				}
			}
		}
	}

	public Element encode(Document doc, Definitions WSDLModel) {
		Map<String, String> namespaces = WSDLModel.getNamespaces();
		String prefix = namespaces.get(WSDLModelConstants.WSDL_NS);
		if (prefix == null) {
			prefix = "";
		} else if (prefix.length() != 0) {
			prefix += ":";
		}

		Element defs = doc.createElement(prefix + "definitions");
		doc.appendChild(defs);
		for (String location : namespaces.keySet()) {
			String name = namespaces.get(location);
			defs.setAttribute("xmlns:" + name, location);
		}
		if (prefix.length() == 0) {
			defs.setAttribute("xmlns", WSDLModelConstants.WSDL_NS);
		}
		defs.setAttribute("xsi:schemaLocation", WSDLModelConstants.WSDL_XSI_SCHEMA_LOCATION);
		encodeComplexElement(defs, WSDLModel, prefix, true);
		return defs;
	}

	protected void beforeDecode(Node node, XMLComplexElement cel) {
		if (cel instanceof Documentation) {
			cel.setValue(XMLModelUtils.getChildNodesContent(node));
		}
	}

	public void decode(Element node, Definitions wsdlModel) {
		NamedNodeMap attribs = node.getAttributes();
		Map<String, String> nss = wsdlModel.getNamespaces();
		for (int i = 0; i < attribs.getLength(); i++) {
			Node n = attribs.item(i);
			String nn = n.getNodeName();
			if (nn.startsWith("xmlns:")) {
				nss.put(n.getNodeValue(), nn.substring(6, nn.length()));
			}
		}
		decode(node, (XMLComplexElement) wsdlModel);
	}

}
