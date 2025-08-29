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
package org.yaoqiang.bpmn.editor.actions;

import java.awt.event.ActionEvent;

import org.osgi.service.component.annotations.Component;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.AppAction;
import org.yaoqiang.asaf.task.Task;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorDialog;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorPanelFactory;
import org.yaoqiang.bpmn.editor.views.PaletteView;

@Component(property = { "action.name:String=removeArtifacts", "action.group:String=artifact", "action.menu.priority:Integer=200" }, service = AppAction.class)
public class RemoveArtifactsAction extends AppAction {

	private static final long serialVersionUID = 3286844311379446571L;

	@Override
	public boolean isEnabled() {
		int mode = Integer.getInteger(ASAF.SHUTDOWN_MODE, -1);
		if (mode == ASAF.SHUTDOWN_MODE_EXIT || mode == ASAF.SHUTDOWN_MODE_RESTART || mode == ASAF.SHUTDOWN_MODE_UPDATE) {
			return false;
		}
		PaletteView paletteView = (PaletteView) ASAF.getDockController().getSingleDockable("palette");
		return paletteView == null ? false : !paletteView.getArtifactsPalette().isNoCustomCategory();
	}

	@Override
	public Task<?, ?> processAction(ActionEvent ae) {
		PaletteView paletteView = (PaletteView) ASAF.getDockController().getSingleDockable("palette");
		BPMNEditorDialog.getInstance().show(false, paletteView.getArtifactsPalette(), BPMNEditorPanelFactory.REMOVE_CATEGORY);
		return null;
	}

}
