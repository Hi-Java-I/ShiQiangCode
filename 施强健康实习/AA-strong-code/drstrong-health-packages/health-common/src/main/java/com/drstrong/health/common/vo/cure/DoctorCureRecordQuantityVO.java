package com.drstrong.health.common.vo.cure;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description DoctorCureRecordVO
 * @since 2025/9/2
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("医生端问诊记录数量信息")
public class DoctorCureRecordQuantityVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("问诊记录数量详情信息")
    private List<CureRecordQuantityDetailVO> cureRecordQuantityDetailVOList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方复诊详情")
    public static class CureRecordQuantityDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("类型(0-全部,1-已接诊,2-未接诊)")
        private Integer status;

        @ApiModelProperty("类型")
        private String statusStr;

        @ApiModelProperty("数量")
        private Integer quantity;
    }
}
