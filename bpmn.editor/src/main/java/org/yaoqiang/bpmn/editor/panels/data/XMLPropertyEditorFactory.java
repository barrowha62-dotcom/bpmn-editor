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
package org.yaoqiang.bpmn.editor.panels.data;

import java.util.HashMap;
import java.util.Map;

import org.yaoqiang.bpmn.editor.panels.XMLPropertyEditor;

public class XMLPropertyEditorFactory {

	private static Map<String, XMLPropertyEditor> editorMap = new HashMap<String, XMLPropertyEditor>();

	public static XMLPropertyEditor getEditor(String name) {
		return editorMap.get(name);
	}

	public static void addEditor(String name, XMLPropertyEditor editor) {
		editorMap.put(name, editor);
	}

	public static XMLPropertyEditor removeEditor(String name) {
		return editorMap.remove(name);
	}

}
