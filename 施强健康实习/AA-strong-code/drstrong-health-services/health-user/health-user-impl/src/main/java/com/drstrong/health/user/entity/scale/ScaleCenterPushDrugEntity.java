package com.drstrong.health.user.entity.scale;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/10/15 14:17
 * @ClassName: ScaleCenterPushDrugEntity
 * @Description : 量表中心关联推药表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "scale_center_push_drug", autoResultMap = true)
public class ScaleCenterPushDrugEntity implements Serializable {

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
     * 推荐标题
     */
    private String pushDrugTitle;

    /**
     * 关联推荐诊断信息
     */
    @TableField(value = "diagnosis_info", typeHandler = JacksonTypeHandler.class)
    private List<DiagnosisVO> diagnosisInfo;

    /**
     * 关联推荐证型信息
     */
    @TableField(value = "chinese_diagnosis_info", typeHandler = JacksonTypeHandler.class)
    private List<DiagnosisVO> chineseDiagnosisInfo;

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
