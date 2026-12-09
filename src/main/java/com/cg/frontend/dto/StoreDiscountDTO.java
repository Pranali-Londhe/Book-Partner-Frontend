package com.cg.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StoreDiscountDTO {

    private String discounttype;
    private Integer lowqty;
    private Integer highqty;
    private BigDecimal discount;

    @JsonProperty("stor_id")
    private String storId;

    @JsonProperty("stor_name")
    private String storName;

    private String city;
    private String state;

    public StoreDiscountDTO() {}

    public String getDiscounttype() { return discounttype; }
    public void setDiscounttype(String discounttype) { this.discounttype = discounttype; }

    public Integer getLowqty() { return lowqty; }
    public void setLowqty(Integer lowqty) { this.lowqty = lowqty; }

    public Integer getHighqty() { return highqty; }
    public void setHighqty(Integer highqty) { this.highqty = highqty; }

    public BigDecimal getDiscount() { return discount; }
    public void setDiscount(BigDecimal discount) { this.discount = discount; }

    public String getStorId() { return storId; }
    public void setStorId(String storId) { this.storId = storId; }

    public String getStorName() { return storName; }
    public void setStorName(String storName) { this.storName = storName; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
}