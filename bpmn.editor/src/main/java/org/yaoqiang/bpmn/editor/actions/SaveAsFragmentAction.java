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

import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileSystemView;

import org.osgi.service.component.annotations.Component;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.AppAction;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.editor.action.SaveAsAction;
import org.yaoqiang.asaf.frame.DefaultFileFilter;
import org.yaoqiang.asaf.task.Task;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;
import org.yaoqiang.bpmn.editor.views.PaletteView;
import org.yaoqiang.bpmn.graph.io.BPMNCodec;
import org.yaoqiang.bpmn.graph.swing.BPMNGraphComponent;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.util.XMLModelUtils;

import com.mxgraph.util.mxCellRenderer;
import com.mxgraph.util.mxUtils;

@Component(property = { "action.name:String=saveAsFragment", "action.group:String=file", "action.menu.priority:Integer=450",
		"action.menu.path:String=file#100" }, service = AppAction.class)
public class SaveAsFragmentAction extends SaveAsAction {

	private static final long serialVersionUID = -2574094751005040942L;

	@Override
	public boolean isEnabled() {
		int mode = Integer.getInteger(ASAF.SHUTDOWN_MODE, -1);
		if (mode == ASAF.SHUTDOWN_MODE_EXIT || mode == ASAF.SHUTDOWN_MODE_RESTART || mode == ASAF.SHUTDOWN_MODE_UPDATE) {
			return false;
		}
		return ASAF.getSelectedFileTab() instanceof BPMNFileTab;
	}

	@Override
	public Task<?, ?> processAction(ActionEvent ae) {
		FileTab fileTab = ASAF.getSelectedFileTab();
		if (fileTab instanceof BPMNFileTab) {
			if (((BPMNFileTab) fileTab).getGraphComponentCount() > 1) {
				JOptionPane.showMessageDialog(null, ResourceMap.getString("warningCannotSaveMultiDiagramAsFragment.text"),
						ResourceMap.getString("warning.Dialog.title"), JOptionPane.WARNING_MESSAGE);
				return null;
			}

			final String fdir = org.yaoqiang.graph.util.Constants.YAOQIANG_FRAGMENTS_DIR;
			FileSystemView fsv = new FileSystemView() {
				public File createNewFolder(File containingDir) throws IOException {
					return null;
				}

				public File getHomeDirectory() {
					return createFileObject(fdir);
				}

				public Boolean isTraversable(File f) {
					return f.getAbsolutePath().equals(fdir);
				}

				public File[] getRoots() {
					return new File[] { new File(fdir) };
				}

			};
			JFileChooser fc = new JFileChooser(fdir, fsv);
			fc.setAcceptAllFileFilterUsed(false);
			FileFilter fragmentFilter = new DefaultFileFilter(".bpmn", "OMG BPMN 2.0 " + ResourceMap.getString("file.Label.text") + " (.bpmn)");
			fc.setFileFilter(fragmentFilter);
			int rc = fc.showSaveDialog(null);

			if (rc != JFileChooser.APPROVE_OPTION) {
				return null;
			}

			String filename = null;
			if ((filename = getValidFileName(fileTab, fc)) == null) {
				return null;
			}

			// ///////////////////////////////////
			try {
				BPMNGraphComponent graphComponent = (BPMNGraphComponent) ((BPMNFileTab) fileTab).getGraphComponent();
				BPMNGraph graph = graphComponent.getGraph();
				BPMNCodec codec = new BPMNCodec(graph);
				Definitions bpmnModel = graph.getBpmnModel();
				bpmnModel.setExporter("Yaoqiang BPMN Editor");
				bpmnModel.setExporterVersion("6.2");
				mxUtils.writeFile(XMLModelUtils.getXml(codec.encode().getDocumentElement()), filename);
				BufferedImage image = mxCellRenderer.createBufferedImage(graph, null, 1, null, graphComponent.isAntiAlias(), null, false, false,
						graphComponent.getCanvas());
				if (image != null) {
					String imagefilename = filename.substring(0, filename.lastIndexOf(".")) + ".png";
					ImageIO.write(image, "png", new File(imagefilename));
					PaletteView view = (PaletteView) ASAF.getDockController().getSingleDockable("palette");
					view.getFragmentsPalette().addFragmentTemplate(new File(imagefilename));
					view.getFragmentsPalette().revalidate();
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}
		return null;

	}

}
