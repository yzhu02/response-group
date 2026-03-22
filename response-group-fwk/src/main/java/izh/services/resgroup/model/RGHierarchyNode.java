package izh.services.resgroup.model;

import javax.xml.bind.annotation.XmlTransient;

import org.codehaus.jackson.annotate.JsonIgnore;

import izh.commons.identification.AbstractBaseModel;

/**
 * 
 * @author yzhu02
 *
 */
public class RGHierarchyNode extends AbstractBaseModel {

	private ResponseGroup responseGroup;
	private RGHierarchyNode parent = null;
	private RGHierarchyNode child = null;

	public RGHierarchyNode(ResponseGroup responseGroup) {
		this.responseGroup = responseGroup;
	}
	
	public ResponseGroup getResponseGroup() {
		return responseGroup;
	}
	public RGHierarchyNode getParent() {
		return parent;
	}
	public void setParent(RGHierarchyNode parent) {
		this.parent = parent;
		parent.child = this;
	}
	public RGHierarchyNode getChild() {
		return child;
	}
	public void setChild(RGHierarchyNode child) {
		this.child = child;
		child.parent = this;
	}

	@JsonIgnore
	@XmlTransient
	@Override
	protected Object[] getPrimaryKeyFields() {
		return new Object[] {responseGroup};
	}

	@JsonIgnore
	@XmlTransient
	@Override
	public String[][] getToStringFields() {
		return new String[][] {
				{"responseGroup", String.valueOf(responseGroup)}
		};
	}
}
