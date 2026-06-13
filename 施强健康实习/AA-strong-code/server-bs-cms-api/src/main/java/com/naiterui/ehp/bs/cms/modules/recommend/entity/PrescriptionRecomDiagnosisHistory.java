package com.naiterui.ehp.bs.cms.modules.recommend.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
* 处方推荐诊断修改历史记录表
*
* @author zzw
* @date 2021-11-02 15:37:12
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("prescription_recom_diagnosis_history")
public class PrescriptionRecomDiagnosisHistory{
    /**
    * 主键
    */
    private Long id;

    /**
    * 处方推荐模板ID
    */
    private Long prescriptionRecomId;

    /**
    * 处方推荐修改日志ID
    */
    private Long modifyHistoryId;

    /**
    * 处方种类：1 西药处方 2 中药处方
    */
    private Integer recomType;

    /**
    * 互联网医院ID：0 桐庐与海南 1 海南 2桐庐
    */
    private Integer agencyId;

    /**
    * 诊断ID
    */
    private Long diagnosisId;

    /**
    * 诊断名称
    */
    private String diagnosisName;

    /**
    * 创建时间
    */
    private Date createdAt;

    /**
    * 创建人
    */
    private String createdBy;

    /**
    * 修改时间
    */
    private Date changedAt;

    /**
    * 修改人
    */
    private String changedBy;

    /**
    * 乐观锁
    */
    private Integer version;

    /**
    * 作废状态：0 正常 1 作废
    */
    private Integer invalid;
}