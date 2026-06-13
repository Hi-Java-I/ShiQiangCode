package com.drstrong.health.cure.dto;

import cn.hutool.core.date.DateTime;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.Date;

/**
 * @Author zth
 * @Date 2025/01/23/16:44
 */
@Data
@Accessors(chain = true)
public class BasicReserveInfo {
    private Long reserveId;
    private String patientName;
    private Date reserveDate;
    private String reserveSn;
    private Integer createdAccountType;
    private Long nextReserveId;
}
