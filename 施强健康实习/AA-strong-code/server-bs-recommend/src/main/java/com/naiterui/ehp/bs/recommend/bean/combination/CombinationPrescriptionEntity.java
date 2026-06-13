package com.naiterui.ehp.bs.recommend.bean.combination;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.handler.LongListTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Author Zan
 * @Create 2024/12/31 10:35
 * @ClassName: CombinationPrescriptionEntity
 * @Description : 组合方主表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "combination_prescription", autoResultMap = true)
public class CombinationPrescriptionEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 推荐方名称
     */
    @TableField(value = "combination_prescription_name")
    private String combinationPrescriptionName;

    /**
     * 推荐方编号
     */
    @TableField(value = "combination_sn")
    private String combinationSn;

    /**
     * 互联网医院ID：0 桐庐与海南 1 海南 2桐庐
     */
    private Integer agencyId;

    /**
     * 推荐排序权重
     */
    private Integer suggestWeight;

    /**
     * 有效状态，0：无效，1：有效
     */
    private Integer efficientStatus;

    /**
     * 使用状态：0 未使用 1 使用
     */
    private Integer useState;

    /**
     * 组合方类型（跟sku类型一样）
     */
    @TableField(value = "combination_type", typeHandler = JacksonTypeHandler.class)
    private List<Integer> combinationType;

    /**
     * 使用次数
     */
    private Integer frequency;

    /**
     * 单疗程天数
     */
    @TableField(value = "single_treatment_days")
    private Integer singleTreatmentDays;

    /**
     * 推荐最小疗程数
     */
    @TableField(value = "recommended_min_treatments")
    private Integer recommendedMinTreatments;

    /**
     * 推荐最大疗程数
     */
    @TableField(value = "recommended_max_treatments")
    private Integer recommendedMaxTreatments;

    /**
     * 生成类型，1手动，2自动
     */
    @TableField(value = "build_status")
    private Integer buildStatus;

    /**
     * 下架时间
     */
    private Date offlineTime;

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

    /**
     * 项目ID列表
     */
    @TableField(value = "project_ids", typeHandler = LongListTypeHandler.class)
    private List<Long> projectIds;

    /**
     * 关联医生UcId列表
     */
    @TableField(value = "uc_doctor_ids", typeHandler = LongListTypeHandler.class)
    private List<Long> ucDoctorIds;

    /**
     * 关联对应的项目推荐方模板SN，只对对应的进行去重
     */
    @TableField(value = "relation_combination_sn", typeHandler = JacksonTypeHandler.class)
    private List<String> relationCombinationSn;
}
