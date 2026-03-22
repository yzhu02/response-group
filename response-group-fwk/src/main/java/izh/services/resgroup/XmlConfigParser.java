package izh.services.resgroup;

import java.beans.PropertyDescriptor;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import izh.commons.beans.meta.BeanMetaUtils;
import izh.commons.utils.JAXBUtil;
import izh.services.resgroup.model.BeanRGConf;
import izh.services.resgroup.model.ResponseGroup;
import izh.services.resgroup.xmlconfig.BeanClassConfig;
import izh.services.resgroup.xmlconfig.BeanClassConfigs;
import izh.services.resgroup.xmlconfig.DetectableClasses;
import izh.services.resgroup.xmlconfig.Excludes;
import izh.services.resgroup.xmlconfig.GlobalSetting;
import izh.services.resgroup.xmlconfig.Includes;
import izh.services.resgroup.xmlconfig.PredefinedFilterClass;
import izh.services.resgroup.xmlconfig.PredefinedFilterConfigs;
import izh.services.resgroup.xmlconfig.Property;
import izh.services.resgroup.xmlconfig.PropertyConfig;
import izh.services.resgroup.xmlconfig.ResponseGroupConfig;
import izh.services.resgroup.xmlconfig.ResponseGroupHierarchies;
import izh.services.resgroup.xmlconfig.ResponseGroupHierarchy;

/**
 * 
 * @author yzhu02
 *
 */
class XmlConfigParser extends AbstractConfigParser {

	private static final Logger logger = LoggerFactory.getLogger(XmlConfigParser.class);

	public XmlConfigParser(ResponseGroupConfigManager rgConfigMgr) {
		super(rgConfigMgr);
	}

	@Override
	public void load(String configLocation) {
		long t0 = System.currentTimeMillis();
		
		this.rgConfigMgr.setLoaded(false);
		try {
			InputStream input = getClass().getClassLoader().getResourceAsStream(configLocation);
			ResponseGroupConfig responseGroupConfig = JAXBUtil.unmarshalToBean(ResponseGroupConfig.class, input);
			if (responseGroupConfig == null) {
				logger.error("ResponseGroupConfig is null when loaded.");
				throw new RuntimeException("ResponseGroupConfig is null when loaded.");
			}
			parse(responseGroupConfig);
			logger.debug(configLocation + " is unmarshaled to ResponseGroupConfig successfully.");
		} catch (RuntimeException ex) {
			logger.error("Failed to unmarshal " + configLocation, ex);
			throw ex;
		}
		this.rgConfigMgr.setLoaded(true);
		
		if (logger.isDebugEnabled()) {
			long t1 = System.currentTimeMillis();
			logger.debug("It took " + (t1 - t0) + " mills to load " + configLocation);
		}
	}

	private void parse(ResponseGroupConfig responseGroupConfig) {
		parse(responseGroupConfig.getGlobalSetting());
		parse(responseGroupConfig.getResponseGroupHierarchies());
		parse(responseGroupConfig.getDetectableClasses());
		parse(responseGroupConfig.getBeanClassConfigs());
		
		parse(responseGroupConfig.getPredefinedFilterConfigs());
//		if (this.rgConfigMgr.getFilterMode() == FilterMode.PREDEFINED 
//				|| this.rgConfigMgr.getFilterMode() == FilterMode.RG_BASED_AND_PREDEFINED) {
//			DetectableClasses detectableClasses = responseGroupConfig.getDetectableClasses();
//			if (detectableClasses != null && CollectionUtils.isNotEmpty(detectableClasses.getDetectableClasses())) {
//				preintrospect(detectableClasses.getDetectableClasses().get(0));
//			}
//		}
	}
	
	private void parse(GlobalSetting globalSetting) {
		if (globalSetting != null) {
			String httpMethodsStr = globalSetting.getHttpMethods();
			if (StringUtils.isNotEmpty(httpMethodsStr)) {
				List<String> httpMethods = new ArrayList<String>();
				String[] strs = httpMethodsStr.split("\\,|\\s");
				if (ArrayUtils.isNotEmpty(strs)) {
					for (String s : strs) {
						httpMethods.add(s);
					}
				}
				this.rgConfigMgr.setHttpMethods(httpMethods);
			}
			
			if (StringUtils.isNotEmpty(globalSetting.getMultiRGsPerDomainSupported())) {
				this.rgConfigMgr.setMultiRGsPerDomainSupported("true".equals(globalSetting.getMultiRGsPerDomainSupported()));
			}
			
			String filterModeStr = globalSetting.getFilterMode();
			if (StringUtils.isNotEmpty(filterModeStr)) {
				this.rgConfigMgr.setFilterMode(FilterMode.valueOf(filterModeStr));
			}
		}
	}
	
	private void parse(ResponseGroupHierarchies responseGroupHierarchies) {
		if (responseGroupHierarchies != null) {
			if (CollectionUtils.isNotEmpty(responseGroupHierarchies.getResponseGroupHierarchies())) {
				for (ResponseGroupHierarchy rgHierarchy : responseGroupHierarchies.getResponseGroupHierarchies()) {
					parseRGHierarchy(rgHierarchy.getDomain(), rgHierarchy.getValue());
				}
			}
		}
	}

	private void parse(DetectableClasses detectableClasses) {
		if (detectableClasses != null) {
			List<String> annotatedClasses = detectableClasses.getDetectableClasses();
			if (CollectionUtils.isNotEmpty(annotatedClasses)) {
				List<Class<?>> beanClasses = new ArrayList<Class<?>>(annotatedClasses.size());
				for (String clazzStr : annotatedClasses) {
					try {
						Class<?> clazz = Class.forName(clazzStr);
						beanClasses.add(clazz);
					} catch (ClassNotFoundException ex) {
						logger.error("Unnable to load class: " + clazzStr, ex);
					}
				}
				extract(beanClasses);
			}
		}
	}
	
	private void parse(BeanClassConfigs beanClassConfigs) {
		if (beanClassConfigs != null) {
			List<BeanClassConfig> beanClassConfigList = beanClassConfigs.getBeanClassConfigs();
			if (CollectionUtils.isNotEmpty(beanClassConfigList)) {
				for (BeanClassConfig beanClassConfig : beanClassConfigList) {
					BeanRGConf beanRGConf = parse(beanClassConfig);
					if (beanRGConf != null) {
						this.rgConfigMgr.beanRGConfMap.put(beanRGConf.getBeanClass(), beanRGConf);
					}
				}
			}
		}
	}
	
	private BeanRGConf parse(BeanClassConfig beanClassConfig) {
		BeanRGConf beanRGConf = null;
		String className = beanClassConfig.getClassName();
		try {
			Class<?> beanClass = Class.forName(className);
			beanRGConf = new BeanRGConf(beanClass);
			beanRGConf.setDomain(beanClassConfig.getDomain());
			if (StringUtils.isNotEmpty(beanClassConfig.getDefaultRG())) {
				beanRGConf.setDefaultRG(ResponseGroup.parse(beanClassConfig.getDefaultRG(), beanClassConfig.getDomain()));
			}
			if (CollectionUtils.isNotEmpty(beanClassConfig.getPropertyConfigs())) {
				for (PropertyConfig propConfig : beanClassConfig.getPropertyConfigs()) {
					String requiredByStrVal = propConfig.getRequiredBy();
					String[] requiredByStrs = requiredByStrVal.split("\\,|\\s");
					Set<ResponseGroup> propRGs = ResponseGroup.parse(requiredByStrs, beanClassConfig.getDomain());
					String propName = propConfig.getName();
					PropertyDescriptor propDesc = BeanMetaUtils.getPropertyDescriptor(beanClass, propName);
					if (propDesc == null) {
						throw new RuntimeException("Property type of property '" + propName + "' is not resolved for bean class: " + beanClass);
					}
					beanRGConf.addPropertyRGConf(propName, propRGs, propConfig.isNestedElemFilterEnabled());
				}
			}
		} catch (ClassNotFoundException ex) {
			logger.error("Unnable to load class: " + className, ex);
		}
		return beanRGConf;
	}

	private void parse(PredefinedFilterConfigs predefinedFilterConfigs) {
		if (predefinedFilterConfigs == null) {
			return;
		}
		String selectorClassStr = predefinedFilterConfigs.getSelectorClass();
		if (StringUtils.isEmpty(selectorClassStr)) {
			logger.error("'selectorClass' is not set for predefinedFilterConfigs. ");
		}
		
		Class<?> selectorClass = null;
		try {
			selectorClass = Class.forName(selectorClassStr);
			if (!ModelFilterSelector.class.isAssignableFrom(selectorClass)) {
				logger.error("'selectorClass' must be impl class of ModelFilterSelector.");
			}
		} catch (ClassNotFoundException ex) {
			logger.error("Unnable to load selector class: " + selectorClassStr, ex);
		}
		
		ModelFilterSelector selector = null;
		if (selectorClass != null) {
			try {
				selector = (ModelFilterSelector) selectorClass.newInstance();
			} catch (Exception e) {
				logger.error("Unabled to instantiate for 'selectorClass' of " + selectorClass);
			}
		}
		
		List<PredefinedFilterClass> predefinedClasses = predefinedFilterConfigs.getPredefinedFilterClasses();
		if (CollectionUtils.isNotEmpty(predefinedClasses)) {
			for (PredefinedFilterClass filterClass : predefinedClasses) {
				String beanClassName = filterClass.getClassName();
				try {
					Class<?> beanClass = Class.forName(beanClassName);
					PropertyUtils.getPropertyDescriptors(beanClass); //to make pre-introspected and cached by utilizing feature of PropertyUtils
					
					if (selector != null) {
						this.rgConfigMgr.staticFilterSelectors.put(beanClass, selector);
					}
					
					Includes includes = filterClass.getIncludes();
					if (includes != null) {
						List<String> includePropNames = parsePropertyNames(includes.getProperties());
						if (CollectionUtils.isNotEmpty(includePropNames)) {
							this.rgConfigMgr.includedPropertyNames.put(beanClass, includePropNames);
						}
					}
					
					Excludes excludes = filterClass.getExcludes();
					if (excludes != null) {
						List<String> excludePropNames = parsePropertyNames(excludes.getProperties());
						if (CollectionUtils.isNotEmpty(excludePropNames)) {
							this.rgConfigMgr.excludedPropertyNames.put(beanClass, excludePropNames);
						}
					}
				} catch (ClassNotFoundException ex) {
					logger.error("Unnable to load class: " + beanClassName, ex);
				}
			}
		}
	}

	private List<String> parsePropertyNames(List<Property> properties) {
		List<String> propNames = null;
		if (CollectionUtils.isNotEmpty(properties)) {
			propNames = new ArrayList<String>();
			for (Property prop : properties) {
				if (StringUtils.isNotEmpty(prop.getName())) {
					propNames.add(prop.getName());
				}
			}
		}
		return propNames;
	}
	
//	private void preintrospect(String className) {
//		try {
//			Class<?> clazz = Class.forName(className);
//			preintrospect(clazz);
//		} catch (ClassNotFoundException ex) {
//			logger.error("Unnable to intro class: " + className, ex);
//		}
//	}
//	
//	/**
//	 * To pre-introspect so that introspected PropertyDescriptors are cached per PropertyUtils
//	 * 
//	 * @param clazz
//	 */
//	private void preintrospect(Class<?> clazz) {
//		if (clazz == null) {
//			return;
//		}
//		if (!Intro.isFilterIntrospectable(clazz)) {
//			return;
//		}
//		PropertyDescriptor[] propDescs = PropertyUtils.getPropertyDescriptors(clazz);
//		if (propDescs != null && propDescs.length > 0) {
//			for (PropertyDescriptor pd : propDescs) {
//				String propName = pd.getName();
//				if (!"class".equals(propName) && !"declaringClass".equals(propName)) {
//					Class<?> propType = pd.getPropertyType();
//					if (propType.isArray()) {
//						//TODO
//					} else if (Collection.class.isAssignableFrom(propType)) {
//						Method getterMethod = pd.getReadMethod();
//						Class<?> elemClass = BeanMetaUtils.introElemClass(getterMethod);
//						//TODO
//					} else if (Map.class.isAssignableFrom(propType)) {
//						Method getterMethod = pd.getReadMethod();
//						Class<?> mapValueClass = BeanMetaUtils.introMapValueClass(getterMethod);
//						//TODO
//					}
//				}
//			}
//		}
//	}
}
