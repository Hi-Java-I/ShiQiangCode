package com.drstrong.health.user.dto.request.activity;

import com.drstrong.health.common.model.PageRequestDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 活动项目量表分页查询 request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:08 2025/3/19
 * @description ：活动项目量表分页查询 request
 */
@Data
@Accessors(chain = true)
public class ActivityRecordPageRequest extends PageRequestDTO {

    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("项目code")
    private String projectCode;

    @ApiModelProperty("机构id")
    private Long orgId;

    @ApiModelProperty("量表id")
    private Long scaleId;

    @ApiModelProperty("量表结果id")
    private Long scaleResultId;

    @ApiModelProperty("平台用户类型")
    private Integer userType;

    @ApiModelProperty("用户类型")
    private Integer notEqualsUserType;

    @ApiModelProperty("平台用户中心id")
    private Long ucUserId;

    @ApiModelProperty("量表填写状态 0未填写 1已填写")
    private Integer scaleStatus;
    /**
     *  就诊人搜索字段
     */
    @ApiModelProperty("搜索字段")
    private String patientProfileSearchKey;

    /**
     *  就诊人ID
     */
    @ApiModelProperty("就诊人ID")
    private List<Long> patientProfileIds;



    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("患者id")
    private Long patientId;
}
