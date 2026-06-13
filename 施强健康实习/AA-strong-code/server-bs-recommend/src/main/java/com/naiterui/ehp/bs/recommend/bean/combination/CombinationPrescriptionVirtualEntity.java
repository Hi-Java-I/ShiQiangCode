package com.naiterui.ehp.bs.recommend.bean.combination;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/7/31 16:17
 * @ClassName: CombinationPrescriptionVirtualEntity
 * @Description : 虚拟推荐方主表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "combination_prescription_virtual", autoResultMap = true)
public class CombinationPrescriptionVirtualEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 虚拟推荐方编号
     */
    @TableField(value = "virtual_combination_sn")
    private String virtualCombinationSn;

    /**
     * 关联推荐方编号
     */
    @TableField(value = "combination_sn")
    private String combinationSn;

    /**
     * 关联治疗方案父SN
     */
    @TableField(value = "parent_instance_sn")
    private String parentInstanceSn;

    /**
     * 组合方明细信息,json存储
     */
    @TableField(value = "detail_info")
    private String detailInfo;

    /**
     * 组合方诊断信息,json存储
     */
    @TableField(value = "diagnosis_info")
    private String diagnosisInfo;

    /**
     * 版本号
     */
    @Version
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
