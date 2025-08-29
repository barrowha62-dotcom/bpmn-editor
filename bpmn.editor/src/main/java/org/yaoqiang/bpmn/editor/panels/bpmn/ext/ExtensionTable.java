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
package org.yaoqiang.bpmn.editor.panels.bpmn.ext;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

import org.yaoqiang.bpmn.editor.panels.bpmn.ext.ExtensionPanel.ReadOnlyXMLProperty;
import org.yaoqiang.bpmn.editor.panels.bpmn.ext.ExtensionPanel.XMLProperty;
import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLElement;

import com.l2fprod.common.propertysheet.PropertySheetTable;
import com.l2fprod.common.propertysheet.PropertySheetTableModel;
import com.l2fprod.common.propertysheet.PropertySheetTableModel.Item;

public class ExtensionTable extends PropertySheetTable {

	private static final long serialVersionUID = -8178392368879683709L;

	public ExtensionTable() {
		nameRenderer = new DataSheetNameRenderer();
	}

	/**
	 * A {@link TableCellRenderer} for property names.
	 */
	private class DataSheetNameRenderer extends DefaultTableCellRenderer {

		private static final long serialVersionUID = -1232470360624108673L;

		private CellBorder border;

		public DataSheetNameRenderer() {
			border = new CellBorder();
		}

		private Color getForeground(boolean isProperty, boolean isSelected) {
			return (isProperty ? (isSelected ? selectedPropertyForeground : propertyForeground)
					: (isSelected ? selectedCategoryForeground : categoryForeground));
		}

		private Color getBackground(boolean isProperty, boolean isSelected) {
			return (isProperty ? (isSelected ? selectedPropertyBackground : propertyBackground)
					: (isSelected ? selectedCategoryBackground : categoryBackground));
		}

		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
			super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
			PropertySheetTableModel.Item item = (Item) value;

			// shortcut if we are painting the category column
			if (column == PropertySheetTableModel.VALUE_COLUMN && !item.isProperty()) {
				setBackground(getBackground(item.isProperty(), isSelected));
				setText("");
				return this;
			}

			setBorder(border);
			// configure the border
			border.configure((PropertySheetTable) table, item);

			setBackground(getBackground(item.isProperty(), isSelected));
			setForeground(getForeground(item.isProperty(), isSelected));

			setEnabled(isSelected || !item.isProperty() ? true : item.getProperty().isEditable());
			setText(item.getName());
			if (item.isProperty()) {
				if (item.getProperty() instanceof ReadOnlyXMLProperty) {
					XMLElement data = ((ReadOnlyXMLProperty) item.getProperty()).getData();
					if (data != null && data.getParent() instanceof XMLCollectionElement && data.isEmpty()) {
						setFont(getFont().deriveFont(Font.BOLD));
						setForeground(isSelected ? Color.WHITE : Color.GREEN.darker());
					}
				} else if (item.getProperty() instanceof XMLProperty) {
					XMLElement data = ((XMLProperty) item.getProperty()).getData();
					if (data != null && data.isEmpty()) {
						setForeground(Color.BLACK);
						setBackground(isSelected ? selectedPropertyBackground : new Color(255, 255, 180));
					}
				}
			}
			return this;
		}
	}
}
