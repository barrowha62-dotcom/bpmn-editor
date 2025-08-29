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

import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.dmn.DMNModelUtils;
import org.yaoqiang.model.util.XMLModelUtils;
import org.yaoqiang.model.xsd.elements.ComplexType;
import org.yaoqiang.model.xsd.elements.Schema;

public class InputData extends DRGElement {

	private static final long serialVersionUID = 1432955943256747190L;

	public InputData(String name) {
		this((DRGElements) null);
		setName(name);
		getVariable().setName(name);
	}

	public InputData(DRGElements parent) {
		super(parent, "inputData");
	}

	protected void fillStructure() {
		super.fillStructure();

		add(new InformationItem(this, "variable"));
	}

	public final Map<String, String> getItemDefinitions() {
		Map<String, String> items = new HashMap<String, String>();
		String typeRef = getVariable().getTypeRef();
		Definitions dmnModel = DMNModelUtils.getDefinitions(this);

		ItemDefinition id = dmnModel.getItemDefinition(typeRef);
		if (id != null) {
			Map<String, String> names = id.getItemComponentNames();
			if (names.isEmpty()) {
				items.put(getName(), typeRef);
			} else {
				for (Entry<String, String> child : names.entrySet()) {
					items.put(getName() + "." + child.getKey(), child.getValue());
				}
			}
			return items;
		}

		XMLComplexElement typeElement = null;
		int index = typeRef.indexOf(":");
		if (index != -1) {
			String prefix = typeRef.substring(0, index);
			String type = typeRef.substring(index + 1);
			for (XMLElement el : dmnModel.getImportedElement(prefix)) {
				if (el instanceof Schema) {
					ComplexType structure = ((Schema) el).getComplexType(type);
					if (structure != null) {
						structure.setNamespace(((Schema) el).getTargetNamespace());
						typeElement = structure;
						break;
					}
				}
			}
		}
		if (typeElement != null) {
			XMLComplexElement dataXml = XMLModelUtils.generateXmlFromSchema(typeElement, true, null);
			Map<String, String> names = dataXml.getElementNames();
			if (names.isEmpty()) {
				items.put(getName(), typeRef);
			} else {
				for (Entry<String, String> child : names.entrySet()) {
					items.put(getName() + "." + child.getKey(), child.getValue());
				}
			}
			return items;
		}
		items.put(getName(), typeRef);
		return items;
	}

}
