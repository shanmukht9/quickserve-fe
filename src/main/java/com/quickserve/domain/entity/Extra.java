package com.quickserve.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Extra {

    private final String id;
    private final String label;
    private final int price;
    private final int duration;

    public Extra(String id, String label, int price, int duration) {
        this.id = id;
        this.label = label;
        this.price = price;
        this.duration = duration;
    }

    public String getId() { return id; }
    public String getLabel() { return label; }
    public int getPrice() { return price; }
    public int getDuration() { return duration; }
}