package com.naiterui.ehp.bs.patient.service;

import java.util.List;

import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.bo.patient.FamilyBO;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.vo.family.FamilyLiteVO;
import com.naiterui.ehp.bs.patient.vo.family.FamilyVO;
import com.naiterui.ehp.bs.patient.vo.family.param.FamilyParamVO;
import com.naiterui.ehp.bs.patient.vo.family.param.RelationFamilyParamVO;

/**
 * 家庭成员业务逻辑接口层

 * @since 2.18
 */
public interface IPatientFamilyService {

    /**
     * 根据患者id获取家庭成员信息
     * IPatientFamilyService.getFamilyListByPatientId()

     * @Date 2018年6月1日
     * @since 2.18
     * @param patientId
     * @return
     * @throws PatientBusinessException
     */
    List<FamilyLiteVO> getFamilyListByPatientId(Long patientId) throws PatientBusinessException;

    /**
     * 获取个人信息
     * IPatientFamilyService.getSelfInfo()

     * @Date 2018年6月2日
     * @since 2.18
     * @param patientId
     * @return
     * @throws PatientBusinessException
     */
    FamilyVO getSelfInfo(Long patientId) throws PatientBusinessException;

    /**
     * 获取家庭成员本人信息，没有则获取患者基本信息
     * IPatientFamilyService.getSelfOrBaseInfo()

     * @Date 2018年9月20日
     * @since 2.24
     * @param patientId
     * @return
     * @throws PatientBusinessException
     */
    FamilyVO getSelfOrBaseInfo(Long patientId) throws PatientBusinessException;

    /**
     * 保存个人基本信息
     * IPatientFamilyService.saveAndGetSelfInfo()

     * @Date 2018年6月2日
     * @since 2.18
     * @param patientId
     * @return
     * @throws PatientBusinessException
     */
    FamilyVO saveAndGetSelfInfo(Long patientId) throws PatientBusinessException;

    /**
     * 根据ID获取家庭成员信息
     * IPatientFamilyService.getFamilyById()

     * @Date 2018年6月2日
     * @since 2.18
     * @param familyId
     * @return
     * @throws PatientBusinessException
     */
    FamilyVO getFamilyById(Long familyId, Long patientId) throws PatientBusinessException;

    /**
     * 新增家庭成员
     * IPatientFamilyService.insertFamily()

     * @Date 2018年6月2日
     * @since 2.18
     * @param paramVO
     * @throws PatientBusinessException
     */
    void insertFamily(Long patientId, FamilyParamVO paramVO) throws PatientBusinessException;

    /**
     * 添加关联家庭成员信息
     * IPatientFamilyService.insertRalatedFamily()

     * @Date 2018年6月2日
     * @since 2.18
     * @param ralationParamVO
     * @throws PatientBusinessException
     */
    void insertRalatedFamily(Long patientId, RelationFamilyParamVO ralationParamVO) throws PatientBusinessException;

    /**
     * 修改家庭成员信息
     * IPatientFamilyService.updateFamily()

     * @Date 2018年6月2日
     * @since 2.18
     * @param patientId
     * @param paramVO
     * @throws PatientBusinessException
     */
    void updateFamily(Long patientId, Long familyId, FamilyParamVO paramVO) throws PatientBusinessException;

    /**
     * 新增或修改本人信息
     * IPatientFamilyService.insertOrUpdateFamily()

     * @Date 2018年6月2日
     * @since 2.18
     * @param patient
     * @throws PatientBusinessException
     */
    void insertOrUpdateSelf(Patient patient) throws PatientBusinessException;

    /**
     * 患者找医生-新增或修改本人信息
     * IPatientFamilyService.insertOrUpdateSelf()

     * @Date 2018年9月13日
     * @since 2.24
     * @param patientId
     * @param gender
     * @param birth
     * @param phone
     * @throws PatientBusinessException
     */
    FamilyBO insertOrUpdateSelf(Long patientId, Integer gender, String birth, String phone, String name) throws PatientBusinessException;

    /**
     * 根据id获取患者家庭成员
     * IPatientFamilyService.getFamilyById()

     * @Date 2018年6月5日
     * @since 2.18
     * @param familyId
     * @return
     * @throws PatientBusinessException
     */
    FamilyBO getInnerFamilyById(Long familyId) throws PatientBusinessException;

    /**
     * 判断家庭成员关系（根据姓名、性别、年龄）
     * IPatientFamilyService.judgeFamily()
     * @Author lichaopi
     * @Date 2018年6月27日
     * @since 1.0.0
     * @param name
     * @param gender
     * @param age
     * @param ageUnit
     * @return
     * @throws PatientBusinessException
     */
    Integer judgeFamily(Long patientId, String name, Integer gender, Integer age, String ageUnit) throws PatientBusinessException;

    /**
     * 判断是否本人
     * IPatientFamilyService.judgeOneself()
     * @Author lichaopi
     * @Date 2018年7月19日
     * @since 1.0.0
     * @param patientId
     * @param name
     * @param gender
     * @param age
     * @param ageUnit
     * @return 1:是本人：2不是本人：3:患者没有填写记录
     * @throws PatientBusinessException
     */
    Integer judgeOneself(Long patientId, String name, Integer gender, Integer age, String ageUnit) throws PatientBusinessException;

    /**
     * @param paramVO
     *
     * @return void
     *
     * @throws PatientBusinessException
     * @method syncOneselfFamilyInfo 信息
     * @author chengqiang
     * @description 同步本人家庭成员信息
     * @date 2018/11/22 14:42
     **/
    void syncOneselfFamilyInfo(Long patientId, RelationFamilyParamVO paramVO) throws PatientBusinessException;

}
