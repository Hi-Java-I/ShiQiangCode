package com.drstrong.health.order.model.entity;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.annotation.*;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.drstrong.health.order.model.vo.HealthPrescriptionInfoVO;
import com.drstrong.health.order.model.vo.OrderPrescriptionDetailVO;
import com.drstrong.health.order.model.vo.VirtualGoodsVO;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * <p>
 * 订单扩展表：订单包含的西药/中药/健康辅助方信息主表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("oms_order_prescription")
public class OrderPrescriptionDO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 父订单编号
     */
    private String orderParentSn;

    /**
     * {@link com.drstrong.health.order.constants.enums.PrescriptionTypeEnum}
     */
    private Integer businessType;

    private String businessDesc;

    private String businessCode;

    /**
     * 医院id
     */
    private Integer hospitalId;

    /**
     * 中药处方/西药处方/健康辅助方id
     */
    private Long businessId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 中药处方/西药处方/健康辅助方编号
     */
    private String businessSn;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(value = "changed_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    @TableField(value = "changed_by", fill = FieldFill.INSERT_UPDATE)
    private Long changedBy;

    /**
     * 是否删除，0：正常；1：删除
     */
    @Builder.Default
    private Boolean delFlag = Boolean.FALSE;

    /**
     * 是否作废，0：正常；1：作废
     */
    @Builder.Default
    private Boolean invalid = Boolean.FALSE;


    public void createByHealthInfo(Long userId, String orderParentSn, Long businessId, PrescriptionTypeEnum businessType, HealthPrescriptionInfoVO healthPrescriptionInfoVO) {
        this.orderParentSn = orderParentSn;
        this.businessId = businessId;
        Optional.ofNullable(healthPrescriptionInfoVO).ifPresent(hvo -> {
            this.doctorId = hvo.getDoctorId();
            this.hospitalId = hvo.getAgencyId();
            this.businessSn = hvo.getSerialNumber();
        });
        this.businessType = businessType.getCode();
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.createdBy = userId;
        this.changedAt = now;
        this.changedBy = userId;
        this.delFlag = false;
        this.invalid = false;
    }


    public void createByPrescriptionInfo(Long userId, String orderParentSn, Long businessId, PrescriptionTypeEnum businessType, MallPrescriptionDTO prescriptionInfoVO) {
        this.orderParentSn = orderParentSn;
        Optional.ofNullable(prescriptionInfoVO).ifPresent(hvo -> {
            this.businessId = businessId;
            this.doctorId = hvo.getDoctorId();
            this.hospitalId = hvo.getAgencyId();
            this.businessSn = hvo.getSerialNumber();
            this.businessType = hvo.getRecomType();
            this.businessDesc = hvo.getPrescriptionName();
            this.businessCode = hvo.getPrescriptionSn();
        });
        this.businessType = businessType.getCode();
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.createdBy = userId;
        this.changedAt = now;
        this.changedBy = userId;
        this.delFlag = false;
        this.invalid = false;
    }

    /**
     * 供应链四期新增
     *
     * @param userId
     * @param orderParentSn
     * @param orderPrescriptionDetailVO
     */
    public void createOrderPrescriptionInfo(Long userId, String orderParentSn, OrderPrescriptionDetailVO orderPrescriptionDetailVO) {
        this.orderParentSn = orderParentSn;
        Optional.ofNullable(orderPrescriptionDetailVO).ifPresent(hvo -> {
            this.businessId = hvo.getRecommendId();
            this.doctorId = hvo.getDoctorId();
            this.hospitalId = hvo.getAgencyId().intValue();
            this.businessSn = hvo.getRecommendSerialNumber();
            this.businessType = hvo.getRecommendType();
        });
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.createdBy = userId;
        this.changedAt = now;
        this.changedBy = userId;
        this.delFlag = false;
        this.invalid = false;
    }


    public void createByVirtualGoods(Long userId, String orderParentSn, VirtualGoodsVO virtualGoodsVO, PrescriptionSimpleInstanceBO prescriptionSimpleInstanceBO) {
        this.orderParentSn = orderParentSn;
        Optional.ofNullable(virtualGoodsVO).ifPresent(hvo -> {
            this.businessId = prescriptionSimpleInstanceBO.getConsultId();
            this.doctorId = prescriptionSimpleInstanceBO.getDoctorId();
            this.hospitalId = hvo.getAgencyId();
            this.businessSn = CharSequenceUtil.EMPTY;
            this.businessType = PrescriptionTypeEnum.CONSULT_FEE_TYPE.getCode();
        });
        this.businessType = PrescriptionTypeEnum.CONSULT_FEE_TYPE.getCode();
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.createdBy = userId;
        this.changedAt = now;
        this.changedBy = userId;
        this.delFlag = false;
        this.invalid = false;
    }
}
