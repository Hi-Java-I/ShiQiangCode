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
@TableName("WEB_APPOINTMENT_INFO")
public class WebAppointmentInfo extends Model<WebAppointmentInfo> {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String orgCode;

    private String orgName;

    private Integer appointNo;

    private Integer ptId;

    private Integer ptNo;

    private String geCode;

    private String geName;

    private String ptAge;

    private Date ptBirthdate;

    private Integer idNo;

    private String ptTel;

    private String ptDistrict;

    private String appointOrgCode;

    private String appointOrgName;

    private String appointDeptCode;

    private String appointDeptName;

    private String appointDocCode;

    private String appointDocName;

    private Date appointTime;

    private Date appointDate;

    private String visitTimeScop;

    private Integer cancelFlag;

    private Date cancelTime;

    private Date updatedLast;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
