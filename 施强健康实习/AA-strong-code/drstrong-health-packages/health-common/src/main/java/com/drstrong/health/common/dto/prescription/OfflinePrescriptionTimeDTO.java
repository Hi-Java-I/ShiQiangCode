package com.drstrong.health.common.dto.prescription;

import lombok.Data;

import java.time.LocalDate;

/**
 * 线下处方时间DTO
 */
@Data
public class OfflinePrescriptionTimeDTO {
   private String serialNumber;

   private LocalDate purchaseTime;

   private Integer medicineCycle;

    private LocalDate endTime;

    public LocalDate getEndTime() {
        return purchaseTime!=null&&medicineCycle!=null?purchaseTime.plusDays(medicineCycle):null;
    }
}
