package izh.services.resgroup.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import javax.xml.bind.annotation.XmlTransient;

import org.codehaus.jackson.annotate.JsonIgnore;

import izh.commons.identification.AbstractBaseModel;

/**
 * 
 * @author yzhu02
 *
 */
public class BeanRGConf extends AbstractBaseModel {

	private Class<?> beanClass;

	private String domain;
	private ResponseGroup defaultRG;
	private Map<String, PropertyRGConf> propertyRGConfs;

	public BeanRGConf(Class<?> beanClass) {
		this.beanClass = beanClass;
	}

	public Class<?> getBeanClass() {
		return beanClass;
	}
	public void setClass(Class<?> beanClass) {
		this.beanClass = beanClass;
	}
	public String getDomain() {
		return domain;
	}
	public void setDomain(String domain) {
		this.domain = domain;
	}
	public ResponseGroup getDefaultRG() {
		return defaultRG;
	}
	public void setDefaultRG(ResponseGroup defaultRG) {
		this.defaultRG = defaultRG;
	}
	public Map<String, PropertyRGConf> getPropertyRGConfs() {
		return propertyRGConfs;
	}
	public void setPropertyRGConfs(Map<String, PropertyRGConf> propertyRGConfs) {
		this.propertyRGConfs = propertyRGConfs;
	}
	
	@JsonIgnore
	@XmlTransient
	@Override
	protected Object[] getPrimaryKeyFields() {
		return new Object[] {beanClass};
	}
	
	@JsonIgnore
	@XmlTransient
	@Override
	public String[][] getToStringFields() {
		return new String[][] {
				{"beanClass", String.valueOf(beanClass)}
		};
	}

	public PropertyRGConf addPropertyRGConf(String propName, Set<ResponseGroup> responseGroups, boolean nestedElemFilterEnabled) {
		PropertyRGConf propertyRGConf = new PropertyRGConf(beanClass, propName, responseGroups);
		propertyRGConf.setNestedElemFilterEnabled(nestedElemFilterEnabled);
		if (propertyRGConfs == null) {
			propertyRGConfs = new HashMap<String, PropertyRGConf>();
		}
		propertyRGConfs.put(propName, propertyRGConf);
		return propertyRGConf;
	}
}
