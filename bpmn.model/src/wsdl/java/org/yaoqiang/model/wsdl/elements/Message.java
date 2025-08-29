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

import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.wsdl.WSDLModelUtils;

public class Message extends WSDLBaseElement {

	private static final long serialVersionUID = -8762190644076915236L;

	public Message(XMLElement parent) {
		super(parent, "message");
	}

	protected void fillStructure() {
		super.fillStructure();
		Parts refParts = new Parts(this);
		add(refParts);
	}

	public final Parts getParts() {
		return (Parts) get("Parts");
	}

	public final List<XMLElement> getPartList() {
		return getParts().getXMLElements();
	}

	public final String getPartName() {
		Part part = (Part) getParts().getFirstCollectionElement();
		return part.getName();
	}

	public final XMLComplexElement getStructure() {
		if (getParts().size() == 1) {
			Part part = (Part) getParts().getFirstCollectionElement();
			if (!part.getElement().isEmpty()) {
				return WSDLModelUtils.getDefinitions(parent).getSchemaElement(part.getElement());
			}
			if (!part.getType().isEmpty()) {
				return WSDLModelUtils.getDefinitions(parent).getSchemaType(part.getType());
			}
		} else if (getParts().size() >= 1) {

		}
		return null;
	}

}
