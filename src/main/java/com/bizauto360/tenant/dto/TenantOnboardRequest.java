package com.bizauto360.tenant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TenantOnboardRequest {

    // Business details
    @NotBlank(message = "Business name is required")
    @Size(max = 200, message = "Business name cannot exceed 200 characters")
    private String businessName;

    @NotBlank(message = "Business slug is required")
    @Size(min = 3, max = 150, message = "Slug must be between 3 and 150 characters")
    private String slug;

    private String businessType;
    private String industry;
    private String businessPhone;
    private String businessEmail;
    private String addressLine1;
    private String city;
    private String state;
    private String pincode;

    // Owner account details
    private String firstName;
    private String lastName;
    private String ownerName;

    @NotBlank(message = "Owner email is required")
    @Email(message = "Must be a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private String phone;

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getBusinessType() {
        return businessType != null ? businessType : industry;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getBusinessPhone() {
        return businessPhone != null ? businessPhone : phone;
    }

    public void setBusinessPhone(String businessPhone) {
        this.businessPhone = businessPhone;
    }

    public String getBusinessEmail() {
        return businessEmail != null ? businessEmail : email;
    }

    public void setBusinessEmail(String businessEmail) {
        this.businessEmail = businessEmail;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getFirstName() {
        if (firstName != null && !firstName.trim().isEmpty()) {
            return firstName.trim();
        }
        if (ownerName != null && !ownerName.trim().isEmpty()) {
            String[] parts = ownerName.trim().split("\\s+", 2);
            return parts[0];
        }
        return "Owner";
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        if (lastName != null && !lastName.trim().isEmpty()) {
            return lastName.trim();
        }
        if (ownerName != null && !ownerName.trim().isEmpty()) {
            String[] parts = ownerName.trim().split("\\s+", 2);
            if (parts.length > 1) {
                return parts[1];
            }
        }
        return null;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
        if (ownerName != null && !ownerName.trim().isEmpty()) {
            String[] parts = ownerName.trim().split("\\s+", 2);
            if (this.firstName == null || this.firstName.trim().isEmpty()) {
                this.firstName = parts[0];
            }
            if ((this.lastName == null || this.lastName.trim().isEmpty()) && parts.length > 1) {
                this.lastName = parts[1];
            }
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
