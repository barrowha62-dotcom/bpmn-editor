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

import javax.swing.BoxLayout;

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLMultiLineTextPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;

/**
 * ExpressionPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ExpressionPanel extends XMLPanel {

	private static final long serialVersionUID = 6134011797069821486L;

	protected XMLMultiLineTextPanel mtp;

	public ExpressionPanel(PanelContainer pc, XMLElement owner, String title, int width, int height) {
		this(pc, owner, title, width, height, true);
	}

	public ExpressionPanel(PanelContainer pc, XMLElement owner, String title, int width, int height, boolean enabled) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		mtp = new XMLMultiLineTextPanel(pc, owner, title, width, height);
		mtp.setEnabled(enabled);
		this.add(mtp);
	}

	public XMLMultiLineTextPanel getMtp() {
		return mtp;
	}

	public void saveObjects() {
		mtp.saveObjects();
		if (getOwner().getParent() instanceof SequenceFlow) {
			getGraphComponent().getGraph().refresh();
		}
	}

}
