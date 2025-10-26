package com.SLIIT.apartment_sales_system.dto;

import com.SLIIT.apartment_sales_system.modal.BookingStatus;

import java.time.LocalDateTime;

public class BookingResponse {
    private Long id;
    private Long propertyId;
    private String propertyTitle;
    private String propertyLocation;
    private String buyerEmail;
    private String buyerName;
    private LocalDateTime requestedTime;
    private LocalDateTime confirmedTime;
    private BookingStatus status;
    private String notes;

    // Default constructor
    public BookingResponse() {}

    // Constructor with all fields
    public BookingResponse(Long id, Long propertyId, String propertyTitle, String propertyLocation, 
                          String buyerEmail, String buyerName, LocalDateTime requestedTime, 
                          LocalDateTime confirmedTime, BookingStatus status, String notes) {
        this.id = id;
        this.propertyId = propertyId;
        this.propertyTitle = propertyTitle;
        this.propertyLocation = propertyLocation;
        this.buyerEmail = buyerEmail;
        this.buyerName = buyerName;
        this.requestedTime = requestedTime;
        this.confirmedTime = confirmedTime;
        this.status = status;
        this.notes = notes;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
    }

    public String getPropertyTitle() {
        return propertyTitle;
    }

    public void setPropertyTitle(String propertyTitle) {
        this.propertyTitle = propertyTitle;
    }

    public String getPropertyLocation() {
        return propertyLocation;
    }

    public void setPropertyLocation(String propertyLocation) {
        this.propertyLocation = propertyLocation;
    }

    public String getBuyerEmail() {
        return buyerEmail;
    }

    public void setBuyerEmail(String buyerEmail) {
        this.buyerEmail = buyerEmail;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
    }

    public LocalDateTime getRequestedTime() {
        return requestedTime;
    }

    public void setRequestedTime(LocalDateTime requestedTime) {
        this.requestedTime = requestedTime;
    }

    public LocalDateTime getConfirmedTime() {
        return confirmedTime;
    }

    public void setConfirmedTime(LocalDateTime confirmedTime) {
        this.confirmedTime = confirmedTime;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
