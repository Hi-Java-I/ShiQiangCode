package com.drstrong.health.user.vo.source;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author andy
 * @CDate 2025/3/14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScanQrPayloadResponse {

    private Long ucUserId;
    private String headUrl;
    private String name;
    private String academicTitle;
    private String departmentName;
    private String hospitalName;

    @ApiModelProperty("0-显示第一执业点 1-显示所属互联网医院  2-均不展示")
    private Integer hospitalDisplayType;

    @ApiModelProperty("医生所属互联网医院")
    private String agencyName;

    @ApiModelProperty("医生ID")
    private Long id;

    @ApiModelProperty("互联网医院ID")
    private Integer agencyId;
}