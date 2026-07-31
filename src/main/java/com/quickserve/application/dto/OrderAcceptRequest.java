package com.quickserve.application.dto;

import com.quickserve.domain.entity.Action;

import java.time.LocalDateTime;

public class OrderAcceptRequest {
    private String jobId;
    private String partnerId;
    private Action action;
    private LocalDateTime requestedTime;

    public String getJobId() {
        return jobId;
    }

    public String getPartnerId() { return partnerId;}

    public Action getAction() {
        return action;
    }

    public LocalDateTime getRequestedTime() {
        return requestedTime;
    }
}
