package com.naiterui.ehp.bs.recommend.bean.combination;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.drstrong.health.common.vo.combination.CombinationUsageDosageVO;
import com.drstrong.health.common.vo.prescription.UsageDosageVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author Zan
 * @Create 2024/12/31 10:44
 * @ClassName: CombinationPrescriptionDetailEntity
 * @Description : 组合方明细表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "combination_prescription_detail", autoResultMap = true)
public class CombinationPrescriptionDetailEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 组合方Id
     */
    @TableField(value = "combination_id")
    private Long combinationId;

    /**
     * 互联网医院ID：0 桐庐与海南 1 海南 2桐庐
     */
    private Integer agencyId;

    /**
     * 药品类型
     */
    private Integer medicineType;

    /**
     * 药品编码
     */
    private String medicineCode;

    /**
     * 药品数量
     */
    private Integer medicineNum;

    /**
     * 用法用量
     */
    @TableField(value = "usage_dosage", typeHandler = JacksonTypeHandler.class)
    private CombinationUsageDosageVO usageDosage;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    @TableLogic
    private Integer delFlag;
}
