package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description 医生推荐药品排序配置
 * @since 2024/8/13
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "medicine_recommended_custom_config", autoResultMap = true)
public class MedicineRecommendedCustomConfigEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long ucUserId;

    /**
     * 配置使用类型:RecommendPrescriptionCustomConfigTypeEnum
     */
    private Integer configType;

    private String configInfo;

    private Integer version;

    private Long createdBy;

    private LocalDateTime createdAt;

    private Long changedBy;

    private LocalDateTime changedAt;

    private Integer delFlag;
}
