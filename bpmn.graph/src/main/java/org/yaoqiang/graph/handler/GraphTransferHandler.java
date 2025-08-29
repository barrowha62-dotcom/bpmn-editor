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
package org.yaoqiang.graph.handler;

import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.io.File;
import java.util.List;

import javax.swing.JComponent;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.editor.action.OpenFileAction;
import org.yaoqiang.graph.swing.GraphComponent;
import org.yaoqiang.graph.view.Graph;

import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.swing.handler.mxGraphTransferHandler;
import com.mxgraph.swing.util.mxGraphTransferable;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxRectangle;

/**
 * GraphTransferHandler
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class GraphTransferHandler extends mxGraphTransferHandler {

	private static final long serialVersionUID = -2842507382192363320L;

	protected int importCountForTarget = 1;

	@Override
	public boolean canImport(JComponent comp, DataFlavor[] flavors) {
		for (int i = 0; i < flavors.length; i++) {
			if (flavors[i] != null && (flavors[i].equals(mxGraphTransferable.dataFlavor)
					|| flavors[i].isFlavorJavaFileListType())) /* ==============start - end====== */ {
				return true;
			}
		}

		return false;

	}

	@Override
	protected void updateImportCount(Transferable t) {
		if (lastImported != t) {
			importCount = initialImportCount;
			importCountForTarget = initialImportCount;
		} else {
			importCount++;
		}

		lastImported = t;
	}

	@Override
	public boolean importData(JComponent c, Transferable t) {
		boolean result = false;

		if (isLocalDrag()) {
			// Enables visual feedback on the Mac
			result = true;
		} else {
			try {
				updateImportCount(t);

				if (c instanceof GraphComponent) {
					GraphComponent graphComponent = (GraphComponent) c;

					if (graphComponent.isEnabled()) {
						if (t.isDataFlavorSupported(mxGraphTransferable.dataFlavor)) {
							mxGraphTransferable gt = (mxGraphTransferable) t.getTransferData(mxGraphTransferable.dataFlavor);
							if (gt.getCells() != null) {
								result = importGraphTransferable(graphComponent, gt);
							}
							// ==============start==============
						} else if (t.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
							List<?> files = (List<?>) t.getTransferData(DataFlavor.javaFileListFlavor);
							((OpenFileAction) ASAF.getAction("open")).openFiles(files.toArray(new File[] {}));
						}
						// ==============end================
					}
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}

		return result;
	}

	@Override
	protected boolean importGraphTransferable(mxGraphComponent graphComponent, mxGraphTransferable gt) {
		boolean result = false;

		try {
			Graph graph = (Graph) graphComponent.getGraph();
			double scale = graph.getView().getScale();
			Object target = graph.getSelectionCell();
			mxRectangle bounds = gt.getBounds();
			double dx = 0, dy = 0;

			// Computes the offset for the placement of the imported cells
			if (location != null && bounds != null) {
				mxPoint translate = graph.getView().getTranslate();

				dx = location.getX() - (bounds.getX() + translate.getX()) * scale;
				dy = location.getY() - (bounds.getY() + translate.getY()) * scale;

				// Keeps the cells aligned to the grid
				dx = graph.snap(dx / scale);
				dy = graph.snap(dy / scale);
			} else {
				int gs = graph.getGridSize();

				dx = importCount * gs;
				dy = importCount * gs;
			}

			if (offset != null) {
				dx += offset.x;
				dy += offset.y;
			}

			// ==============start==============
			// Paste cells from popup menu
			if (location == null && bounds != null) {
				location = ((GraphComponent) graphComponent).getPasteToPoint();
				if (location != null) {
					mxPoint translate = graph.getView().getTranslate();

					dx = location.getX() - (bounds.getCenterX() + translate.getX()) * scale;
					dy = location.getY() - (bounds.getCenterY() + translate.getY()) * scale;

					// Keeps the cells aligned to the grid
					dx = graph.snap(dx / scale);
					dy = graph.snap(dy / scale);
				} else if (graph.getModel().isSequenceFlow(target)) {
					dx = importCountForTarget++ * (50 + bounds.getWidth());
					dy = 0;
				}
			}
			// ==============end================

			importCells(graphComponent, gt, dx, dy);
			location = null;
			offset = null;
			result = true;

			// Requests the focus after an import
			graphComponent.requestFocus();
		} catch (Exception e) {
			e.printStackTrace();
		}

		return result;
	}

	@Override
	protected Object getDropTarget(mxGraphComponent graphComponent, mxGraphTransferable gt) {
		Object[] cells = gt.getCells();
		Object target = null;
		Graph graph = (Graph) graphComponent.getGraph();
		// Finds the target cell at the given location and checks if the
		// target is not already the parent of the first imported cell
		if (location != null) {
			target = graph.getDropTarget(cells, location, graphComponent.getCellAt(location.x, location.y));
		} else {
			Object t = graph.getSelectionCell();
			if (graph.getModel().isSequenceFlow(t)) {
				target = t;
			}
		}
		if (cells.length > 0 && graph.getModel().getParent(cells[0]) == target) {
			target = null;
		}
		// ==============start==============
		if (target == null) {
			target = graph.getDefaultParent();
		}
		// ==============end================
		return target;
	}

}
