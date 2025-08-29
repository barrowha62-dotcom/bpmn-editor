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
import org.yaoqiang.model.XMLTextElement;

/**
 * ExpressionTypes
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ExpressionTypes extends XMLComplexChoiceElement {

	private static final long serialVersionUID = -8926441588310414673L;

	public ExpressionTypes(XMLComplexElement parent) {
		super(parent);
	}

	protected void fillChoices() {
		choices = new ArrayList<XMLElement>();
		choices.add(new XMLTextElement(this, "text"));
		choices.add(new ImportedValues(this));
		choosen = choices.get(0);
	}

	public final String getExpression() {
		if (choosen instanceof XMLTextElement) {
			return ((XMLTextElement) choosen).toValue();
		} else if (choosen instanceof ImportedValues) {
			return ((ImportedValues) choosen).getImportedElement();
		} else {
			return "";
		}
	}

	public final void setExpression(String expression) {
		if (choosen instanceof XMLTextElement) {
			((XMLTextElement) choosen).setValue(expression);
		} else if (choosen instanceof ImportedValues) {
			((ImportedValues) choosen).setImportedElement(expression);
		}
	}

}
