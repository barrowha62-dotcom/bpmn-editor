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
package org.yaoqiang.bpmn.graph.io;

import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.io.InputStream;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.JOptionPane;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.bpmn.graph.model.BPMNGraphModel;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.graph.layout.TreeLayout;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.graph.util.Resources;
import org.yaoqiang.graph.view.ArtifactMap;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLConstants;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.XMLParsingErrors.ErrorMessage;
import org.yaoqiang.model.bpmn.BPMNModelCodec;
import org.yaoqiang.model.bpmn.BPMNModelConstants;
import org.yaoqiang.model.bpmn.BPMNModelEntityResolver;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.artifacts.Artifacts;
import org.yaoqiang.model.bpmn.elements.artifacts.TextAnnotation;
import org.yaoqiang.model.bpmn.elements.bpmndi.BPMNDiagram;
import org.yaoqiang.model.bpmn.elements.bpmndi.BPMNEdge;
import org.yaoqiang.model.bpmn.elements.bpmndi.BPMNPlane;
import org.yaoqiang.model.bpmn.elements.bpmndi.BPMNShape;
import org.yaoqiang.model.bpmn.elements.bpmndi.Bounds;
import org.yaoqiang.model.bpmn.elements.choreography.Choreography;
import org.yaoqiang.model.bpmn.elements.choreography.GlobalChoreographyTask;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.CallChoreography;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.ChoreographyActivity;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.ChoreographyTask;
import org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities.SubChoreography;
import org.yaoqiang.model.bpmn.elements.collaboration.Collaboration;
import org.yaoqiang.model.bpmn.elements.collaboration.MessageFlow;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.core.common.Message;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.Lane;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.util.XMLModelUtils;

import com.mxgraph.io.mxCodec;
import com.mxgraph.layout.mxIGraphLayout;
import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxRectangle;

/**
 * BPMNCodec
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BPMNCodec {

	protected BPMNModelCodec bpmnCodec = new BPMNModelCodec();
	protected mxCodec codec = new mxCodec();

	protected BPMNGraph graph;
	protected BPMNGraphModel model;
	protected Definitions bpmnModel;
	protected Map<String, String> namespaces;

	protected String bpmndiPrefix;
	protected String diPrefix;
	protected String dcPrefix;

	protected boolean autolayout;

	protected Map<String, XMLElement> bpmnElementMap = new HashMap<String, XMLElement>();
	protected Map<String, BPMNShape> messageShapes = new HashMap<String, BPMNShape>();

	public BPMNCodec(BPMNGraph graph) {
		this.graph = graph;
		this.model = graph.getModel();
		setBpmnModel(graph.getBpmnModel());
	}

	public void setBpmnModel(Definitions bpmnModel) {
		this.bpmnModel = bpmnModel;
		this.namespaces = bpmnModel.getNamespaces();

		bpmndiPrefix = namespaces.get(BPMNModelConstants.BPMN_DI_NS);
		diPrefix = namespaces.get(BPMNModelConstants.DI_NS);
		dcPrefix = namespaces.get(BPMNModelConstants.DC_NS);
		if (bpmndiPrefix == null) {
			bpmndiPrefix = "";
		} else if (bpmndiPrefix.length() != 0) {
			bpmndiPrefix += ":";
		}
		if (diPrefix == null) {
			diPrefix = "";
		} else if (diPrefix.length() != 0) {
			diPrefix += ":";
		}
		if (dcPrefix == null) {
			dcPrefix = "";
		} else if (dcPrefix.length() != 0) {
			dcPrefix += ":";
		}
	}

	public Document encode() {
		Document doc = XMLModelUtils.createDocument();

		Set<String> customArtifacts = new HashSet<String>();
		Set<XMLExtensionElement> customArtifactEls = new HashSet<XMLExtensionElement>();
		Artifacts artifacts = BPMNModelUtils.getArtifacts(bpmnModel, false);
		if (artifacts != null) {
			for (XMLElement a : artifacts.getXMLElements()) {
				if (a instanceof TextAnnotation && "image/png".equals(((TextAnnotation) a).getTextFormat())) {
					String artifact = ((TextAnnotation) a).getText();
					XMLElement nameEl = ((TextAnnotation) a).get("yaoqiang:name");
					if (nameEl != null) {
						artifact = nameEl.toValue();
					}
					customArtifacts.add(artifact);
				}
			}
			if (!customArtifacts.isEmpty()) {
				XMLExtensionElement extensionElements = ((BaseElement) artifacts.getParent()).getExtensionElements();
				for (String ca : customArtifacts) {
					if (ArtifactMap.getArtifact(ca) == null) {
						continue;
					}
					XMLExtensionElement artifactElement = new XMLExtensionElement(extensionElements, "yaoqiang:artifact");
					artifactElement.setPrefix("yaoqiang");
					artifactElement.addAttribute(new XMLAttribute(artifactElement, "name", ca));
					artifactElement.addAttribute(new XMLAttribute(artifactElement, "image", ArtifactMap.getArtifact(ca)));
					extensionElements.addChildElement(artifactElement);
					customArtifactEls.add(artifactElement);
				}
			}

		}

		addExtensionElements();

		addDiagramInfo();

		Element defs = bpmnCodec.encode(doc, bpmnModel);

		removeDiagramInfo();
		if (!customArtifactEls.isEmpty()) {
			XMLExtensionElement extensionElements = ((BaseElement) artifacts.getParent()).getExtensionElements();
			for (XMLExtensionElement ca : customArtifactEls) {
				extensionElements.removeChildElement(ca);
			}
		}

		if (bpmndiPrefix.length() == 0) {
			defs.setAttribute("xmlns", BPMNModelConstants.BPMN_DI_NS);
		}

		try {
			Object currentRoot = graph.getCurrentRoot();
			double scale = graph.getView().getScale();
			graph.getView().setScale(1);
			for (Object r : mxGraphModel.getChildren(model, model.getRoot())) {
				if (model.getChildCount(r) > 0) {
					encodeBPMNDiagram(defs, (mxCell) r);
				}
			}
			graph.getView().setCurrentRoot(currentRoot);
			graph.getView().setScale(scale);
		} catch (Exception e) {
			e.printStackTrace();
			if (!GraphicsEnvironment.isHeadless()) {
				JOptionPane.showMessageDialog(null, e.getStackTrace(), "Please Capture This Error Screen Shots and Submit this BUG.",
						JOptionPane.ERROR_MESSAGE);
			}
		}

		return doc;
	}

	private void addExtensionElements() {
		BaseElement container = BPMNModelUtils.getDefaultFlowElementsContainer(bpmnModel);
		if (container == null) {
			return;
		}
		XMLExtensionElement parent = container.getExtensionElements();
		XMLExtensionElement descriptionElement = parent.getChildElement("yaoqiang:description");
		if (descriptionElement == null) {
			descriptionElement = new XMLExtensionElement(parent, "yaoqiang:description");
			descriptionElement.setPrefix("yaoqiang");
			XMLExtensionElement valueElement = new XMLExtensionElement(descriptionElement, "#cdata-section");
			descriptionElement.addChildElement(valueElement);
			parent.addChildElement(descriptionElement);
		}
		descriptionElement.setValue(bpmnModel.getDescription());

		for (XMLExtensionElement ext : bpmnModel.getExtensionElements().getCustomChildElements()) {
			XMLAttribute attrId = (XMLAttribute) ext.getAttribute("id");
			if (attrId != null) {
				parent.removeChildElement(parent.getCustomChildElement(attrId.toValue()));
			}
			ext.setParent(parent);
			parent.addChildElement(ext);
		}
	}

	private void addDiagramInfo() {
		for (Object r : mxGraphModel.getChildren(model, model.getRoot())) {
			if (model.getChildCount(r) > 0) {
				mxCell root = (mxCell) r;
				XMLExtensionElement parent = null;
				if (root == model.getChildAt(model.getRoot(), 0)) {
					PageFormat pageFormat = model.getPageFormat();
					Paper paper = pageFormat.getPaper();
					parent = BPMNModelUtils.getDefaultFlowElementsContainer(bpmnModel).getExtensionElements();
					XMLExtensionElement pageFormatElement = new XMLExtensionElement(parent, "yaoqiang:pageFormat");
					pageFormatElement.setPrefix("yaoqiang");
					pageFormatElement.addAttribute(new XMLAttribute(pageFormatElement, "orientation", String.valueOf(pageFormat.getOrientation())));
					pageFormatElement.addAttribute(new XMLAttribute(pageFormatElement, "width", String.valueOf(paper.getWidth())));
					pageFormatElement.addAttribute(new XMLAttribute(pageFormatElement, "height", String.valueOf(paper.getHeight())));
					pageFormatElement.addAttribute(new XMLAttribute(pageFormatElement, "imageableX", String.valueOf(paper.getImageableX())));
					pageFormatElement.addAttribute(new XMLAttribute(pageFormatElement, "imageableY", String.valueOf(paper.getImageableY())));
					pageFormatElement.addAttribute(new XMLAttribute(pageFormatElement, "imageableWidth", String.valueOf(paper.getImageableWidth())));
					pageFormatElement.addAttribute(new XMLAttribute(pageFormatElement, "imageableHeight", String.valueOf(paper.getImageableHeight())));
					parent.addChildElement(pageFormatElement);
				} else {
					parent = bpmnModel.getRootElement(root.getId()).getExtensionElements();
				}
				Element value = (Element) root.getValue();
				XMLExtensionElement pageElement = new XMLExtensionElement(parent, "yaoqiang:page");
				pageElement.setPrefix("yaoqiang");
				pageElement.addAttribute(new XMLAttribute(pageElement, "background", value.getAttribute("background")));
				pageElement.addAttribute(new XMLAttribute(pageElement, "horizontalCount", value.getAttribute("horizontalCount")));
				pageElement.addAttribute(new XMLAttribute(pageElement, "verticalCount", value.getAttribute("verticalCount")));
				parent.addChildElement(pageElement);
			}
		}
	}

	private void removeDiagramInfo() {
		for (Object r : mxGraphModel.getChildren(model, model.getRoot())) {
			if (model.getChildCount(r) > 0) {
				mxCell root = (mxCell) r;
				XMLExtensionElement parent = null;
				if (root == model.getChildAt(model.getRoot(), 0)) {
					parent = BPMNModelUtils.getDefaultFlowElementsContainer(bpmnModel).getExtensionElements();
					parent.removeChildElement(parent.getChildElement("yaoqiang:pageFormat"));
				} else {
					parent = bpmnModel.getRootElement(root.getId()).getExtensionElements();
				}
				parent.removeChildElement(parent.getChildElement("yaoqiang:page"));
			}
		}
	}

	public void encodeBPMNDiagram(Element defs, mxCell root) {

		Element diagram = defs.getOwnerDocument().createElement(bpmndiPrefix + "BPMNDiagram");
		Element plane = defs.getOwnerDocument().createElement(bpmndiPrefix + "BPMNPlane");
		diagram.appendChild(plane);
		defs.appendChild(diagram);

		if (root == model.getChildAt(model.getRoot(), 0)) {
			// diagram.setAttribute("documentation", documentation);
			BaseElement container = BPMNModelUtils.getDefaultFlowElementsContainer(bpmnModel);
			plane.setAttribute("bpmnElement", container.getId());
			diagram.setAttribute("id", "Yaoqiang_Diagram-" + container.getId());
		} else {
			plane.setAttribute("bpmnElement", root.getId());
			diagram.setAttribute("id", "Yaoqiang_Diagram-" + root.getId());
		}

		diagram.setAttribute("name", ((Element) root.getValue()).getAttribute("name"));

		String resolution = "96.0";
		BPMNDiagram bpmnDiagram = bpmnModel.getFirstBPMNDiagram();
		if (bpmnDiagram != null && bpmnDiagram.getResolution().length() > 0) {
			resolution = bpmnDiagram.getResolution();
		}
		diagram.setAttribute("resolution", resolution);
		if (graph.getView().getCurrentRoot() != null && graph.getView().getCurrentRoot() != root) {
			graph.getView().setCurrentRoot(root);
		}

		List<Object> vertices = new ArrayList<Object>();
		GraphUtils.getAllVerticesInOrder(model, root, vertices);
		List<Object> edges = model.getAllEdgesInOrder(root);
		encodeBPMNShapes(plane, vertices);
		encodeBPMNEdges(plane, edges);
	}

	public void encodeBPMNShapes(Element plane, List<Object> vertices) {
		Element el = null;
		Element label = null;
		Element bounds = null;
		Element labelBounds = null;

		for (Object v : vertices) {
			if (model.isChoreographyTask(v) || model.isChoreographySubprocess(v)) {
				continue;
			}

			mxCell cell = (mxCell) v;
			String cellId = cell.getId();
			el = plane.getOwnerDocument().createElement(bpmndiPrefix + "BPMNShape");
			if (graph.isChoreography(cell) || graph.isSubChoreography(cell)) {
				if (cellId.endsWith("_act")) {
					cellId = cellId.substring(0, cellId.length() - 4);
				} else {
					if (graph.isChoreography(cell)) {
						cellId = cellId + "_CT";
					} else {
						cellId = cellId + "_SC";
					}
				}
				el.setAttribute("id", "Yaoqiang-" + cellId);
				el.setAttribute("bpmnElement", cellId);
			} else if (model.isChoreographyParticipant(cell)) {
				int index = cellId.indexOf("_part_");
				String pShapeId = cellId.substring(0, index);
				el.setAttribute("id", "Yaoqiang-" + cellId);
				el.setAttribute("bpmnElement", cellId.substring(index + 6));
				el.setAttribute("choreographyActivityShape", "Yaoqiang-" + pShapeId);
				String init = "_non";
				if (model.isInitiatingChoreographyParticipant(cell)) {
					init = "";
				}
				if (graph.isAdditionalChoreographyParticipant(cell)) {
					el.setAttribute("participantBandKind", "middle" + init + "_initiating");
				} else if (graph.isTopChoreographyParticipant(cell)) {
					el.setAttribute("participantBandKind", "top" + init + "_initiating");
				} else if (graph.isBottomChoreographyParticipant(cell)) {
					el.setAttribute("participantBandKind", "bottom" + init + "_initiating");
				}
			} else {
				el.setAttribute("id", "Yaoqiang-" + cellId);
				el.setAttribute("bpmnElement", cellId);
			}
			if (graph.isSwimlane(cell)) {
				el.setAttribute("isHorizontal", Boolean.toString(!graph.isVerticalSwimlane(cell)));
				el.setAttribute("isExpanded", Boolean.toString(!graph.isCollapsedSwimlane(cell)));
			} else if (model.isSubProcess(cell)) {
				el.setAttribute("isExpanded", Boolean.toString(model.isExpandedSubProcess(cell)));
			} else if (graph.isSubChoreography(cell)) {
				el.setAttribute("isExpanded", Boolean.toString(model.isExpandedSubProcess(GraphUtils.getChoreographyActivity(model, cell))));
			} else if (model.isCallProcess(cell)) {
				el.setAttribute("isExpanded", "false");
			} else if (cell.getStyle().startsWith("exclusiveGatewayWithIndicator")) {
				el.setAttribute("isMarkerVisible", "true");
			} else if (cell.getStyle().startsWith("exclusiveGateway")) {
				el.setAttribute("isMarkerVisible", "false");
			}
			bounds = plane.getOwnerDocument().createElement(dcPrefix + "Bounds");
			BPMNCodecUtils.setBounds(graph, cell, bounds);
			el.appendChild(bounds);

			label = plane.getOwnerDocument().createElement(bpmndiPrefix + "BPMNLabel");
			labelBounds = plane.getOwnerDocument().createElement(dcPrefix + "Bounds");
			BPMNCodecUtils.setLabelBounds(graph, cell, labelBounds);
			label.appendChild(labelBounds);
			el.appendChild(label);

			plane.appendChild(el);
		}
	}

	public void encodeBPMNEdges(Element plane, List<Object> edges) {
		Element el = null;
		Element label = null;
		Element bounds = null;
		Element labelBounds = null;

		List<mxCell> associations = new ArrayList<mxCell>();

		for (Object e : edges) {
			mxCell cell = (mxCell) e;
			if (model.isAssociation(cell)) {
				associations.add(cell);
				continue;
			}
			if (cell.getSource() == null || cell.getTarget() == null) {
				continue;
			}
			el = BPMNCodecUtils.generateEdgeElement(graph, cell, plane, bpmndiPrefix, dcPrefix, diPrefix);
			if (model.isMessageFlow(cell) && model.getChildCount(cell) > 0) {
				mxCell message = (mxCell) model.getChildAt(cell, 0);
				String messageId = message.getId();
				if (graph.isInitiatingMessage(message)) {
					el.setAttribute("messageVisibleKind", "initiating");
				} else {
					el.setAttribute("messageVisibleKind", "non_initiating");
				}

				Element msgShape = plane.getOwnerDocument().createElement(bpmndiPrefix + "BPMNShape");
				msgShape.setAttribute("id", "Yaoqiang-" + messageId);
				msgShape.setAttribute("bpmnElement", messageId);
				bounds = plane.getOwnerDocument().createElement(dcPrefix + "Bounds");
				BPMNCodecUtils.setBounds(graph, message, bounds);
				msgShape.appendChild(bounds);
				label = plane.getOwnerDocument().createElement(bpmndiPrefix + "BPMNLabel");
				labelBounds = plane.getOwnerDocument().createElement(dcPrefix + "Bounds");
				BPMNCodecUtils.setLabelBounds(graph, message, labelBounds);
				label.appendChild(labelBounds);
				msgShape.appendChild(label);
				plane.appendChild(msgShape);
			}
			plane.appendChild(el);

		}

		for (mxCell e : associations) {
			el = BPMNCodecUtils.generateEdgeElement(graph, e, plane, bpmndiPrefix, dcPrefix, diPrefix);
			plane.appendChild(el);
		}
	}

	public List<ErrorMessage> decode(Object file) {
		return decode(file, false, null, null);
	}

	public List<ErrorMessage> decode(Object file, boolean isFragment, Point dropPoint, Object target) {
		List<ErrorMessage> errorMessages = new ArrayList<ErrorMessage>();
		if (file == null) {
			return errorMessages;
		}

		mxCell root = (mxCell) model.getRoot();
		if (isFragment) {
			bpmnModel = new Definitions();
		}
		Document doc = XMLModelUtils.parseXML(file, !(file instanceof InputStream), new BPMNModelEntityResolver(), new String[] { "BPMN20.xsd" },
				errorMessages);
		if (doc == null) {
			if (!GraphicsEnvironment.isHeadless()) {
				JOptionPane.showMessageDialog(null, Resources.getString(isFragment ? "WarningNotAValidBPMNFragment.text" : "WarningNotAValidBPMNFile.text"),
						Resources.getString("warning.Dialog.title"), JOptionPane.WARNING_MESSAGE);
			}
			return errorMessages;
		} else if (errorMessages.size() > 0) {
			graph.setValid(false);
			if (!GraphicsEnvironment.isHeadless()) {
				ASAF.setLastOpenFile("");
				JOptionPane.showMessageDialog(null, Resources.getString("WarningNotAValidBPMNFileHTML.text"), Resources.getString("warning.Dialog.title"),
						JOptionPane.WARNING_MESSAGE);
			}
		}

		bpmnCodec.decode(doc.getDocumentElement(), bpmnModel);

		Artifacts artifacts = BPMNModelUtils.getArtifacts(bpmnModel, false);
		if (artifacts != null) {
			Set<XMLExtensionElement> customArtifactEls = new HashSet<XMLExtensionElement>();
			XMLExtensionElement extensionElements = ((BaseElement) artifacts.getParent()).getExtensionElements();
			for (XMLExtensionElement el : extensionElements.getChildElements("yaoqiang:artifact")) {
				customArtifactEls.add(el);
				String name = el.getAttribute("name").toValue();
				String artifact = ArtifactMap.getArtifact(name);
				if (artifact == null && el.getAttribute("image") != null) {
					ArtifactMap.addArtifact(name, el.getAttribute("image").toValue());
					ArtifactMap.addNewArtifact(name, el.getAttribute("image").toValue());
				}
			}
			if (!customArtifactEls.isEmpty()) {
				for (XMLExtensionElement ca : customArtifactEls) {
					extensionElements.removeChildElement(ca);
				}
			}
		}

		bpmnElementMap = bpmnCodec.getElementMap();
		setNamespaces();
		if (!isFragment) {
			graph.setBpmnElementMap(bpmnElementMap);
		}

		mxCell defParent = (mxCell) model.getChildAt(root, 0);
		if (isFragment && graph.getCurrentRoot() != null) {
			defParent = (mxCell) graph.getCurrentRoot();
		}
		BPMNDiagram diagram = bpmnModel.getFirstBPMNDiagram();
		List<XMLElement> shapes = new ArrayList<XMLElement>();
		List<XMLElement> edges = new ArrayList<XMLElement>();
		if (diagram != null) {
			String id = diagram.getBPMNPlane().getBpmnElement();
			if (id.equals("_0")) {
				XMLComplexElement bpmnElement = (XMLComplexElement) bpmnElementMap.get(id);
				id = "_" + id;
				bpmnElement.set("id", id);
				bpmnElementMap.put(id, bpmnElement);
				diagram.getBPMNPlane().setBpmnElement(id);
			}
			shapes = diagram.getBPMNPlane().getBPMNShapes();
			edges = diagram.getBPMNPlane().getBPMNEdges();

			if (diagram.getName().length() != 0 && !isFragment) {
				((Element) defParent.getValue()).setAttribute("name", diagram.getName());
			}
		}

		if (isFragment) {
			insertFragment(diagram, shapes, dropPoint, target);
		}

		if (diagram == null || shapes.isEmpty() && edges.isEmpty()) {
			autolayout = true;
			Collaboration collaboration = BPMNModelUtils.getCollaboration(graph.getBpmnModel());
			if (collaboration != null) {
				BPMNModelUtils.generateBPMNDI(graph.getBpmnModel(), collaboration, bpmnElementMap, shapes, edges);
			}
			BPMNProcess process = BPMNModelUtils.getDefaultProcess(graph.getBpmnModel());
			if (process != null) {
				BPMNModelUtils.generateBPMNDI(process, bpmnElementMap, shapes, edges);
			}
		}

		Map<String, BPMNShape> decodedShapes = new HashMap<String, BPMNShape>();
		mxPoint pageSize = new mxPoint();
		decodeBPMNShapes(shapes, defParent, decodedShapes, pageSize);
		decodeBPMNEdges(edges, defParent);
		model.setRoot(root);

		if (!isFragment) {
			try {
				setDefinitionExtensionElements(diagram);
				setPageSize(diagram, defParent, pageSize);
			} catch (Exception e) {
			}
		}

		if (autolayout) {
			mxIGraphLayout bpmnLayout = new TreeLayout(graph, "1".equals(Constants.SETTINGS.getProperty("orientation", "1")));
			if (bpmnLayout instanceof TreeLayout) {
				int nodeDistance = Integer.parseInt(Constants.SETTINGS.getProperty("nodeDistance", "20"));
				int levelDistance = Integer.parseInt(Constants.SETTINGS.getProperty("levelDistance", "40"));
				((TreeLayout) bpmnLayout).setNodeDistance(nodeDistance);
				((TreeLayout) bpmnLayout).setLevelDistance(levelDistance);
			}
			List<Object> lanesAndSubprocesses = graph.getAllLanesAndSubprocesses();
			model.beginUpdate();
			for (Object cell : lanesAndSubprocesses) {
				bpmnLayout.execute(cell);
			}
			model.endUpdate();
		}

		if (bpmnModel.getBPMNDiagrams().size() > 1) {
			for (XMLElement el : bpmnModel.getBPMNDiagrams().getXMLElements()) {
				if (el == diagram) {
					continue;
				}

				BPMNPlane plane = ((BPMNDiagram) el).getBPMNPlane();
				String id = plane.getBpmnElement();
				if (id.equals("_1") || id.equals("_0")) {
					XMLComplexElement bpmnElement = (XMLComplexElement) bpmnElementMap.get(id);
					id = "_" + id;
					bpmnElement.set("id", id);
					bpmnElementMap.put(id, bpmnElement);
					plane.setBpmnElement(id);
				}
				shapes = plane.getBPMNShapes();
				edges = plane.getBPMNEdges();
				defParent = (mxCell) model.getCell(id);
				if (defParent == null) {
					defParent = GraphUtils.generateDiagramCell(id, ((BPMNDiagram) el).getName());
					root.insert(defParent, root.getChildCount());
				} else if (bpmnElementMap.get(id) instanceof CallActivity) {
					CallActivity bpmnElement = (CallActivity) bpmnElementMap.get(id);
					defParent = GraphUtils.generateDiagramCell(bpmnElement.getCalledElement(), ((BPMNDiagram) el).getName());
					root.insert(defParent, root.getChildCount());
					plane.setBpmnElement(bpmnElement.getCalledElement());
				} else {
					if (!GraphicsEnvironment.isHeadless()) {
						JOptionPane.showMessageDialog(null, "Yaoqiang BPMN Editor does not support the Sub-Process defined in a separate diagram",
								"Unsupported BPMN 2.0 file", JOptionPane.ERROR_MESSAGE);
					}
				}

				decodedShapes = new HashMap<String, BPMNShape>();
				pageSize = new mxPoint();
				decodeBPMNShapes(shapes, defParent, decodedShapes, pageSize);
				decodeBPMNEdges(edges, defParent);
				model.setRoot(root);
				try {
					setPageSize((BPMNDiagram) el, defParent, pageSize);
				} catch (Exception e) {
				}
			}
		}

		return errorMessages;
	}

	public void decodeBPMNShapes(List<XMLElement> shapes, mxCell defParent, Map<String, BPMNShape> decodedShapes, mxPoint pageSize) {
		List<XMLElement> undecodedShapes = new ArrayList<XMLElement>();

		for (XMLElement s : shapes) {
			BPMNShape shape = (BPMNShape) s;
			XMLComplexElement bpmnElement = (XMLComplexElement) bpmnElementMap.get(shape.getBpmnElement());
			if (bpmnElement == null) {
				continue;
			}
			if (bpmnElement instanceof Message && bpmnModel.getMessageFlowByMessage(((Message) bpmnElement).getId()) != null) {
				messageShapes.put(((Message) bpmnElement).getId(), shape);
				continue;
			}
			Bounds bounds = shape.getBounds();

			mxCell parent = BPMNCodecUtils.generateNodeParent(graph, bpmnElementMap, decodedShapes, shape);
			if (parent == null) {
				undecodedShapes.add(shape);
				continue;
			}
			if (parent.getParent() == model.getRoot() && parent != defParent) {
				parent = defParent;
			}
			mxGeometry geometry = BPMNCodecUtils.generateNodeGeometry(model, parent, shape, bpmnElement);
			double offsetX = geometry.getX() + geometry.getWidth();
			if (offsetX > pageSize.getX()) {
				pageSize.setX(offsetX);
			}
			double offsetY = geometry.getY() + geometry.getHeight();
			if (offsetY > pageSize.getY()) {
				pageSize.setY(offsetY);
			}
			String style = BPMNCodecUtils.generateNodeStyle(graph, parent, bpmnElementMap, shape);

			decodedShapes.put(shape.getBpmnElement(), shape);

			mxCell cell = new mxCell(bpmnElement, geometry, style);

			String id = shape.getBpmnElement();
			if (id.equals("_1") || id.equals("_0")) {
				id = "_" + id;
				bpmnElement.set("id", id);
				bpmnElementMap.put(id, bpmnElement);
			}
			if (bpmnElement instanceof ChoreographyActivity) {
				cell.setId(id + "_act");
				bpmnElement.set("id", id);
			} else if (bpmnElement instanceof CallActivity) {
				String calledElement = ((CallActivity) bpmnElement).getCalledElement();
				if (calledElement.equals("_1") || calledElement.equals("_0")) {
					calledElement = "_" + calledElement;
					((CallActivity) bpmnElement).setCalledElement(calledElement);
				}
				cell.setId(id);
			} else if (bpmnElement instanceof Participant) {
				XMLElement pShape = bpmnElementMap.get(shape.getChoreographyActivityShape());
				String bandKind = shape.getParticipantBandKind();
				if (pShape != null && bandKind.length() != 0) {
					String pId = ((BPMNShape) pShape).getBpmnElement();
					if (pId.equals("_1") || pId.equals("_0")) {
						((XMLComplexElement) bpmnElementMap.get(pId)).set("id", "_" + pId);
						bpmnElementMap.put("_" + pId, bpmnElementMap.get(pId));
						pId = "_" + pId;
					}
					cell.setId(pId + "_part_" + id);
					bpmnElement.set("id", id);
				} else {
					cell.setId(id);
				}
			} else {
				cell.setId(id);
			}

			cell.setVertex(true);
			cell.setParent(parent);
			codec.insertIntoGraph(cell);
			model.getCells().put(cell.getId(), cell);
			if (bpmnElement instanceof ChoreographyActivity) {
				String wrap = "";
				if (Constants.SETTINGS.getProperty("labelWrap", "1").equals("1")) {
					wrap += "whiteSpace=wrap;";
				}
				geometry = new mxGeometry(0, 0, bounds.getWidth(), bounds.getHeight());
				String actId = cell.getId().substring(0, cell.getId().length() - 4);
				if (bpmnElement instanceof ChoreographyTask) {
					BPMNCodecUtils.insertChoreography(codec, model, ((ChoreographyActivity) bpmnElement).getLoopType(), actId, cell, bpmnElement, geometry,
							wrap + "choreographyTask");
				} else if (bpmnElement instanceof SubChoreography) {
					if (shape.isExpanded()) {
						geometry.setAlternateBounds(new mxRectangle(0, 0, 85, 55));
					} else {
						geometry.setAlternateBounds(new mxRectangle(0, 0, 400, 250));
					}
					Object subprocessCell = BPMNCodecUtils.insertChoreography(codec, model, ((ChoreographyActivity) bpmnElement).getLoopType(), actId, cell,
							bpmnElement, geometry, wrap + "choreographySubprocess");
					if (shape.isExpanded()) {
						graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_TOP, new Object[] { subprocessCell });
					} else {
						graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_MIDDLE, new Object[] { subprocessCell });
					}
				} else if (bpmnElement instanceof CallChoreography) {
					CallChoreography callC = (CallChoreography) bpmnElement;
					XMLElement choreography = bpmnElementMap.get(callC.getCalledChoreographyRef());
					if (choreography == null && callC.getId().endsWith("_CT") || choreography instanceof GlobalChoreographyTask) {
						BPMNCodecUtils.insertChoreography(codec, model, ((ChoreographyActivity) bpmnElement).getLoopType(), actId, cell, bpmnElement, geometry,
								wrap + "choreographyTask;call=1;strokeWidth=3");
					} else if (choreography == null && callC.getId().endsWith("_SC") || choreography instanceof Choreography) {
						BPMNCodecUtils.insertChoreography(codec, model, ((ChoreographyActivity) bpmnElement).getLoopType(), actId, cell, bpmnElement, geometry,
								wrap + "choreographySubprocess;call=1;strokeWidth=3");
					}
				}
			} else if (bpmnElement instanceof Participant) {
				XMLElement pShape = bpmnElementMap.get(shape.getChoreographyActivityShape());
				String bandKind = shape.getParticipantBandKind();
				if (pShape != null && bandKind.length() != 0) {
					if (!bandKind.equals("middle_initiating") && !bandKind.equals("middle_non_initiating")) {
						graph.orderCells(true, new Object[] { cell });
					}
				}
			} else if (bpmnElement instanceof SubProcess) {
				if (!shape.isExpanded()) {
					graph.setCellStyles(mxConstants.STYLE_SPACING_TOP, "2", new Object[] { cell });
					graph.setCellStyles(mxConstants.STYLE_SPACING_LEFT, "0", new Object[] { cell });
					graph.setCellStyles(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_CENTER, new Object[] { cell });
					graph.setCellStyles(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_MIDDLE, new Object[] { cell });
				}
			} else if (bpmnElement instanceof Lane && parent.getParent() == model.getRoot()) {
				graph.orderCells(true, new Object[] { cell });
			}
		}

		if (!undecodedShapes.isEmpty()) {
			decodeBPMNShapes(undecodedShapes, defParent, decodedShapes, pageSize);
		}
	}

	public void decodeBPMNEdges(List<XMLElement> edges, mxCell defParent) {
		for (XMLElement e : edges) {
			BPMNEdge edge = (BPMNEdge) e;
			XMLComplexElement bpmnElement = (XMLComplexElement) bpmnElementMap.get(edge.getBpmnElement());
			if (bpmnElement == null) {
				continue;
			}
			mxCell source = BPMNCodecUtils.getEdgeTerminal(model, bpmnElement, true);
			mxCell target = BPMNCodecUtils.getEdgeTerminal(model, bpmnElement, false);
			if (source == null || target == null) {
				continue;
			}
			Object parent = null;
			if (model.getParent(source) == model.getParent(target)) {
				parent = model.getParent(source);
			} else {
				parent = model.getNearestCommonAncestor(source, target);
			}
			if (parent == null || model.getParent(parent) == model.getRoot() && parent != defParent) {
				parent = defParent;
			}

			mxCell pCell = (mxCell) parent;
			mxGeometry pGeo = new mxGeometry();
			while (pCell != null && pCell.getGeometry() != null) {
				pGeo.setX(pGeo.getX() + pCell.getGeometry().getX());
				pGeo.setY(pGeo.getY() + pCell.getGeometry().getY());
				pCell = (mxCell) model.getParent(pCell);
			}
			List<mxPoint> points = BPMNCodecUtils.convertTomxPointList(edge.getWaypoints(), pGeo);
			mxGeometry geo = new mxGeometry();
			geo.setRelative(true);
			if (points.size() > 2) {
				points.remove(0);
				points.remove(points.size() - 1);
				geo.setPoints(points);
			} else if (points.size() == 2) {
				List<mxPoint> mxPointList = new ArrayList<mxPoint>();
				mxPoint controlPoint = points.remove(0);
				mxPoint tmpPoint = points.remove(points.size() - 1);
				if(controlPoint.getX() == tmpPoint.getX()) {
					controlPoint.setY((controlPoint.getY() + tmpPoint.getY()) / 2);
				} else if(controlPoint.getY() == tmpPoint.getY()) {
					controlPoint.setX((controlPoint.getX() + tmpPoint.getX()) / 2);
				}
				mxPointList.add(controlPoint);
				geo.setPoints(mxPointList);
			}

			BPMNCodecUtils.generateEdgeLabelGeometry(model, geo, edge, bpmnElement);

			mxCell cell = new mxCell(bpmnElement, geo, BPMNCodecUtils.generateEdgeStyle(model, bpmnElementMap, bpmnElement, source, target));
			cell.setId(edge.getBpmnElement());
			cell.setEdge(true);
			cell.setSource(source);
			cell.setTarget(target);
			cell.setParent((mxCell) parent);
			codec.insertIntoGraph(cell);
			model.getCells().put(cell.getId(), cell);

			String messageKind = edge.getMessageVisibleKind();
			if (messageKind != null && messageKind.length() != 0) {
				MessageFlow messageFlow = (MessageFlow) bpmnElementMap.get(edge.getBpmnElement());
				BPMNShape messageShape = messageShapes.get(messageFlow.getMessageRef());
				if (messageShape == null) {
					continue;
				}
				Message message = (Message) bpmnElementMap.get(messageShape.getBpmnElement());

				Bounds messageBounds = messageShape.getBounds();
				mxGeometry geometry = new mxGeometry(0, 0, messageBounds.getWidth(), messageBounds.getHeight());
				geometry.setRelative(true);

				if (model.getBpmnModel().getExporterVersion().startsWith("2.1")) {
					mxPoint offset = new mxPoint(messageBounds.getX(), messageBounds.getY());
					geometry.setOffset(offset);
				} else {
					BPMNCodecUtils.generateLabelGeometry(geometry, null, message, null, null);
				}
				String style = "initiatingMessage;";
				if (messageKind.equals("non_initiating")) {
					style = "nonInitiatingMessage;";
				}
				mxCell messageCell = new mxCell(message, geometry, style);
				messageCell.setId(messageShape.getBpmnElement());
				messageCell.setVertex(true);
				messageCell.setParent(cell);
				codec.insertIntoGraph(messageCell);
				model.getCells().put(messageCell.getId(), messageCell);
			}
		}
	}

	private void insertFragment(BPMNDiagram diagram, List<XMLElement> shapes, Point dropPoint, Object target) {
		if (diagram != null) {
			double leftX = Integer.MAX_VALUE;
			double topY = Integer.MAX_VALUE;
			for (XMLElement s : shapes) {
				BPMNShape shape = (BPMNShape) s;
				Bounds bounds = shape.getBounds();
				if (bounds.getX() < leftX) {
					leftX = bounds.getX();
				}
				if (bounds.getY() < topY) {
					topY = bounds.getY();
				}
			}
			dropPoint.setLocation(dropPoint.getX() - leftX + 16, dropPoint.getY() - topY + 42);
			BPMNCodecUtils.moveDiagram(diagram, dropPoint);
		}
		BPMNCodecUtils.mergeModel(graph, bpmnModel, bpmnElementMap, target);
		bpmnElementMap = graph.getBpmnElementMap();
	}

	private void setNamespaces() {
		if (!bpmnModel.getNamespaces().containsValue("tns")) {
			if (bpmnModel.getTargetNamespace().length() == 0) {
				if (bpmnModel.getId().length() == 0) {
					bpmnModel.setId("_" + System.currentTimeMillis());
				}
				bpmnModel.setTargetNamespace(BPMNModelConstants.BPMN_TARGET_MODEL_NS + bpmnModel.getId());
				bpmnModel.getNamespaces().put(bpmnModel.getTargetNamespace(), "tns");
			} else {
				bpmnModel.getNamespaces().put(bpmnModel.getTargetNamespace(), "tns");
			}
		}

		bpmnModel.getNamespaces().remove(XMLConstants.XMLNS_XSI);
		bpmnModel.getNamespaces().put(XMLConstants.XMLNS_XSI, "xsi");
	}

	private void setDefinitionExtensionElements(BPMNDiagram diagram) throws Exception {
		if (diagram != null) {
			String id = diagram.getBPMNPlane().getBpmnElement();
			BaseElement container = bpmnModel.getRootElement(id);
			if (container != null) {
				XMLExtensionElement extEls = container.getExtensionElements();
				XMLExtensionElement descEl = extEls.getChildElement("yaoqiang:description");
				if (descEl != null) {
					bpmnModel.setDescription(descEl.toValue());
				}

				XMLExtensionElement parent = bpmnModel.getExtensionElements();
				for (XMLExtensionElement ext : extEls.getCustomChildElements()) {
					XMLAttribute attrId = (XMLAttribute) ext.getAttribute("id");
					if (attrId != null) {
						extEls.removeChildElement(ext);
					}
					ext.setParent(parent);
					parent.addChildElement(ext);
				}
			}
		}
	}

	private void setPageSize(BPMNDiagram diagram, mxCell root, mxPoint pageSize) throws Exception {
		NumberFormat nf = NumberFormat.getInstance();
		if (diagram != null) {
			String id = diagram.getBPMNPlane().getBpmnElement();
			BaseElement container = bpmnModel.getRootElement(id);
			if (container != null) {
				XMLExtensionElement extEls = container.getExtensionElements();
				XMLExtensionElement pageFormatEl = extEls.getChildElement("yaoqiang:pageFormat");
				if (pageFormatEl != null) {
					PageFormat pageFormat = null;
					Paper paper = null;

					if (pageFormatEl.getAttribute("orientation") != null && pageFormatEl.getAttribute("width") != null
							&& pageFormatEl.getAttribute("height") != null) {
						int orientation = Integer.parseInt(pageFormatEl.getAttribute("orientation").toValue());
						double width = Double.parseDouble(pageFormatEl.getAttribute("width").toValue());
						double height = Double.parseDouble(pageFormatEl.getAttribute("height").toValue());
						pageFormat = new PageFormat();
						paper = new Paper();
						pageFormat.setOrientation(orientation);
						paper.setSize(width, height);
						if (pageFormatEl.getAttribute("imageableX") != null && pageFormatEl.getAttribute("imageableY") != null
								&& pageFormatEl.getAttribute("imageableWidth") != null && pageFormatEl.getAttribute("imageableHeight") != null) {
							double x = Double.parseDouble(pageFormatEl.getAttribute("imageableX").toValue());
							double y = Double.parseDouble(pageFormatEl.getAttribute("imageableY").toValue());
							double imageableWidth = Double.parseDouble(pageFormatEl.getAttribute("imageableWidth").toValue());
							double imageableHeight = Double.parseDouble(pageFormatEl.getAttribute("imageableHeight").toValue());
							paper.setImageableArea(x, y, imageableWidth, imageableHeight);
						}
					}
					if (pageFormat != null && paper != null) {
						pageFormat.setPaper(paper);
						model.setPageFormat(pageFormat);
					}
					extEls.removeChildElement(pageFormatEl);
				}

				XMLExtensionElement pageElement = extEls.getChildElement("yaoqiang:page");
				if (pageElement != null) {
					if (pageElement.getAttribute("background") != null && pageElement.getAttribute("horizontalCount") != null
							&& pageElement.getAttribute("verticalCount") != null) {
						Element value = (Element) root.getValue();
						value.setAttribute("background", pageElement.getAttribute("background").toValue());
						value.setAttribute("horizontalCount", pageElement.getAttribute("horizontalCount").toValue());
						value.setAttribute("verticalCount", pageElement.getAttribute("verticalCount").toValue());
					}
					extEls.removeChildElement(pageElement);
					return;
				}
			}

		}

		if (root.getValue() instanceof Element) {
			double pageWidth = nf.parse(Constants.SETTINGS.getProperty("pageWidth", String.format("%.1f", 11.7 * 2.54))).doubleValue();
			double pageHeight = nf.parse(Constants.SETTINGS.getProperty("pageHeight", String.format("%.1f", 8.3 * 2.54))).doubleValue();
			int horizontalCount = (int) Math.round((pageSize.getX() * 2.54 / 72) / pageWidth);
			int verticalCount = (int) Math.round((pageSize.getY() * 2.54 / 72) / pageHeight);
			Element value = (Element) root.getValue();
			value.setAttribute("horizontalCount", String.valueOf(Math.max(horizontalCount, 1)));
			value.setAttribute("verticalCount", String.valueOf(Math.max(verticalCount, 1)));
		}
	}

	public boolean isAutolayout() {
		return autolayout;
	}

}
