package com.drstrong.health.datasync.model.nmehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.util.Date;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 医生信息表(从海南监管库DOCTOR_BASIC_INFO同步)
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("DOCTOR_BASIC_INFO_EASY")
public class DoctorBasicInfoEasy extends Model<DoctorBasicInfoEasy> {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 医生科室id
     */
    private String docDeptCode;

    /**
     * 医生科室名称
     */
    private String docDeptName;

    /**
     * 医生名称
     */
    private String docName;

    /**
     * 医生监管内部代码
     */
    private String inDocCode;

    /**
     * 医生id，通过编辑in_doc_code获得
     */
    private Long doctorId;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 编辑时间
     */
    private Date updatedAt;

    /**
     * 创建者
     */
    private String createdBy;

    /**
     * 修改者
     */
    private String updateBy;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
