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
package org.yaoqiang.dmn.graph.handler;

import java.awt.Color;
import java.awt.event.MouseEvent;

import org.yaoqiang.dmn.graph.swing.DMNGraphComponent;

import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.swing.handler.mxCellMarker;
import com.mxgraph.swing.handler.mxConnectionHandler;
import com.mxgraph.view.mxCellState;

public class DMNConnectionHandler extends mxConnectionHandler {

	public DMNConnectionHandler(mxGraphComponent graphComponent) {
		super(graphComponent);

		marker = new mxCellMarker(graphComponent) {
			private static final long serialVersionUID = 103433247310526381L;

			// Overrides to return cell at location only if valid (so that
			// there is no highlight for invalid cells that have no error
			// message when the mouse is released)
			protected Object getCell(MouseEvent e) {
				Object cell = super.getCell(e);

				if (isConnecting()) {
					if (source != null) {
						error = validateConnection(source.getCell(), cell);

						if (error != null && error.length() == 0) {
							cell = null;

							// Enables create target inside groups
							if (createTarget) {
								error = null;
							}
						}
					}
				} else if (!isValidSource(cell)) {
					cell = null;
				}
				return cell;
			}

			// Sets the highlight color according to isValidConnection
			protected boolean isValidState(mxCellState state) {
				if (isConnecting()) {
					return error == null;
				} else {
					return super.isValidState(state);
				}
			}

			// Overrides to use marker color only in highlight mode or for
			// target selection
			protected Color getMarkerColor(MouseEvent e, mxCellState state, boolean isValid) {
				return (isHighlighting() || isConnecting()) ? super.getMarkerColor(e, state, isValid) : null;
			}

			// Overrides to use hotspot only for source selection otherwise
			// intersects always returns true when over a cell
			protected boolean intersects(mxCellState state, MouseEvent e) {
				if (!isHighlighting() || isConnecting()) {
					return true;
				}

				return super.intersects(state, e);
			}
		};

		marker.setHotspotEnabled(true);
	}

	public DMNGraphComponent getGraphComponent() {
		return (DMNGraphComponent) graphComponent;
	}

}
