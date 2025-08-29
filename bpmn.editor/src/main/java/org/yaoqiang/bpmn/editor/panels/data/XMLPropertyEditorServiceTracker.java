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
package org.yaoqiang.bpmn.editor.panels.data;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;
import org.osgi.util.tracker.ServiceTracker;
import org.yaoqiang.bpmn.editor.panels.XMLPropertyEditor;

public class XMLPropertyEditorServiceTracker<S, T> extends ServiceTracker<S, T> {

	private static final int ADDED = 1;

	private static final int MODIFIED = 2;

	private static final int REMOVED = 3;

	private BundleContext context;

	public XMLPropertyEditorServiceTracker(BundleContext context) {
		super(context, XMLPropertyEditor.class.getName(), null);
		this.context = context;
	}

	@SuppressWarnings("unchecked")
	public T addingService(ServiceReference<S> reference) {
		XMLPropertyEditor editor = (XMLPropertyEditor) context.getService(reference);
		processEditor(ADDED, reference, editor);
		return (T) editor;
	}

	public void modifiedService(ServiceReference<S> reference, T service) {
		processEditor(MODIFIED, reference, (XMLPropertyEditor) service);
	}

	public void removedService(ServiceReference<S> reference, T service) {
		processEditor(REMOVED, reference, (XMLPropertyEditor) service);
	}

	private void processEditor(int action, ServiceReference<S> reference, XMLPropertyEditor editor) {
		String name = "";
		Object property = reference.getProperty("editor.name");
		if (property != null) {
			name = property.toString();
		}
		switch (action) {
		case MODIFIED:
			XMLPropertyEditorFactory.removeEditor(name);

		case ADDED:
			XMLPropertyEditorFactory.addEditor(name, editor);
			break;

		case REMOVED:
			XMLPropertyEditorFactory.removeEditor(name);
			context.ungetService(reference);
			break;
		}
	}

}
