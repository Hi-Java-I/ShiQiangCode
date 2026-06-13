package com.naiterui.ehp.bs.emr.entity.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 患者健康信息
 * </p>
 *
 * @author zws
 * @since 2022-04-08
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("phr_health_info")
public class PhrHealthInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 性别：0女，1男，2未知
     */
    private Integer gender;

    /**
     * 身高，单位cm
     */
    private Integer height;

    /**
     * 体重，单位kg
     */
    private BigDecimal weight;

    /**
     * 婚姻情况：0未婚，1已婚
     */
    private Integer marriage;

    /**
     * 孕育情况：1未怀孕，2备孕中，3怀孕中，4哺乳中
     */
    private Integer pregnant;

    /**
     * 城市id
     */
    private Long cityId;

    /**
     * 地区
     */
    private String region;

    /**
     * 疾病史，多个英文逗号分割
     */
    private String medicalHistory;

    /**
     * 家族病史，多个英文逗号分割
     */
    private String familyMedicalHistory;

    /**
     * 手术和外伤史，多个英文逗号分割
     */
    private String surgicalOperationHistory;

    /**
     * 过敏史，多个英文逗号分割
     */
    private String allergyHistory;

    /**
     * 自定义疾病史
     */
    private String medicalHistoryCustom;
    /**
     * 自定义家族病史
     */
    private String familyMedicalHistoryCustom;
    /**
     * 自定义手术和外伤史
     */
    private String surgicalOperationHistoryCustom;
    /**
     * 自定义过敏史
     */
    private String allergyHistoryCustom;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 删除标记：0未删除，1已删除
     */
    @TableLogic
    private Integer deleteFlag;

    /**
     * 乐观锁
     */
    @Version
    private Integer version;

    /**
     * 通过ucPatientId查询健康档案信息
     */
    public static Wrapper<PhrHealthInfo> buildPhrHealthInfoWrapperByUcPatientId(Long ucPatientId) {
        return Wrappers.<PhrHealthInfo>lambdaQuery()
                .eq(PhrHealthInfo::getUcPatientId, ucPatientId);
    }
}
