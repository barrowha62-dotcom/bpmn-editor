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
package org.yaoqiang.bpmn.editor.views;

import java.beans.PropertyChangeEvent;
import java.io.File;

import org.osgi.service.component.annotations.Component;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.AppView;
import org.yaoqiang.asaf.FileTab;

@Component(service = AppView.class)
public class OutlineView extends AppView {

	public OutlineView() {
		super("outline");
	}

	public void processEvent(PropertyChangeEvent e) {
		Object type = e.getOldValue();
		if (type != null && "selectFile".equals(type.toString())) {
			getContentPane().removeAll();
			FileTab fileTab = ASAF.getFileTab((File) e.getNewValue());
			if (fileTab != null && fileTab.getOutline() != null) {
				add(fileTab.getOutline());
			}
			getContentPane().repaint();
		}
	}

	public void initView() {
		getContentPane().removeAll();
		FileTab fileTab = ASAF.getSelectedFileTab();
		if (fileTab != null && fileTab.getOutline() != null) {
			add(fileTab.getOutline());
		}
		getContentPane().repaint();
	}
}
