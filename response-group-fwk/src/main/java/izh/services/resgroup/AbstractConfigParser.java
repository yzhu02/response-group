package izh.services.resgroup;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import izh.commons.beans.meta.BeanMetaUtils;
import izh.services.resgroup.helper.RGAnnotationHelper;
import izh.services.resgroup.model.BeanRGConf;
import izh.services.resgroup.model.RGHierarchyNode;
import izh.services.resgroup.model.ResponseGroup;

/**
 * 
 * @author yzhu02
 *
 */
abstract class AbstractConfigParser {

	private static final Logger logger = LoggerFactory.getLogger(AbstractConfigParser.class);
	
	protected ResponseGroupConfigManager rgConfigMgr;
	
	public AbstractConfigParser(ResponseGroupConfigManager rgConfigMgr) {
		this.rgConfigMgr = rgConfigMgr;
	}

	public abstract void load(String configLocation);
	
	protected boolean extract(List<Class<?>> beanClasses) {
		boolean extracted = false;
		if (CollectionUtils.isNotEmpty(beanClasses)) {
			long t0 = System.currentTimeMillis();
			Set<Class<?>> calculatedClasses = new HashSet<Class<?>>();
			for (Class<?> beanClass : beanClasses) {
				extracted = extractRGs(beanClass, calculatedClasses);
			}
			if (logger.isDebugEnabled()) {
				long t1 = System.currentTimeMillis();
				logger.debug("It took " + (t1 - t0) + " mills to extract bean classes: " + beanClasses);
			}
		}
		return extracted;
	}

	protected boolean extract(Class<?> beanClass) {
		if (beanClass != null) {
			long t0 = System.currentTimeMillis();
			Set<Class<?>> calculatedClasses = new HashSet<Class<?>>();
			boolean extractedRGs = extractRGs(beanClass, calculatedClasses);
			if (logger.isDebugEnabled()) {
				long t1 = System.currentTimeMillis();
				logger.debug("It took " + (t1 - t0) + " mills to extract recursively for bean class " + beanClass);
			}
			return extractedRGs;
		}
		return false;
	}
	
	protected boolean extractRGs(Class<?> beanClass, Set<Class<?>> calculatedClasses) {
		if (RGAnnotationHelper.isNoneRGAnnotatable(beanClass)) {
			return false;
		}
		if (calculatedClasses.contains(beanClass)) {
			return false;
		}
		ResponseGroupDef rgDefAnno = RGAnnotationHelper.extractResponseGroupDef(beanClass);
		if (rgDefAnno == null) {
			return false;
		}
		if (StringUtils.isNotEmpty(rgDefAnno.hierarchy())) {
			parseRGHierarchy(rgDefAnno.domain(), rgDefAnno.hierarchy());
		}
		BeanRGConf beanRGConf = this.rgConfigMgr.beanRGConfMap.get(beanClass);
		if (beanRGConf == null) {
			beanRGConf = parseBeanRGConf(rgDefAnno);
			this.rgConfigMgr.beanRGConfMap.put(beanClass, beanRGConf);
		}
		PropertyDescriptor[] propDescriptors = PropertyUtils.getPropertyDescriptors(beanClass);
		calculatedClasses.add(beanClass);
		for (PropertyDescriptor pd : propDescriptors) {
			if (!"class".equals(pd.getName())) {
				RequiredBy requiredByAnno = RGAnnotationHelper.extractRequiredBy(beanClass, pd);
				if (requiredByAnno != null && ArrayUtils.isNotEmpty(requiredByAnno.responseGroups())) {
					Set<ResponseGroup> responseGroups = ResponseGroup.parse(requiredByAnno.responseGroups(), beanRGConf.getDomain());
					beanRGConf.addPropertyRGConf(pd.getName(), responseGroups, requiredByAnno.nestedElemFilterEnabled());
				}
				Class<?> propType = pd.getPropertyType();
				Method readMethod = pd.getReadMethod();
				if (Collection.class.isAssignableFrom(propType)) {
					Class<?> elemClass = BeanMetaUtils.introElemClass(readMethod);
					if (elemClass != null) {
						extractRGs(elemClass,calculatedClasses);
					}
				} else if (propType.isArray()) {
					Class<?> elemClass = propType.getComponentType();
					extractRGs(elemClass, calculatedClasses);
				} else if (Map.class.isAssignableFrom(propType)) {
					Class<?> valClass = BeanMetaUtils.introMapValueClass(readMethod);
					if (valClass != null) {
						extractRGs(valClass, calculatedClasses);
					}
				} else {
					extractRGs(propType, calculatedClasses);
				}
			}
		}
		return true;
	}

	protected void parseRGHierarchy(String domain, String hierarchyStr) {
		if (StringUtils.isEmpty(domain) || StringUtils.isEmpty(hierarchyStr)) {
			return;
		}
		RGHierarchyNode rgHierarchyNode = this.rgConfigMgr.domainRGHierarchyMap.get(domain);
		if (rgHierarchyNode != null) {
			return; //only the first one get effected
		}
		List<ResponseGroup> rgs = null;
		if (hierarchyStr.indexOf('>') >= 0) {
			rgs = parseHierarchyRGsWithAngleBracket(domain, hierarchyStr);
		} else if (hierarchyStr.indexOf('{') >= 0) {
			rgs = parseHierarchyRGsWithCurlyBrace(domain, hierarchyStr);
		}
		if (CollectionUtils.isNotEmpty(rgs)) {
			ResponseGroup rootRG = rgs.get(0);
			RGHierarchyNode rootRGNode = new RGHierarchyNode(rootRG);
			this.rgConfigMgr.domainRGHierarchyMap.put(domain, rootRGNode);
			this.rgConfigMgr.allRGHierarchyMap.put(rootRG, rootRGNode);
			if (rgs.size() > 1) {
				RGHierarchyNode parent = rootRGNode;
				for (int i=1; i<rgs.size(); ++i) {
					ResponseGroup rg = rgs.get(i);
					RGHierarchyNode node = new RGHierarchyNode(rg);
					node.setParent(parent);
					this.rgConfigMgr.allRGHierarchyMap.put(rg, node);
					parent = node;
				}
			}
		}
	}
	
	private static List<ResponseGroup> parseHierarchyRGsWithAngleBracket(String domain, String hierarchyStr) {
		List<ResponseGroup> rgs = new ArrayList<ResponseGroup>();
		String[] rgNames = hierarchyStr.split("\\>");
		if (rgNames != null && rgNames.length > 0) {
			for (String rgName : rgNames) {
				ResponseGroup rg = ResponseGroup.parse(rgName, domain);
				rgs.add(rg);
			}
		}
		return rgs;
	}
	
	private static List<ResponseGroup> parseHierarchyRGsWithCurlyBrace(String domain, String hierarchyStr) {
		List<ResponseGroup> responseGroups = new ArrayList<ResponseGroup>();
		parseHierarchyRGsWithCurlyBrace(domain, hierarchyStr, responseGroups);
		return responseGroups;
	}
	
	private static void parseHierarchyRGsWithCurlyBrace(String domain, String hierarchyStr, List<ResponseGroup> responseGroups) {
		int beginInx = hierarchyStr.indexOf("{");
		int endInx = hierarchyStr.lastIndexOf("}");
		if (beginInx > 0 && endInx > 0) {
			String rgName = hierarchyStr.substring(0, beginInx);
			ResponseGroup rg = ResponseGroup.parse(rgName, domain);
			responseGroups.add(rg);
			String descendantStr = hierarchyStr.substring(beginInx + 1, endInx);
			if (StringUtils.isNotEmpty(descendantStr)) {
				parseHierarchyRGsWithCurlyBrace(domain, descendantStr, responseGroups);
			}
		} else {
			ResponseGroup rg = ResponseGroup.parse(hierarchyStr, domain);
			responseGroups.add(rg);
		}
	}
	
	private BeanRGConf parseBeanRGConf(ResponseGroupDef rgDefAnno) {
		BeanRGConf beanRGConf = new BeanRGConf(rgDefAnno.getClass());
		beanRGConf.setDomain(rgDefAnno.domain());
		if (StringUtils.isNotEmpty(rgDefAnno.defaultRG())) {
			beanRGConf.setDefaultRG(ResponseGroup.parse(rgDefAnno.defaultRG(), rgDefAnno.domain()));
		}
		return beanRGConf;
	}

}
