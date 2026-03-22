package izh.services.resgroup.model;

import java.util.HashSet;
import java.util.Set;

import javax.xml.bind.annotation.XmlTransient;

import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.codehaus.jackson.annotate.JsonIgnore;

import izh.commons.identification.AbstractBaseModel;

/**
 * 
 * @author yzhu02
 *
 */
public class ResponseGroup extends AbstractBaseModel {

	private String domain;
	private String name;
	
	protected ResponseGroup() {
	}

	protected ResponseGroup(String domain, String name) {
		this.domain = domain;
		this.name = name;
	}
	
	public String getDomain() {
		return domain;
	}
	public void setDomain(String domain) {
		this.domain = domain;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}

	@JsonIgnore
	@XmlTransient
	@Override
	protected Object[] getPrimaryKeyFields() {
		return new Object[] {domain, name};
	}

	@JsonIgnore
	@XmlTransient
	@Override
	public String[][] getToStringFields() {
		return new String[][] {
				{"domain", domain},
				{"name", name}
		};
	}

	public static ResponseGroup parse(String rgStr) {
		return parse(rgStr, null);
	}

	public static ResponseGroup parse(String rgStr, String alternateDomain) {
		String[] domainAndRG = rgStr.split("\\.|:", 2);
		if (domainAndRG.length > 1) {
			String domain = domainAndRG[0];
			String rgName = domainAndRG[1];
			if (StringUtils.isNotEmpty(rgName)) {
				return new ResponseGroup(domain, rgName);
			} else {
				throw new RuntimeException("Invalid response group format! Must be [domain].[responseGroup] or [domain]:[responseGroup]");
			}
		} else if (domainAndRG.length == 1 && StringUtils.isNotEmpty(alternateDomain)) {
			String rgName = domainAndRG[0];
			return new ResponseGroup(alternateDomain, rgName);
		} else {
			throw new RuntimeException("Invalid response group string: " + rgStr + ", missing domain.");
		}
	}

	public static Set<ResponseGroup> parse(String[] rgStrs) {
		return parse(rgStrs, null);
	}

	public static Set<ResponseGroup> parse(String[] rgStrs, String alternateDomain) {
		Set<ResponseGroup> rgSet = new HashSet<ResponseGroup>();
		if (ArrayUtils.isNotEmpty(rgStrs)) {
			for (String rgStr : rgStrs) {
				ResponseGroup rg = parse(rgStr, alternateDomain);
				if (rg != null) {
					rgSet.add(rg);
				}
			}
		}
		return rgSet;
	}
}
