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
@TableName("DOCTOR_BASIC_INFO")
public class DoctorBasicInfo extends Model<DoctorBasicInfo> {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String orgCode;

    private String orgName;

    private String inDocCode;

    private String docType;

    private String docName;

    private String geCode;

    private String geName;

    private String nationCode;

    private String nationName;

    private String docAddress;

    private String docEdu;

    private String docPosition;

    private String docComment;

    private String titleCode;

    private String titleName;

    private String workInstCode;

    private String workInstName;

    private String docDeptCode;

    private String docDeptName;

    private String docTel;

    private String idCard;

    private String pracNo;

    private Date pracRecDate;

    private String certNo;

    private Date certRecDate;

    private String titleNo;

    private Date titleRecDate;

    private String pracType;

    private String pracScopeApproval;

    private String qualifyOrNot;

    private String professional;

    private String agreeTerms;

    private Date docMultiSitedDateStart;

    private Date docMultiSitedDateEnd;

    private String hosOpinion;

    private String hosDigitalSign;

    private Date hosOpinionDate;

    private String medPriceList;

    private String employFilesList;

    private String digitalSign;

    private Integer recordFlag;

    private Integer hosConfirmFlag;

    private Integer presRecordFlag;

    private String docMultiSitedRecordList;

    private String idCardList;

    private String certDocPracList;

    private String titleCertList;

    private String docCertList;

    private String docPhoto;

    private Date updatedLast;

    private String orgRegNo;

    private String orgAddress;

    private String orgPostalCode;

    private String orgTel;

    private LocalDate docBirthdate;

    private String docPostalCode;

    private String healthCondition;

    private String appraisalContent;

    private String punishContent;

    private String otherContent;

    private String workExperienceList;

    private String pracLevel;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
