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
package org.yaoqiang.bpmn.editor.panels;

import java.io.IOException;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.graph.swing.DiagramFileTab;
import org.yaoqiang.graph.swing.GraphComponent;
import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;

/**
 * XMLPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class XMLPanel extends Panel {

	private static final long serialVersionUID = -3132567233013282181L;

	public XMLPanel(PanelContainer pc, XMLElement owner) {
		super(pc, owner);
	}

	public void saveObjects() {
		Panel parentPanel = getParentPanel();
		if (parentPanel != null && !(owner instanceof XMLCollectionElement)) {
			if (getOwner().getParent() instanceof XMLCollectionElement) {
				((XMLCollectionElement) getOwner().getParent()).add(getOwner());
				((TablePanel) parentPanel).addRow(getOwner());
			} else if (getOwner().getParent() instanceof XMLExtensionElement) {
				XMLExtensionElement parent = (XMLExtensionElement) getOwner().getParent();
				if (parent.contains((XMLExtensionElement) owner)) {
					if (panelContainer.isModified()) {
						((TablePanel) parentPanel).addRow(getOwner());
					}
				} else {
					parent.addChildElement((XMLExtensionElement) owner);
					((TablePanel) parentPanel).addRow(getOwner());
				}
			}
		}
		FileTab fileTab = ASAF.getSelectedFileTab();
		if (fileTab instanceof DiagramFileTab && ((DiagramFileTab) fileTab).getDiagramBtn().isSelected()) {
			getGraphComponent().getGraph().refresh();
		} else {
			try {
				fileTab.refreshSourcePane();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	public XMLElement getOwner() {
		return (XMLElement) owner;
	}

	public GraphComponent getGraphComponent() {
		return (GraphComponent) ((DiagramFileTab) ASAF.getSelectedFileTab()).getGraphComponent();
	}

}
