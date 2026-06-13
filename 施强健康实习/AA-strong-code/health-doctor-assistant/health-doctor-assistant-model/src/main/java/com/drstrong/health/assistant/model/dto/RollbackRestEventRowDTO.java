package com.drstrong.health.assistant.model.dto;

import lombok.Data;

import java.util.Date;

/**
 * @author chuangyin
 * @date 2026/1/8 09:29
 * @description
 */
@Data
public class RollbackRestEventRowDTO {
    private String erpSn;
    private Date eventTime;
}
