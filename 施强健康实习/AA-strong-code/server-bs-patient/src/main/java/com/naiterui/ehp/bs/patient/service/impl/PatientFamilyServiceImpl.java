package com.naiterui.ehp.bs.patient.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import cn.hutool.extra.pinyin.PinyinUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONObject;
import com.naiterui.ehp.bp.constants.CommonConstantEnum;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO.AgeUnitEunm;
import com.naiterui.ehp.bp.domain.Patient;
import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bp.bo.patient.FamilyBO;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.patient.dao.IPatientFamilyDao;
import com.naiterui.ehp.bs.patient.domain.PatientFamily;
import com.naiterui.ehp.bs.patient.enums.FamilyRelationEnum;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IPatientFamilyService;
import com.naiterui.ehp.bs.patient.utils.LimitValueConfig;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.vo.family.FamilyLiteVO;
import com.naiterui.ehp.bs.patient.vo.family.FamilyVO;
import com.naiterui.ehp.bs.patient.vo.family.param.FamilyParamVO;
import com.naiterui.ehp.bs.patient.vo.family.param.RelationFamilyParamVO;

/**
 * 家庭成员业务逻辑实现层

 * @since 2.18
 */
@Service
public class PatientFamilyServiceImpl implements IPatientFamilyService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PatientFamilyServiceImpl.class);
    @Autowired
    private IPatientFamilyDao patientFamilyDao;
    @Autowired
    private IPatientDao patientDao;
    /** 本人 */
    private static final int RELATION_ONESELF = 1;
    /** 没有本人 */
    private static final int RELATION_NOT_ONSELF = 2;
    /** 没有家庭成员关系和本人信息（姓名、性别、年龄） */
    private static final int RELATION_NOT = 3;

    @Override
    public List<FamilyLiteVO> getFamilyListByPatientId(Long patientId) throws PatientBusinessException {
        List<PatientFamily> familyList = patientFamilyDao.getFamilyListByPatientId(patientId);
        List<FamilyLiteVO> familyVOList = new ArrayList<>();
        if (familyList != null && familyList.size() > 0) {
            FamilyLiteVO litevo = null;
            for (PatientFamily family : familyList) {
                litevo = new FamilyLiteVO();
                BeanUtils.copyProperties(family, litevo);
                this.setFamilyLiteVOAge(litevo, family.getBirth());
                familyVOList.add(litevo);
            }
        }
        return familyVOList;
    }

    /**
     * 给家庭成员年龄赋值
     * PatientFamilyServiceImpl.setFamilyLiteVOAge()

     * @Date 2018年6月2日
     * @since 2.18
     * @param familyLiteVO
     * @param birthDay
     */
    private void setFamilyLiteVOAge(FamilyLiteVO familyLiteVO, Date birthDay) {
        if (familyLiteVO != null && birthDay != null) {
            JSONObject ageJson = this.getAge(birthDay);
            if (ageJson != null) {
                familyLiteVO.setAge(ageJson.getInteger("age") + ageJson.getString("ageUnit"));
            }
        }
    }

    @Override
    public FamilyVO getSelfInfo(Long patientId) throws PatientBusinessException {
        PatientFamily selfInfo = patientFamilyDao.getSelfInfo(patientId);
        if (selfInfo != null) {
            FamilyVO familyVO = new FamilyVO();
            BeanUtils.copyProperties(selfInfo, familyVO);
            return familyVO;
        }
        return null;
    }

    @Override
    public FamilyVO getSelfOrBaseInfo(Long patientId) throws PatientBusinessException {
        Patient patient = patientDao.getPatient(patientId);
        if (patient == null) {
            LOGGER.error("patient not exist : patientId {}", patientId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        FamilyVO selfInfo = new FamilyVO();
        Integer selfCode = FamilyRelationEnum.RELATION_ONESELF.getValue();
        selfInfo.setRelation(selfCode);
        selfInfo.setName(StringUtils.isEmpty(patient.getName()) ? patient.getNickName() : patient.getName());
        selfInfo.setGender(patient.getGender());
        selfInfo.setPhone(patient.getPhone());
        selfInfo.setIdCard(StringUtils.isEmpty(patient.getIdCard()) ? "" : patient.getIdCard());

        if (patient.getBirthday() != null) {
            selfInfo.setBirth(patient.getBirthday().getTime());
        }
        return selfInfo;
    }

    @Override
    public FamilyVO saveAndGetSelfInfo(Long patientId) throws PatientBusinessException {
        PatientFamily selfInfo = patientFamilyDao.getSelfInfo(patientId);
        // 如果家庭成员表中本人信息为空，则判断个人资料信息是否维护过，维护过则带入个人资料信息
        if (selfInfo == null) {
            Patient patient = patientDao.getPatient(patientId);
            selfInfo = this.initSelfFromBaseInfo(patient);
        }
        if (selfInfo != null) {
            FamilyVO liteVO = new FamilyVO();
            BeanUtils.copyProperties(selfInfo, liteVO);
            if (selfInfo.getBirth() != null) {
                liteVO.setBirth(selfInfo.getBirth().getTime());
            }
            liteVO.setIdCard(StringUtils.isEmpty(liteVO.getIdCard()) ? "" : liteVO.getIdCard());
            return liteVO;
        }
        return null;
    }

    private PatientFamily initSelfFromBaseInfo(Patient patient) {
        if (patient != null && StringUtils.isNotEmpty(patient.getName()) && patient.getBirthday() != null) {
            PatientFamily selfInfo = new PatientFamily();
            selfInfo.setPatientId(patient.getId());
            Integer selfCode = FamilyRelationEnum.RELATION_ONESELF.getValue();
            selfInfo.setRelation(selfCode);
            selfInfo.setName(patient.getName());
            selfInfo.setGender(patient.getGender());
            selfInfo.setBirth(patient.getBirthday());
            selfInfo.setPhone(patient.getPhone());
            selfInfo.setIdCard(patient.getIdCard());
            selfInfo.setCreatedAt(new Date());
            patientFamilyDao.save(selfInfo);
            return selfInfo;
        }
        return null;
    }

    /**
     * 根据出生日期计算年龄
     * PatientFamilyServiceImpl.getAge()

     * @Date 2018年6月2日
     * @since 2.18
     * @param birthDay
     * @return
     */
    private JSONObject getAge(Date birthDay) {
        if (birthDay != null) {
            Date now = new Date();
            int differDays = DateUtil.getTotalDay(birthDay, now);
            int age = 0;
            String ageUnit = AgeUnitEunm.YEAR.getUnit();
            if (differDays >= 365) {
                age = differDays / 365;
            } else if (differDays >= 30 && differDays < 365) {
                double dage = differDays / 30.0;
                age = (int) Math.rint(dage);
                ageUnit = AgeUnitEunm.MONTH.getUnit();
            } else if (differDays >= 0 && differDays < 30) {
                double dage = differDays / 7.0;
                age = (int) Math.rint(dage);
                if (age == 0) {
                    age = 1;
                }
                ageUnit = AgeUnitEunm.WEEK.getUnit();
            }
            JSONObject json = new JSONObject();
            json.put("age", age);
            json.put("ageUnit", ageUnit);
            return json;
        }
        return null;
    }

    @Override
    public FamilyVO getFamilyById(Long familyId, Long patientId) throws PatientBusinessException {
        PatientFamily selfInfo = this.validFamily(familyId, patientId);
        FamilyVO familyVO = new FamilyVO();
        BeanUtils.copyProperties(selfInfo, familyVO);
        if (selfInfo.getBirth() != null) {
            familyVO.setBirth(selfInfo.getBirth().getTime());
        }
        return familyVO;
    }

    /**
     * 校验是否是合法家庭成员
     * PatientFamilyServiceImpl.validFamily()

     * @Date 2018年6月2日
     * @since 2.18
     * @param familyId
     * @param patientId
     * @return
     * @throws PatientBusinessException
     */
    private PatientFamily validFamily(Long familyId, Long patientId) throws PatientBusinessException {
        PatientFamily family = patientFamilyDao.get(familyId);
        if (family == null || family.getPatientId() == null || family.getPatientId().longValue() != patientId) {
            LOGGER.warn("错误的成员信息，familyId : {}, patientId: {}, family: {}", familyId, patientId, family);
            throw new PatientBusinessException(ExceptionCodes.ILLEGAL_REQUEST);
        }
        return family;
    }

    @Override
    public void insertFamily(Long patientId, FamilyParamVO paramVO) throws PatientBusinessException {
        this.addFamily(patientId, paramVO, false);
    }

    private void addFamily(Long patientId, FamilyParamVO paramVO, boolean relationSource) throws PatientBusinessException {
        this.validFamilyParam(paramVO);
        // 判断添加的是否是本人，如果本人已经存在不能再次添加；添加本人成功需要更新个人资料
        boolean addSelf = false;
        if (paramVO.getRelation() == FamilyRelationEnum.RELATION_ONESELF.getValue().intValue()) {
            PatientFamily selfInfo = patientFamilyDao.getSelfInfo(patientId);
            if (selfInfo != null) {
                LOGGER.warn("本人信息已经存在，添加失败， patientId: {}, family: {}", patientId, paramVO);
                throw new PatientBusinessException(ExceptionCodes.ILLEGAL_REQUEST);
            }
            addSelf = true;
        } else if (!relationSource) {
            // 校验是否已经有本人信息，如果没有则提示先添加本人信息
            PatientFamily selfInfo = patientFamilyDao.getSelfInfo(patientId);
            if (selfInfo == null) {
                LOGGER.warn("还未添加本人信息，添加失败， patientId: {}, family: {}", patientId, paramVO);
                throw new PatientBusinessException(ExceptionCodes.ILLEGAL_REQUEST);
            }
        }
        PatientFamily family = new PatientFamily();
        BeanUtils.copyProperties(paramVO, family);
        family.setPatientId(patientId);
        String birthStr = paramVO.getBirth();
        if (StringUtils.isNotEmpty(birthStr)) {
            Date birth = DateUtil.parseStrToDateTime(birthStr);
            family.setBirth(birth);
        }
        family.setCreatedAt(new Date());

        patientFamilyDao.save(family);

        // 同步本人信息
        if (addSelf) {
            Patient patient = patientDao.getPatient(patientId);
            if (patient != null) {
                this.syncSelfToBaseInfo(family, patient);
                patient.setChangedAt(new Date());
                patientDao.update(patient);
            }
        }
    }

    private void syncSelfToBaseInfo(PatientFamily family, Patient patient) throws PatientBusinessException {
        if (patient == null || family == null) {
            return;
        }
        if (!family.getName().equals(patient.getName())) {
            patient.setName(family.getName());
            patient.setFullNamePinyin(PinyinUtil.getPinyin(patient.getName()).replaceAll(" ", ""));
            patient.setFirstNamePinyin(PinyinUtil.getFirstLetter(patient.getName(), "").toUpperCase());
        }
        if (patient.getGender() == null || family.getGender() == null || patient.getGender().intValue() != family.getGender().intValue()) {
            patient.setGender(family.getGender());
        }
        Date birth = family.getBirth();
        Date baseBirth = patient.getBirthday();
        if (birth == null || baseBirth == null || birth.getTime() != baseBirth.getTime()) {
            patient.setBirthday(family.getBirth());
        }
        // 返写个人中心不返写手机号码
        // String phone = family.getPhone();
        // String basePhone = patient.getPhone();
        // if (phone == null || basePhone == null || !phone.equals(basePhone)) {
        // patient.setPhone(family.getPhone());
        // }

        String idCard = family.getIdCard();
        String baseIdCard = patient.getIdCard();
        if (idCard == null || baseIdCard == null || !idCard.equals(baseIdCard)) {
            patient.setIdCard(family.getIdCard());
        }
    }

    @Override
    public void insertRalatedFamily(Long patientId, RelationFamilyParamVO ralationParamVO) throws PatientBusinessException {
        FamilyParamVO memberParamVO = ralationParamVO.getMemberParamVO();
        FamilyParamVO selfParamVO = ralationParamVO.getSelfParamVO();
        this.validFamilyParam(memberParamVO);
        this.validFamilyParam(selfParamVO);
        // 先插入本人信息
        selfParamVO.setRelation(FamilyRelationEnum.RELATION_ONESELF.getValue());
        this.addFamily(patientId, selfParamVO, true);
        // 再插入其他家庭成员信息
        this.addFamily(patientId, memberParamVO, true);
    }

    /**
     * 校验添加成员参数
     * PatientFamilyServiceImpl.validFamilyParam()

     * @Date 2018年6月2日
     * @since 2.18
     * @param paramVO
     * @throws PatientBusinessException
     */
    private void validFamilyParam(FamilyParamVO paramVO) throws PatientBusinessException {
        if (paramVO == null) {
            LOGGER.warn("成员参数信息为空，paramVO: {}", paramVO);
            throw new PatientBusinessException(ExceptionCodes.ILLEGAL_REQUEST);
        }
        String name = paramVO.getName();
        //校验姓名合法
        if (!com.naiterui.ehp.bs.patient.utils.StringUtil.valRealName(name)) {
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NAME_NOT_RULE);
        }
        if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_FAMILY_NAME, name)) {
            LOGGER.warn("家庭成员姓名不合法，name: {}", name);
            throw new PatientBusinessException(ExceptionCodes.FAMILY_NAME_ERROR);
        }

        Integer gender = paramVO.getGender();
        if (gender == null
                || (CommonConstantEnum.GENDER_FEMALE.getId().intValue() != gender && CommonConstantEnum.GENDER_MALE.getId().intValue() != gender)) {
            LOGGER.warn("家庭成员性别输入错误，gender: {}", gender);
            throw new PatientBusinessException(ExceptionCodes.ILLEGAL_REQUEST);
        }

        String birth = paramVO.getBirth();
        if (StringUtils.isEmpty(birth)) {
            LOGGER.warn("家庭成员出生日期为空，birth: {}", birth);
            throw new PatientBusinessException(ExceptionCodes.ILLEGAL_REQUEST);
        }

        String phone = paramVO.getPhone();
        if (FamilyRelationEnum.RELATION_ONESELF.getValue().equals(paramVO.getRelation()) && !StringUtil.isMobileNum(phone)) {
            LOGGER.warn("家庭成员本人电话号码格式不正确，phone: {}", phone);
            throw new PatientBusinessException(ExceptionCodes.FAMILY_PHONE_ERROR);
        }
        String idCard = paramVO.getIdCard();
        if (StringUtils.isNotEmpty(idCard) && !StringUtil.idcardvalidate(idCard)) {
            LOGGER.warn("家庭成员身份证号格式不正确，idCard: {}", idCard);
            throw new PatientBusinessException(ExceptionCodes.FAMILY_IDCARD_ERROR);
        }
    }

    @Override
    public void updateFamily(Long patientId, Long familyId, FamilyParamVO paramVO) throws PatientBusinessException {
        this.validFamilyParam(paramVO);
        // 判断是否是该患者的家庭成员
        PatientFamily family = this.validFamily(familyId, patientId);
        BeanUtils.copyProperties(paramVO, family);
        String birthStr = paramVO.getBirth();
        if (StringUtils.isNotEmpty(birthStr)) {
            Date birth = DateUtil.parseStrToDateTime(birthStr);
            family.setBirth(birth);
        }
        family.setChangedAt(new Date());
        patientFamilyDao.update(family);

        // 同步本人信息
        if (paramVO.getRelation() == FamilyRelationEnum.RELATION_ONESELF.getValue().intValue()) {
            Patient patient = patientDao.getPatient(patientId);
            if (patient != null) {
                this.syncSelfToBaseInfo(family, patient);
                patient.setChangedAt(new Date());
                patientDao.update(patient);
            }
        }

    }

    @Override
    public FamilyBO insertOrUpdateSelf(Long patientId, Integer gender, String birth, String phone, String name) throws PatientBusinessException {
        // 查询个人信息
        PatientFamily selfInfo = patientFamilyDao.getSelfInfo(patientId);
        boolean needSync = false;
        if (selfInfo == null) {
            Patient patient = patientDao.getPatient(patientId);
            if (patient == null) {
                LOGGER.error("新增本人家庭成员失败，患者信息不存在。patientId: {}", patientId);
                throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
            }
            selfInfo = new PatientFamily();
            //String name = StringUtils.isNotBlank(patient.getName()) ? patient.getName() : patient.getNickName();
            selfInfo.setName(name);
            selfInfo.setPatientId(patientId);
            selfInfo.setGender(gender);
            selfInfo.setRelation(FamilyRelationEnum.RELATION_ONESELF.getValue());
            if (birth != null) {
                Date birthDay = DateUtil.parseStrToDateTime(birth);
                selfInfo.setBirth(birthDay);
            }
            selfInfo.setPhone(phone);
            selfInfo.setCreatedAt(new Date());
            patientFamilyDao.save(selfInfo);
            needSync = true;
        } else {
            // 如果有个人信息，判断是否变更
            String savedPhone = "";
            if (selfInfo.getPhone() != null) {
                savedPhone = selfInfo.getPhone();
            }
            if (phone == null) {
                phone = "";
            }
            String savedBirth = "";
            if(selfInfo.getBirth() != null){
                savedBirth = DateUtil.formatDate(selfInfo.getBirth(), DateUtil.DATE_FORMAT);
            }
            Date birthDay = null;
            if(birth != null){
                birthDay = DateUtil.parseStrToDateTime(birth);
                birth = DateUtil.formatDate(birthDay, DateUtil.DATE_FORMAT);
            }

            if (!(selfInfo.getName().equals(name)
                    && selfInfo.getGender().equals(gender)
                    && savedPhone.equals(phone)
                    && savedBirth.equals(birth))) {
                selfInfo.setName(name);
                selfInfo.setGender(gender);
                selfInfo.setBirth(birthDay);
                selfInfo.setPhone(phone);
                selfInfo.setChangedAt(new Date());
                patientFamilyDao.update(selfInfo);
                needSync = true;
            }
        }

        // 同步个人中心信息，手机号不同步
        if (needSync) {
            Patient patient = patientDao.getPatient(patientId);
            if (patient != null) {
                this.syncSelfToBaseInfo(selfInfo, patient);
                patient.setChangedAt(new Date());
                patientDao.update(patient);
            }
        }

        FamilyBO bo = new FamilyBO();
        BeanUtils.copyProperties(selfInfo, bo);
        if (selfInfo.getBirth() != null) {
            bo.setBirth(selfInfo.getBirth().getTime());
            JSONObject ageJson = this.getAge(selfInfo.getBirth());
            if (ageJson != null) {
                bo.setAge(ageJson.getInteger("age"));
                bo.setAgeUnit(ageJson.getString("ageUnit"));
            }
        }
        return bo;
    }

    @Override
    public void insertOrUpdateSelf(Patient patient) throws PatientBusinessException {
        if (patient == null) {
            return;
        }
        PatientFamily selfInfo = patientFamilyDao.getSelfInfo(patient.getId());
        if (selfInfo == null) {
            // 新增本人信息
            this.initSelfFromBaseInfo(patient);
        } else {
            // 更新本人信息
            this.syncBaseInfoToSelf(patient, selfInfo);
            selfInfo.setChangedAt(new Date());
            patientFamilyDao.update(selfInfo);
        }
    }

    private void syncBaseInfoToSelf(Patient patient, PatientFamily family) throws PatientBusinessException {
        if (patient == null || family == null) {
            return;
        }
        if (!patient.getName().equals(family.getName())) {
            family.setName(patient.getName());
        }
        if (patient.getGender() == null || family.getGender() == null || patient.getGender().intValue() != family.getGender().intValue()) {
            family.setGender(patient.getGender());
        }
        Date birth = family.getBirth();
        Date baseBirth = patient.getBirthday();
        if (birth == null || baseBirth == null || birth.getTime() != baseBirth.getTime()) {
            family.setBirth(patient.getBirthday());
        }

        String phone = family.getPhone();
        String basePhone = patient.getPhone();
        if (phone == null || basePhone == null || !phone.equals(basePhone)) {
            family.setPhone(patient.getPhone());
        }

        String idCard = family.getIdCard();
        String baseIdCard = patient.getIdCard();
        if (idCard == null || baseIdCard == null || !idCard.equals(baseIdCard)) {
            family.setIdCard(patient.getIdCard());
        }
    }

    @Override
    public FamilyBO getInnerFamilyById(Long familyId) throws PatientBusinessException {
        PatientFamily family = patientFamilyDao.get(familyId);
        FamilyBO familyBO = new FamilyBO();
        if (family != null) {
            BeanUtils.copyProperties(family, familyBO);
            if (family.getBirth() != null) {
                familyBO.setBirth(family.getBirth().getTime());
                JSONObject ageJson = this.getAge(family.getBirth());
                if (ageJson != null) {
                    familyBO.setAge(ageJson.getInteger("age"));
                    familyBO.setAgeUnit(ageJson.getString("ageUnit"));
                }
            }
        }
        return familyBO;
    }

    @Override
    public Integer judgeFamily(Long patientId, String name, Integer gender, Integer age, String ageUnit) throws PatientBusinessException {
        Integer relation = -1;// 没有找到对应关系
        List<PatientFamily> familyList = patientFamilyDao.getFamilyListByPatientId(patientId);
        if (familyList != null) {
            for (PatientFamily pf : familyList) {
                String fName = pf.getName();
                Integer fGender = pf.getGender();
                JSONObject ageJson = this.getAge(pf.getBirth());
                if (ageJson == null || fGender == null || StringUtils.isEmpty(fName)) {
                    continue;
                }
                Integer fAge = ageJson.getInteger("age");
                String fAgeUnit = ageJson.getString("ageUnit");
                // 全部相同时
                if (fName.trim().equals(name.trim()) && fGender.intValue() == gender.intValue() && fAge.intValue() == age.intValue()
                        && fAgeUnit.equals(ageUnit)) {
                    relation = pf.getRelation();
                    break;
                }
            }
        }
        return relation;
    }

    @Override
    public Integer judgeOneself(Long patientId, String name, Integer gender, Integer age, String ageUnit) throws PatientBusinessException {
        // 判断家庭成员关系
        List<PatientFamily> familyList = patientFamilyDao.getFamilyListByPatientId(patientId);
        // 患者本人信息
        Patient patient = this.patientDao.getPatient(patientId);

        Integer flag = RELATION_NOT;
        // 不为空，肯定有本人关系
        if (familyList != null && !familyList.isEmpty()) {
            for (PatientFamily pf : familyList) {
                String fName = pf.getName();
                Integer fGender = pf.getGender();
                JSONObject ageJson = this.getAge(pf.getBirth());
                if (ageJson == null || fGender == null || StringUtils.isEmpty(fName)) {
                    continue;
                }
                Integer fAge = ageJson.getInteger("age");
                String fAgeUnit = ageJson.getString("ageUnit");
                // 全部相同，且为本人时
                if (fName.trim().equals(name.trim()) && fGender.intValue() == gender.intValue() && fAge.intValue() == age.intValue()
                        && fAgeUnit.equals(ageUnit) && pf.getRelation() == FamilyRelationEnum.RELATION_ONESELF.getValue().intValue()) {
                    flag = RELATION_ONESELF;
                    break;
                }
            }
            // 没有找到应关系,非本人
            if (flag != RELATION_ONESELF) {
                LOGGER.info("家庭成员关系判断没有本人");
                flag = RELATION_NOT_ONSELF;
            }
        } else {
            // 姓名、性别、年龄都有时才作判断
            if (StringUtils.isNotBlank(patient.getName()) && (patient.getGender() != null && patient.getGender() != Patient.GENDER_UNKNOWN)
                    && patient.getBirthday() != null) {
                String pName = patient.getName();
                Integer pGender = patient.getGender();
                JSONObject ageJson = this.getAge(patient.getBirthday());
                if (ageJson != null) {
                    Integer pAge = ageJson.getInteger("age");
                    String pAgeUnit = ageJson.getString("ageUnit");
                    // 全部相同
                    if (pName.trim().equals(name.trim()) && pGender.intValue() == gender.intValue() && pAge.intValue() == age.intValue()
                            && pAgeUnit.equals(ageUnit)) {
                        flag = RELATION_ONESELF;
                    } else {
                        LOGGER.info("基本信息判断没有本人");
                        flag = RELATION_NOT_ONSELF;
                    }
                }

            } else {
                LOGGER.info("姓名、性别、年龄基中一项为空,name:{},gender:{},birthday:{}", patient.getName(), patient.getGender(), patient.getBirthday());
            }
        }
        return flag;
    }

    @Override
    public void syncOneselfFamilyInfo(Long patientId, RelationFamilyParamVO paramVO) throws PatientBusinessException {
        if (null == paramVO || null == paramVO.getSelfParamVO()) {
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        //保存本人信息
        this.syncOneselfFamily(patientId, paramVO.getSelfParamVO());
        //保存家庭成员信息-如果选择关系为本人时，家庭成员信息为空
        if (null != paramVO.getMemberParamVO()) {
            this.syncOneselfFamily(patientId, paramVO.getMemberParamVO());
        }
    }

    /**
     * @param patientId
     * @param paramVO
     *
     * @return void
     *
     * @throws PatientBusinessException
     * @method syncOneselfFamily
     * @author chengqiang
     * @description 保存家庭成员信息，同步个人资料
     * @date 2018/11/22 17:39
     **/
    private void syncOneselfFamily(Long patientId, FamilyParamVO paramVO) throws PatientBusinessException {
        //参数验证
        this.validSyncOneselfFamilyParam(paramVO);
        // 判断添加的是否是本人，添加本人成功需要更新个人资料
        PatientFamily familyInfo = null;
        if (paramVO.getRelation() == FamilyRelationEnum.RELATION_ONESELF.getValue().intValue()) {
            PatientFamily selfInfo = patientFamilyDao.getSelfInfo(patientId);
            familyInfo = this.modifyFamilyInfo(selfInfo, paramVO, patientId);
            //同步个人资料
            Patient patient = patientDao.getPatient(patientId);
            if (patient != null) {
                //证件号不更新
                familyInfo.setIdCard(patient.getIdCard());
                this.syncSelfToBaseInfo(familyInfo, patient);
                patient.setChangedAt(new Date());
                patientDao.update(patient);
            }

        } else {
            //验证姓名和家庭成员关系是否一致
            PatientFamily family = patientFamilyDao.getFamilyByNameRelation(paramVO.getName(), paramVO.getRelation());
            familyInfo = this.modifyFamilyInfo(family, paramVO, patientId);
        }
        //返回主键id
        paramVO.setFamilyId(familyInfo.getId());
    }

    /**
     * @param patientId
     * @param paramVO
     *
     * @return void
     *
     * @throws
     * @method saveFamilyInfo
     * @author chengqiang
     * @description 保存家庭成员信息
     * @date 2018/11/22 17:30
     **/
    private PatientFamily saveFamilyInfo(Long patientId, FamilyParamVO paramVO) {
        PatientFamily family = new PatientFamily();
        BeanUtils.copyProperties(paramVO, family);
        family.setPatientId(patientId);
        String birthStr = paramVO.getBirth();
        if (StringUtils.isNotEmpty(birthStr)) {
            //入参日期格式："2011-11-11"
            Date birth = DateUtil.parseStrToDate(birthStr);
            family.setBirth(birth);
        }
        family.setCreatedAt(new Date());

        patientFamilyDao.save(family);

        return family;
    }

    /**
     * @param patientFamily
     * @param paramVO
     *
     * @return void
     *
     * @throws
     * @method modifyFamilyInfo
     * @author chengqiang
     * @description 更新家庭成员信息
     * @date 2018/12/3 14:26
     **/
    private PatientFamily modifyFamilyInfo(PatientFamily patientFamily, FamilyParamVO paramVO, Long patientId) {
        //更新家庭成员信息
        if (null != patientFamily) {
            patientFamily.setName(paramVO.getName());
            patientFamily.setGender(paramVO.getGender());
            patientFamily.setBirth(DateUtil.parseStrToDate(paramVO.getBirth()));
            patientFamily.setPhone(paramVO.getPhone());
            patientFamily.setChangedAt(new Date());
            patientFamilyDao.update(patientFamily);
            return patientFamily;
        } else {
            //增加家庭成员信息
            PatientFamily familyInfo = this.saveFamilyInfo(patientId, paramVO);
            return familyInfo;
        }
    }

    /**
     * @param paramVO
     *
     * @return void
     *
     * @throws
     * @method validSyncOneselfFamilyParam
     * @author chengqiang
     * @description 验证参数
     * @date 2018/11/22 17:30
     **/
    private void validSyncOneselfFamilyParam(FamilyParamVO paramVO) throws PatientBusinessException {
        if (paramVO == null) {
            LOGGER.warn("成员参数信息为空，paramVO: {}", paramVO);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        if (null == paramVO.getRelation()) {
            LOGGER.warn("和本人关系不合法，relation: {}", paramVO.getRelation());
            throw new PatientBusinessException(ExceptionCodes.FAMILY_NAME_ERROR);
        }
        String name = paramVO.getName();
        //校验姓名合法
        if (!com.naiterui.ehp.bs.patient.utils.StringUtil.valRealName(name)) {
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NAME_NOT_RULE);
        }

        if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_FAMILY_NAME, name)) {
            LOGGER.warn("家庭成员姓名不合法，name: {}", name);
            throw new PatientBusinessException(ExceptionCodes.FAMILY_NAME_ERROR);
        }

        Integer gender = paramVO.getGender();
        if (gender == null
                || (CommonConstantEnum.GENDER_FEMALE.getId().intValue() != gender && CommonConstantEnum.GENDER_MALE.getId().intValue() != gender)) {
            LOGGER.warn("家庭成员性别输入错误，gender: {}", gender);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }

        String birth = paramVO.getBirth();
        if (StringUtils.isEmpty(birth)) {
            LOGGER.warn("家庭成员出生日期为空，birth: {}", birth);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }

        String phone = paramVO.getPhone();
        if (!StringUtil.isMobileNum(phone)) {
            LOGGER.warn("家庭成员本人电话号码格式不正确，phone: {}", phone);
            throw new PatientBusinessException(ExceptionCodes.FAMILY_PHONE_ERROR);
        }

    }
}
