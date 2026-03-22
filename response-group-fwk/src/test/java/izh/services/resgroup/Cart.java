package izh.services.resgroup;

import java.io.Serializable;
import java.util.Date;

/**
 * 
 * @author yzhu02
 * 
 */
@ResponseGroupDef(domain="cart", defaultRG="full", hierarchy="full>mini>count")
public class Cart implements Serializable {
	private static final long serialVersionUID = -1618104810372378336L;

	private String id;
	private Integer cartItemCount;
	private String currencyCode;
	private Date createdTime;
	private Date modifiedTime;
	private String postalCode;

	public Cart() {
	}

	public Cart(String cartId) {
		this.id = cartId;
	}

	@RequiredBy(responseGroups={"*"})
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	@RequiredBy(responseGroups={"full", "mini", "count"})
	public Integer getCartItemCount() {
		return cartItemCount;
	}

	public void setCartItemCount(Integer cartItemCount) {
		this.cartItemCount = cartItemCount;
	}

//	@RequiredBy(responseGroups={"full", "mini"})
//	public List<CartItem> getCartItems() {
//		return cartItems;
//	}
//
//	public void setCartItems(List<CartItem> cartItems) {
//		this.cartItems = cartItems;
//	}

	@RequiredBy(responseGroups={"full"})
	public String getCurrencyCode() {
		return currencyCode;
	}

	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}

	@RequiredBy(responseGroups={"full"})
	public Date getCreatedTime() {
		return createdTime;
	}

	public void setCreatedTime(Date createdTime) {
		this.createdTime = createdTime;
	}

	@RequiredBy(responseGroups={"full"})
	public Date getModifiedTime() {
		return modifiedTime;
	}

	public void setModifiedTime(Date modifiedTime) {
		this.modifiedTime = modifiedTime;
	}
	
	@RequiredBy(responseGroups={"full"})
	public String getPostalCode() {
		return postalCode;
	}

	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}

}
