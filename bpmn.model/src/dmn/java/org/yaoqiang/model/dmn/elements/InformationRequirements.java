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

import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLElement;

/**
 * InformationRequirements
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class InformationRequirements extends XMLCollectionElement {

	private static final long serialVersionUID = 350764472413710916L;

	public InformationRequirements(DRGElement parent) {
		super(parent, "informationRequirements");
	}

	public XMLElement generateNewElement() {
		return new InformationRequirement(this);
	}

	public DRGElement getParent() {
		return (DRGElement) parent;
	}

	public String getElementName() {
		return "informationRequirement";
	}

	public void add(XMLElement el) {
		if (el == null) {
			return;
		}
		for (XMLElement e : elements.values()) {
			if (e == el) {
				return;
			}
		}

		InformationRequirement requirement = (InformationRequirement) el;
		elements.put(requirement.getRequirement().getHref(), requirement);
		requirement.setParent(this);
	}

}
