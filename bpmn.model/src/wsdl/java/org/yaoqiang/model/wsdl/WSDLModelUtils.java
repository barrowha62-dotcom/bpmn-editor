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

import org.w3c.dom.Document;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.util.XMLModelUtils;
import org.yaoqiang.model.wsdl.elements.Definitions;

/**
 * WSDLModelUtils
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class WSDLModelUtils {

	public static Definitions parseWSDL(String location) {
		Definitions wsdlModel = new Definitions();
		Document document = XMLModelUtils.parseXml(location);
		if (document != null) {
			new WSDLModelCodec().decode(document.getDocumentElement(), wsdlModel);
		}
		return wsdlModel;
	}

	public static Definitions getDefinitions(XMLElement el) {
		if (el == null)
			return null;
		while (!(el instanceof Definitions)) {
			el = el.getParent();
			if (el == null)
				break;
		}
		return (Definitions) el;
	}

	public static void main(String[] args) {
		WSDLModelCodec codec = new WSDLModelCodec();
		Document doc = XMLModelUtils.createDocument();
		Definitions definitions = parseWSDL("example.wsdl");
		codec.encode(doc, definitions);
		System.out.println(XMLModelUtils.getXml(doc));
	}
	
}
