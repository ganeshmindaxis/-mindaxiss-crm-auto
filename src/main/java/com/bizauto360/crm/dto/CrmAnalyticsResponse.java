package com.bizauto360.crm.dto;

import java.math.BigDecimal;

public class CrmAnalyticsResponse {

    private long totalCustomers;
    private long totalLeads;
    private long newLeads;
    private long wonLeads;
    private long totalDeals;
    private BigDecimal totalDealValue = BigDecimal.ZERO;
    private long pendingTasks;
    private long completedTasks;

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public long getTotalLeads() {
        return totalLeads;
    }

    public void setTotalLeads(long totalLeads) {
        this.totalLeads = totalLeads;
    }

    public long getNewLeads() {
        return newLeads;
    }

    public void setNewLeads(long newLeads) {
        this.newLeads = newLeads;
    }

    public long getWonLeads() {
        return wonLeads;
    }

    public void setWonLeads(long wonLeads) {
        this.wonLeads = wonLeads;
    }

    public long getTotalDeals() {
        return totalDeals;
    }

    public void setTotalDeals(long totalDeals) {
        this.totalDeals = totalDeals;
    }

    public BigDecimal getTotalDealValue() {
        return totalDealValue;
    }

    public void setTotalDealValue(BigDecimal totalDealValue) {
        this.totalDealValue = totalDealValue;
    }

    public long getPendingTasks() {
        return pendingTasks;
    }

    public void setPendingTasks(long pendingTasks) {
        this.pendingTasks = pendingTasks;
    }

    public long getCompletedTasks() {
        return completedTasks;
    }

    public void setCompletedTasks(long completedTasks) {
        this.completedTasks = completedTasks;
    }
}
