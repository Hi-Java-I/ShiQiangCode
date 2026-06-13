package com.drstrong.health.common.response.doctorassistant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
 * @description DoctorWorkbenchBacklogInfoVO
 * @since 2025/4/25
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("患者工作台首页待办信息")
public class PatientWorkbenchBacklogInfoVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("重要待办信息")
    private List<ImportantBcaklogInfoVO> importantBcaklogInfoVOList;

    @ApiModelProperty("待办总数量")
    private Integer backlogTotalQuantity;

    @ApiModelProperty("其他待办数量")
    private Integer otherBacklogQuantity;

    @ApiModelProperty("其他待办信息")
    private List<OtherBcaklogInfoVO> otherBcaklogInfoVOList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("重要待办信息")
    public static class ImportantBcaklogInfoVO implements Serializable {

        private static final long serialVersionUID = -1L;

        @ApiModelProperty("待办类型")
        private List<Integer> businessTypeList;

        @ApiModelProperty("应用待办数量")
        private Integer quantity;

        @ApiModelProperty("额外信息")
        private String extraInfo;

        @ApiModelProperty("待办业务ID")
        private String businessId;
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
        private String businessId;

        @ApiModelProperty("待办标题")
        private String backlogTitle;

        @ApiModelProperty("待办内容")
        private String backlogContent;

        @ApiModelProperty("医生ucid")
        private Long ucDoctorId;
    }

}
