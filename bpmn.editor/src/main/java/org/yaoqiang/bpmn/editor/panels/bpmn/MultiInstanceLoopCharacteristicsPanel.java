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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLCheckboxPanel;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLMultiLineTextPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLConstants;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.ItemDefinition;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.process.activities.MultiInstanceLoopCharacteristics;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.Task;
import org.yaoqiang.model.bpmn.elements.process.data.DataInput;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutput;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;
import org.yaoqiang.model.util.XMLModelUtils;
import org.yaoqiang.model.xsd.elements.ComplexType;
import org.yaoqiang.model.xsd.elements.Element;

/**
 * MultiInstanceLoopCharacteristicsPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class MultiInstanceLoopCharacteristicsPanel extends XMLPanel {

	private static final long serialVersionUID = -4383319664456964274L;

	protected XMLTextPanel textPanel;

	protected XMLComboPanel behaviorPanel;

	protected XMLCheckboxPanel checkboxPanel;

	protected XMLComboPanel loopDataInputRefPanel;

	protected DataInput inputDataItem;

	protected XMLTextPanel inputDataItemNamePanel;

	protected XMLComboPanel loopDataOutputRefPanel;

	protected DataOutput outputDataItem;

	protected XMLTextPanel outputDataItemNamePanel;

	protected XMLMultiLineTextPanel mtp;

	public MultiInstanceLoopCharacteristicsPanel(PanelContainer pc, MultiInstanceLoopCharacteristics owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		JPanel topPanel = new JPanel();
		topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

		textPanel = new XMLTextPanel(pc, owner.get("loopCardinality"), 120);
		List<String> choices = new ArrayList<String>();
		choices.add("All");
		choices.add("One");
		choices.add("Complex");
		choices.add("None");
		behaviorPanel = new XMLComboPanel(pc, owner.get("behavior"), choices, 80, false, false, true);
		checkboxPanel = new XMLCheckboxPanel(pc, owner.get("isSequential"), false);

		JPanel r1Panel = new JPanel();
		r1Panel.setLayout(new BoxLayout(r1Panel, BoxLayout.X_AXIS));
		r1Panel.add(textPanel);
		r1Panel.add(behaviorPanel);
		r1Panel.add(checkboxPanel);
		topPanel.add(r1Panel);

		List<ItemAwareElement> dataInputRefs = new ArrayList<ItemAwareElement>();
		List<ItemAwareElement> dataOutputRefs = new ArrayList<ItemAwareElement>();
		XMLElement parent = owner.getParent().getParent();
		if (parent instanceof Task) {
			dataInputRefs.addAll(((Task) parent).getDataInputs(true));
			dataOutputRefs.addAll(((Task) parent).getDataOutputs(true));
		} else if (parent instanceof SubProcess) {
			dataInputRefs.addAll(((SubProcess) parent).getAccessibleDataObjects(true));
			dataOutputRefs.addAll(((SubProcess) parent).getAccessibleDataObjects(true));
		}
		loopDataInputRefPanel = new XMLComboPanel(pc, owner.get("loopDataInputRef"), "loopDataInputRef", dataInputRefs, 130, true, false, true);
		JPanel inputDataItemPanel = new JPanel();
		inputDataItemPanel.setLayout(new BoxLayout(inputDataItemPanel, BoxLayout.X_AXIS));
		inputDataItemPanel.setBorder(BorderFactory.createTitledBorder(ResourceMap.getString("inputData.Label.text")));
		inputDataItem = owner.getInputDataItem();
		inputDataItemNamePanel = new XMLTextPanel(pc, inputDataItem.get("name"), "dataItem", 120, !loopDataInputRefPanel.isEmpty());
		inputDataItemPanel.add(loopDataInputRefPanel);
		inputDataItemPanel.add(inputDataItemNamePanel);
		topPanel.add(inputDataItemPanel);
		loopDataInputRefPanel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				inputDataItemNamePanel.setEnabled(!loopDataInputRefPanel.isEmpty());
			}
		});

		loopDataOutputRefPanel = new XMLComboPanel(pc, owner.get("loopDataOutputRef"), "loopDataOutputRef", dataOutputRefs, 130, true, false, true);
		JPanel outputDataItemPanel = new JPanel();
		outputDataItemPanel.setLayout(new BoxLayout(outputDataItemPanel, BoxLayout.X_AXIS));
		outputDataItemPanel.setBorder(BorderFactory.createTitledBorder(ResourceMap.getString("outputData.Label.text")));
		outputDataItem = owner.getOutputDataItem();
		outputDataItemNamePanel = new XMLTextPanel(pc, outputDataItem.get("name"), "dataItem", 120, !loopDataOutputRefPanel.isEmpty());
		outputDataItemPanel.add(loopDataOutputRefPanel);
		outputDataItemPanel.add(outputDataItemNamePanel);
		topPanel.add(outputDataItemPanel);
		loopDataOutputRefPanel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				outputDataItemNamePanel.setEnabled(!loopDataOutputRefPanel.isEmpty());
			}
		});

		add(topPanel, BorderLayout.NORTH);

		mtp = new XMLMultiLineTextPanel(pc, owner.get("completionCondition"), "completionCondition", 350, 100);
		add(mtp);

	}

	public void saveObjects() {
		textPanel.saveObjects();
		mtp.saveObjects();
		checkboxPanel.saveObjects();
		behaviorPanel.saveObjects();
		loopDataInputRefPanel.saveObjects();
		if (loopDataInputRefPanel.isEmpty()) {
			inputDataItem.setId("");
			inputDataItem.setName("");
			inputDataItem.set("itemSubjectRef", "");
		} else {
			if (inputDataItem.getId().isEmpty()) {
				inputDataItem.setId("inputDI" + ((BaseElement) getOwner().getParent().getParent()).getId());
			}
			Element element = null;
			XMLComplexElement structure = ((ItemAwareElement) loopDataInputRefPanel.getSelectedItem()).getStructure();
			if (structure instanceof Element) {
				element = ((Element) structure).getCollectionElement();
			} else if (structure instanceof ComplexType) {
				element = ((ComplexType) structure).getCollectionElement();
			}
			if (element != null) {
				inputDataItem.set("itemSubjectRef", getTypeString(element));
			}
			inputDataItemNamePanel.saveObjects();
		}

		loopDataOutputRefPanel.saveObjects();
		if (loopDataOutputRefPanel.isEmpty()) {
			outputDataItem.setId("");
			outputDataItem.setName("");
			outputDataItem.set("itemSubjectRef", "");
		} else {
			if (outputDataItem.getId().isEmpty()) {
				outputDataItem.setId("outputDI" + ((BaseElement) getOwner().getParent().getParent()).getId());
			}
			Element element = null;
			XMLComplexElement structure = ((ItemAwareElement) loopDataOutputRefPanel.getSelectedItem()).getStructure();
			if (structure instanceof Element) {
				element = ((Element) structure).getCollectionElement();
			} else if (structure instanceof ComplexType) {
				element = ((ComplexType) structure).getCollectionElement();
			}
			if (element != null) {
				outputDataItem.set("itemSubjectRef", getTypeString(element));
			}
			outputDataItemNamePanel.saveObjects();
		}
	}

	private String getTypeString(Element element) {
		String type = element.getType();
		int index = type.indexOf(":");
		if (index != -1) {
			type = type.substring(index + 1);
		}
		Definitions definitions = BPMNModelUtils.getDefinitions(getOwner());
		if (element.isSimpleElement()) {
			String prefix = definitions.getNamespacePrefix(XMLConstants.XMLNS_XSD);
			type = prefix + ":" + type;
		} else {
			String prefix = definitions.getNamespacePrefix(XMLModelUtils.getSchema(element).getTargetNamespace());
			ItemDefinition id = definitions.getItemDefinitionByStructure(prefix + ":" + type);
			if (id != null) {
				type = id.getId();
			}
		}
		return type;
	}

}
