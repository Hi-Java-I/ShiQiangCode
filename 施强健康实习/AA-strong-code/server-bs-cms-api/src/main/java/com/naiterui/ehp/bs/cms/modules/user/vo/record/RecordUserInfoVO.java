package com.naiterui.ehp.bs.cms.modules.user.vo.record;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@JsonIgnoreProperties
public class RecordUserInfoVO implements java.io.Serializable {

    private static final long serialVersionUID = -1683365395922982387L;
    /**
     * 家庭住址城市ID
     */
    @ApiModelProperty(value = "城市ID(市级行政区)")
    private Long cityId;

    /**
     * 家庭地址
     */
    @ApiModelProperty(value = "家庭地址")
    private String cityName;

    /**
     * 家庭住址邮编
     */
    @ApiModelProperty(value = "家庭住址邮编")
    private String zipCode;

    @ApiModelProperty(value = "第一执业机构编码")
    private String hospitalCode;

    @ApiModelProperty(value = "第一执业机构名称(医院名称)")
    private String hospitalName;

    /**
     * 民族编号
     */
    @ApiModelProperty(value = "民族编号")
    private String nationCode;

    /**
     * 民族
     */
    @ApiModelProperty(value = "民族")
    private String nationName;

    /**
     * 健康状况
     */
    @ApiModelProperty(value = "健康状况")
    private String health;

    /**
     * 学历(专科、大学、硕士、博士)
     */
    @ApiModelProperty(value = "学历(专科、大学、硕士、博士)")
    private Integer education;

    /**
     * 学历(专科、大学、硕士、博士)
     */
    @ApiModelProperty(value = "学历(专科、大学、硕士、博士)")
    private String educationStr;

    /**
     * 业务水平考核机构或组织名称、考核培训时间及结果
     */
    @ApiModelProperty(value = "业务水平考核机构或组织名称、考核培训时间及结果")
    private String appraisal;

    /**
     * 处罚或处分
     */
    @ApiModelProperty(value = "处罚或处分")
    private String punish;

    /**
     * 其他要说明的问题
     */
    @ApiModelProperty(value = "其他要说明的问题")
    private String other;

    /**
     * 执业级别
     */
    @ApiModelProperty(value = "执业级别")
    private String pracLevel;

    /**
     * 执业类别
     */
    @ApiModelProperty(value = "执业类别")
    private String pracType;
    
    /**
     * 执业类别
     */
    @ApiModelProperty(value = "执业类别Code")
    private Integer pracTypeCode;
    
    /**
     * 执业类别
     */
    @ApiModelProperty(value = "执业类别Id")
    private Integer pracTypeId;

    /**
     * 执业范围
     */
    @ApiModelProperty(value = "执业范围")
    private String pracScopeApproval;

    /**
     * 执业有效期开始日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "执业有效期开始日期")
    private Date pracStartDate;

    /**
     * 执业有效期结束日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "执业有效期结束日期")
    private Date pracEndDate;

    /**
     * 执业证取得日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "执业证取得日期")
    private Date pracIssue;

    /**
     * 资格证取得日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "资格证取得日期")
    private Date certIssue;

    /**
     * 申请时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "申请时间")
    private Date applyDate;

    /**
     * 申请执业机构意见
     */
    @ApiModelProperty(value = "申请执业机构意见")
    private String auditOpinion;

}
