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

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Set;

import javax.sql.DataSource;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import org.json.JSONObject;
import org.osgi.framework.Version;
import org.osgi.service.jdbc.DataSourceFactory;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.Utils;
import org.yaoqiang.asaf.panel.ComboItem;
import org.yaoqiang.asaf.panel.ComboPanel;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TextPanel;

public class ConnectToRepoPanel extends Panel {

	private static final long serialVersionUID = -4695074671308325621L;

	private static final String DB_SCRIPTS_PATH = "org/yaoqiang/bpmn/editor/resources/db/";

	protected ComboPanel jdbcURLPanel;
	protected TextPanel driverClassPanel;
	protected TextPanel usernamePanel;
	protected TextPanel passwordPanel;

	public ConnectToRepoPanel(PanelContainer pc, JSONObject owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		owner = ASAF.getDBConnection(ASAF.getJdbcURL());
		Set<String> jdbcURLs = ASAF.getDBConnections().keySet();
		if (owner == null) {
			if (jdbcURLs.size() > 0) {
				owner = ASAF.getDBConnection(new ArrayList<String>(jdbcURLs).get(0));
			} else {
				owner = new JSONObject();
			}
		}
		jdbcURLPanel = new ComboPanel(pc, owner, "jdbcURL", jdbcURLs, 100, false, false, true);
		String jdbcURL = owner.optString("jdbcURL");
		jdbcURLPanel.setSelectedItem(new ComboItem(jdbcURL));
		jdbcURLPanel.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Object sel = jdbcURLPanel.getSelectedItem();
				if (sel != null) {
					String jdbcURL = sel.toString();
					JSONObject conn = ASAF.getDBConnection(jdbcURL);
					driverClassPanel.setText(conn.optString("driverClass"));
					usernamePanel.setText(conn.optString("userName"));
					passwordPanel.setText(conn.optString("password"));
				}
				validateInput();
			}
		});
		JButton editConnectionBtn = new JButton(ResourceMap.getString("Edit.Button.text"));
		editConnectionBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				ASAF.getAction("dbConnections").actionPerformed(new ActionEvent(jdbcURLPanel, e.getID(), e.getActionCommand()));
			}
		});
		JPanel urlPanel = new JPanel();
		urlPanel.setLayout(new BoxLayout(urlPanel, BoxLayout.X_AXIS));
		urlPanel.add(jdbcURLPanel);
		urlPanel.add(editConnectionBtn);
		urlPanel.add(Box.createHorizontalStrut(5));

		driverClassPanel = new TextPanel(pc, owner, "driverClass", owner.optString("driverClass"), 100, false);
		usernamePanel = new TextPanel(pc, owner, "userName", owner.optString("userName"), 100, false);
		passwordPanel = new TextPanel(pc, owner, "password", true, owner.optString("password"), 100, 150, 27, false);

		JPanel northPanel = new JPanel();
		northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));
		add(northPanel, BorderLayout.NORTH);

		northPanel.add(urlPanel);
		northPanel.add(driverClassPanel);
		northPanel.add(usernamePanel);
		northPanel.add(passwordPanel);

		validateInput();
	}

	public void validateInput() {
		if (jdbcURLPanel.getSelectedItem() == null) {
			getPanelContainer().setErrorMessage(ResourceMap.getString("noDBConnectionFound.text"));
			getPanelContainer().getParentDialog().setHasValidationError(true);
			return;
		}
		String driverClass = driverClassPanel.getText();
		DataSourceFactory factory = ASAF.getDataSourceManager().getDataSourceFactory(driverClass);
		if (factory == null) {
			getPanelContainer().setErrorMessage(ResourceMap.getString("driverClassNotFound.text", driverClass));
			getPanelContainer().getParentDialog().setHasValidationError(true);
			return;
		}
		getPanelContainer().clearMessage();
		getPanelContainer().getParentDialog().setHasValidationError(false);
	}

	public void saveObjects() {
		String driverClass = driverClassPanel.getText();
		DataSourceFactory factory = ASAF.getDataSourceManager().getDataSourceFactory(driverClass);
		if (factory != null) {
			try {
				String jdbcURL = jdbcURLPanel.getSelectedItem().toString();
				Properties properties = new Properties();
				properties.put(DataSourceFactory.JDBC_URL, jdbcURL);
				properties.put(DataSourceFactory.JDBC_USER, usernamePanel.getText());
				properties.put(DataSourceFactory.JDBC_PASSWORD, passwordPanel.getText());
				DataSource dataSource = factory.createDataSource(properties);
				Connection conn = dataSource.getConnection();
				if (conn != null) {
					String dbType = ASAF.getDataSourceManager().getDataSourceType(driverClass);
					if (dbType.equals("apache")) {
						dbType = "derby";
					}
					ResultSet rs;
					try {
						rs = conn.createStatement().executeQuery("SELECT VALUE FROM YAO_PROPERTY WHERE NAME = 'schema.version'");
						while (rs.next()) {
							String version = rs.getString(1);
							Version ver = Version.parseVersion(version);
							if (ver.compareTo(Version.parseVersion("5.1.0")) < 0) {
								String sql = DB_SCRIPTS_PATH + dbType + "/update.sql";
								Utils.executeSQL(conn, ConnectToRepoPanel.class.getClassLoader().getResourceAsStream(sql));
							}
						}
					} catch (SQLException e) {
						// Table not found
						if ("42S02".equals(e.getSQLState())/* H2, MySQL */ || "42P01".equals(e.getSQLState())/* PostgreSQL */
								|| "42Y07".equals(e.getSQLState())/* Derby */ || "42501".equals(e.getSQLState())/* HyperSQL */) {
							String sql = DB_SCRIPTS_PATH + dbType + "/init.sql";
							Utils.executeSQL(conn, ConnectToRepoPanel.class.getClassLoader().getResourceAsStream(sql));
						} else {
							throw e;
						}
					}
					ASAF.setJdbcURL(jdbcURL);
					ASAF.setDBConnection(conn);
					ASAF.fireViewEvent("repoChange", true);
				}
			} catch (SQLException e) {
				e.printStackTrace();
				JOptionPane.showMessageDialog(null, e.getMessage(), ResourceMap.getString("connectionFailed.Dialog.title"), JOptionPane.ERROR_MESSAGE);
			}
		}

	}

}
