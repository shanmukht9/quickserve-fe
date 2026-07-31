package com.quickserve.application.dto;

public class CartItemRequest {

    private String offeringId;
    private String offeringName;
    private String offeringExtraLabel;
    private String extraId;   // nullable
    private int quantity;

    public String getOfferingId() { return offeringId; }
    public String getExtraId() { return extraId; }
    public int getQuantity() { return quantity; }
    public String getOfferingName(){ return offeringName;}
    public String getOfferingExtraLabel(){ return offeringExtraLabel;}
}