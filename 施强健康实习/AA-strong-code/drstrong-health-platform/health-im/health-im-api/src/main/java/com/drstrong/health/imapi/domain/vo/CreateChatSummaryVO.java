package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 创建聊天小结DTO
 */
@Accessors(chain = true)
@Data
public class CreateChatSummaryVO {

    /**
     * 群聊id
     */
    @NotNull(message = " groupId not null ")
    @ApiModelProperty(value = "群聊id",hidden = false)
    private String groupId;

    /**
     * 群类型,0医患群、1医生团队群、2私聊群
     */
    @ApiModelProperty(value = "群类型,0医患群、1医生团队群、2私聊群",hidden = false)
    private Integer groupType;

    /**
     * 内容
     */
    @ApiModelProperty(value = "内容",hidden = false)
    private String contents;

    /**
     * 环信msg_id
     */
    @ApiModelProperty(value = "环信msg_id",hidden = false)
    private List<Long> msgIdList;

    /**
     * 通话记录ID
     */
    @ApiModelProperty(value = "通话记录ID",hidden = false)
    private Long cdrId;

    /**
     * AccountTypeEnum：3销售,4医助,7辅助账号
     */
    @ApiModelProperty(value = "3销售,4医助,7辅助账号", hidden = true)
    private Integer createByIdentityType;

    /**
     * 环信username  即平台的用户id
     */
    @ApiModelProperty(value = "环信username  即平台的用户id",hidden = true)
    private Long createBy;

    /**
     * AccountTypeEnum：3销售,4医助,7辅助账号
     */
    @ApiModelProperty(value = "3销售,4医助,7辅助账号", hidden = true)
    private Integer changeByIdentityType;

    /**
     * 环信username  即平台的用户id
     */
    @ApiModelProperty(value = "环信username  即平台的用户id",hidden = true)
    private Long changeBy;

    @ApiModelProperty("工单ID")
    private List<Long> workOrderIds;

    @ApiModelProperty("父处方编号")
    private List<String> parentSns;

    @ApiModelProperty("小结类型")
    private Integer type;

    @ApiModelProperty("医生用户id")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户id")
    private Long ucPatientId;

    @ApiModelProperty("预约单信息")
    private Long cureReserveId;
}
