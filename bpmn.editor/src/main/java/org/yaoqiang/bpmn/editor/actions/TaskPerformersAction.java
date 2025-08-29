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

@Component(property = { "action.name:String=taskPerformers", "action.group:String=db", "action.menu.priority:Integer=120",
		"action.menu.path:String=settings#800::yaoqiang#600" }, service = AppAction.class)
public class TaskPerformersAction extends AppAction {

	private static final long serialVersionUID = 7635758394748397623L;

	@Override
	public Task<?, ?> processAction(ActionEvent ae) {
		BPMNEditorDialog.getInstance().show(false, ASAF.getDBConnection(), BPMNEditorPanelFactory.TASK_PERFORMERS);
		return null;
	}

}
