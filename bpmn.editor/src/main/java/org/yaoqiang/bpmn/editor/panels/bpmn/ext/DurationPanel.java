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
package org.yaoqiang.bpmn.editor.panels.bpmn.ext;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.SpinnerPanel;
import org.yaoqiang.asaf.panel.TextPanel;

public class DurationPanel extends Panel {

	private static final long serialVersionUID = -2711059821423928966L;

	protected SpinnerPanel yearPanel = new SpinnerPanel(0, 0, 99, 45);
	protected SpinnerPanel monthPanel = new SpinnerPanel(0, 0, 12, 45);
	protected SpinnerPanel dayPanel = new SpinnerPanel(0, 0, 30, 45);
	protected SpinnerPanel hourPanel = new SpinnerPanel(0, 0, 24, 45);
	protected SpinnerPanel minutePanel = new SpinnerPanel(0, 0, 60, 45);
	protected SpinnerPanel secondPanel = new SpinnerPanel(0, 0, 60, 45);

	public DurationPanel(final PanelContainer pc, Object owner) {
		super(pc, owner);
		setLayout(new BorderLayout());
		setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));

		ChangeListener changeListener = new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				pc.panelChanged();
			}
		};

		yearPanel.getSpinner().addChangeListener(changeListener);
		monthPanel.getSpinner().addChangeListener(changeListener);
		dayPanel.getSpinner().addChangeListener(changeListener);
		hourPanel.getSpinner().addChangeListener(changeListener);
		minutePanel.getSpinner().addChangeListener(changeListener);
		secondPanel.getSpinner().addChangeListener(changeListener);

		JLabel yearLabel = new JLabel(ResourceMap.getString("year.Label.text") + ",");
		JLabel monthLabel = new JLabel(ResourceMap.getString("month.Label.text") + ",");
		JLabel dayLabel = new JLabel(ResourceMap.getString("day.Label.text") + ",");
		JLabel hourLabel = new JLabel(ResourceMap.getString("hour.Label.text") + ",");
		JLabel minuteLabel = new JLabel(ResourceMap.getString("minute.Label.text") + ",");
		JLabel secondLabel = new JLabel(ResourceMap.getString("second.Label.text"));
		JPanel durationPanel = new JPanel();
		durationPanel.setLayout(new BoxLayout(durationPanel, BoxLayout.X_AXIS));
		if (owner.toString().endsWith("yearMonthDuration")) {
			durationPanel.add(yearPanel);
			durationPanel.add(yearLabel);
			durationPanel.add(monthPanel);
			durationPanel.add(monthLabel);
		} else if (owner.toString().endsWith("dayTimeDuration")) {
			durationPanel.add(dayPanel);
			durationPanel.add(dayLabel);
			durationPanel.add(hourPanel);
			durationPanel.add(hourLabel);
			durationPanel.add(minutePanel);
			durationPanel.add(minuteLabel);
			durationPanel.add(secondPanel);
			durationPanel.add(secondLabel);
		}
		this.add(durationPanel, BorderLayout.NORTH);

	}

	public void saveObjects() {
		TextPanel parentPanel = (TextPanel) getParentPanel();
		String expr = buildExpression();
		if (expr.length() != 0) {
			parentPanel.setText(expr);
		}
	}

	public String buildExpression() {
		StringBuilder duration = new StringBuilder("P");
		if (owner.toString().endsWith("yearMonthDuration")) {
			String year = yearPanel.getSpinner().getModel().getValue().toString();
			if (!year.equals("0")) {
				duration.append(year);
				duration.append("Y");
			}
			String month = monthPanel.getSpinner().getModel().getValue().toString();
			if (!month.equals("0")) {
				duration.append(month);
				duration.append("M");
			}
		} else if (owner.toString().endsWith("dayTimeDuration")) {
			String day = dayPanel.getSpinner().getModel().getValue().toString();
			if (!day.equals("0")) {
				duration.append(day);
				duration.append("D");
			}
			duration.append("T");
			String hour = hourPanel.getSpinner().getModel().getValue().toString();
			if (!hour.equals("0")) {
				duration.append(hour);
				duration.append("H");
			}
			String minute = minutePanel.getSpinner().getModel().getValue().toString();
			if (!minute.equals("0")) {
				duration.append(minute);
				duration.append("M");
			}
			String second = secondPanel.getSpinner().getModel().getValue().toString();
			if (!second.equals("0")) {
				duration.append(second);
				duration.append("S");
			}
		}

		if (duration.toString().endsWith("T")) {
			duration.deleteCharAt(duration.length() - 1);
		}
		if (duration.toString().endsWith("P")) {
			duration.deleteCharAt(duration.length() - 1);
		}

		return duration.toString();
	}

}
