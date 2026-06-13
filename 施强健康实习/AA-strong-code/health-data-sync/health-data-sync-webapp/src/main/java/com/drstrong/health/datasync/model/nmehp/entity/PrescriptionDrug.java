package com.drstrong.health.datasync.model.nmehp.entity;

import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.util.Date;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("PRESCRIPTION_DRUG")
public class PrescriptionDrug extends Model<PrescriptionDrug> {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String presNo;

    private String apprDrugName;

    private String drugCode;

    private String drugName;

    private String drugTypeCode;

    private String drugTypeName;

    private String drugForm;

    private String drugMethod;

    private String dosage;

    private String dosageUnit;

    private String totalDosage;

    private String totalDosageUnit;

    private String medicineFreq;

    private String medicineFreqName;

    private String standardDesc;

    private BigDecimal singlePrice;

    private BigDecimal drugTotalPrice;

    private String comments;

    private String antiComments;

    private String decMethName;

    private Integer totalCharge;

    private Date updatedLast;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
