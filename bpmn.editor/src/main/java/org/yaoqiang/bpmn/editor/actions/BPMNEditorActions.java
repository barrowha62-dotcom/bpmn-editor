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

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.Map;
import java.util.Map.Entry;

import javax.swing.JColorChooser;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileFilter;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.StaticActions;
import org.yaoqiang.asaf.Utils;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorDialog;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorPanelFactory;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;
import org.yaoqiang.bpmn.editor.views.PaletteView;
import org.yaoqiang.bpmn.graph.model.BPMNGraphModel;
import org.yaoqiang.bpmn.graph.swing.BPMNGraphComponent;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.graph.model.GraphModel;
import org.yaoqiang.graph.swing.GraphComponent;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.graph.view.Graph;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.ChoreographyActivity;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElementsContainer;
import org.yaoqiang.model.bpmn.elements.core.common.FlowNode;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.events.BoundaryEvent;
import org.yaoqiang.model.bpmn.elements.events.CatchEvent;
import org.yaoqiang.model.bpmn.elements.events.EndEvent;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.events.EventDefinition;
import org.yaoqiang.model.bpmn.elements.events.IntermediateCatchEvent;
import org.yaoqiang.model.bpmn.elements.events.IntermediateThrowEvent;
import org.yaoqiang.model.bpmn.elements.events.LinkEventDefinition;
import org.yaoqiang.model.bpmn.elements.events.StartEvent;
import org.yaoqiang.model.bpmn.elements.events.ThrowEvent;
import org.yaoqiang.model.bpmn.elements.gateways.Gateway;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.GlobalTask;
import org.yaoqiang.model.bpmn.elements.process.Lane;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;
import org.yaoqiang.model.bpmn.elements.process.activities.LoopCharacteristics;
import org.yaoqiang.model.bpmn.elements.process.activities.MultiInstanceLoopCharacteristics;
import org.yaoqiang.model.bpmn.elements.process.activities.ReceiveTask;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.Task;
import org.yaoqiang.model.bpmn.elements.process.data.DataInput;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutput;
import org.yaoqiang.model.util.XMLModelUtils;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.model.mxICell;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxRectangle;
import com.mxgraph.util.mxUtils;

public class BPMNEditorActions implements StaticActions {

	public void openFileAction(ActionEvent e) {
		String filename = null;
		String diagram = "";
		if (e.getSource() instanceof Object[]) {
			Object[] params = (Object[]) e.getSource();
			filename = XMLModelUtils.getAbsoluteFilePath(ASAF.getSelectedFileTab().getFile().getParent(), (String) params[0]);
			diagram = (String) params[1];
		} else {
			filename = XMLModelUtils.getAbsoluteFilePath(ASAF.getSelectedFileTab().getFile().getParent(), e.getSource().toString());
		}
		openFile(new File(filename), diagram);
	}

	private void openFile(File file, String diagram) {
		FileTab fileTab = ASAF.getFileTab(file);
		if (fileTab == null) {
			if ("dmnFile".equals(diagram)) {
				Class<? extends FileTab> editor = Utils.getFileEditor(file);
				if (editor != null) {
					try {
						fileTab = editor.getConstructor(File.class).newInstance(file);
					} catch (Exception ex) {
						ex.printStackTrace();
					}
				} else {
					fileTab = new FileTab(file);
				}
			} else {
				fileTab = new BPMNFileTab(file);
			}
			ASAF.showFileTab(fileTab);
			if (!diagram.isEmpty() && fileTab instanceof BPMNFileTab) {
				((BPMNFileTab) fileTab).openDiagramTab(diagram);
			}
		}
		fileTab.toFront();
		String filepath = file.getAbsolutePath();
		ASAF.setFrameTitle(filepath, file);
	}

	public void changeEventTypeAction(ActionEvent e) {
		Graph graph = getGraphComponent().getGraph();
		GraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		Event value = (Event) ((Event) model.getValue(cell)).clone();
		String type = e.getSource().toString();
		model.beginUpdate();
		String style = null;
		if (type.length() == 0) {
			if (value instanceof StartEvent) {
				style = "startEvent";
			} else if (value instanceof EndEvent) {
				style = "endEvent";
			} else {
				style = "intermediateEvent";
			}
			value.getEventDefinitions().clear();
			value.getEventDefinitionRefs().clear();
		} else if (type.equals("multiple")) {
			if (value instanceof StartEvent) {
				style = "startMultipleEvent";
			} else if (value instanceof IntermediateCatchEvent || value instanceof BoundaryEvent) {
				style = "intermediateMultipleEvent";
			} else if (value instanceof IntermediateThrowEvent) {
				style = "intermediateMultipleThrowEvent";
			} else if (value instanceof EndEvent) {
				style = "endMultipleEvent";
			}
			if (value instanceof CatchEvent) {
				((CatchEvent) value).setParallelMultiple(false);
			}
		} else if (type.equals("parallelMultiple")) {
			if (value instanceof StartEvent) {
				style = "startParallelMultipleEvent";
			} else if (value instanceof IntermediateCatchEvent || value instanceof BoundaryEvent) {
				style = "intermediateParallelMultipleEvent";
			}
			((CatchEvent) value).setParallelMultiple(true);
		} else {
			if (value instanceof StartEvent) {
				style = "startEvent";
			} else if (value instanceof EndEvent) {
				style = "endEvent";
			} else {
				style = "intermediateEvent";
			}
			value.getEventDefinitions().clear();
			value.getEventDefinitionRefs().clear();
			EventDefinition eventDefinition = value.generateEventDefinition(type);
			value.addEventDefinition(eventDefinition);
			if (eventDefinition instanceof LinkEventDefinition) {
				((LinkEventDefinition) eventDefinition).setName(value.getName());
			}
		}
		XMLExtensionElement styleElement = ((BaseElement) value).getExtensionElements().getChildElement("yaoqiang:style");
		if (styleElement != null) {
			for (XMLElement attr : styleElement.toElements()) {
				style += ";" + ((XMLAttribute) attr).toName() + "=" + ((XMLAttribute) attr).toValue();
			}
		}
		model.setStyle(cell, style);
		model.setValue(cell, value);
		model.endUpdate();
	}

	public void changeFlowElementTypeAction(ActionEvent e) {
		BPMNGraph graph = getGraphComponent().getGraph();
		GraphModel model = graph.getModel();
		Definitions bpmnModel = graph.getBpmnModel();

		Object cell = graph.getSelectionCell();
		if (cell == null && graph.getCurrentRoot() != null && model.getParent(graph.getCurrentRoot()) != model.getRoot()) {
			cell = graph.getCurrentRoot();
		}

		String wrap = mxUtils.getString(graph.getCellStyle(cell), mxConstants.STYLE_WHITE_SPACE, "nowrap");

		String type = e.getSource().toString();
		BaseElement value = (BaseElement) model.getValue(cell);
		BaseElement newValue = (BaseElement) ((FlowElements) value.getParent()).generateFlowElement(type);
		model.beginUpdate();
		if ("exclusiveGatewayWithIndicator".equals(type) || "exclusiveGateway".equals(type)) {
			model.setStyle(cell, type);
			type = "exclusiveGateway";
			newValue = (BaseElement) ((FlowElements) value.getParent()).generateFlowElement(type);
		} else if ("eventGatewayInstantiate".equals(type)) {
			type = "eventBasedGateway";
			newValue = (BaseElement) ((FlowElements) value.getParent()).generateFlowElement(type);
			newValue.set("instantiate", "true");
		} else if ("parallelEventGateway".equals(type)) {
			type = "eventBasedGateway";
			newValue = (BaseElement) ((FlowElements) value.getParent()).generateFlowElement(type);
			newValue.set("eventGatewayType", "Parallel");
			newValue.set("instantiate", "true");
		} else if ("intermediateThrowEvent".equals(type)) {
			model.setStyle(cell, "intermediateEvent");
		} else if ("endEvent".equals(type)) {
			model.setStyle(cell, type);
		} else if ("eventSubProcess".equals(type)) {
			type = "subProcess";
			newValue = (BaseElement) ((FlowElements) value.getParent()).generateFlowElement(type);
			newValue.set("triggeredByEvent", "true");
			newValue.add(value.get("flowElements"));
		} else if (value instanceof CallActivity) {
			newValue = (BaseElement) ((FlowElements) value.getParent()).generateFlowElement("callActivity");
			GlobalTask task = null;
			for (XMLElement gt : bpmnModel.getGlobalTasks(type)) {
				task = (GlobalTask) gt;
				break;
			}
			if (task == null) {
				task = bpmnModel.createGlobalTask(type);
			}
			((CallActivity) newValue).setCalledElement(task.getId());
		}
		// TODO:A
		if (value instanceof Activity && newValue instanceof Activity) {
			newValue.add(value.get("properties"));
			newValue.add(value.get("loopCharacteristics"));
		} else if (value instanceof Event && newValue instanceof Event) {
			newValue.add(value.get("properties"));
			newValue.add(((Event) value).getEventDefinitions());
			newValue.add(((Event) value).getEventDefinitionRefs());
		}
		if (value instanceof FlowNode && newValue instanceof FlowNode) {
			newValue.add(((FlowNode) value).getIncomings());
			newValue.add(((FlowNode) value).getOutgoings());
		}
		if (value instanceof SubProcess && newValue instanceof SubProcess) {
			newValue.add(value.get("flowElements"));
		}
		mxGeometry geo = (mxGeometry) ((mxCell) cell).getGeometry().clone();
		if (newValue instanceof Gateway && !(value instanceof Gateway)) {
			int size = Integer.parseInt(Constants.SETTINGS.getProperty("style_gateway_size", "42"));
			geo.setRect(geo.getCenterX() - size / 2, geo.getCenterY() - size / 2, size, size);
			model.setGeometry(cell, geo);
		} else if (newValue instanceof Task && !(value instanceof Task)) {
			model.setStyle(cell, type);
			int width = Integer.parseInt(Constants.SETTINGS.getProperty("style_task_width", "85"));
			int height = Integer.parseInt(Constants.SETTINGS.getProperty("style_task_height", "55"));
			geo.setRect(geo.getCenterX() - width / 2, geo.getCenterY() - height / 2, width, height);
			model.setGeometry(cell, geo);
		} else if (newValue instanceof SubProcess && !(value instanceof SubProcess)) {
			model.setStyle(cell, type);
			int width = Integer.parseInt(Constants.SETTINGS.getProperty("style_task_width", "85"));
			int height = Integer.parseInt(Constants.SETTINGS.getProperty("style_task_height", "55"));
			geo.setRect(geo.getCenterX() - width / 2, geo.getCenterY() - height / 2, width, height);

			graph.setCellStyles(mxConstants.STYLE_SPACING_TOP, "2", new Object[] { cell });
			graph.setCellStyles(mxConstants.STYLE_SPACING_LEFT, "0", new Object[] { cell });
			graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_CENTER, new Object[] { cell });
			graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_MIDDLE, new Object[] { cell });
			int altWidth = Integer.parseInt(Constants.SETTINGS.getProperty("style_subProcess_width", "400"));
			int altHeight = Integer.parseInt(Constants.SETTINGS.getProperty("style_subProcess_height", "250"));
			geo.setAlternateBounds(new mxRectangle(0, 0, altWidth, altHeight));
			model.setGeometry(cell, geo);
		}
		graph.setCellStyles(mxConstants.STYLE_WHITE_SPACE, wrap, new Object[] { cell });

		newValue.setId(value.getId());
		newValue.set("name", value.get("name").toValue());
		model.setValue(cell, newValue);
		model.endUpdate();
	}

	public void changeLoopTypeAction(ActionEvent e) {
		Graph graph = getGraphComponent().getGraph();
		GraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		if (cell == null && graph.getCurrentRoot() != null && model.getParent(graph.getCurrentRoot()) != model.getRoot()) {
			cell = graph.getCurrentRoot();
		}

		Object[] params = (Object[]) e.getSource();
		String type = (String) params[0];
		boolean sequential = (Boolean) params[1];

		FlowNode value = null;
		if (model.getValue(cell) instanceof Activity) {
			value = (Activity) ((Activity) model.getValue(cell)).clone();
			LoopCharacteristics loopCharacteristics = ((Activity) value).setLoopCharacteristics(type);
			if (loopCharacteristics instanceof MultiInstanceLoopCharacteristics) {
				((MultiInstanceLoopCharacteristics) loopCharacteristics).setIsSequential(sequential);
			}
		} else if (model.getValue(cell) instanceof ChoreographyActivity) {
			value = (ChoreographyActivity) ((ChoreographyActivity) model.getValue(cell)).clone();
			((ChoreographyActivity) value).setLoopType(type);
		}
		if (model.getValue(cell) instanceof FlowElementsContainer) {
			value.add(((FlowNode) model.getValue(cell)).get("flowElements"));
		}
		model.setValue(cell, value);
	}

	public void defaultSequenceFlowAction(ActionEvent e) {
		Graph graph = getGraphComponent().getGraph();
		GraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		BaseElement bpmnElement = (BaseElement) model.getValue(cell);
		bpmnElement.set("default", e.getSource().toString());
		graph.refresh();
	}

	public void changeCompensationTypeAction(ActionEvent e) {
		boolean compensation = (Boolean) e.getSource();
		Graph graph = getGraphComponent().getGraph();
		GraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		if (cell == null && graph.getCurrentRoot() != null && model.getParent(graph.getCurrentRoot()) != model.getRoot()) {
			cell = graph.getCurrentRoot();
		}

		BaseElement oldValue = (BaseElement) model.getValue(cell);
		Activity newValue = (Activity) oldValue.clone();
		if (newValue instanceof SubProcess) {
			((SubProcess) newValue).copyFlowElements((SubProcess) oldValue);
		}
		newValue.setIsForCompensation(compensation);
		model.setValue(cell, newValue);
	}

	public void changeInstantiateTypeAction(ActionEvent e) {
		boolean instantiate = (Boolean) e.getSource();
		Graph graph = getGraphComponent().getGraph();
		GraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		ReceiveTask value = (ReceiveTask) ((ReceiveTask) model.getValue(cell)).clone();
		value.setInstantiate(instantiate);
		model.setValue(cell, value);
	}

	public void initPartAction(ActionEvent e) {
		BPMNGraph graph = getGraphComponent().getGraph();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		cell = GraphUtils.getChoreographyActivity(model, cell);
		ChoreographyActivity value = (ChoreographyActivity) ((ChoreographyActivity) model.getValue(cell)).clone();
		value.setInitiatingParticipantRef(((Participant) e.getSource()).getId());
		model.setValue(cell, value);
		graph.refresh();
	}

	public void multiPartAction(ActionEvent e) {
		Object[] objects = (Object[]) e.getSource();
		BPMNGraph graph = getGraphComponent().getGraph();
		BPMNGraphModel model = graph.getModel();
		((Participant) objects[0]).setMultiplicity((String) objects[1]);
		String partId = "_part_" + ((Participant) objects[0]).getId();
		for (Entry<String, Object> entry : model.getCells().entrySet()) {
			if (entry.getKey().endsWith(partId)) {
				double height = 0;
				Object activity = null;
				Object parent = model.getParent(entry.getValue());
				Object[] partCells = GraphModel.getChildVertices(model, parent);
				for (int i = 0; i < partCells.length; i++) {
					if (model.isChoreographyParticipant(partCells[i])) {
						mxCell part = (mxCell) partCells[i];
						mxGeometry geo = model.getGeometry(part);
						if (model.isMultiInstanceParticipant(part)) {
							geo.setHeight(Constants.PARTICIPANT_HEIGHT * 1.75);
						} else {
							geo.setHeight(Constants.PARTICIPANT_HEIGHT);
						}
						model.setGeometry(part, geo);
						height += geo.getHeight();
					} else {
						activity = partCells[i];
					}
				}

				mxGeometry geo = model.getGeometry(parent);
				geo.setHeight(model.getGeometry(activity).getHeight() + height);
				model.setGeometry(parent, geo);

				GraphUtils.arrangeChoreography(model, parent, false);
			}
		}
		graph.refresh();
		graph.resetSelection();
		ASAF.getSelectedFileTab().setModified(true);
	}

	public void addParticipantAction(ActionEvent e) {
		boolean top = (Boolean) e.getSource();
		BPMNGraph graph = getGraphComponent().getGraph();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		double yOffset = 0;
		String style = "";

		mxCell subprocess = GraphUtils.getChoreographyActivity(model, cell);
		String id = subprocess.getId() + "_part_" + model.createId(null);
		mxGeometry subgeo = model.getGeometry(subprocess);
		if (top) {
			yOffset = subgeo.getY() - 1;
			style = "participantAdditionalTop";
		} else {
			yOffset = subgeo.getY() + subgeo.getHeight() - 1;
			style = "participantAdditionalBottom";
		}
		if (graph.isCallChoreography(cell)) {
			style += ";strokeWidth=3";
		}
		String value = "Participant";
		Map<String, Participant> participants = model.getAllParticipants();
		int i = 1;
		while (participants.get(value) != null) {
			value = value.substring(0, 11) + " " + i++;
		}

		mxCell participantCell = new mxCell(new Participant(value), new mxGeometry(0, yOffset, Constants.ACTIVITY_WIDTH, Constants.PARTICIPANT_HEIGHT), style);
		participantCell.setId(id);
		participantCell.setVertex(true);
		graph.addCell(participantCell, (mxICell) cell);

		mxGeometry geo = model.getGeometry(cell);
		geo.setHeight(geo.getHeight() + Constants.PARTICIPANT_HEIGHT);
		model.setGeometry(cell, geo);

		GraphUtils.arrangeChoreography(model, cell, false);
		graph.refresh();
		graph.resetSelection();
	}

	public void removePartAction(ActionEvent e) {
		BPMNGraph graph = getGraphComponent().getGraph();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		graph.removeCells(new Object[] { e.getSource() });
		mxGeometry geo = model.getGeometry(cell);
		geo.setHeight(geo.getHeight() - model.getGeometry(e.getSource()).getHeight());
		model.setGeometry(cell, geo);
		GraphUtils.arrangeChoreography(model, cell, false);
		graph.refresh();
		graph.resetSelection();
	}

	public void changeDataCollectionTypeAction(ActionEvent e) {
		boolean collection = (Boolean) e.getSource();
		Graph graph = getGraphComponent().getGraph();
		GraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		XMLElement value = (XMLElement) ((XMLElement) model.getValue(cell)).clone();
		model.setValue(cell, value);
		if (value instanceof DataObjectReference) {
			((DataObjectReference) value).getRefDataObject().setIsCollection(collection);
		} else {
			((BaseElement) value).set("isCollection", String.valueOf(collection));
		}
	}

	public void changeDataTypeAction(ActionEvent e) {
		String type = e.getSource().toString();
		Graph graph = getGraphComponent().getGraph();
		GraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		BaseElement value = (BaseElement) model.getValue(cell);
		if (!value.toName().equals(type)) {
			BaseElement newValue = null;
			XMLCollectionElement parentElement = (XMLCollectionElement) value.getParent();
			if ("dataInput".equals(type)) {
				newValue = new DataInput(((DataOutput) value).getName(), ((DataOutput) value).isCollection());
			} else {
				newValue = new DataOutput(((DataInput) value).getName(), ((DataInput) value).isCollection());
			}
			newValue.setId(value.getId());
			parentElement.add(newValue);
			model.setValue(cell, newValue);
		}
	}

	public void selectProcessAction(ActionEvent e) {
		String part = e.getSource().toString();
		getGraphComponent().getGraph().selectProcess(part);
	}

	public void labelTopAction() {
		setLabelPosition(mxConstants.ALIGN_TOP, "");
	}

	public void labelTopLeftAction() {
		setLabelPosition(mxConstants.ALIGN_TOP, mxConstants.ALIGN_LEFT);
	}

	public void labelLeftAction() {
		setLabelPosition(mxConstants.ALIGN_LEFT, "");
	}

	public void labelBottomLeftAction() {
		setLabelPosition(mxConstants.ALIGN_BOTTOM, mxConstants.ALIGN_LEFT);
	}

	public void labelBottomAction() {
		setLabelPosition(mxConstants.ALIGN_BOTTOM, "");
	}

	public void labelBottomRightAction() {
		setLabelPosition(mxConstants.ALIGN_BOTTOM, mxConstants.ALIGN_RIGHT);
	}

	public void labelRightAction() {
		setLabelPosition(mxConstants.ALIGN_RIGHT, "");
	}

	public void labelTopRightAction() {
		setLabelPosition(mxConstants.ALIGN_TOP, mxConstants.ALIGN_RIGHT);
	}

	private void setLabelPosition(String labelPosition, String alignment) {
		BPMNGraph graph = getGraphComponent().getGraph();
		GraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();

		model.beginUpdate();
		try {
			if (labelPosition.equals(mxConstants.ALIGN_LEFT)) {
				graph.setCellStyles(mxConstants.STYLE_LABEL_POSITION, mxConstants.ALIGN_LEFT);
				graph.setCellStyles(mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.ALIGN_MIDDLE);
				graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_RIGHT);
				graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_MIDDLE);
			} else if (labelPosition.equals(mxConstants.ALIGN_RIGHT)) {
				graph.setCellStyles(mxConstants.STYLE_LABEL_POSITION, mxConstants.ALIGN_RIGHT);
				graph.setCellStyles(mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.ALIGN_MIDDLE);
				graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_LEFT);
				graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_MIDDLE);
			} else if (labelPosition.equals(mxConstants.ALIGN_TOP)) {
				if (alignment.equals(mxConstants.ALIGN_LEFT)) {
					graph.setCellStyles(mxConstants.STYLE_LABEL_POSITION, mxConstants.ALIGN_LEFT);
					graph.setCellStyles(mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.ALIGN_TOP);
					graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_RIGHT);
					graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_BOTTOM);
				} else if (alignment.equals(mxConstants.ALIGN_RIGHT)) {
					graph.setCellStyles(mxConstants.STYLE_LABEL_POSITION, mxConstants.ALIGN_RIGHT);
					graph.setCellStyles(mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.ALIGN_TOP);
					graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_LEFT);
					graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_BOTTOM);
				} else {
					graph.setCellStyles(mxConstants.STYLE_LABEL_POSITION, mxConstants.ALIGN_CENTER);
					graph.setCellStyles(mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.ALIGN_TOP);
					graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_CENTER);
					graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_BOTTOM);
				}
			} else if (labelPosition.equals(mxConstants.ALIGN_BOTTOM)) {
				if (alignment.equals(mxConstants.ALIGN_LEFT)) {
					graph.setCellStyles(mxConstants.STYLE_LABEL_POSITION, mxConstants.ALIGN_LEFT);
					graph.setCellStyles(mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.ALIGN_BOTTOM);
					graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_RIGHT);
					graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_TOP);
				} else if (alignment.equals(mxConstants.ALIGN_RIGHT)) {
					graph.setCellStyles(mxConstants.STYLE_LABEL_POSITION, mxConstants.ALIGN_RIGHT);
					graph.setCellStyles(mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.ALIGN_BOTTOM);
					graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_LEFT);
					graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_TOP);
				} else {
					graph.setCellStyles(mxConstants.STYLE_LABEL_POSITION, mxConstants.ALIGN_CENTER);
					graph.setCellStyles(mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.ALIGN_BOTTOM);
					graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_CENTER);
					graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_TOP);
				}
			}
		} finally {
			model.endUpdate();
		}
		GraphUtils.setElementStyles(graph, cell, mxConstants.STYLE_LABEL_POSITION, mxConstants.STYLE_VERTICAL_LABEL_POSITION, mxConstants.STYLE_ALIGN,
				mxConstants.STYLE_VERTICAL_ALIGN);
	}

	public void edgeStraightAction() {
		setEdgeStyle("straight");
	}

	public void edgeCurveAction() {
		setEdgeStyle("curve");
	}

	public void edgeHorizontalAction() {
		setEdgeStyle("horizontal");
	}

	public void edgeVerticalAction() {
		setEdgeStyle("vertical");
	}

	public void edgeResetAction() {
		setEdgeStyle("reset");
	}

	private void setEdgeStyle(String style) {
		GraphComponent graphComponent = getGraphComponent();
		Graph graph = graphComponent.getGraph();
		GraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		model.beginUpdate();
		if (style.equals(mxConstants.ELBOW_HORIZONTAL) || style.equals(mxConstants.ELBOW_VERTICAL)) {
			graph.setCellStyles(mxConstants.STYLE_SHAPE, mxConstants.SHAPE_CONNECTOR);
			graph.setCellStyles(mxConstants.STYLE_EDGE, mxConstants.EDGESTYLE_ELBOW);
			graph.setCellStyles(mxConstants.STYLE_ELBOW, style);
			GraphUtils.setElementStyles(graph, mxConstants.STYLE_SHAPE, mxConstants.STYLE_EDGE, mxConstants.STYLE_ELBOW);
		} else if (style.equals(Constants.FLOW_STYLE_STRAIGHT)) {
			graph.setCellStyles(mxConstants.STYLE_SHAPE, mxConstants.SHAPE_CONNECTOR);
			graph.setCellStyles(mxConstants.STYLE_EDGE, mxConstants.NONE);
			GraphUtils.removeElementStyles(graph, mxConstants.STYLE_ELBOW);
			GraphUtils.setElementStyles(graph, mxConstants.STYLE_SHAPE, mxConstants.STYLE_EDGE);
		} else if (style.equals(mxConstants.SHAPE_CURVE)) {
			graph.setCellStyles(mxConstants.STYLE_SHAPE, mxConstants.SHAPE_CURVE);
			graph.setCellStyles(mxConstants.STYLE_EDGE, mxConstants.EDGESTYLE_ELBOW);
			GraphUtils.setElementStyles(graph, mxConstants.STYLE_SHAPE, mxConstants.STYLE_EDGE, mxConstants.STYLE_ELBOW);
		} else if (style.equals("reset")) {
			graph.setCellStyles(mxConstants.STYLE_EDGE, mxConstants.EDGESTYLE_ELBOW);
			graph.setCellStyles(mxConstants.STYLE_SHAPE, mxConstants.SHAPE_CONNECTOR);
			model.getGeometry(cell).setPoints(null);
			graphComponent.refresh();
			GraphUtils.removeElementStyles(graph);
		} else {
			model.setStyle(cell, style);
		}
		model.endUpdate();
	}

	public void resetLabelStyleAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		graph.setCellStyles(mxConstants.STYLE_FONTCOLOR, null);
		graph.setCellStyles(mxConstants.STYLE_LABEL_BACKGROUNDCOLOR, null);
		graph.setCellStyles(mxConstants.STYLE_LABEL_BORDERCOLOR, null);
		GraphUtils.removeElementStyles(graph, mxConstants.STYLE_FONTCOLOR, mxConstants.STYLE_LABEL_BACKGROUNDCOLOR, mxConstants.STYLE_LABEL_BORDERCOLOR);
	}

	public void swapPartAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		GraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		Object[] partCells = mxGraphModel.getChildVertices(model, cell);
		model.beginUpdate();
		mxCell topPart = null;
		mxCell bottomPart = null;
		for (int i = 0; i < partCells.length; i++) {
			if (!graph.isAdditionalChoreographyParticipant(partCells[i])) {
				if (graph.isTopChoreographyParticipant(partCells[i])) {
					topPart = (mxCell) partCells[i];
				} else if (graph.isBottomChoreographyParticipant(partCells[i])) {
					bottomPart = (mxCell) partCells[i];
				}
			}
		}
		mxGeometry geo = topPart.getGeometry();
		String style = topPart.getStyle();
		model.setStyle(topPart, bottomPart.getStyle());
		model.setStyle(bottomPart, style);
		model.setGeometry(topPart, bottomPart.getGeometry());
		model.setGeometry(bottomPart, geo);
		model.endUpdate();
	}

	public void moveLaneAction(ActionEvent e) {
		boolean up = (Boolean) e.getSource();
		BPMNGraph graph = getGraphComponent().getGraph();
		BPMNGraphModel model = graph.getModel();

		if (graph != null && !graph.isSelectionEmpty()) {
			Object lane = graph.getSelectionCell();
			Object parent = model.getParent(lane);
			mxGeometry pgeo = model.getGeometry(parent);

			mxGeometry geo = (mxGeometry) model.getGeometry(lane).clone();
			if (up) {
				if (geo.getY() == 0) {
					geo.setY(pgeo.getHeight());
				} else {
					for (Object l : model.getChildLanesInOrder(parent)) {
						if (l != lane) {
							mxGeometry lgeo = model.getGeometry(l);
							if (lgeo.getY() + lgeo.getHeight() == geo.getY()) {
								geo.setY(lgeo.getY() - 1);
								break;
							}
						}
					}
				}
			} else {
				if (geo.getY() + geo.getHeight() == pgeo.getHeight()) {
					geo.setY(-1);
				} else {
					geo.setY(geo.getY() + geo.getHeight() + 1);
				}
			}
			model.setGeometry(lane, geo);
			GraphUtils.arrangeChildLanesInOrder(graph, parent);
		}
	}

	public void editCalledProcessAction() {
		getBPMNFileTab().openNewDiagramTab();
	}

	public void deleteDiagramAction() {
		int o = JOptionPane.showConfirmDialog(null, ResourceMap.getString("confirmDeleteDiagram.text", getBPMNFileTab().getDiagramName()),
				ResourceMap.getString("confirmDelete.Dialog.title"), JOptionPane.YES_NO_CANCEL_OPTION);
		if (o == JOptionPane.YES_OPTION) {
			getBPMNFileTab().deleteSelectedGraphComponent();
		}

	}

	public void addArtifactsAction() {
		JFileChooser fc = new JFileChooser();
		fc.setAcceptAllFileFilterUsed(false);
		fc.setMultiSelectionEnabled(true);
		fc.setFileFilter(new DefaultFileFilter(".png", "Image files (.png, .jpeg, .jpg, .gif)") {
			public boolean accept(File file) {
				String lcase = file.getName().toLowerCase();
				return super.accept(file) || lcase.endsWith(".jpeg") || lcase.endsWith(".jpg") || lcase.endsWith(".gif");
			}
		});
		int rc = fc.showDialog(null, ResourceMap.getString("selectFile.Button.text"));
		if (rc == JFileChooser.APPROVE_OPTION) {
			PaletteView paletteView = (PaletteView) ASAF.getDockController().getSingleDockable("palette");
			paletteView.getArtifactsPalette().importingImages = fc.getSelectedFiles();
			if (paletteView.getArtifactsPalette().importingImages.length > 0) {
				BPMNEditorDialog.getInstance().show(false, paletteView.getArtifactsPalette(), BPMNEditorPanelFactory.CREATE_CATEGORY);
			}
		}
	}

	public void eventDefinitionAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();

		if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
			cell = GraphUtils.getChoreographyActivity(model, cell);
		}
		XMLElement el = null;
		if (cell != null && model.getValue(cell) instanceof XMLElement) {
			el = (XMLElement) model.getValue(cell);
		}

		if (el instanceof Event) {
			if (((Event) el).getEventDefinitionList().isEmpty()) {
				BPMNEditorDialog.getInstance().show(((Event) el).getRefEventDefinition());
			} else {
				BPMNEditorDialog.getInstance().show(((Event) el).getEventDefinition());
			}
		}
	}

	public void defEventDefinitionsAction() {
		BPMNEditorDialog.getInstance().show(getGraphComponent().getGraph().getBpmnModel(), "eventDefinitions");
	}

	public void eventDefinitionsAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();

		if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
			cell = GraphUtils.getChoreographyActivity(model, cell);
		}
		XMLElement el = null;
		if (cell != null && model.getValue(cell) instanceof XMLElement) {
			el = (XMLElement) model.getValue(cell);
		}

		if (el instanceof Event) {
			BPMNEditorDialog.getInstance().show(((Event) el).getEventDefinitions());
		}
	}

	public void dataPropertiesAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		Definitions bpmnModel = graph.getBpmnModel();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		if (cell == null && graph.getCurrentRoot() != null && model.getParent(graph.getCurrentRoot()) != model.getRoot()) {
			cell = graph.getCurrentRoot();
		}

		if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
			cell = GraphUtils.getChoreographyActivity(model, cell);
		}
		XMLElement el = null;
		if (cell != null && model.getValue(cell) instanceof XMLElement) {
			el = (XMLElement) model.getValue(cell);
		}

		if (el == null) {
			if (model.getParent(graph.getCurrentRoot()) == model.getRoot()) {
				el = bpmnModel.getProcess(((mxCell) graph.getCurrentRoot()).getId());
			}
			if (el == null) {
				el = BPMNModelUtils.getDefaultProcess(bpmnModel);
			}
		} else if (el instanceof Lane) {
			el = BPMNModelUtils.getParentProcess(el);
		} else if (el instanceof Participant) {
			el = bpmnModel.getProcess(((Participant) el).getProcessRef());
		}
		if (el instanceof Activity || el instanceof Event || el instanceof BPMNProcess) {
			BPMNEditorDialog.getInstance().show(((XMLComplexElement) el).get("properties"), "dataProperties");
		}
	}

	public void dataInOutAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		Definitions bpmnModel = graph.getBpmnModel();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		if (cell == null && graph.getCurrentRoot() != null && model.getParent(graph.getCurrentRoot()) != model.getRoot()) {
			cell = graph.getCurrentRoot();
		}

		if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
			cell = GraphUtils.getChoreographyActivity(model, cell);
		}
		XMLElement el = null;
		if (cell != null && model.getValue(cell) instanceof XMLElement) {
			el = (XMLElement) model.getValue(cell);
		}

		if (el == null) {
			if (model.getParent(graph.getCurrentRoot()) == model.getRoot()) {
				el = bpmnModel.getProcess(((mxCell) graph.getCurrentRoot()).getId());
			}
			if (el == null) {
				el = BPMNModelUtils.getDefaultProcess(bpmnModel);
			}
		} else if (el instanceof Lane) {
			el = BPMNModelUtils.getParentProcess(el);
		} else if (el instanceof Participant) {
			el = ((Participant) el).getRefProcess();
		}

		if (el instanceof Activity || el instanceof BPMNProcess) {
			BPMNEditorDialog.getInstance().show(el, "dataInputOutputs");
		} else if (el instanceof CatchEvent) {
			BPMNEditorDialog.getInstance().show(el, "dataOutputs");
		} else if (el instanceof ThrowEvent) {
			BPMNEditorDialog.getInstance().show(el, "dataInputs");
		}
	}

	public void loopCharacteristicsAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		if (cell == null && graph.getCurrentRoot() != null && model.getParent(graph.getCurrentRoot()) != model.getRoot()) {
			cell = graph.getCurrentRoot();
		}

		if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
			cell = GraphUtils.getChoreographyActivity(model, cell);
		}
		XMLElement el = null;
		if (cell != null && model.getValue(cell) instanceof XMLElement) {
			el = (XMLElement) model.getValue(cell);
		}

		if (el instanceof Activity) {
			BPMNEditorDialog.getInstance().show(((Activity) el).getLoopCharacteristics());
		}
	}

	public void dataObjectsAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		Definitions bpmnModel = graph.getBpmnModel();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		if (cell == null && graph.getCurrentRoot() != null && model.getParent(graph.getCurrentRoot()) != model.getRoot()) {
			cell = graph.getCurrentRoot();
		}

		if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
			cell = GraphUtils.getChoreographyActivity(model, cell);
		}
		XMLElement el = null;
		if (cell != null && model.getValue(cell) instanceof XMLElement) {
			el = (XMLElement) model.getValue(cell);
		}

		if (el == null) {
			if (model.getParent(graph.getCurrentRoot()) == model.getRoot()) {
				el = bpmnModel.getProcess(((mxCell) graph.getCurrentRoot()).getId());
			}
			if (el == null) {
				el = BPMNModelUtils.getDefaultProcess(bpmnModel);
			}
		} else if (el instanceof Lane) {
			el = BPMNModelUtils.getParentProcess(el);
		} else if (el instanceof Participant) {
			el = bpmnModel.getProcess(((Participant) el).getProcessRef());
		}
		if (el instanceof SubProcess || el instanceof BPMNProcess) {
			BPMNEditorDialog.getInstance().show(((XMLComplexElement) el).get("flowElements"), "dataObjects");
		}
	}

	public void resourceAssignmentAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		Definitions bpmnModel = graph.getBpmnModel();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		if (cell == null && graph.getCurrentRoot() != null && model.getParent(graph.getCurrentRoot()) != model.getRoot()) {
			cell = graph.getCurrentRoot();
		}

		if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
			cell = GraphUtils.getChoreographyActivity(model, cell);
		}
		XMLElement el = null;
		if (cell != null && model.getValue(cell) instanceof XMLElement) {
			el = (XMLElement) model.getValue(cell);
		}

		if (el == null) {
			if (model.getParent(graph.getCurrentRoot()) == model.getRoot()) {
				el = bpmnModel.getProcess(((mxCell) graph.getCurrentRoot()).getId());
			}
			if (el == null) {
				el = BPMNModelUtils.getDefaultProcess(bpmnModel);
			}
		} else if (el instanceof Lane) {
			el = BPMNModelUtils.getParentProcess(el);
		} else if (el instanceof Participant) {
			el = bpmnModel.getProcess(((Participant) el).getProcessRef());
		}
		if (el instanceof Activity || el instanceof BPMNProcess) {
			BPMNEditorDialog.getInstance().show(((XMLComplexElement) el).get("resources"));
		}
	}

	public void dataStateAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();

		if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
			cell = GraphUtils.getChoreographyActivity(model, cell);
		}
		XMLElement el = null;
		if (cell != null && model.getValue(cell) instanceof XMLElement) {
			el = (XMLElement) model.getValue(cell);
		}

		if (el instanceof DataObjectReference) {
			BPMNEditorDialog.getInstance().show(((DataObjectReference) el).get("dataState"));
		}
	}

	public void conditionExpressionAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		BPMNGraphModel model = graph.getModel();
		mxCell cell = (mxCell) graph.getSelectionCell();

		if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
			cell = GraphUtils.getChoreographyActivity(model, cell);
		}
		XMLElement el = null;
		if (cell != null && model.getValue(cell) instanceof XMLElement) {
			el = (XMLElement) model.getValue(cell);
		}

		if (model.isSequenceFlow(cell) && !model.isDefaultSequenceFlow(cell) && !model.isEvent(cell.getTerminal(true))
				&& !model.isEventGateway(cell.getTerminal(true)) && !model.isParallelGateway(cell.getTerminal(true))) {
			BPMNEditorDialog.getInstance().show(((SequenceFlow) el).getConditionExpression());
		}
	}

	public void documentationsAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		Definitions bpmnModel = graph.getBpmnModel();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		if (cell == null && graph.getCurrentRoot() != null && model.getParent(graph.getCurrentRoot()) != model.getRoot()) {
			cell = graph.getCurrentRoot();
		}

		if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
			cell = GraphUtils.getChoreographyActivity(model, cell);
		}
		XMLElement el = null;
		if (cell != null && model.getValue(cell) instanceof XMLElement) {
			el = (XMLElement) model.getValue(cell);
		}

		if (el == null) {
			if (model.getParent(graph.getCurrentRoot()) == model.getRoot()) {
				el = bpmnModel.getProcess(((mxCell) graph.getCurrentRoot()).getId());
			}
			if (el == null) {
				el = BPMNModelUtils.getDefaultProcess(bpmnModel);
			}
		}
		if (el instanceof BaseElement) {
			BPMNEditorDialog.getInstance().show(((BaseElement) el).getDocumentations(), "documentations");
		}
	}

	public void extensionElementsAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		Definitions bpmnModel = graph.getBpmnModel();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();
		if (cell == null && graph.getCurrentRoot() != null && model.getParent(graph.getCurrentRoot()) != model.getRoot()) {
			cell = graph.getCurrentRoot();
		}

		if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
			cell = GraphUtils.getChoreographyActivity(model, cell);
		}
		XMLElement el = null;
		if (cell != null && model.getValue(cell) instanceof XMLElement) {
			el = (XMLElement) model.getValue(cell);
		}

		if (el == null) {
			if (model.getParent(graph.getCurrentRoot()) == model.getRoot()) {
				el = bpmnModel.getProcess(((mxCell) graph.getCurrentRoot()).getId());
			}
			if (el == null) {
				el = BPMNModelUtils.getDefaultProcess(bpmnModel);
			}
		}
		if (el instanceof BaseElement) {
			BPMNEditorDialog.getInstance().show(((BaseElement) el).getExtensionElements(), "extensionElements");
		}
	}

	public void processPropertiesAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		Definitions bpmnModel = graph.getBpmnModel();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();

		if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
			cell = GraphUtils.getChoreographyActivity(model, cell);
		}
		XMLElement el = null;
		if (cell != null && model.getValue(cell) instanceof XMLElement) {
			el = (XMLElement) model.getValue(cell);
		}

		if (el == null) {
			if (model.getParent(graph.getCurrentRoot()) == model.getRoot()) {
				el = bpmnModel.getProcess(((mxCell) graph.getCurrentRoot()).getId());
			}
			if (el == null) {
				el = BPMNModelUtils.getDefaultProcess(bpmnModel);
			}
		} else if (el instanceof Lane) {
			el = BPMNModelUtils.getParentProcess(el);
		} else if (el instanceof Participant) {
			el = bpmnModel.getProcess(((Participant) el).getProcessRef());
		}
		if (el instanceof BPMNProcess) {
			BPMNEditorDialog.getInstance().show(el);
		}
	}

	public void elementAction() {
		BPMNGraph graph = getGraphComponent().getGraph();
		BPMNGraphModel model = graph.getModel();
		Object cell = graph.getSelectionCell();

		if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
			cell = GraphUtils.getChoreographyActivity(model, cell);
		}
		XMLElement el = null;
		if (cell != null && model.getValue(cell) instanceof XMLElement) {
			el = (XMLElement) model.getValue(cell);
		}
		BPMNEditorDialog.getInstance().show(el);
	}

	public void rootElementAction(ActionEvent e) {
		BPMNEditorDialog.getInstance().show(getGraphComponent().getGraph().getBpmnModel(), e.getSource().toString());
	}

	public void labelBorderAction() {
		setColor(ResourceMap.getString("labelBorder.Dialog.title"), mxConstants.STYLE_LABEL_BORDERCOLOR);
	}

	private void setColor(String name, String key) {
		Graph graph = getGraphComponent().getGraph();
		if (!graph.isSelectionEmpty()) {
			Color newColor = JColorChooser.showDialog(null, name, null);
			if (newColor != null) {
				int index = Constants.LAST_FILLCOLOR.indexOf(newColor);
				if (index > -1) {
					Constants.LAST_FILLCOLOR.remove(index);
				} else {
					Constants.LAST_FILLCOLOR.remove(Constants.LAST_FILLCOLOR.size() - 1);
				}
				Constants.LAST_FILLCOLOR.add(0, newColor);
				// TODO: ASAF
				// bpmnEditor.getMainToolBar().getColorCombo().setModel(new
				// DefaultComboBoxModel(Constants.LAST_FILLCOLOR.toArray()));
				if (newColor.getAlpha() < 255) {
					int opacity = (int) (((double) newColor.getAlpha() / 255) * 100);
					graph.setCellStyles(mxConstants.STYLE_OPACITY, Integer.toString(opacity));
					GraphUtils.setElementStyles(graph, mxConstants.STYLE_OPACITY);
				}

				graph.setCellStyles(key, mxUtils.hexString(newColor));
				GraphUtils.setElementStyles(graph, key);
			}
		}
	}

	private BPMNFileTab getBPMNFileTab() {
		FileTab fileTab = ASAF.getSelectedFileTab();
		if (fileTab instanceof BPMNFileTab) {
			return (BPMNFileTab) fileTab;
		}
		return null;
	}

	private BPMNGraphComponent getGraphComponent() {
		BPMNGraphComponent graphComponent = null;
		FileTab fileTab = ASAF.getSelectedFileTab();
		if (fileTab instanceof BPMNFileTab) {
			graphComponent = (BPMNGraphComponent) ((BPMNFileTab) fileTab).getGraphComponent();
		}
		return graphComponent;
	}

	protected class DefaultFileFilter extends FileFilter {

		private String extension;

		private String description;

		public DefaultFileFilter(String extension, String description) {
			this.extension = extension.toLowerCase();
			this.description = description;
		}

		public boolean accept(File f) {
			String filename = f.getName().toLowerCase();
			return f.isDirectory() || filename.toLowerCase().endsWith(extension);
		}

		public String getDescription() {
			return description;
		}

		public String getExtension() {
			return extension;
		}
	}
}
