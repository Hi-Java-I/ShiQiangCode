package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@ApiModel(value = "推荐方查询VO")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PrescriptionRecomQueryVO implements Serializable {

    private static final long serialVersionUID = 2395546576444545251L;
    @ApiModelProperty(value = "推荐处方ID")
    private String id;
    @ApiModelProperty(value = "诊断")
    private String diagnosis;
    @ApiModelProperty(value = "推荐处方名称")
    private String name;
    @ApiModelProperty(value = "处方种类：1 西药处方 2 中药处方")
    private Integer recomType;
    @ApiModelProperty(value = "互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    private Integer agencyId;
    @ApiModelProperty(value = "互联网医院ID")
    private Integer newAgencyId;
    @ApiModelProperty(value = "使用状态：0 使用 1 不使用")
    private Integer invalid;
    @ApiModelProperty(value = "有效状态：0 无效 1 有效")
    private Integer effective;

    @ApiModelProperty("是否为新页面查询 1-是")
    private Integer newPageQuery;

    @ApiModelProperty("1：平台 ， 2：医生")
    private String source;

    @ApiModelProperty("药品类型 jsonArray 中/西成药[1,5] 协定方[3] ")
    private List<Integer> medicineTypeInfo;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生ID")
    private List<Long> doctorIds;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("审核状态")
    private Integer auditStatus;

    @ApiModelProperty("更新开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changeBegin;

    @ApiModelProperty("更新结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changeEnd;



}
