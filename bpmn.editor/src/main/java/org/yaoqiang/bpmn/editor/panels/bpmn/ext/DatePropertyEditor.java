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

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;

import org.yaoqiang.asaf.panel.date.CalendarPanel;

import com.l2fprod.common.beans.editor.AbstractPropertyEditor;
import com.l2fprod.common.swing.ComponentFactory;
import com.l2fprod.common.swing.PercentLayout;

public class DatePropertyEditor extends AbstractPropertyEditor {

	private JTextField textfield;
	private JButton button;
	private String dateString;

	private boolean dateSelected;
	private boolean emptyDate;

	JPopupMenu popup = new JPopupMenu() {
		private static final long serialVersionUID = -8088748073805123315L;

		public void setVisible(boolean b) {
			Boolean isCanceled = (Boolean) getClientProperty("JPopupMenu.firePopupMenuCanceled");
			if (b || (!b && dateSelected) || ((isCanceled != null) && !b && isCanceled.booleanValue())) {
				super.setVisible(b);
			}
		}
	};

	public DatePropertyEditor() {
		editor = new JPanel(new PercentLayout(PercentLayout.HORIZONTAL, 0));
		((JPanel) editor).add("*", textfield = new JTextField());
		textfield.setBorder(BorderFactory.createEmptyBorder());
		((JPanel) editor).add(button = ComponentFactory.Helper.getFactory().createMiniButton());
		button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				selectDate(e);
			}
		});

		final CalendarPanel calendar = new CalendarPanel(null);

		calendar.getDayChooser().addPropertyChangeListener(new PropertyChangeListener() {
			public void propertyChange(PropertyChangeEvent evt) {
				if (!emptyDate && evt.getPropertyName().equals("day")) {
					dateSelected = true;
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
					dateString = sdf.format(calendar.getDate());
					if (calendar.getDate().getTime() == 0) {
						emptyDate = true;
						dateString = "";
						calendar.setDate(new Date());
						emptyDate = false;
					}
					textfield.setText(dateString);
					popup.setVisible(false);
				}
			}
		});
		popup.add(calendar);
	}

	public Object getValue() {
		while(popup.isVisible());
		return dateString;
	}

	public void setValue(Object value) {
		dateString = value.toString();
		textfield.setText(dateString);
	}

	private void selectDate(ActionEvent e) {
		JButton calendarButton = (JButton) e.getSource();
		int x = calendarButton.getWidth() - (int) popup.getPreferredSize().getWidth();
		int y = calendarButton.getY() + calendarButton.getHeight();
		popup.show(calendarButton, x, y);
		dateSelected = false;
	}

}
