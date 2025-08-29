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
package org.yaoqiang.bpmn.editor.panels.editor;

import java.util.Map;

public class PerformerListItem {

	protected Object object;

	public PerformerListItem() {
		this.object = "";
	}

	public PerformerListItem(Object obj) {
		this.object = obj;
	}

	public Object getObject() {
		return object;
	}

	public boolean isEmpty() {
		return toString().isEmpty();
	}

	public boolean equals(Object obj) {
		if (this.object == obj) {
			return true;
		} else if (obj == null) {
			return false;
		} else {
			return toString().equals(obj.toString());
		}
	}

	public String toString() {
		if (object == null) {
			return "";
		} else {
			if (object instanceof Map<?, ?>) {
				String toString = null;
				Map<?, ?> item = (Map<?, ?>) object;
				if (item.containsKey("userCode")) {
					toString = item.get("userName") + "(" + item.get("userCode") + ")";
				} else if (item.containsKey("groupCode")) {
					toString = item.get("groupName") + "(" + item.get("groupCode") + ")";
				}
				return toString;
			}
			return object.toString();
		}
	}
}
