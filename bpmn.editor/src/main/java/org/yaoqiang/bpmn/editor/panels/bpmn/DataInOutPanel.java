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

import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.common.CallableElement;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.data.InputOutputSpecification;

/**
 * DataInOutPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DataInOutPanel extends XMLPanel {

	private static final long serialVersionUID = 526037619763916126L;

	public DataInOutPanel(PanelContainer pc, XMLComplexElement owner) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		InputOutputSpecification ioSpec = null;
		if (owner instanceof Activity) {
			ioSpec = ((Activity) owner).getIoSpecification();
		} else if (owner instanceof CallableElement) {
			ioSpec = ((CallableElement) owner).getIoSpecification();
		}

		List<XMLElement> dio = new ArrayList<XMLElement>();
		if (owner instanceof Activity) {
			dio.addAll(((Activity) owner).getDataInOuts());
		} else if (owner instanceof CallableElement) {
			dio.addAll(((CallableElement) owner).getDataInOuts());
		}

		List<XMLElement> dioa = new ArrayList<XMLElement>();
		if (owner instanceof Activity) {
			dioa.addAll(((Activity) owner).getDataInOutAssociations());
		}

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("type");
		columnsToShow.add("id");
		columnsToShow.add("name");
		columnsToShow.add("isCollection");
		columnsToShow.add("itemSubjectRef");
		this.add(new TablePanel(getPanelContainer(), ioSpec, new BPMNTableGenerator(), "dataInputOutputs", null, columnsToShow, dio, 500, 100, true, false));

		if (owner instanceof Activity) {
			columnsToShow = new ArrayList<String>();
			columnsToShow.add("type");
			columnsToShow.add("id");
			columnsToShow.add("targetRef");
			columnsToShow.add("sourceRef");
			this.add(new TablePanel(getPanelContainer(), owner, new BPMNTableGenerator(), "dataAssociations", "dataAssociations", columnsToShow, dioa, 500, 100,
					true, false));
		}

	}

	public void saveObjects() {

	}

}
