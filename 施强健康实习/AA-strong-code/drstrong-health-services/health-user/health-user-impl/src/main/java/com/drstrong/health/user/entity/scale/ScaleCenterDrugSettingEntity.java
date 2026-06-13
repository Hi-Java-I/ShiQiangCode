package com.drstrong.health.user.entity.scale;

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
 * @Create 2025/10/15 14:03
 * @ClassName: ScaleCenterDrugSettingEntity
 * @Description : 量表中心关联推荐药品配置表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName("scale_center_drug_setting")
public class ScaleCenterDrugSettingEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 量表中心量表ID
     */
    private Long scaleCenterId;

    /**
     * 关联推荐方ID
     */
    private Long combinationId;

    /**
     * 关联药品类型
     */
    private Integer businessType;

    /**
     * 关联药品Code，skuCode或者prescriptionSn
     */
    private String businessCode;

    /**
     * 关联药品名称
     */
    private String businessName;

    /**
     * 关联药品描述
     */
    private String businessDesc;

    /**
     * 关联药品图片
     */
    private String businessImg;

    /**
     * 关联药品跳转链接（详情）
     */
    private String businessUrl;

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
