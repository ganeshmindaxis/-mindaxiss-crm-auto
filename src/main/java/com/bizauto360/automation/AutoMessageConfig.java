package com.bizauto360.automation;

import java.time.LocalDateTime;

import com.bizauto360.tenant.Tenant;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "auto_message_configs")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AutoMessageConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false, unique = true)
    private Tenant tenant;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "incoming_enabled", nullable = false)
    private boolean incomingEnabled = true;

    @Column(name = "outgoing_enabled", nullable = false)
    private boolean outgoingEnabled = false;

    @Column(name = "missed_enabled", nullable = false)
    private boolean missedEnabled = true;

    @Column(name = "preferred_channel", nullable = false, length = 20)
    private String preferredChannel = "WHATSAPP"; // WHATSAPP, SMS, BOTH

    @Column(name = "missed_call_template", columnDefinition = "TEXT")
    private String missedCallTemplate = "Namaste {NAME}! We noticed we missed your call at {BUSINESS_NAME}. How can we assist you today? View our digital profile & catalog here: {CARD_LINK}";

    @Column(name = "incoming_call_template", columnDefinition = "TEXT")
    private String incomingCallTemplate = "Thank you for connecting with {BUSINESS_NAME}, {NAME}! It was a pleasure speaking with you. Explore our full business catalog, portfolio, and digital card: {CARD_LINK}";

    @Column(name = "outgoing_call_template", columnDefinition = "TEXT")
    private String outgoingCallTemplate = "Hi {NAME}, thank you for your time on our call! As discussed with {BUSINESS_NAME}, here are our quick business details and catalog: {CARD_LINK}";

    @Column(name = "off_hours_template", columnDefinition = "TEXT")
    private String offHoursTemplate = "Hello {NAME}! Thank you for contacting {BUSINESS_NAME}. Our office is currently closed (Working Hours: {HOURS}). We have noted your request and will reach out first thing in the morning! Explore our catalog: {CARD_LINK}";

    @Column(name = "digital_card_enabled", nullable = false)
    private boolean digitalCardEnabled = true;

    @Column(name = "google_review_link", length = 500)
    private String googleReviewLink;

    @Column(name = "catalog_pdf_url", length = 500)
    private String catalogPdfUrl;

    @Column(name = "website_url", length = 500)
    private String websiteUrl;

    @Column(name = "repeat_interval_hours", nullable = false)
    private int repeatIntervalHours = 24;

    @Column(name = "business_hours_start", length = 10)
    private String businessHoursStart = "09:00";

    @Column(name = "business_hours_end", length = 10)
    private String businessHoursEnd = "19:00";

    @Column(name = "business_days", length = 50)
    private String businessDays = "MON,TUE,WED,THU,FRI,SAT";

    @Column(name = "blocked_numbers", columnDefinition = "TEXT")
    private String blockedNumbers;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Tenant getTenant() { return tenant; }
    public void setTenant(Tenant tenant) { this.tenant = tenant; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public boolean isIncomingEnabled() { return incomingEnabled; }
    public void setIncomingEnabled(boolean incomingEnabled) { this.incomingEnabled = incomingEnabled; }

    public boolean isOutgoingEnabled() { return outgoingEnabled; }
    public void setOutgoingEnabled(boolean outgoingEnabled) { this.outgoingEnabled = outgoingEnabled; }

    public boolean isMissedEnabled() { return missedEnabled; }
    public void setMissedEnabled(boolean missedEnabled) { this.missedEnabled = missedEnabled; }

    public String getPreferredChannel() { return preferredChannel; }
    public void setPreferredChannel(String preferredChannel) { this.preferredChannel = preferredChannel; }

    public String getMissedCallTemplate() { return missedCallTemplate; }
    public void setMissedCallTemplate(String missedCallTemplate) { this.missedCallTemplate = missedCallTemplate; }

    public String getIncomingCallTemplate() { return incomingCallTemplate; }
    public void setIncomingCallTemplate(String incomingCallTemplate) { this.incomingCallTemplate = incomingCallTemplate; }

    public String getOutgoingCallTemplate() { return outgoingCallTemplate; }
    public void setOutgoingCallTemplate(String outgoingCallTemplate) { this.outgoingCallTemplate = outgoingCallTemplate; }

    public String getOffHoursTemplate() { return offHoursTemplate; }
    public void setOffHoursTemplate(String offHoursTemplate) { this.offHoursTemplate = offHoursTemplate; }

    public boolean isDigitalCardEnabled() { return digitalCardEnabled; }
    public void setDigitalCardEnabled(boolean digitalCardEnabled) { this.digitalCardEnabled = digitalCardEnabled; }

    public String getGoogleReviewLink() { return googleReviewLink; }
    public void setGoogleReviewLink(String googleReviewLink) { this.googleReviewLink = googleReviewLink; }

    public String getCatalogPdfUrl() { return catalogPdfUrl; }
    public void setCatalogPdfUrl(String catalogPdfUrl) { this.catalogPdfUrl = catalogPdfUrl; }

    public String getWebsiteUrl() { return websiteUrl; }
    public void setWebsiteUrl(String websiteUrl) { this.websiteUrl = websiteUrl; }

    public int getRepeatIntervalHours() { return repeatIntervalHours; }
    public void setRepeatIntervalHours(int repeatIntervalHours) { this.repeatIntervalHours = repeatIntervalHours; }

    public String getBusinessHoursStart() { return businessHoursStart; }
    public void setBusinessHoursStart(String businessHoursStart) { this.businessHoursStart = businessHoursStart; }

    public String getBusinessHoursEnd() { return businessHoursEnd; }
    public void setBusinessHoursEnd(String businessHoursEnd) { this.businessHoursEnd = businessHoursEnd; }

    public String getBusinessDays() { return businessDays; }
    public void setBusinessDays(String businessDays) { this.businessDays = businessDays; }

    public String getBlockedNumbers() { return blockedNumbers; }
    public void setBlockedNumbers(String blockedNumbers) { this.blockedNumbers = blockedNumbers; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
