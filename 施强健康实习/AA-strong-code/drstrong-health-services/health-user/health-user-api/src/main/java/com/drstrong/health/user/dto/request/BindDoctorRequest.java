package com.drstrong.health.user.dto.request;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/28 10:52
 */
@Data
public class BindDoctorRequest implements Serializable {

    private Long ucDoctorId;

    private Long ucPatientId;

    private Integer bindSource;

    private Integer bindBusinessType = 8;

    private String projectCode = "ACT_GNQ";
}
