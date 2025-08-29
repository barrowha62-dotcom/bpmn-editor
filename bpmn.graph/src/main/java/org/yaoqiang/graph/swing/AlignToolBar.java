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
package org.yaoqiang.graph.swing;

import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JToolBar;

import org.yaoqiang.asaf.StaticActionMap;

public class AlignToolBar extends JToolBar {

	private static final long serialVersionUID = 164800671924450803L;

	public AlignToolBar() {
		setOrientation(JToolBar.VERTICAL);
		setFloatable(false);
		initToolBar();
	}

	private void initToolBar() {

		addNoFacusAction(StaticActionMap.getAction("autoLayout"));
		//addNoFacusAction(StaticActionMap.getAction("rotateSwimlane"));

		addSeparator();

		addNoFacusAction(StaticActionMap.getAction("alignLeft"));
		addNoFacusAction(StaticActionMap.getAction("alignCenter"));
		addNoFacusAction(StaticActionMap.getAction("alignRight"));

		addSeparator();

		addNoFacusAction(StaticActionMap.getAction("alignTop"));
		addNoFacusAction(StaticActionMap.getAction("alignMiddle"));
		addNoFacusAction(StaticActionMap.getAction("alignBottom"));

		addSeparator();

		addNoFacusAction(StaticActionMap.getAction("sameHeight"));
		addNoFacusAction(StaticActionMap.getAction("sameWidth"));
		addNoFacusAction(StaticActionMap.getAction("sameSize"));

		addSeparator();

		addNoFacusAction(StaticActionMap.getAction("distributeHorizontally"));
		addNoFacusAction(StaticActionMap.getAction("distributeVertically"));
	}

	private void addNoFacusAction(AbstractAction action) {
		JButton btn = add(action);
		btn.setFocusable(false);
	}

}
