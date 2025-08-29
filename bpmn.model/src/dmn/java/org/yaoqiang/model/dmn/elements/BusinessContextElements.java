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
package org.yaoqiang.model.dmn.elements;

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLFactoryElement;

/**
 * BusinessContextElements
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BusinessContextElements extends XMLFactoryElement {

	private static final long serialVersionUID = -8241915003675487898L;

	public static final String TYPE_PERFORMANCEINDICATOR = "performanceIndicator";
	public static final String TYPE_ORGANIZATIONUNIT = "organizationUnit";

	public BusinessContextElements(XMLElement parent) {
		super(parent, "businessContextElements");
	}

	public XMLElement generateNewElement() {
		if (type.equals(TYPE_PERFORMANCEINDICATOR)) {
			return new PerformanceIndicator(this);
		} else if (type.equals(TYPE_ORGANIZATIONUNIT)) {
			return new OrganizationUnit(this);
		}
		return null;
	}

}
