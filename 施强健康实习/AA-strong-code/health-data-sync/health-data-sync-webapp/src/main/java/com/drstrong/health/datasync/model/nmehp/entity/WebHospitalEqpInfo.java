package com.drstrong.health.datasync.model.nmehp.entity;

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
 * 
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("WEB_HOSPITAL_EQP_INFO")
public class WebHospitalEqpInfo extends Model<WebHospitalEqpInfo> {

    private static final long serialVersionUID=1L;

    private Integer id;

    private String orgCode;

    private String orgName;

    private Date fillDate;

    private String remoteClinicEqpList;

    private String remoteConsultEqpList;

    private String remoteEcgEqpList;

    private String remoteImageEqpList;

    private String remotePatholEqpList;

    private String otherEqpList;

    private String fileList;

    private Date updatedLast;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
