package org.yaoqiang.graph.util;

import org.w3c.dom.CDATASection;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.yaoqiang.bpmn.graph.model.BPMNGraphModel;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.Documentation;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;

import com.mxgraph.model.mxCell;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxDomUtils;

public class SvgUtils {

	public static Document createSvgDocument(int width, int height) {
		Document document = mxDomUtils.createDocument();
		Element root = document.createElement("svg");

		String w = String.valueOf(width);
		String h = String.valueOf(height);

		root.setAttribute("width", w);
		root.setAttribute("height", h);
		root.setAttribute("viewBox", "0 0 " + w + " " + h);
		root.setAttribute("version", "1.1");
		root.setAttribute("xmlns", mxConstants.NS_SVG);
		root.setAttribute("xmlns:xlink", mxConstants.NS_XLINK);

		document.appendChild(root);

		Element style = document.createElement("style");
		CDATASection data = document.createCDATASection("\n\t.linkable {pointer-events: all;} \n\t.linkable:hover {fill: blue;}\n  ");
		style.appendChild(data);
		root.appendChild(style);

		return document;
	}

	public static String getSVGLinkTitleForCell(BPMNGraph graph, Object cell) {
		String title = null;

		BPMNGraphModel model = graph.getModel();
		Object value = model.getValue(cell);
		if (value instanceof BaseElement) {
			if (model.isCallProcess(cell)) {
				title = getCallActivitySVGFileName(graph, cell);
			} else {
				Documentation documentation = (org.yaoqiang.model.bpmn.elements.core.foundation.Documentation) ((BaseElement) value).getDocumentations()
						.getFirstCollectionElement();
				if (documentation != null) {
					title = documentation.toValue();
				}
			}
		}

		return title;
	}

	public static String getSVGLinkForCell(BPMNGraph graph, Object cell) {
		String link = null;

		BPMNGraphModel model = graph.getModel();
		Object value = model.getValue(cell);
		if (value instanceof BaseElement) {
			if (model.isCallProcess(cell)) {
				link = getCallActivitySVGFileName(graph, cell);
			} else {
				Documentation documentation = (org.yaoqiang.model.bpmn.elements.core.foundation.Documentation) ((BaseElement) value).getDocumentations()
						.getFirstCollectionElement();
				if (documentation != null) {
					if (!"text/plain".equals(documentation.getTextFormat())) {
						link = documentation.toValue();
					} else {
						link = "";
					}
				}
			}
		}

		return link;
	}

	private static String getCallActivitySVGFileName(BPMNGraph graph, Object cell) {
		String fileName = "";
		CallActivity callActivity = (CallActivity) graph.getModel().getValue(cell);
		String calledElement = callActivity.getCalledElement();
		int index = calledElement.indexOf(":");
		String tns = graph.getBpmnModel().getTargetNamespacePrefix();
		if ((index == -1 || calledElement.substring(0, index).equals(tns)) && graph.getBpmnModel().getRootElement(calledElement) != null) {
			if (index > 0) {
				calledElement = calledElement.substring(index + 1);
			}
			mxCell diagramCell = (mxCell) graph.getModel().getCell(calledElement);
			String id = diagramCell.getId();
			String diagramName = ((org.w3c.dom.Element) diagramCell.getValue()).getAttribute("name");

			fileName = System.getProperty(Constants.MAIN_FILE_NAME, "") + "_" + diagramName + "(" + id + ").svg";
		} else if (index > 0) {
			String bpmnFile = graph.getBpmnModel().getImportedBPMNFile(calledElement.substring(0, index));
			if (bpmnFile != null) {
				index = bpmnFile.lastIndexOf('.');
				fileName = bpmnFile.substring(0, index) + ".svg";
			}
		}

		return fileName;
	}

}
