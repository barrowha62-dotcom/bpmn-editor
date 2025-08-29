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

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLFactoryElement;

/**
 * Expressions
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Expressions extends XMLFactoryElement {

	private static final long serialVersionUID = -1716624220114617439L;
	
	protected String elementName = null;

	public Expressions(XMLElement parent, String name) {
		super(parent, name);
		this.elementName = name;
	}

	public XMLElement generateNewElement() {
		if (type.equals("formalExpression")) {
			if (elementName == null) {
				return new FormalExpression(this);
			} else {
				return new FormalExpression(this, elementName);
			}
		} else if (type.equals("expression")) {
			if (elementName == null) {
				return new Expression(this);
			} else {
				return new Expression(this, elementName);
			}
		}
		
		return null;
	}
	
}
