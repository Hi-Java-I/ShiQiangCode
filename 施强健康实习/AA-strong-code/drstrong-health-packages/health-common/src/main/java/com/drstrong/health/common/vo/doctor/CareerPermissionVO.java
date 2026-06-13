package com.drstrong.health.common.vo.doctor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 *
 * @description CareerPermissionVO
 * @author huangpeng
 * @since 2025/11/26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("医生职业权限信息")
public class CareerPermissionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("职业类型")
    private Integer careerType;

    @ApiModelProperty("开方权限: 1-西药,2-中药,3-健康辅助方,4-智能处方")
    private List<Integer> prescribePermissions;

}
