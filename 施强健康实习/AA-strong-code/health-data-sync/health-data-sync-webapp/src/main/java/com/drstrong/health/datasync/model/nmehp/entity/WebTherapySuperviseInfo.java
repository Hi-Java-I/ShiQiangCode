package com.drstrong.health.datasync.model.nmehp.entity;

import java.math.BigDecimal;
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
@TableName("WEB_THERAPY_SUPERVISE_INFO")
public class WebTherapySuperviseInfo extends Model<WebTherapySuperviseInfo> {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String orgCode;

    private String orgName;

    private Date visitTime;

    private Date visitFinishTime;

    private String visitDeptCode;

    private String visitDeptName;

    private String visitDocCode;

    private String visitDocName;

    private String ptId;

    private String medRdNo;

    private Integer revisitFlag;

    private String firstVisitOrgCode;

    private String firstVisitOrgName;

    private String medClassCode;

    private String medClassName;

    private BigDecimal price;

    private String ptNo;

    private String geCode;

    private String geName;

    private Integer ptAge;

    private LocalDate ptBirthdate;

    private String idNo;

    private String ptTel;

    private String ptDistrict;

    private String consultDocList;

    private String diseasesCode;

    private String diseasesName;

    private String complaintContent;

    private String presentIllness;

    private String pastHistory;

    private Integer askOrMed;

    private String procIndexList;

    private Date updatedLast;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
