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
import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLCheckboxPanel;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.graph.view.Graph;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.bpmn.elements.core.common.ItemDefinition;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.process.data.DataObject;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;

import com.mxgraph.model.mxCell;

/**
 * ItemDefinitionPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ItemDefinitionPanel extends XMLPanel {

	private static final long serialVersionUID = -7168509183466899923L;

	protected XMLComboPanel kindPanel;
	protected XMLComboPanel structureRefPanel;
	protected XMLPanel isCollectionPanel;

	public ItemDefinitionPanel(PanelContainer pc, ItemDefinition owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		JPanel northPanel = new JPanel();
		northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

		isCollectionPanel = new XMLCheckboxPanel(pc, owner.get("isCollection"), false);

		JPanel idPanel = new JPanel();
		idPanel.setLayout(new BoxLayout(idPanel, BoxLayout.X_AXIS));

		idPanel.add(new XMLTextPanel(pc, owner.get("id"), false));
		idPanel.add(isCollectionPanel);

		northPanel.add(idPanel);

		List<String> choices = new ArrayList<String>();
		choices.add("Information");
		choices.add("Physical");
		kindPanel = new XMLComboPanel(pc, owner.get("itemKind"), null, choices, 100, false, false, true);
		northPanel.add(kindPanel);

		structureRefPanel = new XMLComboPanel(pc, owner.get("structureRef"), null, new ArrayList<String>(BPMNModelUtils.getDefinitions(owner).getTypes()), 100,
				false, false, true);
		northPanel.add(structureRefPanel);

		JPanel generalPanel = new JPanel();
		generalPanel.setLayout(new BorderLayout());
		generalPanel.add(northPanel, BorderLayout.NORTH);

		JPanel extPanel = new JPanel();
		extPanel.setLayout(new BorderLayout());

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("id");
		columnsToShow.add("name");
		columnsToShow.add("type");
		extPanel.add(new TablePanel(panelContainer, owner.getExtensionElements(), new BPMNTableGenerator(), "extensionElement", null, columnsToShow,
				owner.getExtensionElements().getCustomChildElements(), 300, 100, true, false), BorderLayout.CENTER);

		JTabbedPane contentPanel = new JTabbedPane();
		add(contentPanel, BorderLayout.CENTER);
		contentPanel.add(ResourceMap.getString("general.Tab.title"), generalPanel);
		contentPanel.add(ResourceMap.getString("extensionElements.Tab.title"), extPanel);
	}

	public void saveObjects() {
		if (!structureRefPanel.isEmpty()) {
			kindPanel.saveObjects();
			structureRefPanel.saveObjects();
			boolean isCollectionOld = ((ItemDefinition) owner).isCollection();
			isCollectionPanel.saveObjects();
			boolean isCollectionNew = ((ItemDefinition) owner).isCollection();
			if (isCollectionOld != isCollectionNew) {
				Graph graph = getGraphComponent().getGraph();
				for (XMLElement o : BPMNModelUtils.getAllDataObjects(BPMNModelUtils.getDefinitions(getOwner()), ((ItemDefinition) owner).getId())) {
					BaseElement data = (BaseElement) o;
					boolean isColOld = Boolean.parseBoolean(data.get("isCollection").toValue());
					data.set("isCollection", String.valueOf(isCollectionNew));
					boolean isColNew = Boolean.parseBoolean(data.get("isCollection").toValue());
					if (isColOld != isColNew) {
						String style = " ";
						if (isColNew) {
							style = "/org/yaoqiang/graph/images/marker_multiple.png";
						}
						String dataId = data.getId();
						if (data instanceof DataObject) {
							for (DataObjectReference dataObjectRef : ((FlowElements) data.getParent()).getDataObjectRefs(dataId)) {
								mxCell cell = (mxCell) graph.getModel().getCell(dataObjectRef.getId());
								graph.setCellStyles("loopImage", style, new Object[] { cell });
							}
						} else {
							mxCell cell = (mxCell) graph.getModel().getCell(dataId);
							graph.setCellStyles("loopImage", style, new Object[] { cell });
						}
					}
				}
			}
			super.saveObjects();
		}
	}

}
