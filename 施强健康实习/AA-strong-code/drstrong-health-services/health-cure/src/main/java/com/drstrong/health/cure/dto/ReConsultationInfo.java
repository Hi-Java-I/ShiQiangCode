package com.drstrong.health.cure.dto;

import cn.hutool.core.date.DateTime;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * @Author zth
 * @Date 2025/01/23/16:44
 */
@Data
public class ReConsultationInfo {
    private String sourceBusinessType;
    private Date createdAt;
    private String sourceBusinessId;
    private String reserveSn;
}
