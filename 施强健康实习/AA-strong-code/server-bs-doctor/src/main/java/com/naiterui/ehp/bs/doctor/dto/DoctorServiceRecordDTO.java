package com.naiterui.ehp.bs.doctor.dto;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.concurrent.ThreadLocalRandom;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoctorServiceRecordDTO implements Serializable {

    private static final long serialVersionUID = -7812691669227566637L;

    private Long doctorId;

    private Long ucDoctorId;

    private Long ucPatientId;

    private Long patientId;

    private Integer serviceType;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate serviceDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate pushDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate statisticsDate;

    private String month;

    public void fillPushDate() {
        if (ObjectUtil.isNotNull(this.serviceDate)) {
            this.pushDate = generateRandomDate(this.serviceDate);
        }
        if (CharSequenceUtil.isNotEmpty(this.month)) {
            YearMonth yearMonth = YearMonth.parse(this.month);
            LocalDate firstDay = yearMonth.atDay(1);
            this.statisticsDate = firstDay;
        }
    }

    private static LocalDate generateRandomDate(LocalDate serviceDate) {
        if (ObjectUtil.isNotNull(serviceDate)) {
            int randomOffset = -ThreadLocalRandom.current().nextInt(1, 3);
            LocalDate newDate = serviceDate.plusDays(randomOffset);
            if (!newDate.getMonth().equals(serviceDate.getMonth()) || newDate.getYear() != serviceDate.getYear()) {
                newDate = LocalDate.of(serviceDate.getYear(), serviceDate.getMonth(), serviceDate.getDayOfMonth());
            }
            return newDate;
        }
        return null;
    }
}
