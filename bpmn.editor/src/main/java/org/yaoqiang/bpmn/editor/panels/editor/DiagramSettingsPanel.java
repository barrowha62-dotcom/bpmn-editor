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
package org.yaoqiang.bpmn.editor.panels.editor;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JColorChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.ComboPanel;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.RadioPanel;
import org.yaoqiang.asaf.panel.SpinnerPanel;
import org.yaoqiang.asaf.panel.TextPanel;
import org.yaoqiang.bpmn.editor.utils.BPMNEditorUtils;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;

import com.mxgraph.util.mxUtils;

/**
 * DiagramSettingsPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DiagramSettingsPanel extends Panel {

	private static final long serialVersionUID = -5558717394857703056L;

	protected CheckboxPanel rulerPanel;
	protected CheckboxPanel showGridPanel;
	protected SpinnerPanel gridSizePanel;
	protected ComboPanel gridStylePanel;
	protected JLabel gridColorPanel;
	protected CheckboxPanel auxiliaryPanel;
	protected CheckboxPanel warningPanel;
	protected CheckboxPanel conditionPanel;

	protected ComboPanel pageSizePanel;
	protected TextPanel pageWidthPanel;
	protected TextPanel pageHeightPanel;
	protected RadioPanel pageOrientationPanel;
	protected SpinnerPanel pageNumVPanel;
	protected SpinnerPanel pageNumHPanel;

	protected RadioPanel layoutDirPanel;
	protected SpinnerPanel nodeDistPanel;
	protected SpinnerPanel levelDistPanel;

	protected RadioPanel validationPanel;
	protected RadioPanel exportResolutionPanel;

	protected CheckboxPanel connectableEdgePanel;
	protected CheckboxPanel autoMergeEdgesPanel;
	protected CheckboxPanel labelWrapPanel;
	protected CheckboxPanel snapToGridPanel;
	protected CheckboxPanel showToolTipsPanel;

	public DiagramSettingsPanel(final PanelContainer pc, BaseElement owner) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		JPanel gridPanel = new JPanel();
		gridPanel.setLayout(new BoxLayout(gridPanel, BoxLayout.Y_AXIS));
		gridPanel.setBorder(BorderFactory.createTitledBorder(ResourceMap.getString("grid.title")));

		showGridPanel = new CheckboxPanel(pc, owner, "showGrid");
		snapToGridPanel = new CheckboxPanel(pc, owner, "snapToGrid", false);
		gridColorPanel = new JLabel();
		final Color initialColor = mxUtils.parseColor(Constants.SETTINGS.getProperty("gridColor", "#c0c0c0"));
		gridColorPanel.setOpaque(true);
		gridColorPanel.setBackground(initialColor);
		gridColorPanel.setBorder(BorderFactory.createRaisedBevelBorder());
		Dimension textDim = new Dimension(26, 26);
		gridColorPanel.setMinimumSize(new Dimension(textDim));
		gridColorPanel.setMaximumSize(new Dimension(textDim));
		gridColorPanel.setPreferredSize(new Dimension(textDim));
		gridColorPanel.addMouseListener(new MouseAdapter() {
			public void mouseReleased(MouseEvent e) {
				Color newColor = JColorChooser.showDialog(null, ResourceMap.getString("gridColor.Dialog.title"), initialColor);
				if (newColor != null) {
					gridColorPanel.setBackground(newColor);
				}
			}
		});

		List<String> choices = new ArrayList<String>();
		choices.add(ResourceMap.getString("dot.Item.text"));
		choices.add(ResourceMap.getString("cross.Item.text"));
		choices.add(ResourceMap.getString("line.Item.text"));
		choices.add(ResourceMap.getString("dashed.Item.text"));
		gridStylePanel = new ComboPanel(pc, owner, "gridstyle", choices, 80, false, false, true);
		gridStylePanel.getComboBox().setSelectedIndex(Integer.parseInt(Constants.SETTINGS.getProperty("gridstyle", "3")));

		JPanel gr1Panel = new JPanel();
		gr1Panel.setLayout(new BoxLayout(gr1Panel, BoxLayout.X_AXIS));
		gr1Panel.add(showGridPanel);
		gr1Panel.add(gridStylePanel);
		gr1Panel.add(Box.createHorizontalStrut(30));
		gr1Panel.add(new JLabel(ResourceMap.getString("gridColor.Label.text") + ": "));
		gr1Panel.add(gridColorPanel);
		gr1Panel.add(Box.createHorizontalStrut(11));

		gridPanel.add(gr1Panel);

		gridSizePanel = new SpinnerPanel(Integer.parseInt(Constants.SETTINGS.getProperty("gridSize", "10")), 1, 99, 50);
		gridSizePanel.getSpinner().addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				pc.panelChanged();
			}
		});

		JPanel gr2Panel = new JPanel();
		gr2Panel.setLayout(new BoxLayout(gr2Panel, BoxLayout.X_AXIS));
		gr2Panel.add(snapToGridPanel);
		gr2Panel.add(new JLabel(ResourceMap.getString("gridSize.Label.text") + ":"));
		gr2Panel.add(gridSizePanel);
		gr2Panel.add(Box.createHorizontalStrut(235));
		gridPanel.add(gr2Panel);

		this.add(gridPanel);

		choices = new ArrayList<String>();
		choices.add("Letter");
		choices.add("Legal");
		choices.add("A3");
		choices.add("A4");
		choices.add("A5");
		choices.add("Custom");
		pageSizePanel = new ComboPanel(pc, owner, "pageSize", choices, 80, false, false, true);
		pageSizePanel.getComboBox().setSelectedIndex(Integer.parseInt(Constants.SETTINGS.getProperty("pageSize", "3")));
		pageSizePanel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int index = pageSizePanel.getSelectedIndex();
				double width = 0;
				double height = 0;
				switch (index) {
				case 0:
					width = 11;
					height = 8.5;
					break;
				case 1:
					width = 14;
					height = 8.5;
					break;
				case 2:
					width = 16.5;
					height = 11.7;
					break;
				case 4:
					width = 8.3;
					height = 5.8;
					break;
				default:
					width = 11.7;
					height = 8.3;
					break;
				}
				pageWidthPanel.setText(String.format("%.1f", width * 2.54));
				pageHeightPanel.setText(String.format("%.1f", height * 2.54));

				if (index == 5) {
					pageWidthPanel.setEnabled(true);
					pageHeightPanel.setEnabled(true);
				} else {
					pageWidthPanel.setEnabled(false);
					pageHeightPanel.setEnabled(false);
				}
			}
		});

		pageWidthPanel = new TextPanel(pc, owner, "pageWidth", false, Constants.SETTINGS.getProperty("pageWidth", String.format("%.1f", 11.7 * 2.54)), 90, 50,
				26, false);
		pageHeightPanel = new TextPanel(pc, owner, "pageHeight", false, Constants.SETTINGS.getProperty("pageHeight", String.format("%.1f", 8.3 * 2.54)), 90, 50,
				26, false);
		if (pageSizePanel.getSelectedIndex() == 5) {
			pageWidthPanel.setEnabled(true);
			pageHeightPanel.setEnabled(true);
		}

		JPanel pageSetupRow1Panel = new JPanel();
		pageSetupRow1Panel.setLayout(new BoxLayout(pageSetupRow1Panel, BoxLayout.X_AXIS));
		pageSetupRow1Panel.add(pageSizePanel);
		pageSetupRow1Panel.add(pageWidthPanel);
		pageSetupRow1Panel.add(pageHeightPanel);

		choices = new ArrayList<String>();
		choices.add("landscape");
		choices.add("portrait");
		pageOrientationPanel = new RadioPanel(pc, owner, "orientation", choices,
				choices.get(Integer.parseInt(Constants.SETTINGS.getProperty("pageOrientation", "0"))));

		pageNumVPanel = new SpinnerPanel(Integer.parseInt(Constants.SETTINGS.getProperty("pageNumV", "1")), 1, 99, 50);
		pageNumVPanel.getSpinner().addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				pc.panelChanged();
			}
		});
		pageNumHPanel = new SpinnerPanel(Integer.parseInt(Constants.SETTINGS.getProperty("pageNumH", "1")), 1, 99, 50);
		pageNumHPanel.getSpinner().addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				pc.panelChanged();
			}
		});

		JPanel pvPanel = new JPanel();
		pvPanel.setLayout(new BoxLayout(pvPanel, BoxLayout.X_AXIS));
		pvPanel.add(new JLabel(ResourceMap.getString("vertical.Label.text") + ":"));
		pvPanel.add(pageNumVPanel);

		JPanel phPanel = new JPanel();
		phPanel.setLayout(new BoxLayout(phPanel, BoxLayout.X_AXIS));
		phPanel.add(new JLabel(ResourceMap.getString("horizontal.Label.text") + ":"));
		phPanel.add(pageNumHPanel);

		JPanel pageNumPanel = new JPanel();
		pageNumPanel.setLayout(new BoxLayout(pageNumPanel, BoxLayout.X_AXIS));
		pageNumPanel.setBorder(BorderFactory.createTitledBorder(ResourceMap.getString("numberOfPages.title")));
		pageNumPanel.add(pvPanel);
		pageNumPanel.add(phPanel);

		JPanel pageSetupRow2Panel = new JPanel();
		pageSetupRow2Panel.setLayout(new BoxLayout(pageSetupRow2Panel, BoxLayout.X_AXIS));

		pageSetupRow2Panel.add(pageOrientationPanel);
		pageSetupRow2Panel.add(pageNumPanel);

		JPanel pageSetupPanel = new JPanel();
		pageSetupPanel.setLayout(new BoxLayout(pageSetupPanel, BoxLayout.Y_AXIS));
		pageSetupPanel.setBorder(BorderFactory.createTitledBorder(ResourceMap.getString("pagesetup.title")));
		pageSetupPanel.add(pageSetupRow1Panel);
		pageSetupPanel.add(pageSetupRow2Panel);

		this.add(pageSetupPanel);

		JPanel autolayoutPanel = new JPanel();
		autolayoutPanel.setLayout(new BoxLayout(autolayoutPanel, BoxLayout.X_AXIS));
		autolayoutPanel.setBorder(BorderFactory.createTitledBorder(ResourceMap.getString("autolayout.title")));

		choices = new ArrayList<String>();
		choices.add("vertical");
		choices.add("horizontal");
		layoutDirPanel = new RadioPanel(pc, owner, "orientation", choices, choices.get(Integer.parseInt(Constants.SETTINGS.getProperty("orientation", "1"))));

		nodeDistPanel = new SpinnerPanel(Integer.parseInt(Constants.SETTINGS.getProperty("nodeDistance", "20")), 5, Integer.MAX_VALUE, 50);
		nodeDistPanel.getSpinner().addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				pc.panelChanged();
			}
		});
		levelDistPanel = new SpinnerPanel(Integer.parseInt(Constants.SETTINGS.getProperty("levelDistance", "40")), 5, Integer.MAX_VALUE, 50);
		levelDistPanel.getSpinner().addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				pc.panelChanged();
			}
		});

		JPanel a1Panel = new JPanel();
		a1Panel.setLayout(new BoxLayout(a1Panel, BoxLayout.X_AXIS));
		a1Panel.add(new JLabel(ResourceMap.getString("nodeDistance.Label.text") + ":"));
		a1Panel.add(nodeDistPanel);

		JPanel a2Panel = new JPanel();
		a2Panel.setLayout(new BoxLayout(a2Panel, BoxLayout.X_AXIS));
		a2Panel.add(new JLabel(ResourceMap.getString("levelDistance.Label.text") + ":"));
		a2Panel.add(levelDistPanel);

		JPanel distPanel = new JPanel();
		distPanel.setLayout(new BoxLayout(distPanel, BoxLayout.Y_AXIS));
		distPanel.add(a1Panel);
		distPanel.add(a2Panel);

		autolayoutPanel.add(Box.createHorizontalStrut(5));
		autolayoutPanel.add(distPanel);
		autolayoutPanel.add(layoutDirPanel);
		this.add(autolayoutPanel);

		JPanel r3Panel = new JPanel();
		r3Panel.setLayout(new BoxLayout(r3Panel, BoxLayout.X_AXIS));
		choices = new ArrayList<String>();
		choices.add("actualSize");
		choices.add("currentScale");
		exportResolutionPanel = new RadioPanel(pc, owner, "exportImageResolution", choices,
				choices.get(Integer.parseInt(Constants.SETTINGS.getProperty("exportImageResolution", "0"))));
		r3Panel.add(exportResolutionPanel);
		choices = new ArrayList<String>();
		choices.add("relaxed");
		choices.add("strict");
		validationPanel = new RadioPanel(pc, owner, "validation", choices, choices.get(Integer.parseInt(Constants.SETTINGS.getProperty("validation", "1"))));
		r3Panel.add(validationPanel);
		this.add(r3Panel);

		JPanel miscPanel = new JPanel();
		miscPanel.setLayout(new BoxLayout(miscPanel, BoxLayout.Y_AXIS));
		miscPanel.setBorder(BorderFactory.createTitledBorder(ResourceMap.getString("misc.title")));

		warningPanel = new CheckboxPanel(pc, owner, "showWarning", false);
		rulerPanel = new CheckboxPanel(pc, owner, "showRulers");

		auxiliaryPanel = new CheckboxPanel(pc, owner, "showAuxiliary", false);
		conditionPanel = new CheckboxPanel(pc, owner, "showConditionExpression");
		connectableEdgePanel = new CheckboxPanel(pc, owner, "connectableEdge", false);
		labelWrapPanel = new CheckboxPanel(pc, owner, "labelWrap", false);
		autoMergeEdgesPanel = new CheckboxPanel(pc, owner, "autoMergeEdges");
		showToolTipsPanel = new CheckboxPanel(pc, owner, "showToolTips", false);

		JPanel row1Panel = new JPanel();
		row1Panel.setLayout(new BoxLayout(row1Panel, BoxLayout.X_AXIS));
		row1Panel.add(conditionPanel);
		row1Panel.add(showToolTipsPanel);
		row1Panel.add(Box.createHorizontalStrut(30));
		row1Panel.add(rulerPanel);

		JPanel row2Panel = new JPanel();
		row2Panel.setLayout(new BoxLayout(row2Panel, BoxLayout.X_AXIS));
		row2Panel.add(warningPanel);
		row2Panel.add(auxiliaryPanel);
		row2Panel.add(labelWrapPanel);

		JPanel row3Panel = new JPanel();
		row3Panel.setLayout(new BoxLayout(row3Panel, BoxLayout.X_AXIS));
		row3Panel.add(connectableEdgePanel);
		row3Panel.add(autoMergeEdgesPanel);
		row3Panel.add(Box.createHorizontalStrut(90));

		miscPanel.add(row1Panel);
		miscPanel.add(row2Panel);
		miscPanel.add(row3Panel);
		this.add(miscPanel);
	}

	public void saveObjects() {
		Constants.SETTINGS.put("pageOrientation", Integer.toString(pageOrientationPanel.getSelectedIndex()));
		Constants.SETTINGS.put("pageNumV", pageNumVPanel.getValue().toString());
		Constants.SETTINGS.put("pageNumH", pageNumHPanel.getValue().toString());
		Constants.SETTINGS.put("pageSize", Integer.toString(pageSizePanel.getSelectedIndex()));
		Constants.SETTINGS.put("pageWidth", pageWidthPanel.getText());
		Constants.SETTINGS.put("pageHeight", pageHeightPanel.getText());
		BPMNEditorUtils.setDefaultPageFormat();

		Constants.SETTINGS.put("orientation", Integer.toString(layoutDirPanel.getSelectedIndex()));
		Constants.SETTINGS.put("nodeDistance", nodeDistPanel.getValue().toString());
		Constants.SETTINGS.put("levelDistance", levelDistPanel.getValue().toString());

		Constants.SETTINGS.put("exportImageResolution", Integer.toString(exportResolutionPanel.getSelectedIndex()));
		Constants.SETTINGS.put("validation", Integer.toString(validationPanel.getSelectedIndex()));

		Constants.SETTINGS.put("gridSize", gridSizePanel.getValue().toString());
		Constants.SETTINGS.put("gridstyle", Integer.toString(gridStylePanel.getSelectedIndex()));
		Constants.SETTINGS.put("gridColor", "#" + mxUtils.getHexColorString(gridColorPanel.getBackground()).substring(2));

		auxiliaryPanel.saveObjects();
		warningPanel.saveObjects();

		conditionPanel.saveObjects();
		connectableEdgePanel.saveObjects();
		autoMergeEdgesPanel.saveObjects();
		labelWrapPanel.saveObjects();
		snapToGridPanel.saveObjects();
		showToolTipsPanel.saveObjects();
		rulerPanel.saveObjects();
		showGridPanel.saveObjects();

	}

}
