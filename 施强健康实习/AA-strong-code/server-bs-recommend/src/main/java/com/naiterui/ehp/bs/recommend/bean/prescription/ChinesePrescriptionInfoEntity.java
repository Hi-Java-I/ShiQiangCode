package com.naiterui.ehp.bs.recommend.bean.prescription;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;


import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 中药处方扩展信息表
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-12
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "chinese_prescription_info", autoResultMap = true)
public class ChinesePrescriptionInfoEntity implements Serializable {


    private static final long serialVersionUID = 6241054348666877532L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 处方编号
     */
    private String prescriptionSn;

    /**
     * 剂型
     */
    private Integer dosageType;

    /**
     * 处方禁忌,json数组
     */
    @TableField(value = "prescription_taboo_info", typeHandler = JacksonTypeHandler.class)
    private List<String> prescriptionTabooInfo;

    /**
     * 推荐理由
     */
    private String recomReason;

    /**
     * 来源备注
     */
    private String sourceRemark;

    /**
     * 功效
     */
    private String efficacy;

    /**
     * 适用人群
     */
    private String indications;

    /**
     * 后台配置的基础使用次数
     */
    private Integer baseFrequencyNum;

    /**
     * 处方图片地址,json数组
     */
    @TableField(value = "image_url", typeHandler = JacksonTypeHandler.class)
    private List<String> imageUrl;

    /**
     * 医生使用人数
     */
    private Integer doctorUseNum;

    /**
     * 价格，单位：分
     */
    private Long price;

    /**
     * 是否允许查看剂量，0否 1是
     */
    private Integer dosagesShowState;

    /**
     * 推荐处方有效率是否展示 0否 1是
     */
    private Integer efficientShowState;

    /**
     * 参考文献 json
     */
    @TableField(value = "bibliography", typeHandler = JacksonTypeHandler.class)
    private List<Bibliography> bibliography;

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
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    private Integer delFlag;


    @AllArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("参考文献")
    public static class Bibliography implements Serializable {

        private static final long serialVersionUID = -5664599165194620264L;

        /**
         * 内容
         */
        private String content;


        /**
         * 文献链接
         */
        private String linkUrl;

    }
}
