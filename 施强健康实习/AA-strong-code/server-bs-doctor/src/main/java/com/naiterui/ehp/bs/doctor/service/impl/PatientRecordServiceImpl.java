package com.naiterui.ehp.bs.doctor.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.emr.*;
import com.naiterui.ehp.bp.domain.*;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;
import com.naiterui.ehp.bs.doctor.dao.*;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.remote.IRemoter;
import com.naiterui.ehp.bs.doctor.remote.RemoterConfig;
import com.naiterui.ehp.bs.doctor.service.IPatientRecordService;
import com.naiterui.ehp.bs.doctor.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.naiterui.ehp.bs.doctor.vo.PatientRecordPictureVo;
import com.naiterui.ehp.bs.doctor.vo.PatientRecordVo;
import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PatientRecordServiceImpl implements IPatientRecordService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientRecordServiceImpl.class);

    /**
     * 默认处方图片地址
     */
    private static final String DEFAULT_PRESCRIPTION_IMG_URL = ConfigUtil.getString(PropertyValueConstants.DEFAULT_PRESCRIPTION_IMG_URL);
    @Autowired
    private IPatientRecordDao patientRecordDao;
    @Autowired
    private IPatientRecordImgDao patientRecordImgDao;
    @Autowired
    private IDrPhoneContactDao drPhoneContactDao;
    @Autowired
    private IHospitalDao hospitalDao;
    @Autowired
    private IDepartmentDao departmentDao;
    @Autowired
    private IDoctorDao doctorDao;
    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private RemoterConfig remoterConfig;
    @Autowired
    private IRemoter remoter;


    /**
     * 诊疗记录列表（2.8版本启用，读缓存）
     *
     * @param doctorId
     * @param patientId
     * @param type
     * @param level
     * @param page
     * @param num
     *
     * @return
     *
     * @throws BusinessException
     * @Author YongYang
     * @Date 2017年6月26日
     * @see IPatientRecordService#findPageRecordsByType(java.lang.Long,
     * java.lang.Long, java.lang.Integer, java.lang.Integer, int, int)
     * @since 1.0.0
     */
    @Override
    public PageVO<PatientRecordVo> findPageRecordsByType(Long doctorId, Long patientId, Integer type, Integer level, int page, int num)
            throws BusinessException {
        // 患者诊疗记录走搜索服务
        if (type == PatientRecord.RECORD_TYPE_PATIENT) {
            Map<String, String> params = new HashMap<>();
            params.put("patientId", patientId.toString());
            params.put("doctorId", doctorId.toString());
            params.put("page", page + "");
            params.put("num", num + "");
            // 范围 2.8版本 查询医生加患者的诊疗记录
            if (level.intValue() == PropertyValueConstants.ALL) {
                params.put("range", PropertyValueConstants.ALL + "");
            } else {
                params.put("range", PropertyValueConstants.DR + "");
            }

            LOGGER.info("【上行】：{}", JSON.toJSONString(params));
            HttpVO response = HttpClientUtil.doMapParamPost(remoterConfig.getRecordQueryUrl(), params);
            if (response == null || response.getStatus() != HttpStatus.SC_OK) {
                LOGGER.error("http exc response:{}", response);
                throw new BusinessException(ExceptionCodes.HTTP_ERR);
            }
            String data = response.getData();
            JsonNode node = null;
            try {
                node = JacksonMapper.toNode(data);
            } catch (IOException e) {
                LOGGER.error("http exc data:{}", data, e);
                throw new BusinessException(ExceptionCodes.HTTP_ERR, e);
            }
            JsonNode code = node.get("code");
            if (code == null || code.intValue() != 0) {
                throw new BusinessException(ExceptionCodes.HTTP_ERR);
            }
            JsonNode resDatas = node.get("data");
            List<PatientRecordVo> records = null;
            int totalCount = 0;
            for (JsonNode resData : resDatas) {
                totalCount = resData.get("totalCount").intValue();
                JsonNode result = resData.get("result");
                records = buildPatientRecordVo(result);
            }
            return CustomizedPageConvertor.buildPageVOWithCustom(page, num, records, totalCount);
        } else {   // 诊疗记录列表（2.8版本以下使用，读数据库）
            return findPageRecords(doctorId, patientId, page, num);
        }

    }

    /**
     * 诊疗记录列表（2.8版本以下使用，读数据库）
     * PatientRecordServiceImpl.findPageRecords()
     *
     * @param doctorId
     * @param patientId
     * @param page
     * @param num
     *
     * @return
     *
     * @throws BusinessException
     * @Author YongYang
     * @Date 2017年6月26日
     * @since 1.0.0
     */
    public PageVO<PatientRecordVo> findPageRecords(Long doctorId, Long patientId, int page, int num) throws BusinessException {
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        if (doctor == null) {
            LOGGER.error("获取诊疗记录失败，医生账户不存在。doctorId = {},patientId = {}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.DOCTORID_NOT_EXITS);
        }
        int type = PatientRecord.RECORD_TYPE_CONTACTS;

        if (type == PatientRecord.RECORD_TYPE_CONTACTS) {
            DrPhoneContact contact = drPhoneContactDao.getById(patientId);
            // 如果手机联系人已被绑定，获取对应患者诊疗记录
            if (contact != null && contact.getPatientId() != null) {
                // 切换主用户
                patientId = contact.getPatientId();
                // 切换用户类型
                type = PatientRecord.RECORD_TYPE_PATIENT;
            }
        }

        // 分页获取备注列表
        Page<PatientRecord> records = patientRecordDao.findPageRecordsByType(doctorId, patientId, type, page, num);

        // 获取病情备注图片信息
        Map<Long, List<PatientRecordImg>> recordImgs = patientRecordImgDao.getRecordImgs(records.getResult());

        // 结果集处理
        List<PatientRecordVo> recordVOs = new ArrayList<>();
        for (PatientRecord record : records.getResult()) {
            PatientRecordVo recordVO = new PatientRecordVo();
            BeanUtils.copyProperties(record, recordVO);
            // 创建时间-年月日
            recordVO.setCreatedAt(DateUtil.parseDateToString(record.getCreatedAt(), DateUtil.DATE_FORMAT));
            // 创建时间-时：分
            recordVO.setCreatedTimeShort(DateUtil.parseDateToString(record.getCreatedAt(), DateUtil.TIME_MIN_FORMAT));

            // 初始化医生信息
            recordVO.setDoctorName(doctor.getName());

            // 诊疗记录有医院信息,优先取缓存数据
            if (record.getHospitalId() == null) {
                // 添加诊疗记录时，医生还没有完善个人医院信息
                recordVO.setHospital(null);
            } else if (record.getHospitalId() == 0) {
                // 添加诊疗记录时，医生为自定义医院名
                recordVO.setHospital(doctor.getHospitalName());
            } else {
                // 获取添加诊疗记录时的就诊医院信息 TODO：优先走缓存
                Hospital hospital = hospitalDao.get(record.getHospitalId());
                if (hospital != null) {
                    recordVO.setHospital(hospital.getName());
                }
            }

            // 诊疗记录有科室信息，优先取缓存数据
            if (record.getDepartmentId() == null) {
                // 添加诊疗记录时，医生还没完善科室信息
                recordVO.setDepartment(null);
            } else if (record.getDepartmentId() == 0) {
                // 添加诊疗记录时，医生为自定义科室
                recordVO.setDepartment(doctor.getCustomDepartment());
            } else {
                // 获取添加诊疗记录时的就诊科室信息 TODO：优先走缓存
                Department department = departmentDao.get(record.getDepartmentId());
                if (department != null) {
                    recordVO.setDepartment(department.getName());
                }
            }

            if (recordImgs.get(record.getId()) != null) {
                List<PatientRecordPictureVo> pictures = new ArrayList<>();
                for (PatientRecordImg img : recordImgs.get(record.getId())) {
                    PatientRecordPictureVo picture = new PatientRecordPictureVo();
                    // 医生端加前缀 患者端不加前缀
                    picture.setUrl(ImageUrlUtil.genFilePath(img.getImgUrl()));
                    pictures.add(picture);
                }
                recordVO.setPictures(pictures);
            }
            recordVOs.add(recordVO);
        }
        return CustomizedPageConvertor.pageConvert(records, recordVOs);
    }




    private List<PatientRecordVo> buildPatientRecordVo(JsonNode result) {
        List<PatientRecordVo> patientRecordVos = new ArrayList<>();
        try {
            String json = JacksonMapper.toJson(result);
            List<MedicalRecordBO> recordBOList = JacksonMapper.toList(json, MedicalRecordBO.class);
            for (MedicalRecordBO recordBO : recordBOList) {
                PatientRecordVo patientRecordVo = new PatientRecordVo();
                patientRecordVo.setDoctorId(recordBO.getDoctorId());
                patientRecordVo.setDoctorName(recordBO.getDoctorName());
                patientRecordVo.setPatientId(recordBO.getPatientId());
                patientRecordVo.setDepartment(recordBO.getDepartment());
                patientRecordVo.setHospital(recordBO.getHospitalName());
                Integer source = null;
                if (recordBO.getCaseType() == MedicalRecordBO.CASETYPE_OLDDESREOCRD) {
                    source = MedicalRecordBO.CASETYPE_OLDRECORD;
                } else if (recordBO.getCaseType() == MedicalRecordBO.CASETYPE_OLDDESRECOM) {
                    source = MedicalRecordBO.CASETYPE_RECOM;
                } else {
                    source = recordBO.getCaseType();
                }
                patientRecordVo.setSource(source);
                List<PatientRecordPictureVo> pictures = new ArrayList<>();
                if (source == 0) { // 医生添加的图片地址
                    MedicalRecordOldRecordBO oldRBO = recordBO.getRecordOldRecord();
                    patientRecordVo.setUuid(oldRBO.getRecordUuid());
                    patientRecordVo.setRecord(oldRBO.getRecord());
                    patientRecordVo.setRecordContent(oldRBO.getRecord());
                    if (oldRBO.getRecordImgList() != null && oldRBO.getRecordImgList().size() != 0) {
                        for (ImgFileBO img : oldRBO.getRecordImgList()) {
                            PatientRecordPictureVo picture = new PatientRecordPictureVo();
                            picture.setPicUuid(img.getUuid());
                            picture.setUrl(ImageUrlUtil.genFilePath(img.getUrl()));
                            pictures.add(picture);
                        }
                    }

                } else if (source == 1) { // 患者添加的图片地址
                    MedicalRecordOldCaseBO oldCBO = recordBO.getRecordOldCase();
                    patientRecordVo.setRecord(oldCBO.getDescript());
                    patientRecordVo.setRecordContent(oldCBO.getDescript());
                    if (oldCBO.getImgList() != null && oldCBO.getImgList().size() != 0) {
                        for (OldCaseImgUrlBO img : oldCBO.getImgList()) {
                            PatientRecordPictureVo picture = new PatientRecordPictureVo();
                            picture.setPicUuid(img.getUploadTime() + "");
                            picture.setUrl(ImageUrlUtil.getCaseImgDomain(img.getImgUrl()));
                            pictures.add(picture);
                        }
                    }
                } else if (source == 2) {
                    MedicalRecordRecomBO recomBO = recordBO.getRecordRecom();
                    patientRecordVo.setRecommandId(recomBO.getRecommendId());
                    PatientRecordPictureVo picture = new PatientRecordPictureVo();
                    picture.setPicUuid(StringUtil.formatUUID());
                    picture.setUrl(ImageUrlUtil.genFilePath(DEFAULT_PRESCRIPTION_IMG_URL));
                    pictures.add(picture);

                }
                patientRecordVo.setPictures(pictures);
                patientRecordVo.setCreatedAt(DateUtil.formatDate(recordBO.getCreateAt(), DateUtil.DATE_FORMAT));
                patientRecordVo.setCreatedTimeShort(DateUtil.formatDate(recordBO.getCreateAt(), DateUtil.TIME_MIN_FORMAT));
                patientRecordVos.add(patientRecordVo);
            }
        } catch (IOException e) {

        }
        return patientRecordVos;
    }



    @Override
    public void remindPatientSendRecord(Long doctorId, Long patientId) throws BusinessException {
        String redisKey = PropertyValueConstants.RDS_REMIND_PT_RECORD + doctorId + "_" + patientId;
        String flag = RedisUtil.valueOps().getString(redisKey);
        if (flag != null) {
            LOGGER.info("5分种内已提醒过该患者");
            return;
        }
        try {
            remoter.remindPatinetSend(patientId, doctorId);
            RedisUtil.valueOps().set(redisKey, 1, 5 * 60);
        } catch (BusinessException e) {
            LOGGER.error("提醒患者发送病历,doctorId:{},patientId:{}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
    }



}
