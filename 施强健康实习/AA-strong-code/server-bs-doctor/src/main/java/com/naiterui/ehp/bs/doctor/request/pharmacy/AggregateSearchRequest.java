package com.naiterui.ehp.bs.doctor.request.pharmacy;

import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.doctor.enums.AggSearchSourceEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AggregateSearchRequest implements Serializable {

    private static final long serialVersionUID = -2355228217251786384L;

    /**
     * {@link AggSearchSourceEnum}
     */
    @ApiModelProperty("搜索来源:0或者不传就是空中药房,1添加药品入口")
    private Integer searchSource;

    @ApiModelProperty("推荐处方搜索方式 0全部 1简略信息")
    private Integer recommendedPrescriptionSearchType;

    /**
     * {@link AirPharmacyMedicineTypeEnum}
     */
    @ApiModelProperty("搜索药品类型(AirPharmacyMedicineTypeEnum) 为空表示混搜")
    private Integer medicineType;

    /**
     * medicineType = 9 ,commonPrescriptionType 使用 1、2 表示习惯用药和常用方
     */
    @ApiModelProperty("常用方类型")
    private Integer commonPrescriptionType;

    /**
     * medicineType = 8 ,recommendedPrescriptionType使用 1、2 表示平台推荐处方和我的推荐处方
     */
    @ApiModelProperty("推荐处方类型")
    private Integer recommendedPrescriptionType;

    /**
     * 推荐方类型为2时，可传状态查询，不传查全部
     */
    @ApiModelProperty("推荐处方审核状态 0待审核 1通过 2不通过")
    private Integer auditStatus;

    /**
     * medicineType = 1/4/8,categoryId 表示根据中西药/健康药品/推荐处方的前台分类搜索的分类ID
     * medicineType = 9 , categoryType = 1 ，categoryId 使用1、2、3 分别表示中西药、健康药品、协定方
     * medicineType = 9 , categoryType = 2 ，categoryId 使用1、2   分别表示常用西药方和常用中药方
     */
    @ApiModelProperty("分类ID")
    private Long categoryId;

    @ApiModelProperty("搜索关键字")
    private String key;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生ucID")
    private Long ucDoctorId;

    @ApiModelProperty("页码")
    private int page = 1;

    @ApiModelProperty("每页记录数")
    private int num;

    @ApiModelProperty("是否聚合搜索")
    private Boolean isAgg = false;

    @ApiModelProperty("搜索类型枚举(后端使用)")
    private Integer searchType;

    @ApiModelProperty("内部排序值(后端使用)")
    private int sort = 0;

    @ApiModelProperty("当前登录角色ID")
    private Integer currentRoleId;
}
