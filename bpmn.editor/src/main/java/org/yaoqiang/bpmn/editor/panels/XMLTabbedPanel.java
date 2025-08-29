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

import java.awt.BorderLayout;
import java.awt.Component;
import java.util.List;

import javax.swing.JTabbedPane;

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.model.XMLElement;

/**
 * XMLTabbedPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class XMLTabbedPanel extends XMLPanel {

	private static final long serialVersionUID = 1L;

	private JTabbedPane tabbedPane;

	public XMLTabbedPanel(PanelContainer pc, XMLElement owner, List<XMLPanel> panels) {
		super(pc, owner);
		this.setLayout(new BorderLayout());
		tabbedPane = new JTabbedPane();
		for (int i = 0; i < panels.size(); i++) {
			XMLPanel p = panels.get(i);
			tabbedPane.addTab(p.getName(), p);
		}
		if (tabbedPane.getTabCount() > 0) {
			tabbedPane.setSelectedIndex(0);
		}
		add(tabbedPane);
	}

	public XMLPanel getTabbedPane(String name) {
		for (Component c : tabbedPane.getComponents()) {
			if (c instanceof XMLPanel && c.getName().equals(name)) {
				return (XMLPanel) c;
			}
		}
		return null;
	}

	public void addTabbedPane(XMLPanel panel) {
		if (getTabbedPane(panel.getName()) == null) {
			tabbedPane.addTab(panel.getName(), panel);
		}
	}
	
	public void removeTabbedPane(String name) {
		for (Component c : tabbedPane.getComponents()) {
			if (c instanceof XMLPanel && c.getName().equals(name)) {
				tabbedPane.remove(c);
			}
		}
	}
	
	public void saveObjects() {
		for (Component c : tabbedPane.getComponents()) {
			if (c instanceof XMLPanel) {
				((XMLPanel) c).saveObjects();
			}
		}
	}

}
