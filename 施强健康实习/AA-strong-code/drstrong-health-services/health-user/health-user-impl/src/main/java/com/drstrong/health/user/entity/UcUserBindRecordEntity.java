package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 用户扫码绑定记录表
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("uc_user_bind_record")
public class UcUserBindRecordEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 绑定者ID
     */
    private Long bindUser;

    /**
     * 被绑定者ID
     */
    private Long beBindUser;

    /**
     * 医患绑定类型 0：未知；1：扫码绑定；2：三方渠道绑定
     */
    private Integer bindType;


    /**
     * 0:未知；1：医患关系(绑定者：患者，被绑定者：医生)'；2：BD医生绑定关系(绑定者：BD，被绑定者：医生)
     */
    private Integer relationType;


    /**
     * 绑定来源：0-未知 1-MCN 2-微信公众号 21-医生二维码 22-BD二维码 23-患者端医生二维码 3-他人代付 4-自主注册/绑定 5-合作医院 51-合作科室 52-合作社区 53-医生个人合作 54-合作医院自定义 6-医生个人公众号 7-BD拉新 8-微信视频号 9-患者推荐
     */
    private Integer source;

    /**
     * 合作主体id，需要前端先生成一个，后面数据多了，可以创建一张表
     */
    private Integer cooperationId;

    /**
     * 合作主体名称
     */
    private String cooperationName;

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
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;

    /**
     * 备注
     */
    private String remarks;


}
