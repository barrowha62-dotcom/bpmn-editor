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
package org.yaoqiang.graph.util;

import java.awt.Image;
import java.net.URL;
import java.util.Hashtable;
import java.util.Locale;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

import javax.swing.ImageIcon;

public class Resources {

	private static ResourceBundle bundle;

	private static Hashtable<String, ImageIcon> imageCache = new Hashtable<String, ImageIcon>();

	private static Hashtable<String, ImageIcon> iconCache = new Hashtable<String, ImageIcon>();

	public static void set(String basename) {
		Locale locale = Locale.getDefault();
		String language = System.getProperty("asaf.language");
		if (language != null) {
			int index = language.indexOf('_');
			if (index > 0) {
				locale = new Locale(language.substring(0, index), language.substring(index + 1));
			} else {
				locale = new Locale(language);
			}
		}
		set(basename, locale);
	}

	public static void set(String basename, Locale locale) {
		Resources.bundle = PropertyResourceBundle.getBundle(basename, locale, Resources.class.getClassLoader());
	}

	public static Image getImage(String key) {
		ImageIcon icon = getImageIcon(key, false);
		return icon == null ? null : icon.getImage();
	}

	public static ImageIcon getImageIcon(String key) {
		return getImageIcon(key, true);
	}

	public static ImageIcon getImageIcon(String key, boolean small) {
		ImageIcon icon = null;
		String iconPath = getString(key);
		icon = imageCache.get(iconPath);
		if (icon == null) {
			URL url = Resources.class.getResource(iconPath);
			if (url != null) {
				icon = new ImageIcon(url);
				imageCache.put(iconPath, icon);
			}
		}

		if (icon != null && small) {
			if (icon.getIconWidth() > 18 || icon.getIconHeight() > 18) {
				ImageIcon cache = iconCache.get(iconPath);
				if (cache == null) {
					icon = new ImageIcon(icon.getImage().getScaledInstance(18, 18, 0));
					iconCache.put(iconPath, icon);
				} else {
					icon = cache;
				}
			}
		}
		return icon;
	}

	private static String getResource(String key) {
		if (bundle != null && bundle.containsKey(key)) {
			return bundle.getString(key);
		}
		return null;
	}

	public static String getString(String key, String... params) {
		String value = getResource(key);
		if (value == null) {
			return key;
		}

		if (value != null) {
			StringBuffer result = new StringBuffer();
			int i0 = 0, i1;
			while ((i1 = value.indexOf("${", i0)) != -1) {
				if ((i1 == 0) || ((i1 > 0) && (value.charAt(i1 - 1) != '\\'))) {
					int i2 = value.indexOf("}", i1);
					if ((i2 != -1) && (i2 > i1 + 2)) {
						String k = value.substring(i1 + 2, i2);
						String v = getString(k);
						result.append(value.substring(i0, i1));
						if (v != null) {
							result.append(v);
						} else {
							value = "";
							break;
						}
						i0 = i2 + 1;
					} else {
						break;
					}
				} else {
					result.append(value.substring(i0, i1 - 1));
					result.append("${");
					i0 = i1 + 2;
				}
			}
			result.append(value.substring(i0));
			value = result.toString();
		}

		if (value != null && params != null) {
			StringBuffer result = new StringBuffer();
			String index = null;

			for (int i = 0; i < value.length(); i++) {
				char c = value.charAt(i);
				if (c == '{') {
					index = "";
				} else if (index != null && c == '}') {
					int tmp = Integer.parseInt(index);
					if (tmp >= 0 && tmp < params.length) {
						result.append(params[tmp]);
					}
					index = null;
				} else if (index != null) {
					index += c;
				} else {
					result.append(c);
				}
			}

			value = result.toString();
		}

		return value;
	}

}
