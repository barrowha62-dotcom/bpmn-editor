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

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.dmn.DMNModelUtils;

public class ItemDefinition extends NamedElement {

	private static final long serialVersionUID = 4708995303442919689L;

	public ItemDefinition(XMLElement parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "typeLanguage"));
		add(new XMLAttribute(this, "isCollection", Boolean.FALSE.toString()));
		add(new ItemDefinitionTypes(this));
	}

	public final ItemDefinitionTypes getItemDefinitionTypes() {
		return (ItemDefinitionTypes) get("ItemDefinitionTypes");
	}

	public final Map<String, String> getItemComponentNames() {
		Map<String, String> names = new HashMap<String, String>();
		for (XMLElement i : getItemDefinitionTypes().getItemComponents().getXMLElements()) {
			ItemDefinition id = (ItemDefinition) i;
			String typeRef = id.getTypeRef();
			if (typeRef.isEmpty()) {
				Map<String, String> childNames = id.getItemComponentNames();
				for (Entry<String, String> child : childNames.entrySet()) {
					names.put(id.getName() + "." + child.getKey(), child.getValue());
				}
			} else {
				names.put(id.getName(), typeRef);
			}
		}
		return names;
	}

	public final String getTypeRef() {
		XMLElement choosen = getItemDefinitionTypes().getChoosen();
		if (choosen instanceof XMLComplexElement) {
			return ((XMLComplexElement) choosen).get("typeRef").toValue();
		}
		return "";
	}

	public String toString() {
		return getName() + " (" + DMNModelUtils.getDefinitions(this).getTargetNamespacePrefix() + ":" + getId() + ")";
	}

}
