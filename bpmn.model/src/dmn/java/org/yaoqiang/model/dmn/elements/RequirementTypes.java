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

import java.util.ArrayList;

import org.yaoqiang.model.XMLComplexChoiceElement;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;

/**
 * RequirementTypes
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class RequirementTypes extends XMLComplexChoiceElement {

	private static final long serialVersionUID = -1558814524383272363L;

	public RequirementTypes(XMLComplexElement parent) {
		super(parent);
	}

	protected void fillChoices() {
		choices = new ArrayList<XMLElement>();
		choices.add(new DMNElementReference(this, "requiredDecision"));
		choices.add(new DMNElementReference(this, "requiredInput"));
		choices.add(new DMNElementReference(this, "requiredAuthority"));
		choosen = choices.get(0);
	}

	public DMNElementReference getChoosen() {
		return (DMNElementReference) choosen;
	}

}
