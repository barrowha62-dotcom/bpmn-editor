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
package org.yaoqiang.bpmn.editor.panels.bpmn;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLChoosenPanel;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.elements.core.foundation.Documentation;

/**
 * DocumentationPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DocumentationPanel extends XMLPanel {

	private static final long serialVersionUID = 7183596284810128161L;

	protected XMLComboPanel formatPanel;
	protected XMLChoosenPanel textPanel;

	public DocumentationPanel(PanelContainer pc, final Documentation owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		List<String> choices = new ArrayList<String>();
		choices.add("plainText");
		choices.add("url");
		choices.add("attachment");
		formatPanel = new XMLComboPanel(pc, owner.get("textFormat"), "type", choices, false, false, true);
		JPanel idFormatPanel = new JPanel();
		idFormatPanel.setLayout(new BoxLayout(idFormatPanel, BoxLayout.X_AXIS));
		idFormatPanel.add(new XMLTextPanel(pc, owner.get("id"), false));
		idFormatPanel.add(Box.createHorizontalGlue());
		idFormatPanel.add(formatPanel);
		textPanel = new XMLChoosenPanel(pc, owner, null, 400, 160);

		add(idFormatPanel, BorderLayout.NORTH);
		add(textPanel, BorderLayout.CENTER);

		ActionListener al = new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				Object sel = formatPanel.getSelectedItem();
				if (sel.equals(ResourceMap.getString("plainText"))) {
					owner.setTextFormat("text/plain");
				} else if (sel.equals(ResourceMap.getString("url"))) {
					owner.setTextFormat("text/url");
				} else {
					owner.setTextFormat("");
				}
				textPanel.setChoosen(owner);
				textPanel.repaint();
			}
		};
		formatPanel.addActionListener(al);
	}

	public void saveObjects() {
		Object sel = formatPanel.getSelectedItem();
		if (sel.equals(ResourceMap.getString("plainText"))) {
			((Documentation) owner).setTextFormat("text/plain");
		} else if (sel.equals(ResourceMap.getString("url"))) {
			((Documentation) owner).setTextFormat("text/url");
		}
		textPanel.saveObjects();
		super.saveObjects();
	}

}
