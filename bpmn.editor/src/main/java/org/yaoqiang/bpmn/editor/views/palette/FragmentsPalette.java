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
package org.yaoqiang.bpmn.editor.views.palette;

import java.awt.Image;
import java.io.File;
import java.io.FilenameFilter;
import java.net.URL;

import javax.swing.ImageIcon;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.graph.util.Constants;

import com.l2fprod.common.swing.JTaskPaneGroup;
import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;

public class FragmentsPalette extends PalettePane {

	private static final long serialVersionUID = -7601496762864742530L;

	public static final String CATEGORY_PATTERNS = "patterns";
	public static final String CATEGORY_FRAGMENTS = "fragments";

	public FragmentsPalette() {
		super("fragments", false);
		initFragmentsPalette();
	}

	private void initFragmentsPalette() {
		int[] nums = { 1, 2, 3, 4, 5, 6, 7 };
		for (int n : nums) {
			addPatternTemplate(n);
		}

		File fragmentsDir = new File(Constants.YAOQIANG_FRAGMENTS_DIR);

		for (File imgFile : fragmentsDir.listFiles(new FilenameFilter() {
			public boolean accept(File dir, String name) {
				return name.toLowerCase().endsWith(".png");
			}
		})) {
			addFragmentTemplate(imgFile);
		}
	}

	private void addPatternTemplate(int num) {
		String name = "wcp" + num;
		String imagePath = "/org/yaoqiang/model/bpmn/resources/patterns/" + name + ".png";
		URL url = PalettePane.class.getResource(imagePath);
		if (url == null) {
			return;
		}
		ImageIcon icon = new ImageIcon(url);
		String style = "pattern=" + name + ";image;image=" + imagePath;
		mxCell cell = new mxCell(ResourceMap.getString(name), new mxGeometry(0, 0, icon.getIconWidth(), icon.getIconHeight()), style);
		cell.setVertex(true);
		addFragmentElement(CATEGORY_PATTERNS, name, icon, cell);
	}

	public void addFragmentTemplate(File imgFile) {
		String name = imgFile.getName().substring(0, imgFile.getName().lastIndexOf("."));
		ImageIcon icon = new ImageIcon(imgFile.getAbsolutePath());
		String style = "fragment=" + name + ";image;image=File:///" + imgFile.getAbsolutePath();
		mxCell cell = new mxCell(name, new mxGeometry(0, 0, icon.getIconWidth(), icon.getIconHeight()), style);
		cell.setVertex(true);
		addFragmentElement(CATEGORY_FRAGMENTS, name, icon, cell);
	}

	private void addFragmentElement(String category, String name, ImageIcon icon, mxCell cell) {
		JTaskPaneGroup group = categories.get(category);
		if (group == null) {
			group = new JTaskPaneGroup();
			group.setScrollOnExpand(true);
			group.setName(category);
			group.setTitle(ResourceMap.getString((CATEGORY_PATTERNS.equals(category) || CATEGORY_FRAGMENTS.equals(category)) ? category + ".title" : category));
			taskPane.add(group);
			categories.put(category, group);
		}
		if (icon.getIconWidth() > 220) {
			if (icon.getIconHeight() < icon.getIconWidth()) {
				icon = new ImageIcon(icon.getImage().getScaledInstance(220, 220 * icon.getIconHeight() / icon.getIconWidth(), Image.SCALE_SMOOTH));
			} else {
				icon = new ImageIcon(icon.getImage().getScaledInstance(220 * icon.getIconWidth() / icon.getIconHeight(), 220, Image.SCALE_SMOOTH));
			}
		}
		group.add(createElement(name, icon, cell));
	}

}
