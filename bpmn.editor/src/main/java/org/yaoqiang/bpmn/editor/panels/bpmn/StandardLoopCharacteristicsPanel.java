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

import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLCheckboxPanel;
import org.yaoqiang.bpmn.editor.panels.XMLMultiLineTextPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.elements.process.activities.StandardLoopCharacteristics;

public class StandardLoopCharacteristicsPanel extends Panel {

	private static final long serialVersionUID = -4732881950107218107L;

	protected XMLCheckboxPanel checkboxPanel;

	protected XMLTextPanel textPanel;

	protected XMLMultiLineTextPanel mtp;

	public StandardLoopCharacteristicsPanel(PanelContainer pc, StandardLoopCharacteristics owner) {
		super(pc, owner);
		setLayout(new BorderLayout());
		checkboxPanel = new XMLCheckboxPanel(pc, owner.get("testBefore"), false);
		textPanel = new XMLTextPanel(pc, owner.get("loopMaximum"));
		JPanel r1Panel = new JPanel();
		r1Panel.setLayout(new BoxLayout(r1Panel, BoxLayout.X_AXIS));
		r1Panel.add(textPanel);
		r1Panel.add(checkboxPanel);
		add(r1Panel, BorderLayout.NORTH);
		mtp = new XMLMultiLineTextPanel(pc, owner.get("loopCondition"), "loopCondition", 350, 100);
		add(mtp);
	}

	public void saveObjects() {
		checkboxPanel.saveObjects();
		textPanel.saveObjects();
		mtp.saveObjects();
	}
}
