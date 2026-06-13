package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import lombok.Data;

import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/6/13
 * @Description: 机构数据首次上传后，后续存在医疗人员信息增加、修改操作
 */
@Data
public class UploadDoctorIndicatorsVO extends BaseVO {
    private static final long serialVersionUID = -1550212649285323456L;
    //人员ID
    private String doctorID;
    //人员姓名
    private String doctorName;
    //身份证号码
    private String doctorCertID;
    //性别 1男 2女 3未知
    private String sex;
    //出生年月
    private Date birthday;
    //人员所属的诊疗科目代码
    private String subjectCode;
    //医师所属的诊疗科目名称
    private String subjectname;
    //人员所属临床科室代码
    private String deptID;
    //人员所属临床科室名称
    private String deptName;
    //资格证书编码 人员为医生、药师时需要
    private String doctorCertCode;
    //执业证书编码 人员为医生、护士时需要
    private String doctorWorkCode;
    //第一执业机构ID
    private String firstWorkUnitId;
    //第一执业机构名称
    private String firstUnitName;
    //医生所在机构名称 一般和organName一致
    private String doctorUnitName;
    //执业证书发证日期（药师、护士为资格证书）
    private Date doctorWorkDate;
    //执业类别 1 医生 2 护士 3  药师
    private String doctorWorkType;
    //移动电话
    private String mobile;
    //人员职称ID
    private String doctorTileID;
    //人员职称
    private String doctorTile;
    
}