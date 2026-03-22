package reflection;

import java.beans.PropertyDescriptor;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import org.apache.commons.beanutils.PropertyUtils;

public class NullifyTest {

	public static void main(String[] args) throws Exception {
		int n=2;
		
		Cart[] carts1 = new Cart[n];
		for (int i=0; i<n; ++i) {
			Cart cart = createCart("X");
			carts1[i] = cart;
		}
		
		Cart[] carts2 = new Cart[n];
		for (int i=0; i<n; ++i) {
			Cart cart = createCart("Y");
			carts2[i] = cart;
		}
		
		Cart[] carts3 = new Cart[n];
		for (int i=0; i<n; ++i) {
			Cart cart = createCart("Y");
			carts3[i] = cart;
		}

		testNullifyByExplicitSet(carts1);
		
		System.out.println("\n Before propertyDescriptors loaded: ");
		testNullifyByReflection(carts2);
		
		System.out.println("\n After propertyDescriptors loaded: ");
		testNullifyByReflection(carts3);
		
	}
	
	static void testNullifyByReflection(Cart[] carts) throws Exception {
		for (int i=0; i<carts.length; ++i) {
			long t0 = System.nanoTime();
			setNullByReflection(carts[i]);
			long t1 = System.nanoTime();
			System.out.println("REFLECTION took " + (t1 - t0) + " ns.");
		}
	}
	
	static void testNullifyByExplicitSet(Cart[] carts) throws Exception {
		for (int i=0; i<carts.length; ++i) {
			long t0 = System.nanoTime();
			setPropsNull(carts[i]);
			long t1 = System.nanoTime();
			System.out.println("EXPLICIT SET took " + (t1 - t0) + " ns.");
		}
	}
	
	@SuppressWarnings("unchecked")
	static void setNullByReflection(Cart cart) throws Exception {
//		List<PropertyDescriptor> propDescs = BeanMetaUtils.getPropertyDescriptors(Cart.class);
		PropertyDescriptor[] propDescs = PropertyUtils.getPropertyDescriptors(Cart.class);
//		BeanInfo cartBeanInfo = Introspector.getBeanInfo(Cart.class);
//		PropertyDescriptor[] propDescs = cartBeanInfo.getPropertyDescriptors();
		
		for (PropertyDescriptor propDesc : propDescs) {
			String propName = propDesc.getName();
			if (!"class".equals(propName) && !"declaringClass".equals(propName)) {
				if ("cartItems".equals(propName)) {
					List<CartItem> cartItems = (List<CartItem>) getProperty(cart, "cartItems");
					for (CartItem cartItem : cartItems) {
//						List<PropertyDescriptor> cartItemsPropDescs = BeanMetaUtils.getPropertyDescriptors(CartItem.class);
						PropertyDescriptor[] cartItemsPropDescs = PropertyUtils.getPropertyDescriptors(CartItem.class);
//						BeanInfo cartItemBeanInfo = Introspector.getBeanInfo(CartItem.class);
//						PropertyDescriptor[] cartItemsPropDescs = cartItemBeanInfo.getPropertyDescriptors();
						
						for (PropertyDescriptor cartItemPropDesc : cartItemsPropDescs) {
							String cartItemPropName = cartItemPropDesc.getName();
							if (!"class".equals(cartItemPropName) && !"declaringClass".equals(cartItemPropName)) {
								setProperty(cartItem, cartItemPropName, null);
							}
						}
					}
				} else {
					setProperty(cart, propName, null);
				}
			}
		}
	}
	
	private static Object getProperty(Object bean, String propName) throws Exception {
		return PropertyUtils.getProperty(bean, propName);
    }
	
	private static void setProperty(Object bean, String propName, Object propValue) throws Exception {
		PropertyUtils.setProperty(bean, propName, propValue);
    }

	static Cart createCart(String id) {
		Cart cart = new Cart();
		cart.setId(id);
		cart.setCustomer("customer");
		cart.setTenantId(0);
		cart.setVerticalId(0);
		cart.setLocaleId("eng_USA");
		cart.setCartType("customer");
		cart.setItemCount(new BigDecimal(2));
		cart.setCurrencyCode("USD");
		cart.setCartLocation("Sunnyvale CA, USA");
		
		List<CartItem> cartItems = new ArrayList<CartItem>();
		CartItem cartItem1 = createCartItem("A");
		CartItem cartItem2 = createCartItem("B");
		cartItems.add(cartItem1);
		cartItems.add(cartItem2);
		cart.setCartItems(cartItems);
		
		return cart;
	}
	
	static CartItem createCartItem(String id) {
		CartItem cartItem = new CartItem();
		cartItem.setId(id);
		cartItem.setQuantity(new BigDecimal(1));
		cartItem.setProductItem("iPad 4 128GB");
		cartItem.setUnitOfMeasure("EACH");
		cartItem.setCustomAttributes(new HashMap<String, String>());
		cartItem.setUnitPricingInfo("$500.00");
		cartItem.setLineItemPricingInfo("$500.00");
		cartItem.setEmailDeliveryAddress("yz@wm.com");
		cartItem.setGiftMessage("I love u baby");
		cartItem.setGiftRegistry("baby gift");
		cartItem.setAffiliate("affilliate");
		cartItem.setSortTime(new Date());
		cartItem.setItemSavings(new BigDecimal(200.0));
		cartItem.setPercentageSaved(new BigDecimal(20));
		cartItem.setCostBeforeSavings(new BigDecimal(799));
		cartItem.setCarePlan("3 years warranty");
		cartItem.setDefaultedFulfillmentOption("S2H");
		cartItem.setDefaultedShipMethod("VALUE");
		cartItem.setDefaultedStoreFrontId("0");
		cartItem.setLastUpdatedTime(new Date());
		return cartItem;
	}


	static void setPropsNull(Cart cart) {
		cart.setId(null);
		cart.setCustomer(null);
		cart.setTenantId(null);
		cart.setVerticalId(null);
		cart.setLocaleId(null);
		cart.setCartType(null);
		cart.setItemCount(null);
		cart.setCurrencyCode(null);
		cart.setCartLocation(null);
		
		List<CartItem> cartItems = cart.getCartItems();
		for (CartItem cartItem : cartItems) {
			setCartItemPropsNull(cartItem);
		}
	}
	
	static void setCartItemPropsNull(CartItem cartItem) {
		cartItem.setId(null);
		cartItem.setQuantity(null);
		cartItem.setProductItem(null);
		cartItem.setUnitOfMeasure(null);
		cartItem.setCustomAttributes(null);
		cartItem.setUnitPricingInfo(null);
		cartItem.setLineItemPricingInfo(null);
		cartItem.setEmailDeliveryAddress(null);
		cartItem.setGiftMessage(null);
		cartItem.setGiftRegistry(null);
		cartItem.setAffiliate(null);
		cartItem.setSortTime(null);
		cartItem.setItemSavings(null);
		cartItem.setPercentageSaved(null);
		cartItem.setCostBeforeSavings(null);
		cartItem.setCarePlan(null);
		cartItem.setDefaultedFulfillmentOption(null);
		cartItem.setDefaultedShipMethod(null);
		cartItem.setDefaultedStoreFrontId(null);
		cartItem.setLastUpdatedTime(null);
	}
}
