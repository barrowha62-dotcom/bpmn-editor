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

import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JCheckBox;
import javax.swing.JLabel;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.graph.util.Constants;

/**
 * CheckboxPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class CheckboxPanel extends Panel {

	private static final long serialVersionUID = -3308632948998653506L;

	protected String title;

	protected JCheckBox jcb;

	protected boolean defaultValue;

	public CheckboxPanel(final PanelContainer pc, Object owner, String title) {
		this(pc, owner, title, true, true);
	}

	public CheckboxPanel(final PanelContainer pc, Object owner, String title, boolean defaultValue) {
		this(pc, owner, title, true, defaultValue);
	}

	public CheckboxPanel(final PanelContainer pc, Object owner, boolean defaultValue) {
		this(pc, owner, null, true, defaultValue);
	}

	public CheckboxPanel(final PanelContainer pc, Object owner, String title, boolean isEnabled, boolean defaultValue) {
		super(pc, owner);
		this.setLayout(new BorderLayout());
		this.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
		this.title = title;
		this.defaultValue = defaultValue;

		JLabel jl = new JLabel(" " + ResourceMap.getString(title + ".Label.text"));

		jcb = new JCheckBox();
		jcb.setBorder(BorderFactory.createEmptyBorder());
		boolean value = Constants.SETTINGS.getProperty(title, defaultValue ? "1" : "0").equals("1");
		jcb.setSelected(value);
		jcb.setEnabled(isEnabled);
		jcb.addItemListener(new ItemListener() {
			public void itemStateChanged(ItemEvent e) {
				pc.panelChanged();
			}
		});

		this.add(jcb, BorderLayout.WEST);
		this.add(Box.createHorizontalGlue(), BorderLayout.EAST);
		this.add(jl, BorderLayout.CENTER);
	}

	public JCheckBox getCheckBox() {
		return jcb;
	}

	public boolean isSelected() {
		return jcb.isSelected();
	}

	public void setSelected(boolean b) {
		jcb.setSelected(b);
	}

	public void addActionListener(ActionListener l) {
		jcb.addActionListener(l);
	}

	public void saveObjects() {
		if (jcb.isSelected()) {
			Constants.SETTINGS.put(title, "1");
		} else {
			Constants.SETTINGS.put(title, "0");
		}
	}

	public void setEnabled(boolean b) {
		super.setEnabled(b);
		jcb.setEnabled(b);
	}

}