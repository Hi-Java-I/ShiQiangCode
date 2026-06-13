package com.drstrong.health.user.dto.response;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/19 19:26
 */
@Data
public class DoctorIdCardResponse implements Serializable {
    private static final long serialVersionUID = -7112070596867694810L;

    private String idCard;

    private Long ucDoctorId;
}
