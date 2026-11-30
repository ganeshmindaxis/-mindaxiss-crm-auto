package com.bizauto360.call;

import java.time.LocalDateTime;

import com.bizauto360.crm.Customer;
import com.bizauto360.device.Device;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.user.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "call_events")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CallEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "tenant", "assignedUser"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id")
    private Device device;

    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "tenant", "password"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "tenant"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @Column(name = "call_type", nullable = false, length = 30)
    private String callType;

    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds = 0;

    @Column(name = "call_timestamp", nullable = false)
    private LocalDateTime callTimestamp;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "followup_created", nullable = false)
    private boolean followupCreated = false;

    @Column(name = "ai_summary", columnDefinition = "TEXT")
    private String aiSummary;

    @Column(name = "ai_sentiment", length = 50)
    private String aiSentiment;

    @Column(name = "suggested_stage", length = 50)
    private String suggestedStage;

    @Column(name = "ai_next_action", length = 255)
    private String aiNextAction;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @jakarta.persistence.Transient
    private String autoReplySms;

    @jakarta.persistence.Transient
    private Boolean sendSimSms;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public void setTenant(Tenant tenant) {
        this.tenant = tenant;
    }

    public Device getDevice() {
        return device;
    }

    public void setDevice(Device device) {
        this.device = device;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getCallType() {
        return callType;
    }

    public void setCallType(String callType) {
        this.callType = callType;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public LocalDateTime getCallTimestamp() {
        return callTimestamp;
    }

    public void setCallTimestamp(LocalDateTime callTimestamp) {
        this.callTimestamp = callTimestamp;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isFollowupCreated() {
        return followupCreated;
    }

    public void setFollowupCreated(boolean followupCreated) {
        this.followupCreated = followupCreated;
    }

    public boolean isAutoFollowUpSent() {
        return followupCreated;
    }

    public void setAutoFollowUpSent(boolean autoFollowUpSent) {
        this.followupCreated = autoFollowUpSent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getAiSummary() {
        return aiSummary;
    }

    public void setAiSummary(String aiSummary) {
        this.aiSummary = aiSummary;
    }

    public String getAiSentiment() {
        return aiSentiment;
    }

    public void setAiSentiment(String aiSentiment) {
        this.aiSentiment = aiSentiment;
    }

    public String getSuggestedStage() {
        return suggestedStage;
    }

    public void setSuggestedStage(String suggestedStage) {
        this.suggestedStage = suggestedStage;
    }

    public String getAiNextAction() {
        return aiNextAction;
    }

    public void setAiNextAction(String aiNextAction) {
        this.aiNextAction = aiNextAction;
    }

    public String getAutoReplySms() {
        return autoReplySms;
    }

    public void setAutoReplySms(String autoReplySms) {
        this.autoReplySms = autoReplySms;
    }

    public Boolean getSendSimSms() {
        return sendSimSms;
    }

    public void setSendSimSms(Boolean sendSimSms) {
        this.sendSimSms = sendSimSms;
    }
}
