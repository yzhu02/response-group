package izh.services.resgroup.model;

import java.util.Set;

import javax.xml.bind.annotation.XmlTransient;

import org.codehaus.jackson.annotate.JsonIgnore;

import izh.commons.identification.AbstractBaseModel;

/**
 * 
 * @author yzhu02
 *
 */
public class PropertyRGConf extends AbstractBaseModel {

	private Class<?> beanClass;
	private String propertyName;
	private Set<ResponseGroup> responseGroups;
	private Boolean nestedElemFilterEnabled = true;

	PropertyRGConf(Class<?> beanClass, String propertyName, Set<ResponseGroup> responseGroups) {
		this.beanClass = beanClass;
		this.propertyName = propertyName;
		this.responseGroups = responseGroups;
	}

	public String getPropertyName() {
		return propertyName;
	}
	public void setPropertyName(String propertyName) {
		this.propertyName = propertyName;
	}
	public Set<ResponseGroup> getResponseGroups() {
		return responseGroups;
	}
	public void setResponseGroups(Set<ResponseGroup> responseGroups) {
		this.responseGroups = responseGroups;
	}
	public boolean isNestedElemFilterEnabled() {
		return nestedElemFilterEnabled;
	}
	public void setNestedElemFilterEnabled(boolean nestedElemFilterEnabled) {
		this.nestedElemFilterEnabled = nestedElemFilterEnabled;
	}

	@JsonIgnore
	@XmlTransient
	@Override
	protected Object[] getPrimaryKeyFields() {
		return new Object[] {beanClass, propertyName};
	}
	
	@JsonIgnore
	@XmlTransient
	@Override
	public String[][] getToStringFields() {
		return new String[][] {
				{"beanClass", String.valueOf(beanClass)},
				{"propertyName", propertyName}
		};
	}
}
