package com.naiterui.ehp.bs.recommend.bean.prescription;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 处方推荐明细表
 */

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("prescription_recom_detail")
public class PrescriptionRecomDetailEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    /**
     * 处方种类：1 西药处方 2 中药处方 3:协定方
     */
    private Integer recomType;

    /**
     * 互联网医院ID：0 桐庐与海南 1 海南 2桐庐
     */
    private Integer agencyId;
    /**
     * 处方推荐ID
     */
    private Long prescriptionRecomId;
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

    private Date createdAt;

    private String createdBy;

    private Date changedAt;

    private String changedBy;

    private Integer version;

    private Integer invalid;

    private Integer effective;

    private String usagesJson;

    @TableLogic
    private Integer deleteFlag;

    public String getUsagesJson() {
        if (StrUtil.isEmpty(this.usagesJson)) {
            return CharSequenceUtil.EMPTY;
        }
        return usagesJson.replace("周期", "疗程");
    }
}
