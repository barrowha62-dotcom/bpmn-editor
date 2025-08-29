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

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.StaticActionMap;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.view.ArtifactMap;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.bpmn.elements.artifacts.TextAnnotation;

import com.l2fprod.common.swing.JLinkButton;
import com.l2fprod.common.swing.JTaskPaneGroup;
import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.util.mxBase64;

public class ArtifactsPalette extends PalettePane {

	private static final long serialVersionUID = -3703144834640236419L;

	public static final String CATEGORY_CUSTOM_ARTIFACT = "customArtifact";
	public static final String CATEGORY_IMPORTED_ARTIFACT = "Imported Artifact";

	private boolean inited = false;

	public ArtifactsPalette() {
		super("artifacts", false);
		initArtifactsPalette();
		initCustomArtifacts();
	}

	public boolean isInited() {
		return inited;
	}

	public void initButtonPanel() {
		JTaskPaneGroup group = categories.get(CATEGORY_ARTIFACT);
		JPanel buttonPanel = new JPanel();
		buttonPanel.setOpaque(false);
		buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
		JLinkButton button = new JLinkButton(StaticActionMap.getAction("addArtifacts"));
		button.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
		buttonPanel.add(button);
		button = new JLinkButton(ASAF.getAction("removeArtifacts"));
		button.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
		buttonPanel.add(button);
		button = new JLinkButton(ASAF.getAction("renameCategory"));
		button.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
		buttonPanel.add(button);
		group.add(buttonPanel);
		inited = true;
	}

	private void initCustomArtifacts() {
		String[] artifacts = { "bell", "box", "cube", "earth", "gear", "house", "package", "printer", "server", "user", "workplace", "wrench" };
		for (String artifact : artifacts) {
			ImageIcon icon = ResourceMap.getImageIcon(artifact + ".Artifact.icon", false);
			createArtifact(CATEGORY_CUSTOM_ARTIFACT, artifact, icon);
		}

		File adir = new File(Constants.YAOQIANG_ARTIFACTS_DIR);
		if (!adir.exists()) {
			try {
				adir.mkdir();
			} catch (Exception exc) {
			}
		}
		for (File dir : adir.listFiles(new java.io.FileFilter() {
			public boolean accept(File pathname) {
				return pathname.isDirectory();
			}
		})) {
			createCategory(dir.getName());
			setNoCustomCategory(taskPane.getComponentCount() == 2);
			createArtifacts(dir);
		}
	}

	private void createArtifacts(File categoryDir) {
		for (File f : categoryDir.listFiles(new ImageFilenameFilter())) {
			ImageIcon icon = new ImageIcon(f.getAbsolutePath());
			createArtifact(categoryDir.getName(), f.getName().substring(0, f.getName().lastIndexOf(".")), icon);
		}
	}

	public void createArtifact(String category, String name, ImageIcon icon) {
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		try {
			Image image = icon.getImage();
			BufferedImage buffImg = new BufferedImage(image.getWidth(null), image.getHeight(null), BufferedImage.TYPE_INT_ARGB);
			Graphics2D g2 = buffImg.createGraphics();
			g2.drawImage(image, null, null);
			g2.dispose();
			ImageIO.write(buffImg, "png", bos);
		} catch (IOException e) {
			e.printStackTrace();
		}
		ArtifactMap.addArtifact(name, "data:image/png," + mxBase64.encodeToString(bos.toByteArray(), false));
		addArtifactToPalette(category, name, icon);
	}

	public void addArtifactToPalette(String category, String name, ImageIcon icon) {
		TextAnnotation artifact = new TextAnnotation(ResourceMap.getString(name));
		artifact.setTextFormat("image/png");
		artifact.add(new XMLAttribute(artifact, "yaoqiang:name", name));

		mxCell cell = new mxCell(artifact, new mxGeometry(0, 0, icon.getIconWidth(), icon.getIconHeight()), "image;image=" + name);
		cell.setVertex(true);

		if (icon.getIconWidth() > 32) {
			if (icon.getIconHeight() < icon.getIconWidth()) {
				icon = new ImageIcon(icon.getImage().getScaledInstance(32, 32 * icon.getIconHeight() / icon.getIconWidth(), Image.SCALE_SMOOTH));
			} else {
				icon = new ImageIcon(icon.getImage().getScaledInstance(32 * icon.getIconWidth() / icon.getIconHeight(), 32, Image.SCALE_SMOOTH));
			}
		}

		addElement(category, name, icon, cell);
	}

}
