package com.drstrong.health.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class AcademicmeettingVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("客户信息")
    private List<CustomerInfoVO> customers;

    @ApiModelProperty("申请单号")
    private String academicmeettingSn;

    @ApiModelProperty("申请人")
    private Long addUserid;

    @ApiModelProperty("申请时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date addDatetime;

    @ApiModelProperty("公司ID")
    private Long companyId;

    @ApiModelProperty("公司简称")
    private String companyName;

    @ApiModelProperty("部门ID")
    private Long dptId;

    @ApiModelProperty("部门名称")
    private String dptName;

    @ApiModelProperty("岗位ID")
    private Long jobId;

    @ApiModelProperty("岗位名称")
    private String jobName;

    @ApiModelProperty("部门岗位ID")
    private Long dptJobId;

    @ApiModelProperty("会议类型")
    private String typeSn;

    @ApiModelProperty("会议主题")
    private String title;

    @ApiModelProperty("会议时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date datetimeTime;

    @ApiModelProperty("会议地点")
    private String address;

    @ApiModelProperty("临观启动申请编号")
    private String clinicstartSn;

    @ApiModelProperty("临观启动申请ID")
    private Long clinicstartId;

    @ApiModelProperty("赞助对象")
    private String sponsor;

    @ApiModelProperty("赞助方式")
    private String sponsorType;

    @ApiModelProperty("主讲人")
    private String speakerName;

    @ApiModelProperty("主讲人ID")
    private Long speakerId;

    @ApiModelProperty("申请理由")
    private String reason;

    @ApiModelProperty("预期效果")
    private String expectEffect;

    @ApiModelProperty("经费预算合计")
    private BigDecimal totalBudgetfounds;

    @ApiModelProperty("经费核准金额合计")
    private BigDecimal totalAppfounds;

    @ApiModelProperty("物资预算合计")
    private BigDecimal totalBudgetgoods;

    @ApiModelProperty("物资核准金额合计")
    private BigDecimal totalAppgoods;

    @ApiModelProperty("总费用合计")
    private BigDecimal totalFee;

    @ApiModelProperty("核准总费用")
    private BigDecimal totalAppfee;

    @ApiModelProperty("基础销量合计")
    private BigDecimal totalBasesales;

    @ApiModelProperty("第一个月销售合计")
    private Long totalSales1;

    @ApiModelProperty("第二个月销售合计")
    private Long totalSales2;

    @ApiModelProperty("第三个月销售合计")
    private Long totalSales3;

    @ApiModelProperty("授权办事处")
    private String authorDpts;

    @ApiModelProperty("授权办事处ID")
    private String authorDptids;

    /**
     * 工作流状态
     */
    @ApiModelProperty("工作流状态")
    private Integer wfState;

    @ApiModelProperty("工作流状态描述")
    private String wfMemo;

    /**
     * 删除标志
     */
    @ApiModelProperty("删除标志")
    private Integer flag;

    @ApiModelProperty("是否存在确认表")
    private Integer hasAffirm;

    @ApiModelProperty("主讲人2")
    private String speaker2;

    @ApiModelProperty("主讲人2 ID")
    private String speaker2Id;

    @ApiModelProperty("基础销售额合计")
    private BigDecimal totalBasemoney;

    @ApiModelProperty("赞助方式值")
    private String sponsorTypeName;

    @ApiModelProperty("第一个月销售额合计")
    private BigDecimal totalSaleroom1;

    @ApiModelProperty("第二个月销售额合计")
    private BigDecimal totalSaleroom2;

    @ApiModelProperty("第三个月销售额合计")
    private BigDecimal totalSaleroom3;

    @ApiModelProperty("主讲人类型（1 员工 2 客户）")
    private Long speakerType;

    @ApiModelProperty("主讲人sn")
    private String speakerSn;

    @ApiModelProperty("申请人岗位编码")
    private String jobSn;

    @ApiModelProperty("核销标识")
    private Integer cancelFlag;

    @ApiModelProperty("作废标识")
    private Integer isCancel;

    @ApiModelProperty("会议截止时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date meetEnddate;

    /**
     * 是否对公打款
     */
    @ApiModelProperty("是否对公打款")
    private Integer isPublicpay;

    @ApiModelProperty("已打款")
    private Integer isPayment;

    @ApiModelProperty("打款日期")
    private Date paymentDatetime;

    @ApiModelProperty("打款人")
    private Long paymentUserid;

    @ApiModelProperty("打款人姓名")
    private String paymentName;

    @ApiModelProperty("会议科线")
    private String hyDpt;

    @ApiModelProperty("学术专员是否已审批")
    private Integer isApproved;

    @ApiModelProperty("学术专员审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approvedDate;

    @ApiModelProperty("归档时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date archiveDate;

    @ApiModelProperty("是否分管领导审批")
    private String isSeparate;

    @ApiModelProperty("是否借款")
    private Integer isLoan;

    @ApiModelProperty("dateTime")
    private String dateTime;

    @Data
    @Accessors(chain = true)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CustomerInfoVO {

        @ApiModelProperty("客户编号")
        private String customerSn;

        @ApiModelProperty("客户Id")
        private Long customerId;

        @ApiModelProperty("客户姓名")
        private String customerName;

    }

}
