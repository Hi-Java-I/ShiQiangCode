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
@TableName("PRESCRIPTION")
public class Prescription extends Model<Prescription> {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String presNo;

    private String presClassCode;

    private String presClassName;

    private String ptId;

    private String medRdNo;

    private String medClassCode;

    private String medClassName;

    private String ptNo;

    private String geCode;

    private String geName;

    private Integer ptAge;

    private LocalDate birthday;

    private String idNo;

    private String ptTel;

    private String ptDistrict;

    private String insClassCode;

    private String insClassName;

    private String orgCode;

    private String orgName;

    private String visitDeptCode;

    private String visitDeptName;

    private String presDeptCode;

    private String presDeptName;

    private Date presTime;

    private String presDocCode;

    private String presDocName;

    private String presDocPhoteData;

    private Date reviewTime;

    private String reviewDocCode;

    private String reviewDocName;

    private Date trialTime;

    private String trialDocCode;

    private String trialDocName;

    private String diagCodeType;

    private String diseasesCode;

    private String diseasesName;

    private Integer diseasesType;

    private Integer mobilityFlag;

    private Integer longMedicalFlag;

    private Integer presEffecDays;

    private BigDecimal totalPrice;

    private String presPhotosList;

    private Date updatedLast;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
