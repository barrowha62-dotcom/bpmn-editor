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

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLMultiLineTextPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElements;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.activities.LoopCharacteristics;
import org.yaoqiang.model.bpmn.elements.process.activities.MultiInstanceLoopCharacteristics;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.bpmn.elements.process.data.DataAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataInputAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataObject;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutputAssociation;

/**
 * DataAssociationPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DataAssociationPanel extends XMLPanel {

	private static final long serialVersionUID = 2077488391260482881L;

	protected XMLComboPanel targetRefPanel;
	protected XMLComboPanel sourceRefPanel;
	protected XMLMultiLineTextPanel mtp;

	protected boolean readonly = false;

	public DataAssociationPanel(PanelContainer pc, DataAssociation owner) {
		super(pc, owner);
		setLayout(new BorderLayout());
		if (getGraphComponent().getGraph().getModel().getCells().containsKey(owner.getId())) {
			readonly = true;
		}

		List<XMLElement> targetRefs = new ArrayList<XMLElement>();
		List<XMLElement> sourceRefs = new ArrayList<XMLElement>();
		if (owner instanceof DataInputAssociation) {
			targetRefs = ((DataInputAssociation) owner).getAvailableDataInputs();
			sourceRefs.addAll(getAccessibleDataElements(owner));
		} else {
			sourceRefs = ((DataOutputAssociation) owner).getAvailableDataOutputs();
			targetRefs.addAll(getAccessibleDataElements(owner));
		}

		targetRefPanel = new XMLComboPanel(pc, owner.get("targetRef"), "targetRef", targetRefs, 80, false, false, !readonly);

		XMLElement sourceRefElement = null;
		XMLTextElements sourceRefsElement = owner.getSourceRefs();
		if (sourceRefsElement.size() == 0) {
			sourceRefElement = sourceRefsElement.generateNewElement();
			sourceRefsElement.add(sourceRefElement);
		} else {
			sourceRefElement = sourceRefsElement.getXMLElements().get(0);
		}
		sourceRefPanel = new XMLComboPanel(pc, sourceRefElement, "sourceRef", sourceRefs, 80, true, false, !readonly);

		JPanel topPanel = new JPanel();
		topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

		JPanel srctgtPanel = new JPanel();
		srctgtPanel.setLayout(new BoxLayout(srctgtPanel, BoxLayout.X_AXIS));
		srctgtPanel.add(new XMLTextPanel(pc, owner.get("id"), 40, 80, 26, false));
		srctgtPanel.add(targetRefPanel);
		srctgtPanel.add(sourceRefPanel);

		topPanel.add(srctgtPanel);

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("from");
		columnsToShow.add("to");
		topPanel.add(new TablePanel(getPanelContainer(), owner.getAssignments(), new BPMNTableGenerator(), "assignments", "assignments", columnsToShow,
				owner.getAssignmentList(), 500, 100, true, false));

		add(topPanel, BorderLayout.NORTH);

		mtp = new XMLMultiLineTextPanel(pc, owner.get("transformation"), "transformation", 380, 100);
		add(mtp);
	}

	public List<XMLElement> getAccessibleDataElements(DataAssociation owner) {
		List<XMLElement> data = new ArrayList<XMLElement>();
		LoopCharacteristics loopType = null;
		XMLElement parent = owner.getParent().getParent();
		if (parent instanceof Activity) {
			loopType = ((Activity) parent).getLoopCharacteristics();
			data.addAll(((Activity) parent).getAccessibleProperties());
		} else if (parent instanceof Event) {
			data.addAll(((Event) parent).getAccessibleProperties());
		}
		for (XMLElement el : ((FlowElements) parent.getParent()).getAccessibleDataObjects()) {
			data.add(el);
			for (XMLElement doRef : BPMNModelUtils.getAllDataObjectRefs(el)) {
				if (((DataObject) el).getId().equals(((DataObjectReference) doRef).getDataObjectRef())) {
					data.add(doRef);
				}
			}
		}
		data.addAll(BPMNModelUtils.getDefinitions(owner).getDataStores());
		data.addAll(BPMNModelUtils.getAllDataStoreRefs(owner));
		BPMNProcess process = BPMNModelUtils.getParentProcess(owner);
		if (owner instanceof DataInputAssociation) {
			data.addAll(process.getDataInputs());
			if (loopType instanceof MultiInstanceLoopCharacteristics) {
				data.add(((MultiInstanceLoopCharacteristics) loopType).getInputDataItem());
			}
			for (SubProcess s : BPMNModelUtils.getAllMISubProcesses(process)) {
				data.add(((MultiInstanceLoopCharacteristics) s.getLoopCharacteristics()).getInputDataItem());
			}
		} else {
			data.addAll(process.getDataOutputs());
			if (loopType instanceof MultiInstanceLoopCharacteristics) {
				data.add(((MultiInstanceLoopCharacteristics) loopType).getOutputDataItem());
			}
			for (SubProcess s : BPMNModelUtils.getAllMISubProcesses(process)) {
				data.add(((MultiInstanceLoopCharacteristics) s.getLoopCharacteristics()).getOutputDataItem());
			}
		}
		return data;
	}

	public XMLComboPanel getSourceRefPanel() {
		return sourceRefPanel;
	}

	public XMLComboPanel getTargetRefPanel() {
		return targetRefPanel;
	}

	public void saveObjects() {
		if (!readonly) {
			targetRefPanel.saveObjects();
			sourceRefPanel.saveObjects();
		}
		mtp.saveObjects();
		super.saveObjects();
	}

}
