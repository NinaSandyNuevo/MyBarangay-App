package com.example.mybarangay;

public class Booking {
    private String bookingId;
    private String workerId;
    private String workerUserId;
    private String workerName;
    private String clientId;
    private String clientName;
    private String skill;
    private String date;
    private String timeSlot;
    private String address;
    private String notes;
    private String status;
    private String rejectionReason;
    private long createdAt;
    private long updatedAt;
    private String historyRole;

    public Booking() {}


    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getWorkerId() { return workerId; }
    public void setWorkerId(String workerId) { this.workerId = workerId; }

    public String getWorkerUserId() { return workerUserId; }
    public void setWorkerUserId(String workerUserId) { this.workerUserId = workerUserId; }

    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getSkill() { return skill; }
    public void setSkill(String skill) { this.skill = skill; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public long getCreatedAt() { return createdAt; }



    public String getBookerName() {
        return clientName;
    }

    public String getBookerContact() {

        return workerName != null ? workerName : "N/A";
    }

    public String getSelectedTime() {
        return date != null ? date : "N/A";
    }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }


    public String getHistoryRole() { return historyRole; }
    public void setHistoryRole(String historyRole) { this.historyRole = historyRole; }
}