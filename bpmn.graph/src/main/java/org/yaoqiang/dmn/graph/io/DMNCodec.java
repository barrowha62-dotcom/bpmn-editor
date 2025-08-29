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
package org.yaoqiang.dmn.graph.io;

import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.io.InputStream;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.JOptionPane;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.dmn.graph.model.DMNGraphModel;
import org.yaoqiang.dmn.graph.view.DMNGraph;
import org.yaoqiang.graph.layout.TreeLayout;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.view.ArtifactMap;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.XMLParsingErrors.ErrorMessage;
import org.yaoqiang.model.dmn.DMNModelCodec;
import org.yaoqiang.model.dmn.DMNModelEntityResolver;
import org.yaoqiang.model.dmn.DMNModelUtils;
import org.yaoqiang.model.dmn.elements.Artifacts;
import org.yaoqiang.model.dmn.elements.Association;
import org.yaoqiang.model.dmn.elements.AuthorityRequirement;
import org.yaoqiang.model.dmn.elements.BusinessKnowledgeModel;
import org.yaoqiang.model.dmn.elements.DMNElement;
import org.yaoqiang.model.dmn.elements.DRGElement;
import org.yaoqiang.model.dmn.elements.Decision;
import org.yaoqiang.model.dmn.elements.Definitions;
import org.yaoqiang.model.dmn.elements.InformationRequirement;
import org.yaoqiang.model.dmn.elements.InputData;
import org.yaoqiang.model.dmn.elements.KnowledgeSource;
import org.yaoqiang.model.dmn.elements.TextAnnotation;
import org.yaoqiang.model.util.XMLModelUtils;

import com.mxgraph.io.mxCodec;
import com.mxgraph.layout.mxIGraphLayout;
import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.model.mxICell;
import com.mxgraph.util.mxPoint;

public class DMNCodec {

	protected DMNModelCodec dmnCodec = new DMNModelCodec();
	protected mxCodec codec = new mxCodec();

	protected DMNGraph graph;
	protected DMNGraphModel model;
	protected Definitions dmnModel;
	protected Map<String, String> namespaces;

	public DMNCodec(DMNGraph graph) {
		this.graph = graph;
		this.model = graph.getModel();
		this.dmnModel = graph.getDmnModel();
		this.namespaces = dmnModel.getNamespaces();
	}

	public Document encode() {
		Document doc = XMLModelUtils.createDocument();

		encodeCustomArtifacts();

		addDiagramInfo();
		dmnCodec.encode(doc, dmnModel);
		removeDiagramInfo();

		return doc;
	}

	private void encodeCustomArtifacts() {
		Set<String> customArtifacts = new HashSet<String>();
		Set<XMLExtensionElement> customArtifactEls = new HashSet<XMLExtensionElement>();
		Artifacts artifacts = dmnModel.getArtifacts();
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
			XMLExtensionElement extensionElements = dmnModel.getExtensionElements();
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

	private void addDiagramInfo() {
		for (Object r : mxGraphModel.getChildren(model, model.getRoot())) {
			if (model.getChildCount(r) > 0) {
				mxCell root = (mxCell) r;
				XMLExtensionElement extensionElements = null;
				if (root == model.getChildAt(model.getRoot(), 0)) {
					PageFormat pageFormat = model.getPageFormat();
					Paper paper = pageFormat.getPaper();
					extensionElements = dmnModel.getExtensionElements();
					XMLExtensionElement pageFormatElement = new XMLExtensionElement(extensionElements, "yaoqiang:pageFormat");
					pageFormatElement.setPrefix("yaoqiang");
					pageFormatElement.addAttribute(new XMLAttribute(pageFormatElement, "orientation", String.valueOf(pageFormat.getOrientation())));
					pageFormatElement.addAttribute(new XMLAttribute(pageFormatElement, "width", String.valueOf(paper.getWidth())));
					pageFormatElement.addAttribute(new XMLAttribute(pageFormatElement, "height", String.valueOf(paper.getHeight())));
					pageFormatElement.addAttribute(new XMLAttribute(pageFormatElement, "imageableX", String.valueOf(paper.getImageableX())));
					pageFormatElement.addAttribute(new XMLAttribute(pageFormatElement, "imageableY", String.valueOf(paper.getImageableY())));
					pageFormatElement.addAttribute(new XMLAttribute(pageFormatElement, "imageableWidth", String.valueOf(paper.getImageableWidth())));
					pageFormatElement.addAttribute(new XMLAttribute(pageFormatElement, "imageableHeight", String.valueOf(paper.getImageableHeight())));
					extensionElements.addChildElement(pageFormatElement);
				}
				Element value = (Element) root.getValue();
				XMLExtensionElement pageElement = new XMLExtensionElement(extensionElements, "yaoqiang:page");
				pageElement.setPrefix("yaoqiang");
				pageElement.addAttribute(new XMLAttribute(pageElement, "background", value.getAttribute("background")));
				pageElement.addAttribute(new XMLAttribute(pageElement, "horizontalCount", value.getAttribute("horizontalCount")));
				pageElement.addAttribute(new XMLAttribute(pageElement, "verticalCount", value.getAttribute("verticalCount")));
				extensionElements.addChildElement(pageElement);

				for (Object v : mxGraphModel.getChildVertices(model, root)) {
					addDMNElementBounds(v);
				}
			}
		}
	}

	private void addDMNElementBounds(Object cell) {
		mxGeometry geo = model.getGeometry(cell);
		Object el = model.getValue(cell);
		if (el instanceof DMNElement) {
			XMLExtensionElement parent = ((DMNElement) el).getExtensionElements();
			XMLExtensionElement boundsElement = parent.getChildElement("yaoqiang:bounds");
			if (boundsElement == null) {
				boundsElement = new XMLExtensionElement(parent, "yaoqiang:bounds");
				boundsElement.setPrefix("yaoqiang");
				parent.addChildElement(boundsElement);
			}
			boundsElement.setAttribute("x", Double.toString(Math.round(geo.getX() * 100.0) / 100.0));
			boundsElement.setAttribute("y", Double.toString(Math.round(geo.getY() * 100.0) / 100.0));
			boundsElement.setAttribute("width", Double.toString(Math.round(geo.getWidth() * 100.0) / 100.0));
			boundsElement.setAttribute("height", Double.toString(Math.round(geo.getHeight() * 100.0) / 100.0));
		}
	}

	private void removeDiagramInfo() {
		for (Object r : mxGraphModel.getChildren(model, model.getRoot())) {
			if (model.getChildCount(r) > 0) {
				mxCell root = (mxCell) r;
				XMLExtensionElement extensionElements = null;
				if (root == model.getChildAt(model.getRoot(), 0)) {
					extensionElements = dmnModel.getExtensionElements();
					extensionElements.removeChildElement(extensionElements.getChildElement("yaoqiang:pageFormat"));
				}
				extensionElements.removeChildElement(extensionElements.getChildElement("yaoqiang:page"));

				for (Object v : mxGraphModel.getChildVertices(model, root)) {
					removeDMNElementBounds(v);
				}
			}
		}
	}

	private void removeDMNElementBounds(Object cell) {
		Object el = model.getValue(cell);
		if (el instanceof DMNElement) {
			XMLExtensionElement extensionElements = ((DMNElement) el).getExtensionElements();
			extensionElements.removeChildElement(extensionElements.getChildElement("yaoqiang:bounds"));
		}
	}

	public List<ErrorMessage> decode(Object file) {
		return decode(file, null, null);
	}

	public List<ErrorMessage> decode(Object file, Point dropPoint, Object target) {
		List<ErrorMessage> errorMessages = new ArrayList<ErrorMessage>();
		if (file == null) {
			return errorMessages;
		}

		mxCell root = (mxCell) model.getRoot();

		Document doc = XMLModelUtils.parseXML(file, !(file instanceof InputStream), new DMNModelEntityResolver(), new String[] { "DMN.xsd" }, errorMessages);
		if (doc == null) {
			if (!GraphicsEnvironment.isHeadless()) {
				JOptionPane.showMessageDialog(null, ResourceMap.getString("WarningNotAValidDMNFile.text"), ResourceMap.getString("warning.Dialog.title"),
						JOptionPane.WARNING_MESSAGE);
			}
			return errorMessages;
		} else if (errorMessages.size() > 0) {
			graph.setValid(false);
			if (!GraphicsEnvironment.isHeadless()) {
				ASAF.setLastOpenFile("");
				JOptionPane.showMessageDialog(null, ResourceMap.getString("WarningNotAValidDMNFileHTML.text"), ResourceMap.getString("warning.Dialog.title"),
						JOptionPane.WARNING_MESSAGE);
			}
		}

		dmnCodec.decode(doc.getDocumentElement(), dmnModel);

		decodeCustomArtifacts();

		mxCell defParent = (mxCell) model.getChildAt(root, 0);

		mxCell cell = null;
		mxGeometry geometry = null;

		for (XMLElement el : dmnModel.getDRGElementList()) {
			String style = "drgElement";
			if (el instanceof Decision) {
				style = "decision";
			} else if (el instanceof InputData) {
				style = "inputData";
			} else if (el instanceof BusinessKnowledgeModel) {
				style = "businessKnowledgeModel";
			} else if (el instanceof KnowledgeSource) {
				style = "knowledgeSource";
			}
			style += DMNModelUtils.getYaoqiangStyle((DMNElement) el);
			geometry = getDMNElementGeometry((DMNElement) el);
			cell = new mxCell(el, geometry, style);
			cell.setId(((DRGElement) el).getId());
			cell.setVertex(true);
			cell.setParent(defParent);
			codec.insertIntoGraph(cell);
			model.getCells().put(cell.getId(), cell);
		}

		for (Decision decision : dmnModel.getDecisions()) {
			for (XMLElement r : decision.getInformationRequirementList()) {
				InformationRequirement requirement = (InformationRequirement) r;
				String sourceId = requirement.getRequirement().getHref().substring(1);
				String id = decision.getId() + "_require_" + sourceId;

				mxGeometry geo = new mxGeometry();
				geo.setRelative(true);
				cell = new mxCell(id, geo, "informationRequirement");
				cell.setId(id);
				cell.setEdge(true);
				cell.setSource((mxICell) model.getCell(sourceId));
				cell.setTarget((mxICell) model.getCell(decision.getId()));
				cell.setParent(defParent);
				codec.insertIntoGraph(cell);
				model.getCells().put(cell.getId(), cell);
			}
			for (BusinessKnowledgeModel k : decision.getRequiredKnowledges()) {
				mxGeometry geo = new mxGeometry();
				geo.setRelative(true);
				String id = decision.getId() + "_require_" + k.getId();
				cell = new mxCell(id, geo, "knowledgeRequirement");
				cell.setId(id);
				cell.setEdge(true);
				cell.setSource((mxICell) model.getCell(k.getId()));
				cell.setTarget((mxICell) model.getCell(decision.getId()));
				cell.setParent(defParent);
				codec.insertIntoGraph(cell);
				model.getCells().put(cell.getId(), cell);
			}
			for (KnowledgeSource ks : decision.getRequiredKnowledgeSources()) {
				mxGeometry geo = new mxGeometry();
				geo.setRelative(true);
				String id = decision.getId() + "_require_" + ks.getId();
				cell = new mxCell(id, geo, "authorityRequirement");
				cell.setId(id);
				cell.setEdge(true);
				cell.setSource((mxICell) model.getCell(ks.getId()));
				cell.setTarget((mxICell) model.getCell(decision.getId()));
				cell.setParent(defParent);
				codec.insertIntoGraph(cell);
				model.getCells().put(cell.getId(), cell);
			}
		}

		for (BusinessKnowledgeModel bkm : dmnModel.getBusinessKnowledgeModels()) {
			for (BusinessKnowledgeModel k : bkm.getRequiredKnowledges()) {
				mxGeometry geo = new mxGeometry();
				geo.setRelative(true);
				String id = bkm.getId() + "_require_" + k.getId();
				cell = new mxCell(id, geo, "knowledgeRequirement");
				cell.setId(id);
				cell.setEdge(true);
				cell.setSource((mxICell) model.getCell(k.getId()));
				cell.setTarget((mxICell) model.getCell(bkm.getId()));
				cell.setParent(defParent);
				codec.insertIntoGraph(cell);
				model.getCells().put(cell.getId(), cell);
			}
			for (KnowledgeSource ks : bkm.getRequiredKnowledgeSources()) {
				mxGeometry geo = new mxGeometry();
				geo.setRelative(true);
				String id = bkm.getId() + "_require_" + ks.getId();
				cell = new mxCell(id, geo, "authorityRequirement");
				cell.setId(id);
				cell.setEdge(true);
				cell.setSource((mxICell) model.getCell(ks.getId()));
				cell.setTarget((mxICell) model.getCell(bkm.getId()));
				cell.setParent(defParent);
				codec.insertIntoGraph(cell);
				model.getCells().put(cell.getId(), cell);
			}
		}

		for (KnowledgeSource ks : dmnModel.getKnowledgeSources()) {
			for (XMLElement r : ks.getAuthorityRequirementList()) {
				AuthorityRequirement requirement = (AuthorityRequirement) r;
				String sourceId = requirement.getRequirement().getHref().substring(1);
				String id = ks.getId() + "_require_" + sourceId;

				mxGeometry geo = new mxGeometry();
				geo.setRelative(true);
				cell = new mxCell(id, geo, "authorityRequirement");
				cell.setId(id);
				cell.setEdge(true);
				cell.setSource((mxICell) model.getCell(sourceId));
				cell.setTarget((mxICell) model.getCell(ks.getId()));
				cell.setParent(defParent);
				codec.insertIntoGraph(cell);
				model.getCells().put(cell.getId(), cell);
			}
		}

		for (TextAnnotation a : dmnModel.getTextAnnotations()) {
			String style = "annotation" + DMNModelUtils.getYaoqiangStyle(a);
			if ("image/png".equals(a.getTextFormat())) {
				String image = a.getText();
				XMLElement nameEl = a.get("yaoqiang:name");
				if (nameEl != null) {
					image = nameEl.toValue();
				}
				style = "image;image=" + image;
			}
			cell = new mxCell(a, getDMNElementGeometry(a), style);
			cell.setId(a.getId());
			cell.setVertex(true);
			cell.setParent(defParent);
			codec.insertIntoGraph(cell);
			model.getCells().put(cell.getId(), cell);
		}

		for (Association a : dmnModel.getAssociations()) {
			mxGeometry geo = new mxGeometry();
			geo.setRelative(true);
			cell = new mxCell(a, geo, "association");
			cell.setId(a.getId());
			cell.setEdge(true);
			String sourceRef = a.getSourceRef();
			if (sourceRef.startsWith("#")) {
				sourceRef = sourceRef.substring(1);
			}
			String targetRef = a.getTargetRef();
			if (targetRef.startsWith("#")) {
				targetRef = targetRef.substring(1);
			}
			cell.setSource((mxICell) model.getCell(sourceRef));
			cell.setTarget((mxICell) model.getCell(targetRef));
			cell.setParent(defParent);
			codec.insertIntoGraph(cell);
			model.getCells().put(cell.getId(), cell);
		}

		model.setRoot(root);

		if (geometry != null && geometry.getX() == 480) {
			mxIGraphLayout dmnLayout = new TreeLayout(graph, false, true);
			model.beginUpdate();
			dmnLayout.execute(graph.getDefaultParent());
			model.endUpdate();
		}

		mxPoint pageSize = new mxPoint();
		try {
			setPageSize(defParent, pageSize);
		} catch (Exception e) {
		}

		return errorMessages;
	}

	private void decodeCustomArtifacts() {
		Set<XMLExtensionElement> customArtifactEls = new HashSet<XMLExtensionElement>();
		XMLExtensionElement extensionElements = dmnModel.getExtensionElements();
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

	private mxGeometry getDMNElementGeometry(DMNElement dmnElement) {
		mxGeometry geo = new mxGeometry(480, 100, 120, 40);

		XMLExtensionElement boundsElement = dmnElement.getExtensionElements().getChildElement("yaoqiang:bounds");
		if (boundsElement != null) {
			String x = boundsElement.getAttribute("x").toValue();
			String y = boundsElement.getAttribute("y").toValue();
			String width = boundsElement.getAttribute("width").toValue();
			String height = boundsElement.getAttribute("height").toValue();
			geo.setX(Double.valueOf(x));
			geo.setY(Double.valueOf(y));
			geo.setWidth(Double.valueOf(width));
			geo.setHeight(Double.valueOf(height));
		} else {
			if (dmnElement instanceof KnowledgeSource) {
				geo.setWidth(100);
				geo.setHeight(60);
			}
		}

		return geo;
	}

	private void setPageSize(mxCell root, mxPoint pageSize) throws Exception {
		NumberFormat nf = NumberFormat.getInstance();
		XMLExtensionElement extEls = dmnModel.getExtensionElements();
		XMLExtensionElement pageFormatEl = extEls.getChildElement("yaoqiang:pageFormat");
		if (pageFormatEl != null) {
			PageFormat pageFormat = null;
			Paper paper = null;

			if (pageFormatEl.getAttribute("orientation") != null && pageFormatEl.getAttribute("width") != null && pageFormatEl.getAttribute("height") != null) {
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

}
