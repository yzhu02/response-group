package izh.services.resgroup;

import java.beans.PropertyDescriptor;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.ObjectUtils;
import org.apache.commons.lang.SerializationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import izh.commons.beans.meta.BeanMetaUtils;
import izh.services.resgroup.helper.Intro;
import izh.services.resgroup.helper.RGAnnotationHelper;
import izh.services.resgroup.model.BeanRGConf;
import izh.services.resgroup.model.PropertyRGConf;
import izh.services.resgroup.model.RGHierarchyNode;
import izh.services.resgroup.model.ResponseGroup;

/**
 * The class to filter given bean object based on given annotations.
 * The unmatched fields will be set to null.
 * 
 * @author yzhu02
 *
 */
public class ResponseGroupModelFilter<T> {
	private static final Logger logger = LoggerFactory.getLogger(ResponseGroupModelFilter.class);

	private ResponseGroupConfigManager rgConfigMgr = null;
	
	public ResponseGroupModelFilter(ResponseGroupConfigManager rgConfigMgr) {
		this.rgConfigMgr = rgConfigMgr;
	}
	
	public static class CLONER<T> extends ResponseGroupModelFilter<T> {
		public CLONER(ResponseGroupConfigManager rgConfigMgr) {
			super(rgConfigMgr);
		}
		@Override
		protected Object getDeepClonedBean(Object srcBean) {
			if (srcBean instanceof Serializable) {
				return SerializationUtils.clone((Serializable) srcBean);
			}
			return null;
		}
		@Override
		protected Object prepareTodoBean(Object bean, boolean cloned) {
			if (cloned == false) {
				try {
					return BeanUtils.cloneBean(bean);
				} catch (IllegalAccessException ex) {
					throw new RuntimeException("Failed to shallow clone source bean: " + bean, ex);
				} catch (InstantiationException ex) {
					throw new RuntimeException("Failed to shallow clone source bean: " + bean, ex);
				} catch (InvocationTargetException ex) {
					throw new RuntimeException("Failed to shallow clone source bean: " + bean, ex);
				} catch (NoSuchMethodException ex) {
					throw new RuntimeException("Failed to shallow clone source bean: " + bean, ex);
				}
			}
			return bean;
		}
	}

	/**
	 * Perform filter on given bean object per given response groups.
	 * 
	 * @param srcBean the bean object to be filtered
	 * @param rgStrs the response groups to indicate how to filter
	 * @return filtered bean object
	 */
	@SuppressWarnings("unchecked")
	public T filter(T srcBean, String[] rgStrs) {
		if (this.rgConfigMgr.getFilterMode() == FilterMode.PREDEFINED) {
			return srcBean;
		}
		if (rgStrs == null) {
			rgStrs = getDefaultRgParamStrs();
		}
		if (rgStrs == null) {
			return srcBean;
		}
		
		T filteredBean = null;
		long t0 = System.currentTimeMillis();
		Set<ResponseGroup> requestedRGs = ResponseGroup.parse(rgStrs);
		Set<Object> calculatedBeans = new HashSet<Object>();
		Object destBean = getDeepClonedBean(srcBean);
		if (destBean != null) {
			filteredBean = (T) filterBeanPerAnnotation(destBean, requestedRGs, calculatedBeans, true);
		} else {
			filteredBean = (T) filterBeanPerAnnotation(srcBean, requestedRGs, calculatedBeans, false);
		}
		long t1 = System.currentTimeMillis();
		logger.debug("It took " + (t1 - t0) + " ms for response group filtering");
		return filteredBean;
	}
	
	private String[] getDefaultRgParamStrs() {
		String[] rgStrs = null;
		Set<ResponseGroup> defaultRGs = rgConfigMgr.getAllDefaultRGs();
		if (defaultRGs != null && !defaultRGs.isEmpty()) {
			rgStrs = new String[defaultRGs.size()];
			int inx = 0;
			for (ResponseGroup rg : defaultRGs) {
				rgStrs[inx] = rg.getDomain() + "." + rg.getName();
				inx++;
			}
		}
		return rgStrs;
	}

	protected Object getDeepClonedBean(Object srcBean) {
		return null;
	}
	
	protected Object prepareTodoBean(Object bean, boolean cloned) {
		return bean;
	}
	
	private Object filterBeanPerAnnotation(Object bean, Set<ResponseGroup> requestedRGs, Set<Object> calculatedBeans, boolean cloned) {
		if (bean == null) {
			return bean;
		}
		Class<?> beanClass = bean.getClass();
		bean = prepareTodoBean(bean, cloned);
		if (RGAnnotationHelper.isNoneRGAnnotatable(beanClass)) {
			return bean;
		}
		if (!calculatedBeans.contains(bean)) {

//			ResponseGroupDef responseGroupDefAnno = ResponseGroupAnnoHelper.extractResponseGroupDef(beanClass);
//			if (responseGroupDefAnno == null) {
//				logger.error("Cannot figure out associated response group definition for class: " + beanClass);
//			} else {
//				PropertyDescriptor[] propDescriptors = PropertyUtils.getPropertyDescriptors(beanClass);
//				for (PropertyDescriptor pd : propDescriptors) {
//					if (!"class".equals(pd.getName()) && !"declaringClass".equals(pd.getName())) {
//						refineProperty(pd, bean, responseGroupDefAnno.domain(), requestedRGs, calculatedBeans, cloned);
//					}
//				}
//			}
			
			BeanRGConf beanRGConf = rgConfigMgr.getBeanRGConf(beanClass);
			if (beanRGConf == null) {
				logger.warn("Cannot figure out associated response group definition for class: " + beanClass);
			} else {
				PropertyDescriptor[] propDescriptors = PropertyUtils.getPropertyDescriptors(beanClass);
				for (PropertyDescriptor pd : propDescriptors) {
					if (!"class".equals(pd.getName()) && !"declaringClass".equals(pd.getName())) {
						PropertyRGConf propRGConf = rgConfigMgr.getPropertyRGConf(beanClass, pd.getName());
						refineProperty(pd, bean, propRGConf, requestedRGs, calculatedBeans, cloned);
					}
				}
			}

			calculatedBeans.add(bean);
		}
		return bean;
	}

	private boolean shouldResetNull(Set<ResponseGroup> configuredRGs, Set<ResponseGroup> requestedRGs) {
		for (ResponseGroup annotatedRG : configuredRGs) {
			if ("*".equals(annotatedRG.getName())) {
				return false;
			}
			for (ResponseGroup requestedRG : requestedRGs) {
				if (ObjectUtils.equals(annotatedRG, requestedRG)) {
					return false;
				}
				if (isRequestedRGBiggerOrEqual(annotatedRG, requestedRG)) {
					return false;
				}
			}
		}
		return true;
	}
	
	private boolean isRequestedRGBiggerOrEqual(ResponseGroup annotatedRG, ResponseGroup requestedRG) {
		RGHierarchyNode rgHierarchyNode = rgConfigMgr.getResponseGroupHierarchy(annotatedRG);
		while (rgHierarchyNode != null) {
			if (ObjectUtils.equals(rgHierarchyNode.getResponseGroup(), requestedRG)) {
				return true;
			}
			rgHierarchyNode = rgHierarchyNode.getParent();
		}
		return false;
	}

//	private void refineProperty(PropertyDescriptor propDesc, Object bean, String annotatedClassLevelDomain, Set<ResponseGroup> requestedRGs, Set<Object> calculatedBeans, boolean cloned) {
//		String propName = propDesc.getName();
//		boolean reseted = false;
//		RequiredBy requiredByAnno = ResponseGroupAnnoHelper.extractRequiredBy(bean.getClass(), propDesc);
//		if (requiredByAnno != null) {
//			Set<ResponseGroup> annotatedRGs = ResponseGroup.parse(requiredByAnno.responseGroups(), annotatedClassLevelDomain);
//			if (shouldResetNull(annotatedRGs, requestedRGs)) {
//				resetPropertyToNull(bean, propName);
//				reseted = true;
//			}
//		}
//		if (!reseted) {
//			Class<?> propType = propDesc.getPropertyType();
//			if (propType.isArray() && isNestedElemFilterApplied(requiredByAnno, propDesc)) {
//				refineArrayProperty(propDesc, bean, requestedRGs, calculatedBeans, cloned);
//			} else if (List.class.isAssignableFrom(propType) && isNestedElemFilterApplied(requiredByAnno, propDesc)) {
//				refineListProperty(propDesc, bean, requestedRGs, calculatedBeans, cloned);
//			} else if (Set.class.isAssignableFrom(propType) && isNestedElemFilterApplied(requiredByAnno, propDesc)) {
//				refineSetProperty(propDesc, bean, requestedRGs, calculatedBeans, cloned);
//			} else if (Map.class.isAssignableFrom(propType) && isNestedElemFilterApplied(requiredByAnno, propDesc)) {
//				refineMapProperty(propDesc, bean, requestedRGs, calculatedBeans, cloned);
//			} else {
//				ResponseGroupDef propResponseGroupDefAnno = ResponseGroupAnnoHelper.extractResponseGroupDef(propType);
//				if (propResponseGroupDefAnno != null) {
//					Object prop = getProperty(bean, propName);
//					if (prop != null) {
//						Object refinedProp = filterBeanPerAnnotation(prop, requestedRGs, calculatedBeans, cloned);
//						if (refinedProp != prop) {
//							setProperty(bean, propName, refinedProp);
//						}
//					}
//				}
//			}
//		}
//	}

	private void refineProperty(PropertyDescriptor propDesc, Object bean, PropertyRGConf propRGConf, Set<ResponseGroup> requestedRGs, Set<Object> calculatedBeans, boolean cloned) {
		String propName = propDesc.getName();
		boolean reseted = false;
		if (propRGConf != null) {
			Set<ResponseGroup> configuredrGs = propRGConf.getResponseGroups();
			if (shouldResetNull(configuredrGs, requestedRGs)) {
				resetPropertyToNull(bean, propName);
				reseted = true;
			}
		}
		if (!reseted) {
			Class<?> propType = propDesc.getPropertyType();
			if (propType.isArray() && isNestedElemFilterApplied(propRGConf, propDesc)) {
				refineArrayProperty(propDesc, bean, requestedRGs, calculatedBeans, cloned);
			} else if (List.class.isAssignableFrom(propType) && isNestedElemFilterApplied(propRGConf, propDesc)) {
				refineListProperty(propDesc, bean, requestedRGs, calculatedBeans, cloned);
			} else if (Set.class.isAssignableFrom(propType) && isNestedElemFilterApplied(propRGConf, propDesc)) {
				refineSetProperty(propDesc, bean, requestedRGs, calculatedBeans, cloned);
			} else if (Map.class.isAssignableFrom(propType) && isNestedElemFilterApplied(propRGConf, propDesc)) {
				refineMapProperty(propDesc, bean, requestedRGs, calculatedBeans, cloned);
			} else {
				BeanRGConf propBeanRGConf = rgConfigMgr.getBeanRGConf(propType);
				if (propBeanRGConf != null) {
					Object prop = getProperty(bean, propName);
					if (prop != null) {
						Object refinedProp = filterBeanPerAnnotation(prop, requestedRGs, calculatedBeans, cloned);
						if (refinedProp != prop) {
							setProperty(bean, propName, refinedProp);
						}
					}
				}
			}
		}
	}

//	private boolean isNestedElemFilterApplied(RequiredBy requiredByAnno, PropertyDescriptor propDesc) {
//		if (requiredByAnno != null) {
//			return requiredByAnno.nestedElemFilterEnabled();
//		} else {
//			ResponseGroupDef elemResponseGroupDef = null;
//			Class<?> propType = propDesc.getPropertyType();
//			if (propType.isArray()) {
//				elemResponseGroupDef = ResponseGroupAnnoHelper.extractResponseGroupDef(propType.getComponentType());
//			} else if (Collection.class.isAssignableFrom(propType)) {
//				Method getterMethod = propDesc.getReadMethod();
//				Class<?> elemClass = BeanMetaUtils.introElemClass(getterMethod);
//				elemResponseGroupDef = ResponseGroupAnnoHelper.extractResponseGroupDef(elemClass);
//			} else if (Map.class.isAssignableFrom(propType)) {
//				Method getterMethod = propDesc.getReadMethod();
//				Class<?> mapValueClass = BeanMetaUtils.introMapValueClass(getterMethod);
//				elemResponseGroupDef = ResponseGroupAnnoHelper.extractResponseGroupDef(mapValueClass);
//			}
//			return elemResponseGroupDef != null;
//		}
//	}
	
	private boolean isNestedElemFilterApplied(PropertyRGConf propRGConf, PropertyDescriptor propDesc) {
		BeanRGConf propElemBeanRGConf = null;
		Class<?> propType = propDesc.getPropertyType();
		if (propType.isArray()) {
			Class<?> elemType = propType.getComponentType();
			propElemBeanRGConf = rgConfigMgr.getBeanRGConf(elemType);
			if (propElemBeanRGConf == null) {
				return false;
			}
			if (propRGConf != null && !propRGConf.isNestedElemFilterEnabled()) {
				return false;
			}
			if (elemType != null) {
				return Intro.isFilterIntrospectable(elemType);
			}
		} else if (Collection.class.isAssignableFrom(propType)) {
			Method getterMethod = propDesc.getReadMethod();
			Class<?> elemType = BeanMetaUtils.introElemClass(getterMethod);
			propElemBeanRGConf = rgConfigMgr.getBeanRGConf(elemType);
			if (propElemBeanRGConf == null) {
				return false;
			}
			if (propRGConf != null && !propRGConf.isNestedElemFilterEnabled()) {
				return false;
			}
			if (elemType != null) {
				return Intro.isFilterIntrospectable(elemType);
			}
		} else if (Map.class.isAssignableFrom(propType)) {
			Method getterMethod = propDesc.getReadMethod();
			Class<?> mapValueType = BeanMetaUtils.introMapValueClass(getterMethod);
			propElemBeanRGConf = rgConfigMgr.getBeanRGConf(mapValueType);
			if (propElemBeanRGConf == null) {
				return false;
			}
			if (propRGConf != null && !propRGConf.isNestedElemFilterEnabled()) {
				return false;
			}
			if (mapValueType != null) {
				return Intro.isFilterIntrospectable(mapValueType);
			}
		}
		
		if (!Intro.isFilterIntrospectable(propType)) {
			return false;
		}
		if (propRGConf != null) {
			return propRGConf.isNestedElemFilterEnabled();
		}
		return true;
	}
	
	private static void resetPropertyToNull(Object bean, String propName) {
		setProperty(bean, propName, null);
	}

	private static Object getProperty(Object bean, String propName) {
		try {
			return PropertyUtils.getProperty(bean, propName);
		} catch (IllegalAccessException ex) {
			logger.error("Failed to read property: " + propName, ex);
		} catch (InvocationTargetException ex) {
			logger.error("Failed to read property: " + propName, ex);
		} catch (NoSuchMethodException ex) {
			logger.error("Failed to read property: " + propName, ex);
		}
		return null;
	}

	private static void setProperty(Object bean, String propName, Object propValue) {
		try {
			PropertyUtils.setProperty(bean, propName, propValue);
		} catch (IllegalAccessException ex) {
			logger.error("Failed to write property: " + propName, ex);
		} catch (InvocationTargetException ex) {
			logger.error("Failed to write property: " + propName, ex);
		} catch (NoSuchMethodException ex) {
			logger.error("Failed to write property: " + propName, ex);
		}
    }

	private void refineArrayProperty(PropertyDescriptor pd, Object bean, Set<ResponseGroup> requestedRGs, Set<Object> calculatedBeans, boolean cloned) {
		Object[] propArray = (Object[]) getProperty(bean, pd.getName());
		if (ArrayUtils.isNotEmpty(propArray)) {
			for (int i=0; i<propArray.length; ++i) {
				if (propArray[i] != bean) {
					propArray[i] = filterBeanPerAnnotation(propArray[i], requestedRGs, calculatedBeans, cloned);
				}
			}
		}
	}

	@SuppressWarnings("unchecked")
	private void refineListProperty(PropertyDescriptor pd, Object bean, Set<ResponseGroup> requestedRGs, Set<Object> calculatedBeans, boolean cloned) {
		List<Object> propList = (List<Object>) getProperty(bean, pd.getName());
		if (propList != null) {
			ListIterator<Object> listIter = propList.listIterator();
			if (propList instanceof ImmutableList) {
				List<Object> copiedPropList = new ArrayList<Object>();
				while (listIter.hasNext()) {
					Object elem = listIter.next();
					if (elem != bean) {
						Object refinedElem = filterBeanPerAnnotation(elem, requestedRGs, calculatedBeans, cloned);
						copiedPropList.add(refinedElem);
					}
				}
				setProperty(bean, pd.getName(), copiedPropList);
			} else {
				while (listIter.hasNext()) {
					Object elem = listIter.next();
					if (elem != bean) {
						Object refinedElem = filterBeanPerAnnotation(elem, requestedRGs, calculatedBeans, cloned);
						listIter.set(refinedElem);
					}
				}
			}
		}
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private void refineSetProperty(PropertyDescriptor pd, Object bean, Set<ResponseGroup> requestedRGs, Set<Object> calculatedBeans, boolean cloned) {
		Set<Object> propSet = (Set<Object>) getProperty(bean, pd.getName());
		if (propSet != null) {
			Set<Object> refinedPropSet = null;
			try {
				refinedPropSet = propSet.getClass().newInstance();
			} catch (Exception e) {
			}
			if (refinedPropSet == null) {
				if (propSet instanceof ImmutableSet) {
					refinedPropSet = new HashSet<Object>();
				} else if (propSet instanceof SortedSet) {
					refinedPropSet = new TreeSet();
				} else {
					refinedPropSet = new HashSet<Object>();
				}
			}
			for (Object elem : propSet) {
				if (elem != bean) {
					Object refinedElem = filterBeanPerAnnotation(elem, requestedRGs, calculatedBeans, cloned);
					refinedPropSet.add(refinedElem);
				}
			}
			setProperty(bean, pd.getName(), refinedPropSet);
		}
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private void refineMapProperty(PropertyDescriptor pd, Object bean, Set<ResponseGroup> requestedRGs, Set<Object> calculatedBeans, boolean cloned) {
		Map<Object, Object> propMap = (Map<Object, Object>) getProperty(bean, pd.getName());
		if (propMap != null) {
			Map<Object, Object> refinedPropMap = null;
			try {
				refinedPropMap = propMap.getClass().newInstance();
			} catch (Exception e) {
			}
			if (refinedPropMap == null) {
				if (propMap instanceof ImmutableMap) {
					refinedPropMap = new HashMap();
				} else if (propMap instanceof SortedMap) {
					refinedPropMap = new TreeMap();
				} else {
					refinedPropMap = new HashMap();
				}
			}
			for (Map.Entry<Object, Object> entry : propMap.entrySet()) {
				Object key = entry.getKey();
				Object val = entry.getValue();
				if (key != bean && key != null && val != bean && val != null) {
					Object refinedKey = filterBeanPerAnnotation(key, requestedRGs, calculatedBeans, cloned);
					Object refinedVal = filterBeanPerAnnotation(val, requestedRGs, calculatedBeans, cloned);
					refinedPropMap.put(refinedKey, refinedVal);
				}
			}
			setProperty(bean, pd.getName(), refinedPropMap);
		}
	}
}
