package com.drstrong.health.cure.dto;

import cn.hutool.core.date.DateTime;
import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

/**
 * @Author zth
 * @Date 2025/01/23/16:46
 */
@Data
public class FollowUpReserveDate {
    private Date reserveDate;
    private Long Id;
}
