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

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLCheckboxPanel;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.CallableElement;
import org.yaoqiang.model.bpmn.elements.core.common.ItemDefinition;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.events.CatchEvent;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.events.ThrowEvent;
import org.yaoqiang.model.bpmn.elements.process.GlobalTask;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.data.DataInput;
import org.yaoqiang.model.bpmn.elements.process.data.DataObject;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutput;
import org.yaoqiang.model.bpmn.elements.process.data.DataState;
import org.yaoqiang.model.bpmn.elements.process.data.InputOutputSpecification;
import org.yaoqiang.model.bpmn.elements.process.data.Property;

/**
 * DataObjectPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DataObjectPanel extends XMLPanel {

	private static final long serialVersionUID = 1L;

	protected XMLTextPanel namePanel;
	protected XMLComboPanel itemSubjectRefPanel;
	protected XMLCheckboxPanel isCollectionPanel;
	protected DataStatePanel statePanel;

	protected boolean actOwner = true;

	public DataObjectPanel(PanelContainer pc, BaseElement owner) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		if (owner instanceof DataObject || owner.getParent().getParent() instanceof CallableElement && !(owner.getParent().getParent() instanceof GlobalTask)
				|| owner.getParent().getParent().getParent() instanceof CallableElement && !(owner.getParent().getParent().getParent() instanceof GlobalTask)) {
			actOwner = false;
		}

		namePanel = new XMLTextPanel(pc, owner.get("name"));
		namePanel.addValidation(this);
		itemSubjectRefPanel = new XMLComboPanel(pc, owner.get("itemSubjectRef"), "itemSubjectRef", BPMNModelUtils.getAllItemDefinitions(owner), true, false,
				true);
		if (!(owner instanceof Property)) {
			isCollectionPanel = new XMLCheckboxPanel(pc, owner.get("isCollection"), false);
			itemSubjectRefPanel.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent ae) {
					if (itemSubjectRefPanel.isEmpty()) {
						isCollectionPanel.setEnabled(true);
					} else {
						Object sel = itemSubjectRefPanel.getSelectedItem();
						isCollectionPanel.setSelected(sel instanceof ItemDefinition && ((ItemDefinition) sel).isCollection());
						isCollectionPanel.setEnabled(false);
					}
				}
			});
		}

		JPanel idNamePanel = new JPanel();
		idNamePanel.setLayout(new BoxLayout(idNamePanel, BoxLayout.X_AXIS));

		if (owner instanceof DataObject) {
			idNamePanel.add(new XMLTextPanel(pc, owner.get("id"), false));
			idNamePanel.add(namePanel);
		} else {
			idNamePanel.add(new XMLTextPanel(pc, owner.get("id"), false));
			idNamePanel.add(itemSubjectRefPanel);
			if (!(owner instanceof Property) && !actOwner) {
				idNamePanel.add(isCollectionPanel);
			}
		}
		this.add(idNamePanel);

		JPanel collectionTypePanel = new JPanel();
		collectionTypePanel.setLayout(new BoxLayout(collectionTypePanel, BoxLayout.X_AXIS));
		if (owner instanceof DataObject) {
			collectionTypePanel.add(itemSubjectRefPanel);
			collectionTypePanel.add(isCollectionPanel);
		} else {
			collectionTypePanel.add(namePanel);
			if (!(owner instanceof Property)) {
				if (!actOwner) {
					statePanel = new DataStatePanel(pc, (DataState) owner.get("dataState"));
					collectionTypePanel.add(statePanel);
				} else if (actOwner) {
					collectionTypePanel.add(isCollectionPanel);
				}
			}
		}

		this.add(collectionTypePanel);
		if (!(owner instanceof Property)) {
			if (itemSubjectRefPanel.isEmpty()) {
				isCollectionPanel.setEnabled(true);
			} else {
				Object sel = itemSubjectRefPanel.getSelectedItem();
				isCollectionPanel.setSelected(sel instanceof ItemDefinition && ((ItemDefinition) sel).isCollection());
				isCollectionPanel.setEnabled(false);
			}
		}
		validateInput();
	}

	public void validateInput() {
		if (namePanel.getText().isEmpty()) {
			getPanelContainer().setErrorMessage(ResourceMap.getString("nameCanNotBeEmpty.text"));
			getPanelContainer().getParentDialog().setHasValidationError(true);
			return;
		} else if (actOwner) {
			String name = namePanel.getText();
			Activity activity = null;
			Event event = null;
			XMLElement flowNode = getOwner().getParent().getParent();
			if (owner instanceof Property) {
				if (flowNode instanceof Activity) {
					activity = (Activity) flowNode;
				} else if (flowNode instanceof Event) {
					event = (Event) flowNode;
				}
			} else {
				if (flowNode instanceof Event) {
					event = (Event) flowNode;
				} else {
					flowNode = flowNode.getParent();
					if (flowNode instanceof Activity) {
						activity = (Activity) flowNode;
					}
				}
			}
			List<XMLElement> data = new ArrayList<XMLElement>();
			if (activity != null) {
				data.addAll(activity.getProcessProperties());
				data.addAll(activity.getProcessDataInOuts());
				data.addAll(activity.getParent().getAccessibleDataObjects());
			} else if (event != null) {
				data.addAll(event.getProcessProperties());
				data.addAll(event.getProcessDataInOuts());
				data.addAll(event.getParent().getAccessibleDataObjects());
			}
			for (XMLElement d : data) {
				if (name.equals(((BaseElement) d).get("name").toValue())) {
					getPanelContainer().setErrorMessage(ResourceMap.getString("dataNameExist.text", name));
					getPanelContainer().getParentDialog().setHasValidationError(true);
					return;
				}
			}
		}
		getPanelContainer().clearMessage();
		getPanelContainer().getParentDialog().setHasValidationError(false);
	}

	public void saveObjects() {
		BaseElement dataObject = (BaseElement) owner;
		String dataObjectId = dataObject.getId();
		XMLElement parent = getOwner().getParent().getParent();
		if (dataObjectId.length() == 0) {
			String id = null;
			if (dataObject instanceof DataInput) {
				id = "inputDI" + ((BaseElement) parent.getParent()).getId();
			} else if (dataObject instanceof DataOutput) {
				id = "outputDI" + ((BaseElement) parent.getParent()).getId();
			}
			dataObject.setId(id);
		}
		if (dataObject instanceof DataInput) {
			if (parent instanceof InputOutputSpecification) {
				((InputOutputSpecification) parent).addDataInputRef(dataObjectId);
			} else if (parent instanceof ThrowEvent) {
				((ThrowEvent) parent).addDataInputRef(dataObjectId);
			}
		} else if (dataObject instanceof DataOutput) {
			if (parent instanceof InputOutputSpecification) {
				((InputOutputSpecification) parent).addDataOutputRef(dataObjectId);
			} else if (parent instanceof CatchEvent) {
				((CatchEvent) parent).addDataOutputRef(dataObjectId);
			}
		}

		namePanel.saveObjects();
		if (!(dataObject instanceof DataObject) && !(owner instanceof Property) && !actOwner) {
			statePanel.saveObjects();
		}

		if (!(owner instanceof Property)) {
			isCollectionPanel.saveObjects();
		}

		itemSubjectRefPanel.saveObjects();
		super.saveObjects();
	}

}
