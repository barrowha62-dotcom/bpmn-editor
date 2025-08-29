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

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TextPanel;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorDialog;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorPanelFactory;

import com.l2fprod.common.beans.editor.AbstractPropertyEditor;
import com.l2fprod.common.swing.ComponentFactory;
import com.l2fprod.common.swing.PercentLayout;

public class DurationPropertyEditor extends AbstractPropertyEditor {

	private JTextField textfield;
	private JButton button;
	private String dateString;

	public DurationPropertyEditor(final String type) {
		editor = new JPanel(new PercentLayout(PercentLayout.HORIZONTAL, 0));
		final TextPanel textPanel = new TextPanel(new PanelContainer(), null, "value", (String) getValue(), true);
		((JPanel) editor).add("*", textfield = textPanel.getTextField());
		textfield.setBorder(BorderFactory.createEmptyBorder());
		((JPanel) editor).add(button = ComponentFactory.Helper.getFactory().createMiniButton());
		button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				BPMNEditorDialog.createDialog().show(textPanel, type, BPMNEditorPanelFactory.DURATION);
				dateString = textPanel.getText();
			}
		});

	}

	public Object getValue() {
		return dateString;
	}

	public void setValue(Object value) {
		dateString = value.toString();
		textfield.setText(dateString);
	}

}
