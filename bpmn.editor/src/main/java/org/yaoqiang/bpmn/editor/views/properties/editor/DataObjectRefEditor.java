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

import org.yaoqiang.model.bpmn.elements.process.data.DataObject;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;

import com.l2fprod.common.beans.editor.ComboBoxPropertyEditor;

public class DataObjectRefEditor extends ComboBoxPropertyEditor {

	public DataObjectRefEditor(DataObjectReference dataObjectReference) {
		List<ComboBoxPropertyEditor.Value> values = new ArrayList<ComboBoxPropertyEditor.Value>();
		DataObject dataObject = dataObjectReference.getRefDataObject();
		boolean isCollection = dataObject == null ? false : dataObject.isCollection();
		for (DataObject d : dataObjectReference.getParent().getAccessibleDataObjects(isCollection)) {
			values.add(new ComboBoxPropertyEditor.Value(d.getId(), d.getName()));
		}
		setAvailableValues(values.toArray());
	}
}
