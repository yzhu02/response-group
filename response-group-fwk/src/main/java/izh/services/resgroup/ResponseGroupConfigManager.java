package izh.services.resgroup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import izh.services.resgroup.model.BeanRGConf;
import izh.services.resgroup.model.PropertyRGConf;
import izh.services.resgroup.model.RGHierarchyNode;
import izh.services.resgroup.model.ResponseGroup;

/**
 * The manager to load response group configurations in environmentConfig/default/response-group-config.properties
 * and expose analyzed friendly objects to be used within response group framework.
 * 
 * @author yzhu02
 *
 */
public class ResponseGroupConfigManager {

	private static final Logger logger = LoggerFactory.getLogger(ResponseGroupConfigManager.class);

	private String configLocation = null;
	
	private FilterMode filterMode = FilterMode.RG_BASED;
	
	private List<String> httpMethods = new ArrayList<String>();
	private boolean multiRGsPerDomainSupported = true;
	
	private Set<ResponseGroup> allResponseGroups = new HashSet<ResponseGroup>(); //redundant information for fast lookup
	private Set<ResponseGroup> allDefaultRGs = new HashSet<ResponseGroup>(); //redundant information for fast lookup
	
	boolean loaded = false;
	private AbstractConfigParser configParser = null;
	//Below are resolved by XmlConfigParser
	Map<Class<?>, ModelFilterSelector> staticFilterSelectors = new HashMap<Class<?>, ModelFilterSelector>();
	Map<Class<?>, List<String>> includedPropertyNames = new HashMap<Class<?>, List<String>>();
	Map<Class<?>, List<String>> excludedPropertyNames = new HashMap<Class<?>, List<String>>();
	
	Map<Class<?>, BeanRGConf> beanRGConfMap = new HashMap<Class<?>, BeanRGConf>();
	Map<String, RGHierarchyNode> domainRGHierarchyMap = new HashMap<String, RGHierarchyNode>(); //map from domain to root hierarchy node
	Map<ResponseGroup, RGHierarchyNode> allRGHierarchyMap = new HashMap<ResponseGroup, RGHierarchyNode>(); //redundant for fast lookup
	//End of resolved by XmlConfigParser
	
	private static ResponseGroupConfigManager instance = new ResponseGroupConfigManager();

	public ResponseGroupConfigManager() {
		setConfigLocation(PropertiesConfigParser.DEFAULT_PROPERTIES_CONFIG_FILE);
	}

	public static ResponseGroupConfigManager getInstance() {
		return instance;
	}

	/**
	 * Set location of configuration properties file.
	 * 
	 * @param configLocation
	 */
	public void setConfigLocation(String configLocation) {
		String oldConfigLoc = this.configLocation;
		this.configLocation = configLocation;
		if (!StringUtils.equals(oldConfigLoc, configLocation) && StringUtils.isNotEmpty(configLocation)) {
			clear();
			if (isPropertiesConfig(this.configLocation)) {
				configParser = new PropertiesConfigParser(this);
			} else if (isXmlConfig(this.configLocation)) {
				configParser = new XmlConfigParser(this);
			}
			if (configParser != null) { 
				configParser.load(this.configLocation);
				prepareQuickLookups();
			}
		}
	}
	
	public boolean isLoaded() {
		return loaded;
	}

	void setLoaded(boolean loaded) {
		this.loaded = loaded;
	}

	private void clear() {
		this.httpMethods.clear();
		this.staticFilterSelectors.clear();
		this.includedPropertyNames.clear();
		this.excludedPropertyNames.clear();
		this.beanRGConfMap.clear();
		this.allResponseGroups.clear();
		this.allDefaultRGs.clear();
		this.domainRGHierarchyMap.clear();
		this.allRGHierarchyMap.clear();
	}

	private static boolean isPropertiesConfig(String configLocation) {
		return StringUtils.isNotEmpty(configLocation) && configLocation.toLowerCase().endsWith(".properties");
	}

	private static boolean isXmlConfig(String configLocation) {
		return StringUtils.isNotEmpty(configLocation) && configLocation.toLowerCase().endsWith(".xml");
	}
	
	private void prepareQuickLookups() {
		this.allDefaultRGs.clear();
		this.allResponseGroups.clear();
		if (MapUtils.isNotEmpty(this.beanRGConfMap)) {
			for (Map.Entry<Class<?>, BeanRGConf> entry : this.beanRGConfMap.entrySet()) {
				BeanRGConf beanRGConf = entry.getValue();
				if (beanRGConf.getDefaultRG() != null) {
					this.allDefaultRGs.add(beanRGConf.getDefaultRG());
				}
				Map<String, PropertyRGConf> propertyRGConfs = beanRGConf.getPropertyRGConfs();
				if (MapUtils.isNotEmpty(propertyRGConfs)) {
					for (Map.Entry<String, PropertyRGConf> propRGConfEntry : propertyRGConfs.entrySet()) {
						PropertyRGConf propRGConf = propRGConfEntry.getValue();
						this.allResponseGroups.addAll(propRGConf.getResponseGroups());
					}
				}
			}
		}
	}

	public BeanRGConf getBeanRGConf(Class<?> beanClass) {
		BeanRGConf beanRGConf = this.beanRGConfMap.get(beanClass);
		if (beanRGConf == null && this.configParser != null) {
			logger.debug("No BeanRGConf found, trying to extract from annotations of bean class: " + beanClass);
			boolean extracted = configParser.extract(beanClass);
			if (extracted) {
				beanRGConf = this.beanRGConfMap.get(beanClass);
			}
		}
		return beanRGConf;
	}
	
	public PropertyRGConf getPropertyRGConf(Class<?> beanClass, String propName) {
		BeanRGConf beanRGConf = getBeanRGConf(beanClass);
		if (beanRGConf != null) {
			Map<String, PropertyRGConf> propRGConfs = beanRGConf.getPropertyRGConfs();
			if (MapUtils.isNotEmpty(propRGConfs)) {
				return propRGConfs.get(propName);
			}
		}
		return null;
	}

	/**
	 * Returns Map of domain based (map key) annotated response groups (map value).
	 * @return
	 */
	public Set<ResponseGroup> getAllResponseGroups() {
		return allResponseGroups;
	}

	/**
	 * Returns Map of domain based (map key) default response group (map value).
	 * 
	 * @return
	 */
	public Set<ResponseGroup> getAllDefaultRGs() {
		return allDefaultRGs;
	}
	
	public RGHierarchyNode getResponseGroupHierarchy(ResponseGroup responseGroup) {
		return this.allRGHierarchyMap != null ? this.allRGHierarchyMap.get(responseGroup) : null;
	}

	/**
	 * Returns list of http methods those need to apply response groups.
	 * 
	 * @return
	 */
	public List<String> getHttpMethods() {
		return httpMethods;
	}

	void setHttpMethods(List<String> httpMethods) {
		this.httpMethods = httpMethods;
	}

	/**
	 * Indicate if it is to support multiple response groups per domain in a single request.
	 * If not specified, it is true by default.
	 * 
	 * @return
	 */
	public boolean isMultiRGsPerDomainSupported() {
		return multiRGsPerDomainSupported;
	}
	
	void setMultiRGsPerDomainSupported(boolean multiRGsPerDomainSupported) {
		this.multiRGsPerDomainSupported = multiRGsPerDomainSupported;
	}

	public FilterMode getFilterMode() {
		return filterMode;
	}

	void setFilterMode(FilterMode filterMode) {
		this.filterMode = filterMode;
	}

	public Map<Class<?>, ModelFilterSelector> getStaticFilterSelectors() {
		return staticFilterSelectors;
	}
	
	public List<String> getIncludedPropertyNames(Class<?> clazz) {
		return includedPropertyNames != null ? includedPropertyNames.get(clazz) : null;
	}
	
	public List<String> getExcludedPropertyNames(Class<?> clazz) {
		return excludedPropertyNames != null ? excludedPropertyNames.get(clazz) : null;
	}
}
