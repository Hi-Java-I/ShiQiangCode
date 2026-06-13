package com.naiterui.ehp.bs.cms.modules.recommend.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
* 处方推荐明细修改历史记录表
*
* @author zzw
* @date 2021-11-02 15:36:52
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("prescription_recom_detail_history")
public class PrescriptionRecomDetailHistory{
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
    * 药品Id
    */
    private Long medicineId;

    /**
    * 药品CODE
    */
    private String medicineCode;

    /**
    * 药品名称
    */
    private String medicineName;

    /**
    * 药品数量
    */
    private Integer medicineNum;

    /**
    * 用药周期
    */
    private Double medicineCycle;

    /**
    * 用药周期单位
    */
    private String medicineCycleUnit;

    /**
    * 药材克数
    */
    private BigDecimal medicineGrams;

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

    /**
    * 有效状态：0 无效 1 有效
    */
    private Integer effective;
}