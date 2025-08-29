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

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.AbstractAction;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;

import org.yaoqiang.bpmn.graph.model.BPMNGraphModel;
import org.yaoqiang.bpmn.graph.swing.BPMNGraphComponent;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.graph.util.Resources;
import org.yaoqiang.model.bpmn.elements.events.EndEvent;
import org.yaoqiang.model.bpmn.elements.events.IntermediateCatchEvent;
import org.yaoqiang.model.bpmn.elements.events.IntermediateThrowEvent;
import org.yaoqiang.model.bpmn.elements.events.StartEvent;
import org.yaoqiang.model.bpmn.elements.gateways.ComplexGateway;
import org.yaoqiang.model.bpmn.elements.gateways.EventBasedGateway;
import org.yaoqiang.model.bpmn.elements.gateways.ExclusiveGateway;
import org.yaoqiang.model.bpmn.elements.gateways.InclusiveGateway;
import org.yaoqiang.model.bpmn.elements.gateways.ParallelGateway;
import org.yaoqiang.model.bpmn.elements.process.activities.AdHocSubProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.BusinessRuleTask;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;
import org.yaoqiang.model.bpmn.elements.process.activities.ReceiveTask;
import org.yaoqiang.model.bpmn.elements.process.activities.ScriptTask;
import org.yaoqiang.model.bpmn.elements.process.activities.SendTask;
import org.yaoqiang.model.bpmn.elements.process.activities.ServiceTask;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.Task;
import org.yaoqiang.model.bpmn.elements.process.activities.Transaction;
import org.yaoqiang.model.bpmn.elements.process.humaninteraction.ManualTask;
import org.yaoqiang.model.bpmn.elements.process.humaninteraction.UserTask;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.swing.handler.mxCellMarker;
import com.mxgraph.swing.handler.mxConnectionHandler;
import com.mxgraph.util.mxEvent;
import com.mxgraph.util.mxEventObject;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxRectangle;
import com.mxgraph.view.mxCellState;
import com.mxgraph.view.mxGraph;

/**
 * ConnectionHandler
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ConnectionHandler extends mxConnectionHandler {

	public boolean create = true;

	private static final String SHAPE_DIR = "/org/yaoqiang/graph/shape/markers/";

	private ImageIcon getShapeImageIcon(String icon) {
		return Resources.getImageIcon(SHAPE_DIR + icon, true);
	}

	public ConnectionHandler(mxGraphComponent graphComponent) {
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
				// ==============start==============
				if (source != null && ((mxCell) source.getCell()).getParent() == cell
						&& ((BPMNGraphModel) graphComponent.getGraph().getModel()).isExpandedSubProcess(cell)) {
					cell = null;
				}
				// ==============end================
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

	public BPMNGraphComponent getGraphComponent() {
		return (BPMNGraphComponent) graphComponent;
	}

	public boolean isCreateTarget() {
		BPMNGraph graph = getGraphComponent().getGraph();
		BPMNGraphModel model = graph.getModel();
		if (model.isEdge(source.getCell()) || graph.hasChoreography() || graph.hasConversation() || model.isEndEvent(source.getCell())
				|| model.isDataOutput(source.getCell()) || model.isGroupArtifact(source.getCell()) || model.isEventSubProcess(source.getCell())
				|| model.isParticipant(source.getCell()) || graph.isSwimlane(source.getCell())) {
			return false;
		}
		return true;
	}

	public void mouseMoved(MouseEvent e) {
		mouseDragged(e);

		if (isHighlighting() && !marker.hasValidState()) {
			source = null;
		}

		if (!isHighlighting() && source != null) {
			int imgWidth = handleSize;
			int imgHeight = handleSize;

			if (connectIcon != null) {
				imgWidth = connectIcon.getIconWidth();
				imgHeight = connectIcon.getIconHeight();
			}

			int x = (int) source.getCenterX() - imgWidth / 2;
			int y = (int) source.getCenterY() - imgHeight / 2;

			if (graphComponent.getGraph().isSwimlane(source.getCell())) {
				mxRectangle size = graphComponent.getGraph().getStartSize(source.getCell());

				if (size.getWidth() > 0) {
					x = (int) (source.getX() + size.getWidth() / 2 - imgWidth / 2);
				} else {
					y = (int) (source.getY() + size.getHeight() / 2 - imgHeight / 2);
				}
			} else if (getGraphComponent().getGraph().getModel().isExpandedSubProcess(source.getCell())) {
				x = (int) (source.getX() + source.getWidth() - 12);
			} else if (getGraphComponent().getGraph().getModel().isGroupArtifact(source.getCell())) {
				x = (int) (source.getX() + source.getWidth() - 12);
				y = (int) (source.getY() + 12);
			}

			setBounds(new Rectangle(x, y, imgWidth, imgHeight));
		} else {
			setBounds(null);
		}

		if (source != null && (bounds == null || bounds.contains(e.getPoint()))) {
			// ==============start==============
			graphComponent.getGraphControl().setCursor(GraphUtils.getConnectCursor(graphComponent));
			// ==============end================
			e.consume();
		}
	}

	public void mouseReleased(MouseEvent e) {
		if (isActive()) {
			if (error != null) {
				if (error.length() > 0) {
					// ==============start==============
					JOptionPane.showMessageDialog(graphComponent, error, "Validation Error!", JOptionPane.WARNING_MESSAGE);
					// ==============end================
				}
			} else if (first != null) {
				mxGraph graph = graphComponent.getGraph();
				double dx = first.getX() - e.getX();
				double dy = first.getY() - e.getY();

				if (connectPreview.isActive() && (marker.hasValidState() || isCreateTarget() || graph.isAllowDanglingEdges())) {
					graph.getModel().beginUpdate();

					try {
						Object dropTarget = null;
						Object vertex = source.getCell();

						if (!marker.hasValidState() && isCreateTarget()) {
							vertex = createTargetVertex(e, source.getCell());
							dropTarget = graph.getDropTarget(new Object[] { vertex }, e.getPoint(), graphComponent.getCellAt(e.getX(), e.getY()));

							if (vertex != null) {
								// Disables edges as drop targets if the target cell was created
								if (dropTarget == null || !graph.getModel().isEdge(dropTarget)) {
									mxCellState pstate = graph.getView().getState(dropTarget);

									if (pstate != null) {
										mxGeometry geo = graph.getModel().getGeometry(vertex);

										mxPoint origin = pstate.getOrigin();
										geo.setX(geo.getX() - origin.getX());
										geo.setY(geo.getY() - origin.getY());
									}
								} else {
									dropTarget = graph.getDefaultParent();
								}

								graph.addCells(new Object[] { vertex }, dropTarget);

								// FIXME: Here we pre-create the state for the vertex to be
								// inserted in order to invoke update in the connectPreview.
								// This means we have a cell state which should be created
								// after the model.update, so this should be fixed.
								mxCellState targetState = graph.getView().getState(vertex, true);
								connectPreview.update(e, targetState, e.getX(), e.getY());
							} else {
								graphComponent.refresh();
							}
						}

						if (vertex != null) {
							Object cell = connectPreview.stop(graphComponent.isSignificant(dx, dy), e);

							if (cell != null) {
								if (vertex != source.getCell()) {
									graph.setSelectionCell(vertex);
									graphComponent.refresh();
									graphComponent.startEditing();
								} else {
									graph.setSelectionCell(cell);
								}
								eventSource.fireEvent(new mxEventObject(mxEvent.CONNECT, "cell", cell, "event", e, "target", dropTarget));
							}

							e.consume();
						}
					} finally {
						graph.getModel().endUpdate();
					}
				}
			}
		}

		reset();
	}

	public Object createTargetVertex(MouseEvent e, Object source) {
		BPMNGraph graph = getGraphComponent().getGraph();
		BPMNGraphModel model = graph.getModel();
		Object targetParent = getGraphComponent().getCellAt(e.getX(), e.getY());
		final mxCell[] target = new mxCell[1];
		target[0] = new mxCell();
		target[0].setVertex(true);
		target[0].setStyle("task");

		final int width = Integer.parseInt(Constants.SETTINGS.getProperty("style_task_width", "85"));
		final int height = Integer.parseInt(Constants.SETTINGS.getProperty("style_task_height", "55"));
		final mxGeometry geo = new mxGeometry(0, 0, width, height);
		target[0].setGeometry(geo);

		final int gateWaySize = Integer.parseInt(Constants.SETTINGS.getProperty("style_gateway_size", "42"));
		final mxGeometry gateWayGeo = new mxGeometry(0, 0, gateWaySize, gateWaySize);

		final int subprocessWidth = Integer.parseInt(Constants.SETTINGS.getProperty("style_subprocess_width", "400"));
		final int subprocessHeight = Integer.parseInt(Constants.SETTINGS.getProperty("style_subprocess_height", "250"));
		final mxGeometry subprocessGeo = new mxGeometry(0, 0, 85, 55);
		subprocessGeo.setAlternateBounds(new mxRectangle(0, 0, subprocessWidth, subprocessHeight));

		final JDialog dialog = new JDialog() {
			private static final long serialVersionUID = 2189389368898372086L;

			protected JRootPane createRootPane() {
				KeyStroke stroke = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
				JRootPane rootPane = new JRootPane();
				rootPane.registerKeyboardAction(new ActionListener() {
					public void actionPerformed(ActionEvent actionEvent) {
						create = false;
						dispose();
					}
				}, stroke, JComponent.WHEN_IN_FOCUSED_WINDOW);
				return rootPane;
			}
		};
		dialog.setModal(true);
		dialog.setUndecorated(true);
		dialog.setLocation(e.getLocationOnScreen());
		JMenuBar menuBar = new JMenuBar();
		menuBar.setBorderPainted(false);
		JMenu menu = menuBar.add(new JMenu(Resources.getString("task.Menu.text")));
		menu.add(new AbstractAction(Resources.getString("task.Action.text")) {
			private static final long serialVersionUID = -1611245355110855186L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new Task(Resources.getString("task.Action.text")));
				create = true;
				dialog.dispose();
			}
		});
		menu.add(new AbstractAction(Resources.getString("sendTask.Action.text"), getShapeImageIcon("task_send.png")) {
			private static final long serialVersionUID = -3844960188265669082L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new SendTask(Resources.getString("sendTask.Action.text")));
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("receiveTask.Action.text"), getShapeImageIcon("task_receive.png")) {
			private static final long serialVersionUID = 1691280172715903327L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new ReceiveTask(Resources.getString("receiveTask.Action.text")));
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("serviceTask.Action.text"), getShapeImageIcon("task_service.png")) {
			private static final long serialVersionUID = -8211002550564218740L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new ServiceTask(Resources.getString("serviceTask.Action.text")));
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("userTask.Action.text"), getShapeImageIcon("task_user.png")) {
			private static final long serialVersionUID = 392290782993080476L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new UserTask(Resources.getString("userTask.Action.text")));
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("manualTask.Action.text"), getShapeImageIcon("task_manual.png")) {
			private static final long serialVersionUID = -7275303335441020154L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new ManualTask(Resources.getString("manualTask.Action.text")));
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("scriptTask.Action.text"), getShapeImageIcon("task_script.png")) {
			private static final long serialVersionUID = -1666035613396497829L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new ScriptTask(Resources.getString("scriptTask.Action.text")));
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("businessRuleTask.Action.text"), getShapeImageIcon("task_businessrule.png")) {
			private static final long serialVersionUID = -3208987886595389014L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new BusinessRuleTask(Resources.getString("businessRuleTask.Action.text")));
				create = true;
				dialog.dispose();

			}
		});
		menu = menuBar.add(new JMenu(Resources.getString("subProcess.Menu.text")));
		menu.add(new AbstractAction(Resources.getString("subProcess.Action.text")) {
			private static final long serialVersionUID = -1611245355110855186L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new SubProcess(Resources.getString("subProcess.Action.text")));
				target[0].setGeometry(subprocessGeo);
				target[0].setStyle("subProcess;align=center;verticalAlign=middle;spacingTop=2;spacingLeft=0");
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("tranSubProcess.Action.text")) {
			private static final long serialVersionUID = 1691280172715903327L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new Transaction(Resources.getString("tranSubProcess.Action.text")));
				target[0].setGeometry(subprocessGeo);
				target[0].setStyle("subProcess;align=center;verticalAlign=middle;spacingTop=2;spacingLeft=0");
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("adHocSubProcess.Action.text")) {
			private static final long serialVersionUID = -8211002550564218740L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new AdHocSubProcess(Resources.getString("adHocSubProcess.Action.text")));
				target[0].setGeometry(subprocessGeo);
				target[0].setStyle("subProcess;align=center;verticalAlign=middle;spacingTop=2;spacingLeft=0");
				create = true;
				dialog.dispose();

			}
		});
		menu = menuBar.add(new JMenu(Resources.getString("callActivity.Menu.text")));
		menu.add(new AbstractAction(Resources.getString("callActivity.Action.text")) {
			private static final long serialVersionUID = -1611245355110855186L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new CallActivity(Resources.getString("callActivity.text"), "globalTask"));
				target[0].setStyle("callTask");
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("callUser.Action.text"), getShapeImageIcon("task_user.png")) {
			private static final long serialVersionUID = -3844960188265669082L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new CallActivity(Resources.getString("callActivity.text"), "globalUserTask"));
				target[0].setStyle("callTask");
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("callManual.Action.text"), getShapeImageIcon("task_manual.png")) {
			private static final long serialVersionUID = 1691280172715903327L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new CallActivity(Resources.getString("callActivity.text"), "globalManualTask"));
				target[0].setStyle("callTask");
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("callScript.Action.text"), getShapeImageIcon("task_script.png")) {
			private static final long serialVersionUID = -8211002550564218740L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new CallActivity(Resources.getString("callActivity.text"), "globalScriptTask"));
				target[0].setStyle("callTask");
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("callBusinessRule.Action.text"), getShapeImageIcon("task_businessrule.png")) {
			private static final long serialVersionUID = 392290782993080476L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new CallActivity(Resources.getString("callActivity.text"), "globalBusinessRuleTask"));
				target[0].setStyle("callTask");
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("callProcess.Action.text")) {
			private static final long serialVersionUID = -7275303335441020154L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new CallActivity(Resources.getString("callActivity.text"), "callProcess"));
				target[0].setStyle("callProcess");
				create = true;
				dialog.dispose();

			}
		});
		menu = menuBar.add(new JMenu(Resources.getString("gateway.Menu.text")));
		menu.add(new AbstractAction(Resources.getString("exclusiveGateway.Action.text")) {
			private static final long serialVersionUID = -1611245355110855186L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new ExclusiveGateway(Resources.getString("exclusiveGateway.Action.text")));
				target[0].setGeometry(gateWayGeo);
				target[0].setStyle("exclusiveGateway");
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("exclusiveGatewayWithIndicator.Action.text"), getShapeImageIcon("gateway_exclusive.png")) {
			private static final long serialVersionUID = -3844960188265669082L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new ExclusiveGateway(Resources.getString("exclusiveGateway.Action.text")));
				target[0].setGeometry(gateWayGeo);
				target[0].setStyle("exclusiveGatewayWithIndicator");
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("parallelGateway.Action.text"), getShapeImageIcon("gateway_parallel.png")) {
			private static final long serialVersionUID = 1691280172715903327L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new ParallelGateway(Resources.getString("parallelGateway.Action.text")));
				target[0].setGeometry(gateWayGeo);
				target[0].setStyle("gateway");
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("inclusiveGateway.Action.text"), getShapeImageIcon("gateway_inclusive.png")) {
			private static final long serialVersionUID = -8211002550564218740L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new InclusiveGateway(Resources.getString("inclusiveGateway.Action.text")));
				target[0].setGeometry(gateWayGeo);
				target[0].setStyle("gateway");
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("complexGateway.Action.text"), getShapeImageIcon("gateway_complex.png")) {
			private static final long serialVersionUID = 392290782993080476L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new ComplexGateway(Resources.getString("complexGateway.Action.text")));
				target[0].setGeometry(gateWayGeo);
				target[0].setStyle("gateway");
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("eventGateway.Action.text"), getShapeImageIcon("gateway_event.png")) {
			private static final long serialVersionUID = -7275303335441020154L;

			public void actionPerformed(ActionEvent e) {
				target[0].setValue(new EventBasedGateway(Resources.getString("eventGateway.Action.text")));
				target[0].setGeometry(gateWayGeo);
				target[0].setStyle("gateway");
				create = true;
				dialog.dispose();

			}
		});
		menu = menuBar.add(new JMenu(Resources.getString("event.Menu.text")));
		if (!model.hasSameParentPool(source, targetParent)) {
			menu.add(new AbstractAction(Resources.getString("startEvent.Action.text")) {
				private static final long serialVersionUID = -4771205634124736243L;

				public void actionPerformed(ActionEvent e) {
					String size = Constants.SETTINGS.getProperty("style_startEvent_size", "32");
					mxGeometry geo = new mxGeometry(0, 0, Integer.parseInt(size), Integer.parseInt(size));
					target[0].setValue(new StartEvent(Resources.getString("startEvent.Element.text")));
					target[0].setGeometry(geo);
					target[0].setStyle("startEvent");
					create = true;
					dialog.dispose();

				}
			});
		}
		menu.add(new AbstractAction(Resources.getString("intermediateThrowEvent.Action.text")) {
			private static final long serialVersionUID = 8410063499332903660L;

			public void actionPerformed(ActionEvent e) {
				String size = Constants.SETTINGS.getProperty("style_intermediateEvent_size", "32");
				mxGeometry geo = new mxGeometry(0, 0, Integer.parseInt(size), Integer.parseInt(size));
				target[0].setValue(new IntermediateThrowEvent(Resources.getString("intermediateThrowEvent.Action.text")));
				target[0].setGeometry(geo);
				target[0].setStyle("intermediateEvent");
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("intermediateCatchEvent.Action.text")) {
			private static final long serialVersionUID = 8608648819131423456L;

			public void actionPerformed(ActionEvent e) {
				String size = Constants.SETTINGS.getProperty("style_intermediateEvent_size", "32");
				mxGeometry geo = new mxGeometry(0, 0, Integer.parseInt(size), Integer.parseInt(size));
				target[0].setValue(new IntermediateCatchEvent(Resources.getString("intermediateCatchEvent.Action.text")));
				target[0].setGeometry(geo);
				target[0].setStyle("intermediateEvent");
				create = true;
				dialog.dispose();

			}
		});
		menu.add(new AbstractAction(Resources.getString("endEvent.Action.text")) {
			private static final long serialVersionUID = -581622438562374357L;

			public void actionPerformed(ActionEvent e) {
				String size = Constants.SETTINGS.getProperty("style_endEvent_size", "32");
				mxGeometry geo = new mxGeometry(0, 0, Integer.parseInt(size), Integer.parseInt(size));
				target[0].setValue(new EndEvent(Resources.getString("endEvent.Action.text")));
				target[0].setGeometry(geo);
				target[0].setStyle("endEvent");
				create = true;
				dialog.dispose();

			}
		});

		menu = menuBar.add(new JMenu(new AbstractAction("", new ImageIcon(ConnectionHandler.class.getResource("/org/yaoqiang/graph/images/close.png"))) {
			private static final long serialVersionUID = -1878271033938524199L;

			public void actionPerformed(ActionEvent e) {
			}
		}));
		menu.addMouseListener(new MouseAdapter() {
			public void mousePressed(MouseEvent e) {
				create = false;
				dialog.dispose();
			}
		});
		dialog.add(menuBar);
		dialog.pack();
		dialog.setVisible(true);
		if (!create) {
			return null;
		}
		if (target.length == 1) {
			Object clone = graph.cloneCells(target)[0];
			if (Constants.SETTINGS.getProperty("labelWrap", "0").equals("1")) {
				model.setStyle(clone, model.getStyle(clone) + ";whiteSpace=wrap;");
				GraphUtils.setElementStyles(graph, clone, "whiteSpace");
			}
			mxGeometry newGeo = model.getGeometry(clone);

			if (newGeo != null) {
				mxPoint point = graphComponent.getPointForEvent(e, false);
				mxGeometry srcGeo = model.getGeometry(source);
				if (point.getX() > srcGeo.getX() && (point.getX() < srcGeo.getX() + srcGeo.getWidth())) {
					newGeo.setX(point.getX() - newGeo.getWidth() / 2);
					if (point.getY() > srcGeo.getY()) {
						newGeo.setY(point.getY());
					} else {
						newGeo.setY(point.getY() - newGeo.getHeight());
					}
				} else if (point.getX() <= srcGeo.getX()) {
					newGeo.setX(point.getX() - newGeo.getWidth());
					newGeo.setY(point.getY() - newGeo.getHeight() / 2);
				} else {
					newGeo.setX(point.getX());
					newGeo.setY(point.getY() - newGeo.getHeight() / 2);
				}
			}
			return clone;
		}

		return null;
	}

	public void paint(Graphics g) {
		if (bounds != null) {
			if (connectIcon != null) {
				g.drawImage(connectIcon.getImage(), bounds.x, bounds.y, bounds.width, bounds.height, null);
			} else if (handleEnabled) {
				// ==============start==============
				g.setColor(Color.BLACK);
				g.draw3DRect(bounds.x, bounds.y, bounds.width - 1, bounds.height - 1, true);
				g.setColor(Color.BLUE);
				g.fill3DRect(bounds.x + 1, bounds.y + 1, bounds.width - 2, bounds.height - 2, true);
				// ==============end================
			}
		}
	}
}
