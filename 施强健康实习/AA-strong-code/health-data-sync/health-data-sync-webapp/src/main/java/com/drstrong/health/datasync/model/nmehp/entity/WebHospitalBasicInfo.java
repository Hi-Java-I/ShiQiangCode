package com.drstrong.health.datasync.model.nmehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.time.LocalDate;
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
@TableName("WEB_HOSPITAL_BASIC_INFO")
public class WebHospitalBasicInfo extends Model<WebHospitalBasicInfo> {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String orgCode;

    private String orgName;

    private String orgAddress;

    private String orgContactName;

    private String orgTel;

    private String orgPrincipaName;

    private LocalDate dateStart;

    private LocalDate dateEnd;

    private String economicAttribute;

    private String orgCategory;

    private String orgLevel;

    private String orgGrade;

    private Integer authBeds;

    private Integer avgActualBeds;

    private String orgComment;

    private String deptCommentList;

    private String hosDigitalSign;

    private String recordFeasibility;

    private String recordProve;

    private String recordRulesList;

    private String recordTopology;

    private String fileList;

    private Date updatedLast;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
