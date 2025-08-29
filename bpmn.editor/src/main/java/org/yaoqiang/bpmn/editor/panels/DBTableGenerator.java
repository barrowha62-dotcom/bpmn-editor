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
package org.yaoqiang.bpmn.editor.panels;

import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.JToolBar;
import javax.swing.table.TableColumn;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TableGenerator;
import org.yaoqiang.asaf.panel.TablePanel;

public class DBTableGenerator implements TableGenerator {

	private static TableGenerator tableGenerator;

	private TablePanel sourcePanel;

	public static TableGenerator getInstance() {
		if (tableGenerator == null) {
			tableGenerator = createTableGenerator();
		}
		return tableGenerator;
	}

	private static TableGenerator createTableGenerator() {
		return new DBTableGenerator();
	}

	@Override
	public void setPanelContainer(PanelContainer pc) {
	}

	@Override
	public void addTableListener() {
	}

	@Override
	public void setSourcePanel(TablePanel sourcePanel) {
		this.sourcePanel = sourcePanel;
	}

	@Override
	public int getRowIndex(Object obj) {
		int row = -1;
		for (int i = 0; i < sourcePanel.getTable().getRowCount(); i++) {
			Object toCompare = sourcePanel.getTable().getValueAt(i, 0);
			if (obj == toCompare) {
				row = i;
				break;
			}
		}
		return row;
	}

	@Override
	public void setColumnWidth(TableColumn column) {
		String name = column.getHeaderValue().toString();
		if (name.equals(ResourceMap.getString("id.Column.title")) || name.equals(ResourceMap.getString("revision.Column.title"))
				|| name.equals(ResourceMap.getString("version.Column.title"))) {
			column.setMaxWidth(150);
			column.setPreferredWidth(50);
		} else if (name.equals(ResourceMap.getString("author.Column.title"))) {
			column.setMaxWidth(150);
			column.setPreferredWidth(100);
		} else if (name.equals(ResourceMap.getString("date.Column.title"))) {
			column.setMaxWidth(150);
			column.setPreferredWidth(150);
		}
	}

	@Override
	public JToolBar createToolbar() {
		return null;
	}

	@Override
	public Vector<Object> createRow(Object owner, Object rowObject, List<String> columns) {
		Vector<Object> v = new Vector<Object>();
		if (rowObject instanceof Map<?, ?>) {
			for (String column : columns) {
				v.add(((Map<?, ?>) rowObject).get(column));
			}
		}
		v.add(0, rowObject);
		return v;
	}

}
