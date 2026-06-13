package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author xushaohua
 * @desc 创建或加入医助患者群dto
 * @date 2022-1-4
 */
@Data
@Accessors(chain = true)
public class BatchDoctorDaGroupDTO {

    /**
     * 群主基本信息
     */
    @ApiModelProperty(value = "群主基本信息: 群主为医生", required = true)
    @Valid
    @NotNull(message = "群主(医生)基本信息不能为空")
    private List<GroupMemberDTO> ownerInfos;

    /**
     * 初始群成员信息
     */
    @ApiModelProperty(value = "医生助手信息", required = true)
    @Valid
    @NotNull(message = "医生助手信息不能为空")
    private GroupMemberDTO daInfo;

}
