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
package org.yaoqiang.bpmn.editor.views.properties.editor;

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLConstants;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.ItemDefinition;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.util.XMLModelUtils;

import com.l2fprod.common.beans.editor.ComboBoxPropertyEditor;

public class ItemSubjectRefEditor extends ComboBoxPropertyEditor {

	public ItemSubjectRefEditor(XMLElement element) {
		List<ComboBoxPropertyEditor.Value> values = new ArrayList<ComboBoxPropertyEditor.Value>();
		Definitions def = BPMNModelUtils.getDefinitions(element);
		for (String t : XMLModelUtils.getXmlBuiltinTypes(def.getNamespacePrefix(XMLConstants.XMLNS_XSD))) {
			values.add(new ComboBoxPropertyEditor.Value(t, t));
		}
		List<ItemDefinition> itemDefinitions = null;
		if (element.toName().equals("inputDataItem") || element.toName().equals("outputDataItem")) {
			itemDefinitions = def.getItemDefinitions(false);
		} else {
			itemDefinitions = def.getItemDefinitions();
		}
		for (ItemDefinition id : itemDefinitions) {
			values.add(new ComboBoxPropertyEditor.Value(id.getId(), id.getStructureRef()));
		}
		setAvailableValues(values.toArray());
	}
}
