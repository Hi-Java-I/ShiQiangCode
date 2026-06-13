package com.drstrong.health.common.response.doctorassistant;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author huangpeng
 * @description DoctorWorkbenchBacklogInfoVO
 * @since 2025/4/25
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医生工作台首页待办信息")
public class DoctorWorkbenchBacklogInfoVO implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 问诊待办数量: 待接诊待办 + 问诊中待回复待办
     */
    @ApiModelProperty("应用待办数量信息")
    private List<AppBacklogQuantityInfo> appBacklogQuantityInfoList;

    @ApiModelProperty("其他待办数量")
    private Integer otherBacklogQuantity;

    @ApiModelProperty("其他待办信息")
    private List<OtherBcaklogInfoVO> otherBcaklogInfoVOList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("应用待办数量信息")
    public static class AppBacklogQuantityInfo implements Serializable {

        private static final long serialVersionUID = -1L;

        @ApiModelProperty("应用code")
        private String appCode;

        @ApiModelProperty("应用待办数量")
        private Integer quantity;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("其他待办信息")
    public static class OtherBcaklogInfoVO implements Serializable {

        private static final long serialVersionUID = -1L;

        @ApiModelProperty("待办ID")
        private Long backlogId;

        @ApiModelProperty("待办类型")
        private Integer businessType;

        /**
         * 待办业务ID
         */
        @ApiModelProperty("待办业务ID")
        private Long businessId;

        @ApiModelProperty("待办内容")
        private String backlogContent;

        @ApiModelProperty("待办URL")
        private String backlogUrl;

        @ApiModelProperty("待办备注")
        private String remark;

        @ApiModelProperty("待办创建时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
        private Date createTime;
    }

}
