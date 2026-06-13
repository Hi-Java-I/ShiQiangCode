package com.drstrong.health.user.entity;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.user.handler.LongListTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 推荐医生配置表
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2025-03-12
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("recommend_doctor_config")
public class RecommendDoctorConfigEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 标签ID
     */
    @TableField(value = "tag_ids", typeHandler = LongListTypeHandler.class)
    private List<Long> tagIds;

    /**
     * 医生用户中心ID
     */
    private Long ucDoctorId;

    /**
     * 权重
     */
    private Integer weight;

    /**
     * 推荐类型:1系统推荐，2患者查找
     */
    private Integer recommendType;

    /**
     * 推荐配额
     */
    private Integer recommendQuota;

    /**
     * 当前已推荐次数
     */
    private Integer currentQuota;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    private LocalDateTime changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 删除标记  1：已删除  0 ：正常未删除
     */
    private Integer delFlag;

    /**
     * 版本号
     */
    private Integer version;

    public List<Long> getTagIds() {
        if (CollUtil.isEmpty(tagIds)) {
            return CollUtil.newArrayList();
        }
        return JSON.parseArray(JSON.toJSONString(tagIds), Long.class);
    }
}
