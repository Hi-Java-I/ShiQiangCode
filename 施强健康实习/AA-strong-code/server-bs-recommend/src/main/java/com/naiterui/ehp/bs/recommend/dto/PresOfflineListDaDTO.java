package com.naiterui.ehp.bs.recommend.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @description: 查询线下处方列表  医助端
 * @author: xushaohua
 * @date: 2022-3-22
 */
@Accessors(chain = true)
@Data
public class PresOfflineListDaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 患者id
     */
    @ApiModelProperty(value = "医生id",required = true)
    @NotNull(message = "医生ID不能为空")
    private Long ucDoctorId;

    /**
     * 分页参数：页码
     */
    @ApiModelProperty(value = "分页参数：页码 不填默认为1",required = false)
    private Integer pageNo = 1;

    /**
     * 分页参数：每页数据条数
     */
    @ApiModelProperty(value = "分页参数：每页数据条数 不填默认为20",required = false)
    private Integer pageSize = 20;

}
