package izh.services.resgroup;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import org.apache.commons.lang.StringUtils;
import org.apache.cxf.interceptor.Fault;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 
 * @author yzhu02
 *
 */
class PropertiesConfigParser extends AbstractConfigParser {

	private static final Logger logger = LoggerFactory.getLogger(PropertiesConfigParser.class);

	static final String SYS_ENV_PARAM = "izh.platform.config.runOnEnv";
	
	static final String PROPERTIES_CONFIG_FILE_NAME		= "response-group-config.properties";
	static final String DEFAULT_PROPERTIES_CONFIG_FILE	= "environmentConfig/default/" + PROPERTIES_CONFIG_FILE_NAME;

	public PropertiesConfigParser(ResponseGroupConfigManager rgConfigMgr) {
		super(rgConfigMgr);
	}

	@Override
	public void load(String configLocation) {
		this.rgConfigMgr.setLoaded(false);
		InputStream configInput = null;
		String configLoc = configLocation;
		if (configLoc != null) {
			logger.info("loading response group configuration from " + configLoc + "...");
			configInput = getClass().getClassLoader().getResourceAsStream(configLoc);
		}
		if (configInput == null) {
			String env = System.getProperty(SYS_ENV_PARAM);
			if (env != null) {
				String envConfigLoc = "environmentConfig/" + env + "/" + PROPERTIES_CONFIG_FILE_NAME;
				if (!StringUtils.equals(configLoc, envConfigLoc)) {
					configLoc = envConfigLoc;
					logger.info("loading response group configuration from " + configLoc + "...");
					configInput = getClass().getClassLoader().getResourceAsStream(configLoc);
				}
			}
		}
		if (configInput == null) {
			if (!StringUtils.equals(configLoc, DEFAULT_PROPERTIES_CONFIG_FILE)) {
				configLoc = DEFAULT_PROPERTIES_CONFIG_FILE;
				logger.info("loading response group configuration from " + configLoc + "...");
				configInput = getClass().getClassLoader().getResourceAsStream(configLoc);
			}
		}
		if (configInput != null) {
			Properties props = new Properties();
			try {
				props.load(configInput);
			} catch (IOException ex) {
				throw new Fault(ex);
			}
			List<Class<?>> beanClasses = resolveBeanClasses(props);
			resolveHttpMethods(props);
			resolveMultiRGsPerDomainSupported(props);
			extract(beanClasses);
			this.rgConfigMgr.setLoaded(true);
		}
	}

	private List<Class<?>> resolveBeanClasses(Properties props) {
		String beanClassesPropValue = props.getProperty(ResponseGroupConsts.PROP_RESPONSE_GROUP_BEAN_CLASSES);
		if (beanClassesPropValue == null) {
			throw new RuntimeException("Property \"" + ResponseGroupConsts.PROP_RESPONSE_GROUP_BEAN_CLASSES + "\" not found.");
		}
		String[] beanClassesStrs = beanClassesPropValue.split(",");
		List<Class<?>> beanClasses = new ArrayList<Class<?>>(beanClassesStrs.length);
		for (String clazzStr : beanClassesStrs) {
			try {
				Class<?> clazz = Class.forName(clazzStr);
				beanClasses.add(clazz);
			} catch (ClassNotFoundException ex) {
				logger.error("Unnable to load class: " + clazzStr, ex);
			}
		}
		return beanClasses;
	}
	
	private void resolveHttpMethods(Properties props) {
		String httpMethodsPropValue = props.getProperty(ResponseGroupConsts.HTTP_METHODS);
		if (StringUtils.isNotEmpty(httpMethodsPropValue)) {
			List<String> httpMethods = new ArrayList<String>();
			String[] httpMethodsArray = httpMethodsPropValue.split(",");
			for (String m : httpMethodsArray) {
				httpMethods.add(m);
			}
			this.rgConfigMgr.setHttpMethods(httpMethods);
		}
	}
	
	private void resolveMultiRGsPerDomainSupported(Properties props) {
		Boolean explicit = isPropertyMatched(props.getProperty(ResponseGroupConsts.MULTI_RGS_PER_DOMAIN_SUPPORTED), Boolean.toString(false));
		if (explicit != null) {
			this.rgConfigMgr.setMultiRGsPerDomainSupported(explicit);
		}
	}
	
	private static Boolean isPropertyMatched(String propValue, String explicit) {
		if (StringUtils.isNotEmpty(propValue)) {
			if (explicit.equals(propValue) || explicit.equals(propValue.toLowerCase())) {
				return Boolean.TRUE;
			} else {
				return Boolean.FALSE;
			}
		}
		return null;
	}

}
