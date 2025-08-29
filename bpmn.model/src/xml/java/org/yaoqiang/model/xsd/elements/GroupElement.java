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
package org.yaoqiang.model.xsd.elements;

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLComplexChoiceElement;
import org.yaoqiang.model.XMLElement;

public class GroupElement extends XMLComplexChoiceElement {

	private static final long serialVersionUID = 2129541612174010417L;

	public GroupElement(ComplexType parent) {
		super(parent);
	}

	@Override
	protected void fillChoices() {
		choices = new ArrayList<XMLElement>();
		choices.add(new GroupElements(this, "sequence"));
		choices.add(new GroupElements(this, "group"));
		choices.add(new GroupElements(this, "choice"));
		choices.add(new GroupElements(this, "all"));
		choosen = choices.get(0);
	}

	public List<Element> getElements() {
		return ((GroupElements) choosen).getElements();
	}

}
