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
package org.yaoqiang.bpmn.editor.panels;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import org.w3c.dom.Document;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.SystemInfo;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.utils.BPMNEditorUtils;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.Documentation;
import org.yaoqiang.model.util.XMLModelUtils;

/**
 * XMLLocationPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class XMLLocationPanel extends XMLPanel {

	private static final long serialVersionUID = 7077288009052721876L;

	protected JTextField jtf;

	protected JButton jb;

	protected Document document;

	protected File file = null;

	public XMLLocationPanel(final PanelContainer pc, final XMLElement owner, final String type) {
		super(pc, owner);
		this.setLayout(new BorderLayout());
		this.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

		Dimension textDim = new Dimension(250, 26);

		JLabel jl = new JLabel(ResourceMap.getString((type == null ? getOwner().toName() : type) + ".Label.text") + ": ");

		jtf = new JTextField();
		jtf.setText(owner.toValue());
		file = new File(XMLModelUtils.getAbsoluteFilePath(ASAF.getSelectedFileTab().getFile().getParent(), owner.toValue()));
		if (file.exists() && file.isDirectory()) {
			file = null;
		}
		jtf.setMinimumSize(new Dimension(textDim));
		jtf.setMaximumSize(new Dimension(textDim));
		jtf.setPreferredSize(new Dimension(textDim));

		jtf.addKeyListener(new KeyAdapter() {
			public void keyPressed(KeyEvent e) {
				getPanelContainer().panelChanged();
			}
		});

		jtf.addFocusListener(new FocusAdapter() {
			public void focusLost(FocusEvent evt) {
				JTextField c = (JTextField) evt.getSource();
				String location = c.getText();
				if (type.equals("location") && !location.isEmpty()) {
					parseLocation(location);
				}
			}
		});

		jb = new JButton(ResourceMap.getString("select.Button.text"));

		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new BorderLayout());
		if ("file".equals(type)) {
			mainPanel.add(Box.createVerticalStrut(20), BorderLayout.NORTH);
		}
		mainPanel.add(jl, BorderLayout.WEST);
		mainPanel.add(jtf, BorderLayout.CENTER);
		mainPanel.add(jb, BorderLayout.EAST);
		this.add(mainPanel, BorderLayout.NORTH);

		jb.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				String filepath = null;
				if (SystemInfo.isMacOS()) {
					FileDialog fd = new FileDialog((Frame) null, ResourceMap.getString("open.Dialog.title"));
					fd.setDirectory(ASAF.getLastOpenDir());
					fd.setVisible(true);
					String dir = fd.getDirectory();
					String filename = fd.getFile();
					file = (dir != null && filename != null) ? new File(dir + System.getProperty("file.separator") + filename) : null;
					if (file != null) {
						ASAF.setLastOpenDir(dir);
						filepath = file.getAbsolutePath();
					}
				} else {
					JFileChooser fc = new JFileChooser(ASAF.getLastOpenDir());
					int rc = fc.showOpenDialog(null);
					if (rc == JFileChooser.APPROVE_OPTION) {
						file = fc.getSelectedFile();
						ASAF.setLastOpenDir(file.getParent());
						filepath = file.getAbsolutePath();
					}
				}

				if ((type.equals("location") || type.equals("locationURI")) && filepath != null) {
					parseLocation(filepath);
				}
				if (filepath != null && filepath.length() > 0) {
					// TODO: SET AbsolutePath in importpanel
					jtf.setText(XMLModelUtils.getRelativeFilePath(ASAF.getSelectedFileTab().getFile(), filepath));
					getPanelContainer().panelChanged();
				}

			}
		});
	}

	private void parseLocation(String location) {
		if (location.startsWith("http") || location.startsWith("ftp")) {
			try {
				document = XMLModelUtils.parseXml(new URL(location).openStream());
			} catch (MalformedURLException e) {
				e.printStackTrace();
			} catch (IOException e) {
			}
		} else {
			File file = new File(location);
			if (!file.exists()) {
				file = new File(XMLModelUtils.getAbsoluteFilePath(ASAF.getSelectedFileTab().getFile().getParent(), location));
			}
			if (file.isFile()) {
				this.file = file;
				document = XMLModelUtils.parseXml(file.getAbsolutePath());
			}
		}
		if (document != null) {
			String importType = document.getDocumentElement().getNamespaceURI();
			if (importType != null) {
				XMLPanel parentPanel = (XMLPanel) XMLLocationPanel.this.getParent();
				XMLComboPanel importTypePanel = null;
				XMLTextPanel namespacePanel = null;
				if (parentPanel instanceof XMLImportPanel) {
					importTypePanel = ((XMLImportPanel) parentPanel).getImportTypePanel();
					namespacePanel = ((XMLImportPanel) parentPanel).getNamespacePanel();
				}

				if (!importTypePanel.getSelectedItem().equals(importType)) {
					importTypePanel.setSelectedItem(importType);
				}
				String namespace = document.getDocumentElement().getAttribute("targetNamespace");
				if (namespace.isEmpty()) {
					namespace = document.getDocumentElement().getAttribute("namespace");
				}
				if (namespace != null && !namespace.equals(namespacePanel.getText())) {
					namespacePanel.setText(namespace);
				}
			}
		}
	}

	public void saveObjects() {
		String text = getText();
		if (owner instanceof Documentation) {
			String format = BPMNEditorUtils.getMediaType(text);
			((Documentation) owner).setTextFormat(format);
			getOwner().setValue(getText());
		} else {
			getOwner().setValue(text);
		}
	}

	public JTextField getTextField() {
		return jtf;
	}

	public String getText() {
		return jtf.getText().trim();
	}

	public final File getSelectedFile() {
		return file;
	}

	public Document getDocument() {
		return document;
	}

	public void requestFocus() {
		jtf.requestFocus();
	}

	public void setEnabled(boolean b) {
		super.setEnabled(b);
		jtf.setEnabled(b);
		jb.setEnabled(b);
	}

	public void addValidation(Panel panel) {
		jtf.getDocument().addDocumentListener(panel.documentListener);
	}

}
