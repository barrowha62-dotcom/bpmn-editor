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
package org.yaoqiang.model.dmn.elements;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLConstants;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.dmn.DMNModelUtils;
import org.yaoqiang.model.elements.Import;
import org.yaoqiang.model.elements.Imports;
import org.yaoqiang.model.util.XMLModelUtils;
import org.yaoqiang.model.xsd.elements.Schema;

public class Definitions extends NamedElement {

	private static final long serialVersionUID = 6747770811738042855L;

	protected LinkedHashMap<String, String> namespaces;

	protected Map<String, Set<XMLElement>> importedElements = new HashMap<String, Set<XMLElement>>();

	protected Map<String, Set<XMLElement>> importedElementsByNamespace = new HashMap<String, Set<XMLElement>>();

	protected List<String> types;

	public Definitions() {
		super(null, "definitions");
		setName("Decision Model");
		resetNamespace();
		resetTypes();
	}

	protected void fillStructure() {
		super.fillStructure();

		add(new XMLAttribute(this, "expressionLanguage", "http://www.omg.org/spec/FEEL/20140401"));
		add(new XMLAttribute(this, "typeLanguage", "http://www.omg.org/spec/FEEL/20140401"));
		add(new XMLAttribute(this, "namespace"));
		add(new XMLAttribute(this, "exporter"));
		add(new XMLAttribute(this, "exporterVersion"));

		add(new Imports(this));
		add(new ItemDefinitions(this));
		add(new DRGElements(this));
		add(new Artifacts(this));
		add(new ElementCollections(this));
		add(new BusinessContextElements(this));
	}

	public final String getTypeLanguage() {
		return get("typeLanguage").toValue();
	}

	public final Imports getImports() {
		return (Imports) get("imports");
	}

	public final List<XMLElement> getImportList() {
		return getImports().getXMLElements();
	}

	public final String getNamespace() {
		return get("namespace").toValue();
	}

	public final void setNamespace(String namespace) {
		set("namespace", namespace);
	}

	public final void setExporter(String exporter) {
		set("exporter", exporter);
	}

	public final void setExporterVersion(String exporterVersion) {
		set("exporterVersion", exporterVersion);
	}

	public final ItemDefinitions getItemDefinitions() {
		return (ItemDefinitions) get("itemDefinitions");
	}

	public final ItemDefinition getItemDefinition(String id) {
		int index = id.indexOf(":");
		if (index != -1) {
			id = id.substring(index + 1);
		}
		for (XMLElement t : getItemDefinitionList()) {
			if (((ItemDefinition) t).getId().equals(id)) {
				return (ItemDefinition) t;
			}
		}
		return null;
	}

	public final List<XMLElement> getItemDefinitionList() {
		List<XMLElement> itemDefinitions = getItemDefinitions().getXMLElements();
		Collections.sort(itemDefinitions, new Comparator<XMLElement>() {
			public int compare(XMLElement t1, XMLElement t2) {
				String id1 = ((ItemDefinition) t1).getId();
				String id2 = ((ItemDefinition) t2).getId();
				return (int) id1.compareTo(id2);
			}
		});
		return itemDefinitions;
	}

	public final List<Object> getAllItemDefinitions() {
		List<Object> items = new ArrayList<Object>();
		items.addAll(getTypes());
		items.addAll(getItemDefinitionList());
		return items;
	}

	public final DRGElements getDRGElements() {
		return (DRGElements) get("drgElements");
	}

	public final List<XMLElement> getDRGElementList() {
		return getDRGElements().getXMLElements();
	}

	public final XMLElement getDRGElement(String id) {
		return getDRGElements().get(id);
	}

	public final void addDRGElement(DRGElement drgElement) {
		getDRGElements().add(drgElement);
	}

	public List<Decision> getDecisions() {
		return getDRGElements().getDecisions();
	}

	public Map<String, String> getDecisionMap() {
		Map<String, String> decisions = new HashMap<String, String>();
		for (Decision decision : getDecisions()) {
			decisions.put(decision.getId(), decision.toString());
		}
		return decisions;
	}

	public Decision getDecision(String id) {
		return (Decision) getDRGElements().get(id);
	}

	public List<BusinessKnowledgeModel> getBusinessKnowledgeModels() {
		return getDRGElements().getBusinessKnowledgeModels();
	}

	public Map<String, String> getBusinessKnowledgeModelMap() {
		Map<String, String> businessKnowledgeModels = new HashMap<String, String>();
		for (BusinessKnowledgeModel businessKnowledgeModel : getBusinessKnowledgeModels()) {
			businessKnowledgeModels.put(businessKnowledgeModel.getId(), businessKnowledgeModel.toString());
		}
		return businessKnowledgeModels;
	}

	public BusinessKnowledgeModel getBusinessKnowledgeModel(String id) {
		return (BusinessKnowledgeModel) getDRGElements().get(id);
	}

	public List<InputData> getInputDatas() {
		return getDRGElements().getInputDatas();
	}

	public Map<String, String> getInputDataMap() {
		Map<String, String> inputDatas = new HashMap<String, String>();
		for (InputData inputData : getInputDatas()) {
			inputDatas.put(inputData.getId(), inputData.toString());
		}
		return inputDatas;
	}

	public InputData getInputData(String id) {
		return (InputData) getDRGElements().get(id);
	}

	public List<KnowledgeSource> getKnowledgeSources() {
		return getDRGElements().getKnowledgeSources();
	}

	public Map<String, String> getKnowledgeSourceMap() {
		Map<String, String> knowledgeSources = new HashMap<String, String>();
		for (KnowledgeSource knowledgeSource : getKnowledgeSources()) {
			knowledgeSources.put(knowledgeSource.getId(), knowledgeSource.toString());
		}
		return knowledgeSources;
	}

	public KnowledgeSource getKnowledgeSource(String id) {
		return (KnowledgeSource) ((DRGElements) get("drgElements")).get(id);
	}

	public final Artifacts getArtifacts() {
		return (Artifacts) get("artifacts");
	}

	public final List<XMLElement> getArtifactList() {
		return getArtifacts().getXMLElements();
	}

	public final void addArtifact(Artifact artifact) {
		getArtifacts().add(artifact);
	}

	public List<TextAnnotation> getTextAnnotations() {
		return getArtifacts().getTextAnnotations();
	}

	public List<Association> getAssociations() {
		return getArtifacts().getAssociations();
	}

	public final ElementCollections getElementCollections() {
		return (ElementCollections) get("elementCollections");
	}

	public final BusinessContextElements getBusinessContextElements() {
		return (BusinessContextElements) get("businessContextElements");
	}

	public Map<String, String> getNamespaces() {
		return namespaces;
	}

	public final String getTargetNamespacePrefix() {
		return getNamespacePrefix(getNamespace());
	}

	public final String getNamespacePrefix(String namespace) {
		return namespaces.get(namespace);
	}

	public final String addNamespace(String namespace) {
		String prefix = null;
		if (!namespaces.containsKey(namespace)) {
			String name = "ns";
			int n = 1;
			while (namespaces.containsValue(name + n)) {
				n++;
			}
			prefix = name + n;
			namespaces.put(namespace, prefix);
		} else {
			prefix = namespaces.get(namespace);
		}
		return prefix;
	}

	public final String removeNamespace(String namespace) {
		return namespaces.remove(namespace);
	}

	public final void changeNamespace(String old_namespace, String new_namespace) {
		String prefix = namespaces.remove(old_namespace);
		if (prefix != null) {
			namespaces.put(new_namespace, prefix);
		}
	}

	public void clear() {
		importedElements.clear();
		getImports().clear();
		getItemDefinitions().clear();
		getDRGElements().clear();
		getArtifacts().clear();
		getElementCollections().clear();
		getBusinessContextElements().clear();
		resetNamespace();
		resetTypes();
	}

	public void resetNamespace() {
		namespaces = new LinkedHashMap<String, String>();
		namespaces.put(XMLConstants.XMLNS_XSD, "xsd");
		namespaces.put(XMLConstants.YAOQIANG_NS, "yaoqiang");
	}

	public void resetTypes() {
		types = XMLModelUtils.getXmlBuiltinTypes(getNamespacePrefix(XMLConstants.XMLNS_XSD));
	}

	public List<String> getTypes() {
		return types;
	}

	public final void addTypes(Collection<String> types) {
		getTypes().addAll(types);
		Collections.sort(getTypes(), new Comparator<String>() {
			public int compare(String s1, String s2) {
				return (int) s1.compareTo(s2);
			}
		});
	}

	public final void removeTypes(Collection<String> types) {
		getTypes().removeAll(types);
	}

	public final void initImportedElements(String parentLocation) {
		for (XMLElement el : getImportList()) {
			Import i = (Import) el;
			String location = i.getLocation();
			String namespace = i.getNamespace();
			String type = i.getImportType();
			if (!new File(location).exists()) {
				if (!location.startsWith("http") && !location.startsWith("ftp")) {
					location = parentLocation.isEmpty() ? location : parentLocation + File.separator + location;
					File importedFile = new File(location);
					if (importedFile.exists()) {
						i.setImportedFile(importedFile);
					} else {
						continue;
					}
				}
			}
			XMLElement importedModel = null;
			if (XMLModelUtils.isXSDFile(type)) {
				Schema schema = XMLModelUtils.parseSchema(location);
				importedModel = schema;
				addImportedElement(location, namespace, schema);
			} else if (XMLModelUtils.isDMNFile(type)) {
				org.yaoqiang.model.dmn.elements.Definitions dmnModel = DMNModelUtils.parseDMN(location);
				String parent = "";
				File parentFile = new File(location);
				if (parentFile.exists()) {
					parent = parentFile.getParent();
				}
				dmnModel.initImportedElements(parent);
				importedModel = dmnModel;
				addImportedElement(location, namespace, dmnModel);
			}
			i.setImportedModel(importedModel);
		}
	}

	public final void initImportedElements(Map<String, XMLElement> importedElements) {
		for (XMLElement el : getImportList()) {
			Import i = (Import) el;
			String namespace = i.getNamespace();
			String location = i.getLocation();
			String type = i.getImportType();
			XMLElement importedElement = null;
			if (!location.startsWith("http") && !location.startsWith("ftp")) {
				importedElement = importedElements.get(namespace);
			}
			if (importedElement != null) {
				for (Entry<String, XMLElement> entry : importedElements.entrySet()) {
					if (entry.getValue() == importedElement) {
						if (entry.getKey().endsWith(location)) {
							location = entry.getKey();
							break;
						}
					}
				}

				if (XMLModelUtils.isDMNFile(type)) {
					((Definitions) importedElement).initImportedElements(importedElements);
				}
				addImportedElement(location, namespace, importedElement);
			} else {
				if (XMLModelUtils.isXSDFile(type)) {
					Schema schema = XMLModelUtils.parseSchema(location);
					importedElement = schema;
					addImportedElement(location, namespace, schema);
				} else if (XMLModelUtils.isDMNFile(type)) {
					Definitions dmnModel = DMNModelUtils.parseDMN(location);
					String parent = "";
					File parentFile = new File(location);
					if (parentFile.exists()) {
						parent = parentFile.getParent();
					}
					dmnModel.initImportedElements(parent);
					importedElement = dmnModel;
					addImportedElement(location, namespace, dmnModel);
				}
			}
			i.setImportedModel(importedElement);
		}
	}

	public final String addImportedElement(String location, String namespace, XMLElement element) {
		Set<XMLElement> elements = importedElementsByNamespace.get(namespace);
		if (elements == null) {
			elements = new HashSet<XMLElement>();
			importedElementsByNamespace.put(namespace, elements);
		}
		elements.add(element);

		elements = importedElements.get(location);
		if (elements == null) {
			elements = new HashSet<XMLElement>();
			importedElements.put(location, elements);
		}
		elements.add(element);

		String prefix = addNamespace(namespace);
		Set<String> types = getImportedElementTypes(prefix, element);
		addTypes(types);

		return prefix;
	}

	public final String removeImportedElement(Import _import) {
		String prefix = null;
		importedElementsByNamespace.remove(_import.getNamespace());

		Set<XMLElement> elements = importedElements.remove(_import.getImportedFile().getAbsolutePath());
		if (elements != null) {
			for (XMLElement element : elements) {
				if (element instanceof Schema) {
					prefix = namespaces.remove(((Schema) element).getTargetNamespace());
				}
				if (prefix != null) {
					Set<String> types = getImportedElementTypes(prefix, element);
					removeTypes(types);
				}
			}
		}
		return prefix;
	}

	public final Set<String> getImportedElementTypes(String prefix, XMLElement element) {
		Set<String> typeList = new HashSet<String>();
		if (element instanceof Schema) {
			Schema schema = (Schema) element;
			for (String type : schema.getComplexTypeNameList()) {
				typeList.add(prefix + ":" + type);
			}
			for (String type : schema.getSimpleTypeNameList()) {
				typeList.add(prefix + ":" + type);
			}
		} else {
			// TODO:
		}
		return typeList;
	}

	public final Set<XMLElement> getImportedElement(String prefix) {
		Set<XMLElement> elements = new HashSet<XMLElement>();
		Set<String> locations = getImportedFiles().get(prefix);
		if (locations != null) {
			for (String l : locations) {
				elements.addAll(importedElements.get(l));
			}
		}
		return elements;
	}

	public final Map<String, Set<String>> getImportedFiles() {
		Map<String, Set<String>> files = new HashMap<String, Set<String>>();
		for (XMLElement el : getImportList()) {
			Import i = (Import) el;
			String location = i.getLocation();
			String ns = i.getNamespace();

			Set<XMLElement> els = getImportedElementsByNamespace().get(ns);
			if (els != null) {
				for (XMLElement e : els) {
					location = getImportedElementLocation(e);
					if (location != null) {
						break;
					}
				}
			}

			String prefix = getNamespacePrefix(ns);
			Set<String> locations = files.get(prefix);
			if (locations == null) {
				locations = new HashSet<String>();
				files.put(prefix, locations);
			}
			locations.add(location);
			Set<XMLElement> elements = importedElements.get(location);
			if (elements != null) {
				for (XMLElement e : elements) {
					String namespace = null;
					if (e instanceof Definitions) {
						namespace = ((Definitions) e).getNamespace();
					} else if (e instanceof Schema) {
						namespace = ((Schema) e).getTargetNamespace();
					}
					String p = getNamespacePrefix(namespace);
					if (!prefix.equals(p)) {
						files.put(p, locations);
					}
				}
			}
		}
		return files;
	}

	public final String getImportedElementLocation(XMLElement element) {
		for (Entry<String, Set<XMLElement>> entry : importedElements.entrySet()) {
			if (entry.getValue().contains(element)) {
				return entry.getKey();
			}
		}
		return null;
	}

	public final Map<String, Set<XMLElement>> getImportedElements() {
		return importedElements;
	}

	public final Map<String, Set<XMLElement>> getImportedElementsByNamespace() {
		return importedElementsByNamespace;
	}

}
