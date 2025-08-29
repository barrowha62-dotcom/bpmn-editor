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

import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import org.fife.rsta.ac.LanguageSupportFactory;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.fife.ui.rtextarea.RTextScrollPane;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.ls.XMLLanguageSupport;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;

/**
 * XMLMultiLineTextPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class XMLMultiLineTextPanel extends XMLPanel {

	private static final long serialVersionUID = -7260488739536922550L;

	protected RSyntaxTextArea jta;

	private Object data;

	public XMLMultiLineTextPanel(PanelContainer pc, XMLElement owner, String title, int width, int height) {
		this(pc, owner, title, SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT, width, height);
	}

	public XMLMultiLineTextPanel(PanelContainer pc, XMLElement owner, String title, String style, int width, int height) {
		super(pc, owner);

		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		if (title != null && title.length() != 0) {
			setBorder(BorderFactory.createTitledBorder(ResourceMap.getString(title + ".title")));
		} else {
			setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
		}

		Dimension dim = new Dimension(width, height);
		jta = new RSyntaxTextArea();
		jta.setEditable(true);
		jta.setSyntaxEditingStyle(style);
		jta.setCodeFoldingEnabled(true);
		jta.setAntiAliasingEnabled(true);
		LanguageSupportFactory.get().register(jta);
		if (owner != null) {
			jta.putClientProperty(XMLLanguageSupport.LANGUAGE_SUPPORT_XML, owner);
			jta.setText(owner.toValue());
		}
		jta.getDocument().addDocumentListener(new DocumentListener() {
			public void changedUpdate(DocumentEvent e) {
				getPanelContainer().panelChanged();
			}

			public void removeUpdate(DocumentEvent e) {
				changedUpdate(e);
			}

			public void insertUpdate(DocumentEvent e) {
				changedUpdate(e);
			}
		});

		RTextScrollPane sp = new RTextScrollPane(jta);
		sp.setFoldIndicatorEnabled(true);
		sp.setPreferredSize(dim);
		add(sp);
	}

	public void saveObjects() {
		getOwner().setValue(getText());
		if (owner instanceof XMLExtensionElement && getOwner().toValue().length() == 0) {
			((XMLExtensionElement) getOwner().getParent()).removeChildElement((XMLExtensionElement) owner);
		}
	}

	public String getText() {
		return jta.getText().trim();
	}

	public RSyntaxTextArea getTextArea() {
		return jta;
	}

	public void setText(String text) {
		jta.setText(text);
	}

	public void appendText(String txt) {
		int cp = jta.getCaretPosition();
		String ct = jta.getText();
		String text = ct.substring(0, cp) + txt + ct.substring(cp);
		jta.setText(text);
		jta.setCaretPosition(cp + txt.length());
		jta.requestFocus();
	}

	public void setEnabled(boolean b) {
		super.setEnabled(b);
		jta.setEditable(b);
		jta.setEnabled(b);
	}

	public void addValidation(Panel panel) {
		jta.getDocument().addDocumentListener(panel.documentListener);
	}

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
	}

}
