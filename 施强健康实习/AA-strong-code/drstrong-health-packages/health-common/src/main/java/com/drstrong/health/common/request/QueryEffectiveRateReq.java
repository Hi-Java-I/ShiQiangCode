package com.drstrong.health.common.request;

import com.drstrong.health.common.vo.recom.DiagnosisVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class QueryEffectiveRateReq {

    @ApiModelProperty("诊断对象")
    private List<DiagnosisVO> diagnosisVOs;

    private List<BusinessTypeAndCode> businessTypeAndCodes;

    //新增一个内部类包含业务类型和业务编码
    @Data
    public static class BusinessTypeAndCode {
        @ApiModelProperty("业务类型1-推荐方，2-协定方，3-药品，4-父处方，5-子处方")
        private Integer businessType;

        @ApiModelProperty("业务编码")
        private String businessCode;

    }
}
