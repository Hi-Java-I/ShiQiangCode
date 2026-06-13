package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.time.LocalDateTime;
import java.util.Date;
import java.io.Serializable;
import java.util.Date;

import com.drstrong.health.datasync.annotation.EhpJoin;
import com.drstrong.health.datasync.annotation.EhpJoins;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanCureConsult;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDoctor;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDrPatientRemarkname;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanPatient;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 问诊
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("cure_consult")
public class CureConsult extends Model<CureConsult> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    @EhpJoin(value = "id",clazz = HaiNanCureConsult.class)
    private Long id;

    /**
     * 群组id
     */
    private String groupId;

    /**
     * 问诊类型：0图文问诊、1音视频问诊
     */
    private Integer consultType;

    /**
     * 问诊状态：0待问诊（待支付）、1进行中、2问诊自动结束、3超时自动取消，4医生手动取消，5待接诊，21医生主动关闭，22医生拒诊，23医生超时未接诊
     */
    private Integer consultStatus;

    /**
     * 问诊来源：0：在线问诊  1：预约挂号
     */
    private Integer consultSource;

    /**
     * 发起人类型：0患者发起、1医生发起、2医助发起
     */
    private Integer creatorType;

    /**
     * 医生id
     */
    @EhpJoins({
            @EhpJoin(value = "uc_user_id",clazz = HaiNanDoctor.class)
    })
    private Long doctorId;

    /**
     * 患者id
     */
    @EhpJoins({
            @EhpJoin(value = "uc_user_id",clazz = HaiNanPatient.class)
    })
    private Long patientId;

    /**
     * 医助id
     */
    private Long doctorAssistantId;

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

    /**
     * 患者旧id
     */
    private Long oldPatientId;

    /**
     * 互联网医院id
     */
    private Integer agencyId;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
