package com.drstrong.health.datasync.model.nmehp.entity;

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
@TableName("DRUG_DELIVERY_SUPERSIVE")
public class DrugDeliverySupersive extends Model<DrugDeliverySupersive> {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String orgCode;

    private String orgName;

    private String presNo;

    private String presDocCode;

    private String presDocName;

    private String trialDocCode;

    private String trialDocName;

    private String drugECommereCode;

    private String drugECommereName;

    private Integer saleMethod;

    private String confirmManCode;

    private String confirmManName;

    private Date confirmTime;

    private String saleOperatorCode;

    private String saleOperatorName;

    private Date selfTakeTime;

    private String deliveryOrderManCode;

    private String deliveryOrderManName;

    private Date deliveryOrderTime;

    private String deliveryOrgCode;

    private String deliveryOrgName;

    private String deliveryMan;

    private String deliveryManTel;

    private Date deliveryTime;

    private Date deliveryArrivalTime;

    private Integer onTimeFlag;

    private Integer errorFlag;

    private String errorReason;

    private Date updatedLast;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
