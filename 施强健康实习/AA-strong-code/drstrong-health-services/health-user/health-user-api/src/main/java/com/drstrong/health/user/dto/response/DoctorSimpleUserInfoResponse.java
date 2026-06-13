package com.drstrong.health.user.dto.response;

import lombok.Data;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/20 15:24
 */
@Data
public class DoctorSimpleUserInfoResponse {
    private Integer doctorId;

    private Long ucDoctorId;

    private String name;

    private String idCard;

    private String headUrl;
}
