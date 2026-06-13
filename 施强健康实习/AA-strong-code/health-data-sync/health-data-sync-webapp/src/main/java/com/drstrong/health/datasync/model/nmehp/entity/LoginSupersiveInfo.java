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
@TableName("LOGIN_SUPERSIVE_INFO")
public class LoginSupersiveInfo extends Model<LoginSupersiveInfo> {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String orgCode;

    private String orgName;

    private String loginDocCode;

    private String loginDocName;

    private Date loginTime;

    private String loginDocPhoto;

    private Date updatedLast;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
