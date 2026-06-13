package com.drstrong.health.datasync.model.hainanehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.time.LocalDateTime;
import java.util.Date;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 问诊
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("cure_consult")
public class HaiNanCureConsult extends Model<HaiNanCureConsult> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 群组id
     */
    private String groupId;

    /**
     * 发起人类型：0患者发起、1医生发起
     */
    private Integer consultType;

    /**
     * 问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消、4医生主动取消
     */
    private Integer consultStatus;

    /**
     * 发起人类型：0患者发起、1医生发起
     */
    private Integer creatorType;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 开始时间（付费从支付成功算起；免费和创建时间相同）
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 是否免费：0是、1否
     */
    private Integer free;

    /**
     * 价格，以分为单位
     */
    private Integer price;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 删除标记：1已删除，0未删除
     */
    private Integer deleteFlag;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
