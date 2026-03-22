package izh.services.commons.utils;

import java.beans.PropertyDescriptor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 
 * @author yzhu02
 *
 */
public class Nullifier {

	private static final Logger logger = LoggerFactory.getLogger(Nullifier.class);

	public static void nullifyByIncludes(Object bean, Collection<String> inclPropNames) {
		if (CollectionUtils.isEmpty(inclPropNames)) {
			return;
		}
		PropertyDescriptor[] propDescs = PropertyUtils.getPropertyDescriptors(bean);
		if (ArrayUtils.isEmpty(propDescs)) {
			return;
		}
		Map<String, Set<String>> mapPropNameToAttrKeys = prepareMapPropNameToAttrKeys(inclPropNames);
		for (PropertyDescriptor pd : propDescs) {
			if (isPropertyModifiable(pd)) {
				String propName = pd.getName();
				Class<?> propType = pd.getPropertyType();
				boolean filteredByMap = false;
				if (Map.class.isAssignableFrom(propType)) {
					Set<String> mapPropAttrKeys = mapPropNameToAttrKeys.get(propName);
					if (CollectionUtils.isNotEmpty(mapPropAttrKeys)) {
						filterMapByIncludes(bean, propName, mapPropAttrKeys);
						filteredByMap = true;
					}
				}
				if (filteredByMap == false && !inclPropNames.contains(propName)) {
					setProperty(bean, propName, null);
				}
			}
		}
	}
	
	public static void nullifyByExcludes(Object bean, Collection<String> exclPropNames) {
		if (CollectionUtils.isEmpty(exclPropNames)) {
			return;
		}
		PropertyDescriptor[] propDescs = PropertyUtils.getPropertyDescriptors(bean);
		if (ArrayUtils.isEmpty(propDescs)) {
			return;
		}
		Map<String, Set<String>> mapPropNameToAttrKeys = prepareMapPropNameToAttrKeys(exclPropNames);
		for (PropertyDescriptor pd : propDescs) {
			if (isPropertyModifiable(pd)) {
				String propName = pd.getName();
				Class<?> propType = pd.getPropertyType();
				if (Map.class.isAssignableFrom(propType)) {
					Set<String> mapPropAttrKeys = mapPropNameToAttrKeys.get(propName);
					if (CollectionUtils.isNotEmpty(mapPropAttrKeys)) {
						filterMapByExcludes(bean, propName, mapPropAttrKeys);
					}
				}
				if (exclPropNames.contains(propName)) {
					setProperty(bean, propName, null);
				}
			}
		}
	}

	private static Map<String, Set<String>> prepareMapPropNameToAttrKeys(Collection<String> propNames) {
		Map<String, Set<String>> mapPropNameToAttrKeys = new HashMap<String, Set<String>>();
		if (CollectionUtils.isEmpty(propNames)) {
			return mapPropNameToAttrKeys;
		}
		for (String propName : propNames) {
			String[] mapPropNameAndAttrKeyEntry = asMapPropNameAndAttrKey(propName);
			if (mapPropNameAndAttrKeyEntry != null) {
				Set<String> attrKeys = mapPropNameToAttrKeys.get(mapPropNameAndAttrKeyEntry[0]);
				if (attrKeys == null) {
					attrKeys = new HashSet<String>();
					mapPropNameToAttrKeys.put(mapPropNameAndAttrKeyEntry[0], attrKeys);
				}
				attrKeys.add(mapPropNameAndAttrKeyEntry[1]);
			}
		}
		return mapPropNameToAttrKeys;
	}

	private static boolean isPropertyModifiable(PropertyDescriptor propDesc) {
		String propName = propDesc.getName();
		if ("class".equals(propName) || "declaringClass".equals(propName)) {
			return false;
		}
		Class<?> propType = propDesc.getPropertyType();
		if (propType.isPrimitive()) {
			return false;
		}
		if (propDesc.getWriteMethod() == null) {
			return false;
		}
		return true;
	}

	private static String[] asMapPropNameAndAttrKey(String propName) {
		int inx = propName.indexOf("[");
		if (inx > 0) {
			String[] entry = new String[2];
			entry[0] = propName.substring(0, inx);
			entry[1] = propName.substring(inx + 1, propName.length() - 1);
			return entry;
		} else {
			return null;
		}
	}

	private static void filterMapByIncludes(Object bean, String propName, Set<String> mapPropAttrKeysToIncl) {
		@SuppressWarnings("unchecked")
		Map<Object, Object> mapProp = (Map<Object, Object>) getProperty(bean, propName);
		if (mapProp == null) {
			logger.warn("Map property: " + propName + " is null.");
		} else {
			List<Object> keysToRemove = new ArrayList<Object>();
			for (Map.Entry<Object, Object> entry : mapProp.entrySet()) {
				if (!mapPropAttrKeysToIncl.contains(entry.getKey().toString())) {
					keysToRemove.add(entry.getKey());
				}
			}
			if (CollectionUtils.isNotEmpty(keysToRemove)) {
				for (Object key : keysToRemove) {
					mapProp.remove(key);
				}
			}
		}
	}
	
	private static void filterMapByExcludes(Object bean, String propName, Set<String> mapPropAttrKeysToExcl) {
		@SuppressWarnings("unchecked")
		Map<Object, Object> mapProp = (Map<Object, Object>) getProperty(bean, propName);
		if (mapProp == null) {
			logger.warn("Map property: " + propName + " is null.");
		} else {
			List<Object> keysToRemove = new ArrayList<Object>();
			for (Map.Entry<Object, Object> entry : mapProp.entrySet()) {
				if (mapPropAttrKeysToExcl.contains(entry.getKey().toString())) {
					keysToRemove.add(entry.getKey());
				}
			}
			if (CollectionUtils.isNotEmpty(keysToRemove)) {
				for (Object key : keysToRemove) {
					mapProp.remove(key);
				}
			}
		}
	}
	
	private static Object getProperty(Object bean, String propName) {
		try {
			return PropertyUtils.getProperty(bean, propName);
		} catch (Exception ex) {
			logger.error("Failed to read property: " + propName, ex);
		}
		return null;
	}
	
	private static void setProperty(Object bean, String propName, Object propValue) {
		try {
			PropertyUtils.setProperty(bean, propName, propValue);
		} catch (Exception ex) {
			logger.error("Failed to write property: " + propName, ex);
		}
    }
}
