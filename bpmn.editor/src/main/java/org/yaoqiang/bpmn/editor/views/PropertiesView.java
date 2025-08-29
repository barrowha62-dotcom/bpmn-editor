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

import org.osgi.service.component.annotations.Component;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.AppView;
import org.yaoqiang.bpmn.editor.views.properties.PropertySheetPage;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.artifacts.Artifact;

@Component(service = AppView.class)
public class PropertiesView extends AppView {

	private PropertySheetPage propertySheet;

	public PropertiesView() {
		super("properties");
	}

	public void processEvent(PropertyChangeEvent e) {
		Object type = e.getOldValue();
		if (type != null && propertySheet != null && !propertySheet.isIgnoreChange()) {
			if ("selectFile".equals(type.toString()) && ASAF.getSelectedFileTab() instanceof BPMNFileTab && ASAF.getSelectedFileTab().getFile().exists()
					|| ASAF.getSelectedFileTab() instanceof BPMNFileTab && "selectElement".equals(type.toString())) {
				BPMNGraph graph = ((BPMNFileTab) ASAF.getSelectedFileTab()).getGraph();
				Object element = e.getNewValue();
				if ("selectFile".equals(type.toString())) {
					element = graph.getModel().getValue(graph.getSelectionCell());
				}
				propertySheet.setIgnoreChange(true);
				if (element instanceof XMLElement && !(element instanceof Artifact) && graph.getModel().getParent(graph.getSelectionCell()) != null) {
					propertySheet.showProperties(graph, (XMLElement) element);
				} else {
					propertySheet.showProperties(graph, graph.getModel().getBpmnModel());
				}
				propertySheet.setIgnoreChange(false);
			} else {
				if ("selectFile".equals(type.toString())) {
					propertySheet.clearProperties();
				}
			}
		}
	}

	public void initView() {
		getContentPane().removeAll();
		propertySheet = new PropertySheetPage();

		add(propertySheet);
	}

}
