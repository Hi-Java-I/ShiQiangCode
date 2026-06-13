package com.naiterui.ehp.bs.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel
public class CureDoctorVO {

    private Long ucUserId;

    private Long id;

    private String name;

    private String headUrl;

    private Integer status;

    private String academicTitle;

    private String departmentName;

    private Integer agencyId;

    private String hospitalName;
}
