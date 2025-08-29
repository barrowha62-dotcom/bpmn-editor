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
package org.yaoqiang.graph.swing;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JToolBar;

import org.yaoqiang.asaf.StaticActionMap;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.graph.view.Graph;

import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxUtils;

public class StyleToolBar extends JToolBar {

	private static final long serialVersionUID = -8985871272697919569L;

	private JButton bold;
	private JButton italic;
	private JButton left;
	private JButton center;
	private JButton right;

	private boolean ignoreComboChange = false;
	private JComboBox zoomCombo;
	private JComboBox fontCombo;
	private JComboBox sizeCombo;

	public StyleToolBar(DiagramFileTab fileTab) {
		setFloatable(false);
		initToolBar(fileTab);
		fileTab.setStyleToolBar(this);
	}

	private void initToolBar(final DiagramFileTab fileTab) {
		final Graph graph = fileTab.getGraphComponent().getGraph();

		zoomCombo = new JComboBox(new Object[] { "400%", "200%", "150%", "100%", "75%", "50%" });
		zoomCombo.setEditable(true);
		zoomCombo.setMinimumSize(new Dimension(72, 0));
		zoomCombo.setPreferredSize(new Dimension(72, 26));
		zoomCombo.setMaximumSize(new Dimension(72, 100));
		zoomCombo.setMaximumRowCount(9);

		zoomCombo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				mxGraphComponent graphComponent = fileTab.getGraphComponent();
				if (!ignoreComboChange) {
					String zoom = zoomCombo.getSelectedItem().toString();
					try {
						zoom = zoom.replace("%", "");
						double scale = Double.parseDouble(zoom) / 100;
						graphComponent.zoomTo(scale, graphComponent.isCenterZoom());
					} catch (Exception ex) {
					}
				}
				// TODO: ASAF
				// App.getInstance(BPMNEditor.class).getStatusBar().setScale(Math.round(100 *
				// graphComponent.getGraph().getView().getScale()));
			}
		});

		add(zoomCombo);

		addSeparator(new Dimension(6, 24));

		bold = addNoFacusAction(StaticActionMap.getAction("fontStyleBold"));
		italic = addNoFacusAction(StaticActionMap.getAction("fontStyleItalic"));

		addSeparator(new Dimension(6, 24));

		left = addNoFacusAction(StaticActionMap.getAction("taskLabelLeft"));
		center = addNoFacusAction(StaticActionMap.getAction("taskLabelCenter"));
		right = addNoFacusAction(StaticActionMap.getAction("taskLabelRight"));

		addSeparator(new Dimension(6, 24));

		addNoFacusAction(StaticActionMap.getAction("fontColor"));
		addNoFacusAction(StaticActionMap.getAction("stroke"));
		addNoFacusAction(StaticActionMap.getAction("fillColor"));

		addSeparator(new Dimension(6, 24));

		GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
		List<String> fonts = new ArrayList<String>();
		fonts.addAll(Arrays.asList(new String[] { "Arial", "Helvetica", "Verdana", "Times New Roman", "Courier New", "-" }));
		fonts.addAll(Arrays.asList(env.getAvailableFontFamilyNames()));

		fontCombo = new JComboBox(fonts.toArray());
		fontCombo.setEditable(true);
		fontCombo.setMinimumSize(new Dimension(150, 0));
		fontCombo.setPreferredSize(new Dimension(150, 26));
		fontCombo.setMaximumSize(new Dimension(150, 100));
		add(fontCombo);

		fontCombo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (!ignoreComboChange) {
					String font = fontCombo.getSelectedItem().toString();
					if (font != null && !font.equals("-")) {
						graph.setCellStyles(mxConstants.STYLE_FONTFAMILY, font);
						GraphUtils.setElementStyles(graph, mxConstants.STYLE_FONTFAMILY);
					}
				}
			}
		});

		sizeCombo = new JComboBox(new Object[] { "6pt", "8pt", "9pt", "10pt", "11pt", "12pt", "14pt", "18pt", "24pt", "30pt", "36pt", "48pt", "60pt" });
		sizeCombo.setEditable(true);
		sizeCombo.setMinimumSize(new Dimension(65, 0));
		sizeCombo.setPreferredSize(new Dimension(65, 26));
		sizeCombo.setMaximumSize(new Dimension(65, 100));
		add(sizeCombo);

		sizeCombo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (!ignoreComboChange) {
					graph.setCellStyles(mxConstants.STYLE_FONTSIZE, sizeCombo.getSelectedItem().toString().replace("pt", ""));
					GraphUtils.setElementStyles(graph, mxConstants.STYLE_FONTSIZE);
				}
			}
		});
	}

	private JButton addNoFacusAction(AbstractAction action) {
		JButton btn = add(action);
		btn.setFocusable(false);
		return btn;
	}

	public void setIgnoreComboChange(boolean ignoreComboChange) {
		this.ignoreComboChange = ignoreComboChange;
	}

	public JComboBox getZoomCombo() {
		return zoomCombo;
	}

	public JComboBox getFontCombo() {
		return fontCombo;
	}

	public JComboBox getSizeCombo() {
		return sizeCombo;
	}

	public void refreshButtonState(DiagramFileTab fileTab) {
		Graph graph = fileTab.getGraphComponent().getGraph();
		if (graph.getSelectionCount() == 1) {
			Map<String, Object> style = graph.getCellStyle(graph.getSelectionCell());
			if ((mxUtils.getInt(style, mxConstants.STYLE_FONTSTYLE) & mxConstants.FONT_BOLD) == mxConstants.FONT_BOLD) {
				bold.setSelected(true);
				bold.putClientProperty("Nimbus.State", "MouseOver");
			} else {
				bold.setSelected(false);
				bold.putClientProperty("Nimbus.State", null);
			}
			if ((mxUtils.getInt(style, mxConstants.STYLE_FONTSTYLE) & mxConstants.FONT_ITALIC) == mxConstants.FONT_ITALIC) {
				italic.setSelected(true);
				italic.putClientProperty("Nimbus.State", "MouseOver");
			} else {
				italic.setSelected(false);
				italic.putClientProperty("Nimbus.State", null);
			}

			String align = mxUtils.getString(style, mxConstants.STYLE_ALIGN);
			if (mxConstants.ALIGN_LEFT.equals(align)) {
				left.setSelected(true);
				left.putClientProperty("Nimbus.State", "MouseOver");
			} else {
				left.setSelected(false);
				left.putClientProperty("Nimbus.State", null);
			}
			if (mxConstants.ALIGN_CENTER.equals(align)) {
				center.setSelected(true);
				center.putClientProperty("Nimbus.State", "MouseOver");
			} else {
				center.setSelected(false);
				center.putClientProperty("Nimbus.State", null);
			}
			if (mxConstants.ALIGN_RIGHT.equals(align)) {
				right.setSelected(true);
				right.putClientProperty("Nimbus.State", "MouseOver");
			} else {
				right.setSelected(false);
				right.putClientProperty("Nimbus.State", null);
			}

			String font = mxUtils.getString(style, mxConstants.STYLE_FONTFAMILY);
			String fontSize = mxUtils.getString(style, mxConstants.STYLE_FONTSIZE);
			setIgnoreComboChange(true);
			try {
				if (font != null) {
					fontCombo.setSelectedItem(font);
				}
				sizeCombo.setSelectedItem(fontSize + "pt");
			} finally {
				setIgnoreComboChange(false);
			}
		} else {
			bold.setSelected(false);
			bold.putClientProperty("Nimbus.State", null);
			italic.setSelected(false);
			italic.putClientProperty("Nimbus.State", null);
			left.setSelected(false);
			left.putClientProperty("Nimbus.State", null);
			center.setSelected(false);
			center.putClientProperty("Nimbus.State", null);
			right.setSelected(false);
			right.putClientProperty("Nimbus.State", null);
		}
	}

}
