package com.drstrong.health.datasync.model.mall.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2024/10/16 16:11
 */
@Data
@TableName("pms_patient_spu_blacklist")
public class PatientSpuBlacklistEntity implements Serializable {
    private static final long serialVersionUID = -2336387706333813552L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户id
     */
    private Long ucPatientId;

    /**
     * spu编码集合，对应药品库规格编码
     */
    private String spuDetailInfo;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    private int delFlag;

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
     * 患者药品黑名单(无效退款患者
     */
    private Date changedAt;
}
