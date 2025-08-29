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
package org.yaoqiang.bpmn.editor.utils;

import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.imageio.ImageIO;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.bpmn.graph.io.BPMNCodec;
import org.yaoqiang.bpmn.graph.swing.BPMNGraphComponent;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.graph.io.odt.OdtConstants;
import org.yaoqiang.graph.swing.GraphComponent;
import org.yaoqiang.graph.util.Resources;
import org.yaoqiang.graph.view.Graph;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.bpmndi.BPMNDiagram;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElement;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.elements.Import;
import org.yaoqiang.model.util.XMLModelUtils;

import com.mxgraph.util.mxCellRenderer;
import com.mxgraph.util.mxDomUtils;

public class BPMNEditorUtils {

	public static void setDefaultPageFormat() {
		PageFormat pageFormat = new PageFormat();
		Paper paper = pageFormat.getPaper();
		try {
			NumberFormat nf = NumberFormat.getInstance();
			double height = nf.parse(org.yaoqiang.graph.util.Constants.SETTINGS.getProperty("pageHeight", String.format("%.1f", 8.3 * 2.54))).doubleValue();
			double width = nf.parse(org.yaoqiang.graph.util.Constants.SETTINGS.getProperty("pageWidth", String.format("%.1f", 11.7 * 2.54))).doubleValue();
			if (height > 200) {
				height = height * 2.54 / 72;
				width = width * 2.54 / 72;
				org.yaoqiang.graph.util.Constants.SETTINGS.setProperty("pageHeight", String.format("%.1f", height));
				org.yaoqiang.graph.util.Constants.SETTINGS.setProperty("pageWidth", String.format("%.1f", width));
			}
			paper.setSize(height * 72 / 2.54, width * 72 / 2.54);
		} catch (Exception e) {
		}
		double margin = 5;
		paper.setImageableArea(margin, margin, paper.getWidth() - margin * 2, paper.getHeight() - margin * 2);
		pageFormat.setOrientation(Integer.parseInt(org.yaoqiang.graph.util.Constants.SETTINGS.getProperty("pageOrientation", "0")));
		pageFormat.setPaper(paper);
		org.yaoqiang.graph.util.Constants.PAGE_FORMAT = pageFormat;
	}

	public static String getMediaType(String suffix) {
		String format = "";
		if (suffix.endsWith(".doc")) {
			format = "application/msword";
		} else if (suffix.endsWith(".docx") || suffix.endsWith(".pptx") || suffix.endsWith(".xlsx")) {
			format = "application/vnd.openxmlformats";
		} else if (suffix.endsWith(".gif")) {
			format = "image/gif";
		} else if (suffix.endsWith(".gz")) {
			format = "application/x-gzip";
		} else if (suffix.endsWith(".jpg") || suffix.endsWith(".jpeg")) {
			format = "image/jpeg";
		} else if (suffix.endsWith(".pdf")) {
			format = "application/pdf";
		} else if (suffix.endsWith(".png")) {
			format = "image/png";
		} else if (suffix.endsWith(".ppt")) {
			format = "application/mspowerpoint";
		} else if (suffix.endsWith(".ps")) {
			format = "application/postscript";
		} else if (suffix.endsWith(".vsd")) {
			format = "application/x-visio";
		} else if (suffix.endsWith(".xls")) {
			format = "application/excel";
		} else if (suffix.endsWith(".zip")) {
			format = "application/zip";
		} else {
			format = "application/octet-stream";
		}
		return format;
	}

	public static void createODTFile(BPMNGraphComponent graphComponent, String filename) {
		Map<String, Object> odtFiles = new HashMap<String, Object>();
		BPMNGraph graph = graphComponent.getGraph();

		odtFiles.put("BPMNDefinition_Name", graph.getBpmnModel().getName());

		int diagramNum = 0;
		Object currentRoot = graph.getCurrentRoot();
		graph.getView().setCurrentRoot(null);
		BufferedImage image = createImageForPage(graphComponent, null);
		graph.getView().setCurrentRoot(currentRoot);
		BPMNDiagram bpmnDiagram = graph.getBpmnModel().getFirstBPMNDiagram();
		if (image != null) {
			diagramNum++;
			odtFiles.put("Pictures/BPMNDiagram_1.png", image);
			odtFiles.put("BPMNDiagram_1_Name",
					bpmnDiagram == null || bpmnDiagram.getName().length() == 0 ? Resources.getString("untitledDiagram.title") : bpmnDiagram.getName());
		}
		for (XMLElement el : BPMNModelUtils.getAllSubProcesses(graph.getBpmnModel())) {
			Object parent = graph.getModel().getCell(((SubProcess) el).getId());
			if (graph.getModel().isCollapsedSubProcess(parent) && graph.getChildCells(parent).length > 0) {
				graph.getView().setCurrentRoot(parent);
				image = createImageForPage(graphComponent, null);
				graph.getView().setCurrentRoot(currentRoot);
				if (image != null) {
					diagramNum++;
					odtFiles.put("Pictures/BPMNDiagram_" + diagramNum + ".png", image);
					odtFiles.put("BPMNDiagram_" + diagramNum + "_Name", ((SubProcess) el).getName());
				}
			}
		}
		if (graph.getBpmnModel().getBPMNDiagrams().size() > 1) {
			for (XMLElement el : graph.getBpmnModel().getBPMNDiagrams().getXMLElements()) {
				if (el == bpmnDiagram) {
					continue;
				}
				Object parent = graph.getModel().getCell(((BPMNDiagram) el).getBPMNPlane().getBpmnElement());
				image = createImageForPage(graphComponent, graph.getChildCells(parent));
				if (image != null) {
					diagramNum++;
					odtFiles.put("Pictures/BPMNDiagram_" + diagramNum + ".png", image);
					odtFiles.put("BPMNDiagram_" + diagramNum + "_Name", ((BPMNDiagram) el).getName());
				}
			}
		}

		odtFiles.put("mimetype", new ByteArrayInputStream("application/vnd.oasis.opendocument.text".getBytes()));
		odtFiles.put("settings.xml", new ByteArrayInputStream(createODTSettingsXml().getBytes()));
		odtFiles.put("meta.xml", new ByteArrayInputStream(createODTMetaXml(graph).getBytes()));
		try {
			odtFiles.put("styles.xml", new ByteArrayInputStream(createODTStylesXml(new File(filename).getName()).getBytes("UTF-8")));
			odtFiles.put("content.xml", new ByteArrayInputStream(createODTContentXml(graph.getBpmnModel(), odtFiles, diagramNum).getBytes("UTF-8")));
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		odtFiles.put("META-INF/manifest.xml", new ByteArrayInputStream(createODTManifestXml(diagramNum).getBytes()));
		createZipFile(filename, odtFiles);
	}

	private static BufferedImage createImageForPage(GraphComponent graphComponent, Object[] cells) {
		BufferedImage after = null;
		BufferedImage image = mxCellRenderer.createBufferedImage(graphComponent.getGraph(), cells, 1, null, graphComponent.isAntiAlias(), null, true, false,
				graphComponent.getCanvas());
		if (image != null) {
			int w = image.getWidth();
			int h = image.getHeight();
			double imgH = 882.528;
			double imgW = 553.728;
			boolean scale = false;
			boolean rotate = false;

			if (Math.max(w, h) > imgH || Math.min(w, h) > imgW) {
				scale = true;
			}
			if (w > h && w > imgW) {
				rotate = true;
			}

			if (!scale && !rotate) {
				after = image;
			} else {
				AffineTransform at = new AffineTransform();
				double s = 1.0;
				if (rotate) {
					if (scale) {
						s = Math.min(imgH / w, imgW / h);
						at.scale(s, s);
					}
					at.translate(0.5 * h, 0.5 * w);
					at.rotate(Math.PI / 2);
					at.translate(-0.5 * w, -0.5 * h);
					after = new BufferedImage((int) (s * h), (int) (s * w), BufferedImage.TYPE_INT_ARGB);
				} else {
					s = Math.min(imgH / h, imgW / w);
					at.scale(s, s);
					after = new BufferedImage((int) (s * w), (int) (s * h), BufferedImage.TYPE_INT_ARGB);
				}
				AffineTransformOp rotateOp = new AffineTransformOp(at, AffineTransformOp.TYPE_BILINEAR);
				after = rotateOp.filter(image, after);
			}
		}

		return after;
	}

	private static void createZipFile(String filename, Map<String, Object> files) {
		ZipOutputStream out;
		try {
			out = new ZipOutputStream(new FileOutputStream(filename));

			int len;
			byte[] buffer = new byte[1024];

			for (Map.Entry<String, Object> entry : files.entrySet()) {
				out.putNextEntry(new ZipEntry(entry.getKey()));

				if (entry.getValue() instanceof BufferedImage) {
					ImageIO.write((BufferedImage) entry.getValue(), "png", out);
				} else if (entry.getValue() instanceof ByteArrayInputStream) {
					ByteArrayInputStream in = (ByteArrayInputStream) entry.getValue();
					while ((len = in.read(buffer)) > 0) {
						out.write(buffer, 0, len);
					}
					in.close();
				} else if (entry.getValue() instanceof String) {
					FileInputStream in = new FileInputStream((String) entry.getValue());
					while ((len = in.read(buffer)) > 0) {
						out.write(buffer, 0, len);
					}
					in.close();
				}

				out.closeEntry();

			}

			out.close();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private static String createODTSettingsXml() {
		Document doc = mxDomUtils.createDocument();
		Element root = doc.createElement("office:document-settings");
		doc.appendChild(root);
		root.setAttribute("xmlns:office", OdtConstants.XMLNS_OFFICE);
		root.setAttribute("office:version", "1.1");
		return XMLModelUtils.getXml(doc);
	}

	private static String createODTMetaXml(Graph graph) {
		Document doc = mxDomUtils.createDocument();
		Element root = doc.createElement("office:document-meta");
		doc.appendChild(root);
		root.setAttribute("xmlns:office", OdtConstants.XMLNS_OFFICE);
		root.setAttribute("xmlns:meta", OdtConstants.XMLNS_META);
		root.setAttribute("office:version", "1.1");
		Element meta = doc.createElement("office:meta");
		root.appendChild(meta);
		Element metaChild = doc.createElement("meta:generator");
		metaChild.setTextContent(Resources.getString("bpmnEditor.App.title") + "/" + Constants.VERSION);
		meta.appendChild(metaChild);
		metaChild = doc.createElement("meta:initial-creator");
		metaChild.setTextContent(Resources.getString("bpmnEditor.App.title"));
		meta.appendChild(metaChild);
		metaChild = doc.createElement("meta:creation-date");
		metaChild.setTextContent(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(new Date()));
		meta.appendChild(metaChild);
		return XMLModelUtils.getXml(doc);
	}

	private static String createODTStylesXml(String filename) {
		Document doc = null;
		try {
			URL url = BPMNEditorUtils.class.getResource("/org/yaoqiang/bpmn/editor/resources/odt/styles.xml");
			doc = XMLModelUtils.parseXml(url.openStream());
		} catch (IOException e) {
			e.printStackTrace();
		}
		String xmlstring = XMLModelUtils.getXml(doc);
		xmlstring = xmlstring.replaceFirst("@@FILE_NAME@@", replaceEscapedChars(filename));
		xmlstring = xmlstring.replaceFirst("@@DATE@@", new SimpleDateFormat("d MMM yyyy").format(new Date()));
		return xmlstring;
	}

	private static String createODTContentXml(Definitions bpmnModel, Map<String, Object> files, int diagramNum) {
		Document doc = null;
		try {
			URL url = BPMNEditorUtils.class.getResource("/org/yaoqiang/bpmn/editor/resources/odt/content.xml");
			doc = XMLModelUtils.parseXml(url.openStream());
		} catch (IOException e) {
			e.printStackTrace();
		}
		String xmlstring = XMLModelUtils.getXml(doc);

		xmlstring = xmlstring.replaceFirst("@@AUTHOR@@", replaceEscapedChars(System.getProperty("user.name")));
		xmlstring = xmlstring.replaceFirst("@@DEFINITION_NAME@@", replaceEscapedChars((String) files.remove("BPMNDefinition_Name")));

		String diagrams = "";
		String diagramItem = "<text:p text:style-name=\"P5\"><draw:frame draw:style-name=\"Graphics\" draw:name=\"@@BPMN_DIAGRAM_ID@@\" text:anchor-type=\"paragraph\" svg:x=\"0in\" svg:y=\"0in\" svg:width=\"@@WIDTH@@in\" svg:height=\"@@HEIGHT@@in\" style:rel-width=\"100%\" style:rel-height=\"100%\"><draw:image xlink:href=\"@@BPMN_DIAGRAM_PATH@@\" xlink:type=\"simple\" xlink:show=\"embed\" xlink:actuate=\"onLoad\"/></draw:frame>\n@@BPMN_DIAGRAM_NAME@@\n</text:p>";
		for (int i = 1; i <= diagramNum; i++) {
			String diagramId = "BPMNDiagram_" + i;
			String diagramPath = "Pictures/BPMNDiagram_" + i + ".png";
			diagrams += diagramItem;
			diagrams = diagrams.replaceFirst("@@BPMN_DIAGRAM_ID@@", diagramId);
			diagrams = diagrams.replaceFirst("@@BPMN_DIAGRAM_PATH@@", diagramPath);
			diagrams = diagrams.replaceFirst("@@BPMN_DIAGRAM_NAME@@",
					"BPMN Diagram " + i + ": " + replaceEscapedChars((String) files.remove(diagramId + "_Name")));
			diagrams = diagrams.replaceFirst("@@WIDTH@@", "" + (double) ((BufferedImage) files.get(diagramPath)).getWidth() / 96);
			diagrams = diagrams.replaceFirst("@@HEIGHT@@", "" + (double) ((BufferedImage) files.get(diagramPath)).getHeight() / 96);
			if (((BufferedImage) files.get(diagramPath)).getHeight() < 880) {
				diagrams += "<text:p text:style-name=\"P5\"/>";
			}
		}
		xmlstring = xmlstring.replaceFirst("@@BPMN_DIAGRAMS@@", diagrams);
		xmlstring = createODTElementsContentXml(bpmnModel, xmlstring);
		return xmlstring;
	}

	private static String createODTElementsContentXml(Definitions bpmnModel, String xmlstring) {
		String elementTable = "";
		String elementRow = "<table:table-row table:style-name=\"TableRow\"><table:table-cell table:style-name=\"TableCell\"><text:p text:style-name=\"Standard\">@@TYPE@@</text:p></table:table-cell><table:table-cell table:style-name=\"TableCell\"><text:p text:style-name=\"Standard\">@@ID@@</text:p></table:table-cell><table:table-cell table:style-name=\"TableCell\"><text:p text:style-name=\"Standard\">@@NAME@@</text:p></table:table-cell><table:table-cell table:style-name=\"TableCell\"><text:p text:style-name=\"Standard\">@@DESC@@</text:p></table:table-cell></table:table-row>";
		for (XMLElement el : BPMNModelUtils.getAllFlowElements(bpmnModel)) {
			FlowElement f = (FlowElement) el;
			String desc = "";
			for (XMLElement doc : f.getDocumentations().getXMLElements()) {
				desc += doc.toValue();
			}
			elementTable += elementRow.replaceFirst("@@TYPE@@", f.getClass().getSimpleName()).replaceFirst("@@ID@@", f.getId())
					.replaceFirst("@@NAME@@", replaceEscapedChars(f.getName())).replaceFirst("@@DESC@@", replaceEscapedChars(desc));
		}
		return xmlstring.replaceFirst("@@BPMN_ELEMENTS@@", elementTable);
	}

	private static String createODTManifestXml(int diagramNum) {
		Document doc = null;
		try {
			URL url = BPMNEditorUtils.class.getResource("/org/yaoqiang/bpmn/editor/resources/odt/manifest.xml");
			doc = XMLModelUtils.parseXml(url.openStream());
		} catch (IOException e) {
			e.printStackTrace();
		}
		String xmlstring = XMLModelUtils.getXml(doc);
		String picEntries = "";
		String picEntry = "<manifest:file-entry manifest:full-path=\"@@BPMN_DIAGRAM_PATH@@\" manifest:media-type=\"image/png\"/>";
		for (int i = 1; i <= diagramNum; i++) {
			if (picEntries.length() > 0) {
				picEntries += "\n\t";
			}
			picEntries += picEntry.replaceFirst("@@BPMN_DIAGRAM_PATH@@", "Pictures/BPMNDiagram_" + i + ".png");
		}
		xmlstring = xmlstring.replaceFirst("@@MANIFEST_FILE_ENTRY@@", picEntries);
		return xmlstring;
	}

	private static String replaceEscapedChars(String string) {
		return string.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\\", "\\\\");
	}

	public static List<Map<String, Object>> getUserPerformers(Connection conn) {
		List<Map<String, Object>> performers = new ArrayList<Map<String, Object>>();
		try {
			ResultSet rs = conn.createStatement().executeQuery("SELECT USER_CODE, USER_NAME FROM YAO_USER");
			while (rs.next()) {
				Map<String, Object> user = new HashMap<String, Object>();
				user.put("userCode", rs.getString(1));
				user.put("userName", rs.getString(2));
				performers.add(user);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return performers;
	}

	public static List<Map<String, Object>> getGroupPerformers(Connection conn) {
		List<Map<String, Object>> performers = new ArrayList<Map<String, Object>>();
		try {
			ResultSet rs = conn.createStatement().executeQuery("SELECT GROUP_CODE, GROUP_NAME FROM YAO_GROUP");
			while (rs.next()) {
				Map<String, Object> group = new HashMap<String, Object>();
				group.put("groupCode", rs.getString(1));
				group.put("groupName", rs.getString(2));
				performers.add(group);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return performers;
	}

	public static List<Map<String, Object>> getBPMNModelHistories(Connection conn, String def_id) {
		List<Map<String, Object>> histories = new ArrayList<Map<String, Object>>();
		try {
			PreparedStatement ps = conn
					.prepareStatement("SELECT REVISION, CREATE_TIME, AUTHOR, COMMENT FROM YAO_DEFINITIONS WHERE DEF_ID = ? ORDER BY REVISION DESC");
			ps.setString(1, def_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				Map<String, Object> history = new HashMap<String, Object>();
				history.put("revision", rs.getInt(1));
				history.put("date", ASAF.DF.format(rs.getTimestamp(2)));
				history.put("author", rs.getString(3));
				history.put("comment", rs.getString(4));
				histories.add(history);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return histories;
	}

	public static InputStream getBPMNModelContent(Connection conn, String def_id, int revision) {
		InputStream inputStream = null;
		try {
			PreparedStatement ps = conn.prepareStatement("SELECT DEF_CONTENT FROM YAO_DEFINITIONS WHERE DEF_ID = ? AND REVISION = ?");
			ps.setString(1, def_id);
			ps.setInt(2, revision);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				inputStream = new ByteArrayInputStream(rs.getBytes(1));
				break;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return inputStream;
	}

	public static List<Map<String, Object>> getBPMNDefinitions(Connection conn) {
		List<Map<String, Object>> definitions = new ArrayList<Map<String, Object>>();
		try {
			ResultSet rs = conn.createStatement().executeQuery("SELECT DEF_ID, DEF_NAME, REVISION FROM YAO_DEFINITIONS WHERE HEAD = 1");
			while (rs.next()) {
				Map<String, Object> definition = new HashMap<String, Object>();
				String name = rs.getString(2);
				if (name.isEmpty()) {
					name = rs.getString(1);
				}
				definition.put("def_id", rs.getString(1));
				definition.put("name", name);
				definition.put("version", rs.getInt(3));
				definitions.add(definition);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return definitions;
	}

	public static List<Long> getBPMNDefinitionsRecordIds(Connection conn, String def_id) {
		List<Long> ids = new ArrayList<Long>();
		try {
			PreparedStatement ps = conn.prepareStatement("SELECT ID FROM YAO_DEFINITIONS WHERE DEF_ID = ?");
			ps.setString(1, def_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				ids.add(rs.getLong(1));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return ids;
	}

	public static void deleteBPMNDefinitions(Connection conn, String def_id) {
		try {
			String ids = "";
			for (Long id : getBPMNDefinitionsRecordIds(conn, def_id)) {
				ids += id + ",";
			}
			String sql = "DELETE FROM YAO_DEFINITIONS_IMPORTED_ELEMENTS WHERE MAIN_DEF_ID IN (" + ids.substring(0, ids.length() - 1) + ")";
			conn.prepareStatement(sql).executeUpdate();

			PreparedStatement ps = conn.prepareStatement("DELETE FROM YAO_DEFINITIONS WHERE DEF_ID = ?");
			ps.setString(1, def_id);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static String getBPMNDefinitionsCreateTime(Connection conn, String def_id) {
		try {
			PreparedStatement ps = conn.prepareStatement("SELECT CREATE_TIME FROM YAO_DEFINITIONS WHERE REVISION = 1 AND DEF_ID = ?");
			ps.setString(1, def_id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return ASAF.DF.format(rs.getTimestamp(1));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public static int getBPMNDefinitionsRevision(Connection conn, String def_id) {
		int revision = 0;
		try {
			PreparedStatement ps = conn.prepareStatement("SELECT MAX(REVISION) FROM YAO_DEFINITIONS WHERE DEF_ID = ?");
			ps.setString(1, def_id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				revision = rs.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return revision;
	}

	public static void saveBPMNDefinitions(Connection conn, BPMNGraph graph, String name, String author, String comment, String modDate, boolean exist,
			int revision) {
		try {
			PreparedStatement ps = conn.prepareStatement(
					"INSERT INTO YAO_DEFINITIONS(DEF_ID,DEF_NAME,NO_OF_PROCESSES,DEF_CONTENT,AUTHOR,COMMENT,CREATE_TIME,REVISION,HEAD) VALUES(?,?,?,?,?,?,?,?,?)",
					Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, graph.getBpmnModel().getId());
			ps.setString(2, name);
			ps.setInt(3, graph.getBpmnModel().getProcesses().size());
			ps.setBytes(4, XMLModelUtils.getXml(new BPMNCodec(graph).encode().getDocumentElement()).getBytes());
			ps.setString(5, author);
			ps.setString(6, comment);
			ps.setTimestamp(7, new Timestamp(ASAF.DF.parse(modDate).getTime()));
			ps.setInt(8, revision);
			ps.setInt(9, 1);
			ps.execute();

			Long id = null;
			ResultSet rs = ps.getGeneratedKeys();
			while (rs.next()) {
				id = rs.getLong(1);
				break;
			}
			if (exist) {
				ps = conn.prepareStatement("UPDATE YAO_DEFINITIONS SET HEAD = 0 WHERE REVISION = ? AND DEF_ID = ?");
				ps.setInt(1, revision - 1);
				ps.setString(2, graph.getBpmnModel().getId());
				ps.executeUpdate();
			}
			saveImportedElements(conn, id, graph.getBpmnModel());
		} catch (SQLException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		}
	}

	private static void saveImportedElements(Connection conn, Long def_id, XMLElement definitions) {
		List<XMLElement> importList = new ArrayList<XMLElement>();
		String id = "";
		String name = "";
		if (definitions instanceof Definitions) {
			id = ((Definitions) definitions).getId();
			name = ((Definitions) definitions).getName();
			importList = ((Definitions) definitions).getImportList();
		} else if (definitions instanceof org.yaoqiang.model.dmn.elements.Definitions) {
			id = ((org.yaoqiang.model.dmn.elements.Definitions) definitions).getId();
			name = ((org.yaoqiang.model.dmn.elements.Definitions) definitions).getName();
			importList = ((org.yaoqiang.model.dmn.elements.Definitions) definitions).getImportList();
		}
		for (XMLElement el : importList) {
			Import i = (Import) el;
			String namespace = i.getNamespace();
			String importType = i.getImportType();
			String location = i.getLocation();
			File importedFile = i.getImportedFile();
			String content = "";
			if (importedFile != null && importedFile.exists() && importedFile.isFile() && getImportedElement(conn, def_id, namespace) == null) {
				XMLElement importedModel = i.getImportedModel();
				if (XMLModelUtils.isBPMNFile(importType)) {
					saveImportedElements(conn, def_id, importedModel);
				} else if (XMLModelUtils.isDMNFile(importType)) {
					saveImportedElements(conn, def_id, importedModel);
				}
				Document document = XMLModelUtils.parseXml(importedFile.getAbsolutePath());
				content = XMLModelUtils.getXml(document.getDocumentElement());
			}
			saveImportedElement(conn, def_id, id, name, namespace, importType, location, content);
		}
	}

	private static void saveImportedElement(Connection conn, Long def_id, String id, String name, String namespace, String type, String location,
			String content) {
		try {
			long createTime = new Date().getTime();
			PreparedStatement ps = conn.prepareStatement(
					"INSERT INTO YAO_DEFINITIONS_IMPORTED_ELEMENTS(MAIN_DEF_ID,DEF_ID,DEF_NAME,NAMESPACE,LOCATION,TYPE,ELEMENT_CONTENT,CREATE_TIME) VALUES(?,?,?,?,?,?,?,?)");
			ps.setLong(1, def_id);
			ps.setString(2, id);
			ps.setString(3, name);
			ps.setString(4, namespace);
			ps.setString(5, location);
			ps.setString(6, type);
			ps.setBytes(7, content.getBytes());
			ps.setTimestamp(8, new Timestamp(createTime));
			ps.execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private static Long getImportedElement(Connection conn, Long def_id, String namespace) {
		try {
			PreparedStatement ps = conn.prepareStatement("SELECT ID FROM YAO_DEFINITIONS_IMPORTED_ELEMENTS WHERE MAIN_DEF_ID = ? AND NAMESPACE = ?");
			ps.setLong(1, def_id);
			ps.setString(2, namespace);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return rs.getLong(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

}
