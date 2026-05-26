package com.homework.leave.dto;

import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class ReturnRequestForm {

    private boolean delayed;

    private LocalDate delayedReturnDate;

    @Size(max = 100, message = "返校理由不能超过100字")
    private String reason;

    public boolean isDelayed() {
        return delayed;
    }

    public void setDelayed(boolean delayed) {
        this.delayed = delayed;
    }

    public LocalDate getDelayedReturnDate() {
        return delayedReturnDate;
    }

    public void setDelayedReturnDate(LocalDate delayedReturnDate) {
        this.delayedReturnDate = delayedReturnDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
