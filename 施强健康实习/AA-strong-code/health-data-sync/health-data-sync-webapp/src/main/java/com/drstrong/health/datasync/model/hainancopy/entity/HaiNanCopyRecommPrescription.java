package com.drstrong.health.datasync.model.hainancopy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.drstrong.health.datasync.annotation.SourceTable;
import com.drstrong.health.datasync.model.ehp.entity.RecommPrescription;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 推荐药方原始信息
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("recomm_prescription")
@SourceTable(RecommPrescription.class)
public class HaiNanCopyRecommPrescription extends Model<HaiNanCopyRecommPrescription> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 处方ID
     */
    private Long recommendId;

    /**
     * 签名文件名称
     */
    private String prescriptionPhotoName;

    /**
     * 签名文件位置
     */
    private String prescriptionPhotoUrl;

    /**
     * 文件类型(1:原始处方, 2:医师签名, 3:药师签名)
     */
    private Integer type;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 版本控制
     */
    private Integer version;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
