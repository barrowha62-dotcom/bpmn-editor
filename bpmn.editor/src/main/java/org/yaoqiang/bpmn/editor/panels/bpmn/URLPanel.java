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

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.XMLElement;

public class URLPanel extends XMLPanel {

	private static final long serialVersionUID = -26945649448934876L;
	protected XMLTextPanel urlPanel;

	public URLPanel(final PanelContainer pc, final XMLElement owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		urlPanel = new XMLTextPanel(panelContainer, owner, "url");

		add(urlPanel, BorderLayout.NORTH);
	}

	public void saveObjects() {
		urlPanel.saveObjects();
	}

}
