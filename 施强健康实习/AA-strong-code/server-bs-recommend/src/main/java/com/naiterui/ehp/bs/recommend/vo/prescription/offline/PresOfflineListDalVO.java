package com.naiterui.ehp.bs.recommend.vo.prescription.offline;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bp.bo.emr.params.DiagnosisRecomBO;
import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 医助端-线下处方列表接口
 * @author xushaohua
 */
@Data
@Accessors(chain = true)
public class PresOfflineListDalVO {

    /**
     * 线下处方id
     */
    @ApiModelProperty(value = "线下处方id",required = true)
    private Long prescriptionId;

    /**
     * 线下处方笺编号
     */
    @ApiModelProperty(value = "线下处方笺编号",required = true)
    private String serialNumber;

    /**
     * 临观活动名称
     */
    @ApiModelProperty(value = "临观活动名称",required = true)
    private String activityTemplateName;

    /**
     * 关联随访计划id
     */
    @ApiModelProperty(value = "关联随访计划id",required = true)
    private Long followUpPlanId;

    /**
     * 用药周期
     */
    @ApiModelProperty(value = "用药周期",required = true)
    private Integer medicineCycle;

    /**
     * 临床诊断名称
     */
    @ApiModelProperty(value = "临床诊断名称列表",required = true)
    private List<String> diagnosisNames;

    /**
     * 提交时间
     */
    @ApiModelProperty(value = "提交时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;


    @ApiModelProperty(value = "诊断相关信息")
    private List<DiagnosisRecomVO> diagnosisInfoList;
}
