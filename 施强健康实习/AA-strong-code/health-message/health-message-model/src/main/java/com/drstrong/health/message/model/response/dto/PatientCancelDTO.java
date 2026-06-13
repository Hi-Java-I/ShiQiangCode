package com.drstrong.health.message.model.response.dto;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/28
 */
@Data
public class PatientCancelDTO {

    private String openId;

    private Integer cancel;
}
