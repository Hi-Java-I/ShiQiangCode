package com.drstrong.health.user.entity.scale;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/9/16 14:25
 * @ClassName: ScaleCenterResultEntity
 * @Description : 量表中心结果记录表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "scale_center_result", autoResultMap = true)
public class ScaleCenterResultEntity implements Serializable {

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
     * 填写人类型
     */
    private Integer writingUserType;

    /**
     * 填写人用户ID（ucId）
     */
    private Long writingUserId;

    /**
     * 填写就诊人id
     */
    private Long writingProfileId;

    /**
     * 填写人姓名
     */
    private String writingName;

    /**
     * 填写人首字母拼音
     */
    @TableField(value = "writing_first_name_pinyin")
    private String writingFirstNamePinyin;

    /**
     * 医生用户中心ID
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心ID
     */
    private Long ucPatientId;

    /**
     * 量表填写状态，0-未填写，1-已填写
     */
    private Integer scaleStatus;

    /**
     * 关联量表结果ID
     */
    private Long scaleResultId;

    /**
     * 量表测评来源
     */
    private Integer scaleEvaluationSource;

    /**
     * 额外字段json
     */
    @TableField(value = "extra_info", typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private ExtraInfo extraInfo;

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

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("额外字段")
    public static class ExtraInfo {

        @ApiModelProperty("医助随访计划Id：随访子计划ID")
        private Long adPlanId;
    }
}
