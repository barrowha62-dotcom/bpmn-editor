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
import java.awt.print.PageFormat;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;

import org.osgi.service.component.annotations.Component;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.AppAction;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.task.Task;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;
import org.yaoqiang.graph.swing.GraphComponent;

@Component(property = { "action.name:String=printDiagram", "action.group:String=file", "action.menu.priority:Integer=805",
		"action.menu.path:String=file#100" }, service = AppAction.class)
public class PrintDiagramAction extends AppAction {

	private static final long serialVersionUID = 3060264223703093065L;

	@Override
	public boolean isEnabled() {
		int mode = Integer.getInteger(ASAF.SHUTDOWN_MODE, -1);
		if (mode == ASAF.SHUTDOWN_MODE_EXIT || mode == ASAF.SHUTDOWN_MODE_RESTART || mode == ASAF.SHUTDOWN_MODE_UPDATE) {
			return false;
		}
		return ASAF.getSelectedFileTab() instanceof BPMNFileTab;
	}

	@Override
	public Task<?, ?> processAction(ActionEvent ae) {
		FileTab fileTab = ASAF.getSelectedFileTab();
		if (fileTab instanceof BPMNFileTab) {
			GraphComponent graphComponent = ((BPMNFileTab) fileTab).getGraphComponent();
			PrinterJob pj = PrinterJob.getPrinterJob();
			if (pj.printDialog()) {
				PageFormat pf = graphComponent.getPageFormat();
				pj.setPrintable(graphComponent, pf);

				try {
					pj.print();
				} catch (PrinterException e2) {
					System.out.println(e2);
				}
			}
		}
		return null;
	}

}
