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
import org.yaoqiang.model.XMLEmptyElement;
import org.yaoqiang.model.XMLTextElement;

public class ItemDefinitionTypes extends XMLComplexChoiceElement {

	private static final long serialVersionUID = -9200827503730752699L;

	public ItemDefinitionTypes(ItemDefinition parent) {
		super(parent);
	}

	protected void fillChoices() {
		choices = new ArrayList<XMLElement>();
		choices.add(new XMLComplexElement(this, "allowedValuesType") {
			private static final long serialVersionUID = 3755386798238893932L;

			protected void fillStructure() {
				add(new XMLTextElement(this, "typeRef"));
				add(new UnaryTests(this, "allowedValues"));
			}
		});
		choices.add(new ItemComponents(this));
		choosen = choices.get(1);
	}

	public final UnaryTests getAllowedValues() {
		return (UnaryTests) ((XMLComplexElement) choices.get(0)).get("allowedValues");
	}

	public final ItemComponents getItemComponents() {
		return (ItemComponents) choices.get(1);
	}

	public final void setChoosen(XMLElement ch) {
		if (ch instanceof XMLEmptyElement || ch instanceof ItemComponents) {
			choosen = choices.get(1);
		} else {
			XMLComplexElement choice = (XMLComplexElement) choices.get(0);
			if (ch instanceof XMLTextElement) {
				String typeRef = ((XMLTextElement) ch).toValue();
				choice.set("typeRef", typeRef);
			}
			choosen = choice;
		}
	}
}
