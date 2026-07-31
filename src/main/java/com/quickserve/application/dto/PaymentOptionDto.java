package com.quickserve.application.dto;

public class PaymentOptionDto {


    private String code;
    private String displayName;
    private boolean enabled;

    public PaymentOptionDto() {
    }

    public PaymentOptionDto(
            String code,
            String displayName,
            boolean enabled
    ) {
        this.code = code;
        this.displayName = displayName;
        this.enabled = enabled;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }


}
