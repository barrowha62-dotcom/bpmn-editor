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

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DragGestureEvent;
import java.awt.dnd.DragGestureListener;
import java.awt.dnd.DragSource;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FilenameFilter;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.UIManager;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.Utils;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.graph.view.ArtifactMap;
import org.yaoqiang.model.bpmn.elements.artifacts.Artifact;
import org.yaoqiang.model.bpmn.elements.artifacts.Group;
import org.yaoqiang.model.bpmn.elements.artifacts.TextAnnotation;

import com.l2fprod.common.swing.JTaskPane;
import com.l2fprod.common.swing.JTaskPaneGroup;
import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGeometry;
import com.mxgraph.swing.util.mxGraphTransferable;
import com.mxgraph.swing.util.mxSwingConstants;
import com.mxgraph.util.mxEvent;
import com.mxgraph.util.mxEventObject;
import com.mxgraph.util.mxEventSource;
import com.mxgraph.util.mxRectangle;

/**
 * PalettePane
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class PalettePane extends JSplitPane {

	private static final long serialVersionUID = 1018918755098740461L;

	public static final String CATEGORY_ARTIFACT = "artifact";

	protected JLabel selectedEntry = null;

	protected mxEventSource eventSource = new mxEventSource(this);

	private boolean noCustomCategory = true;

	protected Map<String, JTaskPaneGroup> categories = new HashMap<String, JTaskPaneGroup>();

	protected JTaskPane taskPane = new JTaskPane();

	private JEditorPane descriptionPane = new JEditorPane("text/html", "<html>");

	public File[] importingImages;

	protected PalettePane(String name, boolean hasDescriptionPane) {
		setBorder(null);
		setOrientation(JSplitPane.VERTICAL_SPLIT);
		setName(name);
		setResizeWeight(1);
		setContinuousLayout(true);
		setTopComponent(new JScrollPane(taskPane));
		if (hasDescriptionPane) {
			setBottomComponent(initDescriptionPane());
			resetToPreferredSizes();
		} else {
			setDividerSize(0);
			setBottomComponent(null);
		}
	}

	public void initArtifactsPalette() {
		addArtifactElement("textAnnotation", "annotation", new TextAnnotation(ResourceMap.getString("textAnnotation")));
		addArtifactElement("group", "group", new Group());
	}

	private void addArtifactElement(String name, String style, Artifact artifact) {
		int width = 85;
		int height = 55;
		if ("group".equals(name)) {
			width = 400;
			height = 250;
		}
		mxCell cell = new mxCell(artifact, new mxGeometry(0, 0, width, height), style);
		cell.setVertex(true);
		addElement(CATEGORY_ARTIFACT, name, cell);
	}

	protected void addElement(String category, String name, mxCell cell) {
		addElement(category, name, null, cell);
	}

	protected void addElement(String category, String name, ImageIcon icon, mxCell cell) {
		JTaskPaneGroup group = categories.get(category);
		if (group == null) {
			group = new JTaskPaneGroup();
			group.setScrollOnExpand(true);
			group.setName(category);
			group.setTitle(ResourceMap.getString(category + ".title"));
			taskPane.add(group);
			categories.put(category, group);
		}
		group.add(createElement(name, icon, cell));
	}

	protected Component createElement(String name, Icon icon, final mxCell cell) {
		mxRectangle bounds = (mxGeometry) cell.getGeometry().clone();
		final mxGraphTransferable t = new mxGraphTransferable(new Object[] { cell }, bounds);

		if (icon == null) {
			icon = ResourceMap.getImageIcon(name + ".Element.icon", false);
		}

		final JLabel entry = new JLabel(icon);
		entry.setName(name);
		if (PalettePane.this.getName().equals("fragments")) {
			entry.setPreferredSize(new Dimension(220, icon.getIconHeight() + 30));
		} else {
			entry.setPreferredSize(new Dimension(55, 50));
		}
		entry.setBackground(UIManager.getColor("Panel.background").brighter());
		entry.setVerticalTextPosition(JLabel.BOTTOM);
		entry.setHorizontalTextPosition(JLabel.CENTER);
		entry.setIconTextGap(0);
		entry.setText(ResourceMap.getString(PalettePane.this.getName().equals("elements") ? name + ".Element.text" : name));
		entry.setToolTipText(entry.getText());
		entry.addMouseListener(new MouseAdapter() {

			public void mouseReleased(MouseEvent e) {
				mousePressed(e);
			}

			public void mousePressed(MouseEvent e) {
				setSelectionEntry(entry, t);
				if ((PalettePane.this.getName().equals("artifacts") || PalettePane.this.getName().equals("fragments")) && e.isPopupTrigger()) {
					final JLabel label = (JLabel) e.getSource();
					final JTaskPaneGroup category = PalettePane.this.getCategory(label);
					if (ResourceMap.getString("patterns.title").equals(category.getTitle())
							|| ResourceMap.getString("customArtifact.title").equals(category.getTitle())
							|| ResourceMap.getString("artifact.title").equals(category.getTitle())) {
						return;
					}
					JPopupMenu popup = new JPopupMenu();
					JMenuItem item = new JMenuItem(ResourceMap.getString("delete.Action.shortDescription"));
					item.setIcon(ResourceMap.getImageIcon("delete.Action.icon"));
					item.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							category.remove(label);
							if (PalettePane.this.getName().equals("artifacts")) {
								ArtifactMap.removeArtifact(label.getName());
								String categoryPath = Constants.YAOQIANG_ARTIFACTS_DIR + File.separator + category.getTitle();
								File categoryDir = new File(categoryPath);
								for (File f : categoryDir.listFiles(new ImageFilenameFilter())) {
									if (label.getName().equals(f.getName().substring(0, f.getName().lastIndexOf(".")))) {
										f.delete();
									}
								}
								if (categoryDir.list().length == 0) {
									PalettePane.this.removeCategory(category.getName());
									categoryDir.delete();
									setNoCustomCategory(taskPane.getComponentCount() == 2);
									ASAF.refreshState("artifact");
								}
							} else if (PalettePane.this.getName().equals("fragments")) {
								String imagepath = cell.getStyle().substring(cell.getStyle().lastIndexOf("image=File:///") + 14);
								String bpmnfilepath = imagepath.substring(0, imagepath.lastIndexOf(".")) + ".bpmn";
								new File(imagepath).delete();
								new File(bpmnfilepath).delete();
								if (category.getContentPane().getComponentCount() == 0) {
									PalettePane.this.removeCategory(category.getName());
								}
							}
							PalettePane.this.revalidate();
						}
					});
					popup.add(item);

					popup.show(label, e.getX(), e.getY());
				}
			}

		});

		DragGestureListener dragGestureListener = new DragGestureListener() {
			public void dragGestureRecognized(DragGestureEvent e) {
				e.startDrag(null, mxSwingConstants.EMPTY_IMAGE, new Point(), t, null);
			}

		};
		DragSource dragSource = new DragSource();
		dragSource.createDefaultDragGestureRecognizer(entry, DnDConstants.ACTION_COPY, dragGestureListener);

		return entry;
	}

	private JScrollPane initDescriptionPane() {
		descriptionPane.setBorder(BorderFactory.createEmptyBorder());
		descriptionPane.setEditable(false);
		descriptionPane.setBackground(UIManager.getColor("Panel.background"));
		Utils.htmlize(descriptionPane);
		JScrollPane descriptionScrollPane = new JScrollPane(descriptionPane);
		descriptionScrollPane.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
		descriptionScrollPane.setMinimumSize(new Dimension(100, 50));
		descriptionScrollPane.setPreferredSize(new Dimension(100, 50));
		return descriptionScrollPane;
	}

	public void clearSelection() {
		setSelectionEntry(null, null);
	}

	public void setSelectionEntry(JLabel entry, mxGraphTransferable t) {
		JLabel previous = selectedEntry;
		selectedEntry = entry;
		if (previous != null) {
			previous.setBorder(null);
		}
		if (selectedEntry != null) {
			selectedEntry.setBorder(BorderFactory.createLineBorder(Color.WHITE));
		}

		descriptionPane.setText(ResourceMap.getString(selectedEntry.getName() + ".Element.desc"));
		eventSource.fireEvent(new mxEventObject(mxEvent.SELECT, "entry", selectedEntry, "transferable", t, "previous", previous));
		if (ASAF.getSelectedFileTab() instanceof BPMNFileTab) {
			((BPMNFileTab) ASAF.getSelectedFileTab()).getGraph().clearSelection();
		}
	}

	public JTaskPane getTaskPane() {
		return taskPane;
	}

	public Map<String, JTaskPaneGroup> getCategories() {
		return categories;
	}

	public JTaskPaneGroup getCategory(JLabel entry) {
		Component parent = entry.getParent();
		while (!(parent instanceof JTaskPaneGroup)) {
			parent = parent.getParent();
		}
		return (JTaskPaneGroup) parent;
	}

	public boolean isNoCustomCategory() {
		return noCustomCategory;
	}

	public void setNoCustomCategory(boolean noCustomCategory) {
		this.noCustomCategory = noCustomCategory;
	}

	public JTaskPaneGroup createCategory(String category) {
		JTaskPaneGroup group = categories.get(category);
		if (group == null) {
			group = new JTaskPaneGroup();
			group.setScrollOnExpand(true);
			group.setName(category);
			group.setTitle(category);
			taskPane.add(group);
			categories.put(category, group);
			taskPane.revalidate();
			taskPane.repaint();
		}
		return group;
	}

	public JTaskPaneGroup removeCategory(String category) {
		JTaskPaneGroup group = categories.remove(category);
		taskPane.remove(group);
		taskPane.revalidate();
		taskPane.repaint();
		return group;
	}

	public static class ImageFilenameFilter implements FilenameFilter {
		public boolean accept(File dir, String name) {
			return name.toLowerCase().endsWith(".png") || name.toLowerCase().endsWith(".jpeg") || name.toLowerCase().endsWith(".jpg")
					|| name.toLowerCase().endsWith(".gif");
		}
	}

}
