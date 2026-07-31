package com.quickserve.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "general_data")
public class GeneralDataEntity {

    @Id
    @Column(name = "data_key", nullable = false)
    private String key;

    @Column(name = "value", columnDefinition = "TEXT")
    private String value;

    public GeneralDataEntity() {
    }

    public GeneralDataEntity(
            String key,
            String value
    ) {
        this.key = key;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public void setKey(
            String key
    ) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(
            String value
    ) {
        this.value = value;
    }
}
