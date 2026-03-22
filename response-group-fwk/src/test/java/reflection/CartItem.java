package reflection;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 * 
 * @author yzhu02
 * 
 */
@XmlType(namespace = "izh.services.cart")
@XmlRootElement(name = "cartItem")
public class CartItem {

	private String id;

	private BigDecimal quantity = BigDecimal.ZERO;

	private String productItem;

	private String unitOfMeasure = "EACH";

	private Map<String, String> customAttributes;

	private String unitPricingInfo;
	
	private String lineItemPricingInfo;

	private String emailDeliveryAddress;

	private String giftMessage;

	private String giftRegistry;

	private String affiliate;

	private Date sortTime;

	private BigDecimal savings;

	private BigDecimal perSavings;

	private BigDecimal costBeforeSavings;

	private String carePlan;	

	private String defaultedFulfillmentOption;

	private String defaultedShipMethod;

	private String defaultedStoreFrontId;

	private Date lastUpdatedTime;

	public void setId(String id) {
		this.id = id;
	}
	
	public String getId() {
		return this.id;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public String getProductItem() {
		return productItem;
	}

	public void setProductItem(String productItem) {
		this.productItem = productItem;
	}

	public String getUnitOfMeasure() {
		return unitOfMeasure;
	}

	public void setUnitOfMeasure(String unitOfMeasure) {
		this.unitOfMeasure = unitOfMeasure;
	}

	public Map<String, String> getCustomAttributes() {
		return customAttributes;
	}

	public void setCustomAttributes(Map<String, String> customAttributes) {
		this.customAttributes = customAttributes;
	}

	public String getEmailDeliveryAddress() {
		return emailDeliveryAddress;
	}

	public void setEmailDeliveryAddress(String emailDeliveryAddress) {
		this.emailDeliveryAddress = emailDeliveryAddress;
	}

	public String getGiftMessage() {
		return giftMessage;
	}

	public void setGiftMessage(String giftMessage) {
		this.giftMessage = giftMessage;
	}

	public Date getSortTime() {
		return sortTime;
	}

	public void setSortTime(Date sortTime) {
		this.sortTime = sortTime;
	}

	public String getGiftRegistry() {
		return giftRegistry;
	}

	public void setGiftRegistry(String giftRegistry) {
		this.giftRegistry = giftRegistry;
	}

	public BigDecimal getPercentageSaved() {
		return perSavings;
	}

	public void setPercentageSaved(BigDecimal perSavings) {
		this.perSavings = perSavings;
	}

	public BigDecimal getItemSavings() {
		return savings;
	}

	public void setItemSavings(BigDecimal savings) {
		this.savings = savings;
	}

	public BigDecimal getCostBeforeSavings() {
		return costBeforeSavings;
	}

	public void setCostBeforeSavings(BigDecimal costBeforeSavings) {
		this.costBeforeSavings = costBeforeSavings;
	}

	public String getAffiliate() {
		return affiliate;
	}

	public void setAffiliate(String affiliate) {
		this.affiliate = affiliate;
	}
	
	public String getLineItemPricingInfo() {
		return lineItemPricingInfo;
	}

	public void setLineItemPricingInfo(String lineItemPricingInfo) {
		this.lineItemPricingInfo = lineItemPricingInfo;
	}
    
	public String getUnitPricingInfo() {
		return unitPricingInfo;
	}

	public void setUnitPricingInfo(String unitPricingInfo) {
		this.unitPricingInfo = unitPricingInfo;
	}

	public String getCarePlan() {
		return carePlan;
	}

	public void setCarePlan(String carePlan) {
		this.carePlan = carePlan;
	}

	public String getDefaultedFulfillmentOption() {
		return defaultedFulfillmentOption;
	}

	public void setDefaultedFulfillmentOption(
			String defaultedFulfillmentOption) {
		this.defaultedFulfillmentOption = defaultedFulfillmentOption;
	}

	public String getDefaultedShipMethod() {
		return defaultedShipMethod;
	}

	public void setDefaultedShipMethod(String defaultedShipMethod) {
		this.defaultedShipMethod = defaultedShipMethod;
	}

	public String getDefaultedStoreFrontId() {
		return defaultedStoreFrontId;
	}

	public void setDefaultedStoreFrontId(String defaultedStoreFrontId) {
		this.defaultedStoreFrontId = defaultedStoreFrontId;
	}

	public Date getLastUpdatedTime() {
		return lastUpdatedTime;
	}

	public void setLastUpdatedTime(Date lastUpdatedTime) {
		this.lastUpdatedTime = lastUpdatedTime;
	}
}
