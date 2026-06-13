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
 * 
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("SIGN_HOSPITAL_BASIC_INFO")
public class SignHospitalBasicInfo extends Model<SignHospitalBasicInfo> {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String webOrgCode;

    private String webOrgName;

    private String orgCode;

    private String orgName;

    private String orgLevel;

    private String nature;

    private String orgTel;

    private String orgPrincipaName;

    private String orgPrincipaTel;

    private String address;

    private String orgComment;

    private Date signTime;

    private Integer signLife;

    private Date updatedLast;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
