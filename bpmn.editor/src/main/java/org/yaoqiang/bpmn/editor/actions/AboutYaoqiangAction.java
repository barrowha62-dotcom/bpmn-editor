/**
 * Yaoqiang BPMN Editor
 * Copyright (C) 2009-2023 Shi Yaoqiang(blenta@126.com), All rights reserved.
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
package org.yaoqiang.bpmn.editor.actions;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;

import org.osgi.service.component.annotations.Component;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.AppAction;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.task.Task;
import org.yaoqiang.bpmn.editor.utils.Constants;

@Component(property = { "action.name:String=aboutYaoqiang", "action.menu.priority:Integer=900", "action.menu.path:String=help" }, service = AppAction.class)
public class AboutYaoqiangAction extends AppAction {

	private static final long serialVersionUID = -1152224446225457412L;

	public AboutYaoqiangAction() {
		Map<String, Object> props = new HashMap<String, Object>();
		props.put("action.name", "aboutYaoqiang");
		props.put("action.menu.priority", 900);
		props.put("action.menu.path", "help");
		activate(null, props);
	}

	@Override
	public boolean isEnabled() {
		return true;
	}

	@Override
	public Task<?, ?> processAction(ActionEvent e) {
		JDialog about = new AboutDialog();
		about.setVisible(true);
		return null;
	}

	class AboutDialog extends JDialog {

		private static final long serialVersionUID = 486040778898381718L;

		public AboutDialog() {
			super((Frame) null, true);
			setIconImage(ASAF.getLogo());
			setTitle(ResourceMap.getString("aboutYaoqiangDialog.title"));
			setLayout(new BorderLayout());

			// Creates the gradient panel
			JPanel panel = new JPanel(new BorderLayout()) {

				private static final long serialVersionUID = -5062895855016210947L;

				public void paintComponent(Graphics g) {
					super.paintComponent(g);

					// Paint gradient background
					Graphics2D g2d = (Graphics2D) g;
					g2d.setPaint(new GradientPaint(0, 0, Color.WHITE, getWidth(), 0, getBackground()));
					g2d.fillRect(0, 0, getWidth(), getHeight());
				}

			};

			panel.setBorder(
					BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY), BorderFactory.createEmptyBorder(8, 8, 12, 8)));

			// Adds title
			JLabel titleLabel = new JLabel(ResourceMap.getString("yaoqiang.title"));
			titleLabel.setFont(new Font(titleLabel.getFont().getName(), Font.BOLD, 13));
			titleLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
			titleLabel.setOpaque(false);
			panel.add(titleLabel);

			getContentPane().add(panel, BorderLayout.NORTH);

			JPanel content = new JPanel();
			content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
			content.add(createAboutPanel());

			getContentPane().add(content, BorderLayout.CENTER);
			setResizable(false);
			pack();
			setLocationRelativeTo(null);
		}

		private JPanel createAboutPanel() {
			JPanel p = new JPanel();
			p.setLayout(new BorderLayout());

			JLabel logo = new JLabel(ResourceMap.getImageIcon("splash.image", false));
			p.add(logo, BorderLayout.NORTH);

			JEditorPane text = new JEditorPane();
			text.setAlignmentX(CENTER_ALIGNMENT);
			text.setAlignmentY(TOP_ALIGNMENT);
			text.setContentType("text/html");
			text.setOpaque(false);
			String version = ResourceMap.getString("version.Label.text");
			String ver = ASAF.getVersion() == null ? Constants.VERSION : ASAF.getVersion();
			String website = ResourceMap.getString("visitwebsite.text");
			String t = "<html><p align=center><b>" + version + ": " + ver + "</b><br>" + "<br>" + website + "<br></html>";
			text.setText(t);
			text.setEditable(false);

			p.add(text, BorderLayout.CENTER);

			return p;
		}

		protected JRootPane createRootPane() {
			KeyStroke stroke = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
			JRootPane rootPane = new JRootPane();
			rootPane.registerKeyboardAction(new ActionListener() {
				public void actionPerformed(ActionEvent actionEvent) {
					setVisible(false);
				}
			}, stroke, JComponent.WHEN_IN_FOCUSED_WINDOW);
			return rootPane;
		}
	}
}
