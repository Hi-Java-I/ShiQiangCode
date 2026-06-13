package com.naiterui.ehp.bs.doctor.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.naiterui.ehp.bs.doctor.fegin.EmrFeignClient;
import com.naiterui.ehp.bs.doctor.mapper.PatientMapper;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.data.remind.MedicationBO;
import com.naiterui.ehp.bp.bo.data.remind.MedicationRemindNotifyBO;
import com.naiterui.ehp.bp.bo.data.remind.PatientDrugBO;
import com.naiterui.ehp.bp.bo.emr.RecordRecomIdBO;
import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.doctor.dao.IPatientDao;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.remote.IRemoter;
import com.naiterui.ehp.bs.doctor.service.IDoctorNotifyService;
import com.naiterui.ehp.bs.doctor.service.IDrPatientRemarkService;
import com.naiterui.ehp.bs.doctor.utils.PatientUtil;
import com.naiterui.ehp.bs.doctor.vo.PatientDrungVO;


@Service
public class DoctorNotifyServiceImpl implements IDoctorNotifyService {

    @Autowired
    private IRemoter remoter;

    private static Logger LOGGER = LoggerFactory.getLogger(DoctorNotifyServiceImpl.class);

    @Autowired
    private IPatientDao patientDao;

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private IDrPatientRemarkService drPatientRemarkNameService;

    @Autowired
    private EmrFeignClient emrFeignClient;

    /**
     * 获取通知的患者列表
     * IRemoter.getPatientDrung()
     *
     * @return
     *
     * @throws BusinessException
     * @Author YongYang
     * @Date 2018年3月28日
     * @since 1.0.0
     */
    @Override
    public PageVO<PatientDrungVO> getPatientDrung(Long doctorId, String notifyId, PageParamVO pageParamVO) throws BusinessException {
        MedicationRemindNotifyBO result = new MedicationRemindNotifyBO();
        try {
            result = this.remoter.getPatientDrung(notifyId);
        } catch (BusinessException e) {
            LOGGER.error("[data]DoctorNotifyServiceImpl getPatientDrung notifyId:{}", notifyId);
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
        // 校验空对象
        if (result == null) {
            LOGGER.error("[data]DoctorNotifyServiceImpl getPatientDrung notifyId:{},result:{}", notifyId, result);
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
        List<PatientDrugBO> data = result.getPatientDrugs();
        Long remindTime = result.getRemindTime();
        if (data == null || data.isEmpty() || remindTime == null) {
            LOGGER.error("[data]DoctorNotifyServiceImpl getPatientDrung notifyId:{},data:{},remindTime:{}", notifyId, data, remindTime);
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
        // 校验通知是否15天过期
        this.cheakNotifyExpire(remindTime);
        int pageNo = pageParamVO.getPage();
        int pageSize = pageParamVO.getNum();
        int count = data.size();
        List<PatientDrugBO> list = this.buildData(data, pageNo, pageSize, count);
        List<PatientDrungVO> patientDrungVOs = this.buildPatientDrungVO(list, doctorId);
        // 添加病历id-2.19需求
        this.buildRecordId(patientDrungVOs);
        return CustomizedPageConvertor.buildPageVOWithCustom(pageNo, pageSize, patientDrungVOs, count);
    }

    public List<PatientDrugBO> buildData(List<PatientDrugBO> data, int pageNo, int pageSize, int count) throws BusinessException {
        int startPage = (pageNo - 1) * pageSize;
        if (startPage > count) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        int endPage = count - startPage > pageSize ? startPage + pageSize : count;
        List<PatientDrugBO> result = data.subList(startPage, endPage);
        return result;
    }

    /**
     * 校验通知是否过期
     * DoctorNotifyServiceImpl.cheakNotifyExpire()
     *
     * @param remindTime
     *
     * @throws BusinessException
     * @Author YongYang
     * @Date 2018年4月2日
     * @since 1.0.0
     */
    private void cheakNotifyExpire(Long remindTime) throws BusinessException {
        // 判断通知15天过期
        String remindNotifyExpire = ConfigUtil.getString("doctor.remind.notify.expire");
        if (StringUtils.isEmpty(remindNotifyExpire)) {
            LOGGER.error("DoctorNotifyServiceImpl getPatientDrung remindNotifyExpire:{}", remindNotifyExpire);
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
        String currentDateStr = DateUtil.getCurrentFormatDateTime();
        String beginTimeStr = DateUtil.parseDateToString(DateUtil.parseStrToDate(currentDateStr), DateUtil.DATE_TIME_FORMAT);
        Date currentDate = DateUtil.parseStrToDateTime(beginTimeStr);

        Date remindDate = new Date(remindTime);
        String remindStr = DateUtil.formatDate(remindDate, DateUtil.DATE_FORMAT);
        String remindStrFormat = DateUtil.parseDateToString(DateUtil.parseStrToDate(remindStr), DateUtil.DATE_TIME_FORMAT);
        Date remindDateFormat = DateUtil.parseStrToDateTime(remindStrFormat);
        int days = Integer.parseInt(remindNotifyExpire);
        Date expireDate = DateUtil.addDays(remindDateFormat, days);
        LOGGER.debug("DoctorNotifyServiceImpl getPatientDrung expireDate:{}",
                DateUtil.parseDateToString(expireDate, DateUtil.DATE_TIME_FORMAT_IN_COMMA_DATE));
        LOGGER.debug("DoctorNotifyServiceImpl getPatientDrung currentDate:{}",
                DateUtil.parseDateToString(currentDate, DateUtil.DATE_TIME_FORMAT_IN_COMMA_DATE));
        if (expireDate.getTime() < currentDate.getTime()) {
            LOGGER.error("DoctorNotifyServiceImpl getPatientDrung expireDate:{}",
                    DateUtil.parseDateToString(expireDate, DateUtil.DATE_TIME_FORMAT_IN_COMMA_DATE));
            LOGGER.error("DoctorNotifyServiceImpl getPatientDrung currentDate:{}",
                    DateUtil.parseDateToString(currentDate, DateUtil.DATE_TIME_FORMAT_IN_COMMA_DATE));
            throw new BusinessException(ExceptionCodes.PARAM_ERROR_NOTIFY_EXPIRE);
        }

    }

    public List<PatientDrungVO> buildPatientDrungVO(List<PatientDrugBO> result, Long doctorId) {
        List<PatientDrungVO> patientDrungVOs = new ArrayList<>();
        for (PatientDrugBO patientDrungBO : result) {
            PatientDrungVO patientDrungVO = new PatientDrungVO();
            patientDrungVO.setPatientId(patientDrungBO.getPatientId());
            patientDrungVO.setRecommandId(patientDrungBO.getRecommandId());
            Long patientId = patientDrungBO.getPatientId();
            Patient patient = patientMapper.selectById(patientId);
//            Patient patient = this.patientDao.get(patientId);
            String patientName = null;
            if (patient == null) {
                patientName = "";
            } else {
                // 查询该患者的备注名
                DrPatientRemarkname drRemark = this.drPatientRemarkNameService.getRemarkInfo(doctorId, patientId);
                patientName = PatientUtil.getPatientName(patient, drRemark);
            }
            String headUrl = patient == null ? "" : patient.getHeadUrl();
            patientDrungVO.setPatientId(patientId);
            patientDrungVO.setHeadUrl(headUrl);
            patientDrungVO.setPatientName(patientName);
            patientDrungVO.setRecommandTime(patientDrungBO.getCreatedAt());

            // 获取到期时间最早的药品
            List<MedicationBO> medicationBOs = patientDrungBO.getMedications();
            if (medicationBOs != null && !medicationBOs.isEmpty()) {
                MedicationBO medicationBO = medicationBOs.get(0);
                String medicationName = medicationBO.getName();
                String spec = medicationBO.getSpec();
                patientDrungVO.setMedicationName(medicationName);
                patientDrungVO.setSpec(spec);

                Long endTime = medicationBO.getEndTime();
                Date endDate = new Date(endTime);
                Date nowDate = new Date();
                int endDay = this.minusDate(endDate, nowDate);
                patientDrungVO.setEndDay(endDay);
            }
            // 添加数据
            patientDrungVOs.add(patientDrungVO);

        }
        return patientDrungVOs;
    }

    public int minusDate(Date endDate, Date nowDate) {
        String endDateStr = DateUtil.formatDate(endDate, DateUtil.DATE_FORMAT);
        String nowDateStr = DateUtil.formatDate(nowDate, DateUtil.DATE_FORMAT);
        endDate = DateUtil.parseStrToDate(endDateStr);
        nowDate = DateUtil.parseStrToDate(nowDateStr);
        long endDay = DateUtil.compareDate(endDate, nowDate);
        /*
        if (endDay <= 0) {
            return 0;
        }
        */
        return Long.valueOf(endDay).intValue() / (1000 * 3600 * 24);
    }

    /**
     * 添加病历id
     * DoctorNotifyServiceImpl.buildRecordId()
     *
     * @param list
     *
     * @Author lichaopi
     * @Date 2018年6月30日
     * @since 1.0.0
     */
    private void buildRecordId(List<PatientDrungVO> list) throws BusinessException {
        if (list != null && !list.isEmpty()) {
            String recomIds = "";
            for (PatientDrungVO pd : list) {
                if (pd.getRecommandId() != null) {
                    recomIds += pd.getRecommandId() + ",";
                }
            }
            // 查询病历id列表
            if (!StringUtils.isEmpty(recomIds)) {
//                List<RecordRecomIdBO> recordIdList = remoter.getRecordIdListByRecomIdList(recomIds.substring(0, recomIds.length() - 1));
                List<RecordRecomIdBO> recordIdList = emrFeignClient.getRecordRecomIdList(recomIds.substring(0, recomIds.length() - 1));
                // 有病历
                if (recordIdList != null && !recordIdList.isEmpty()) {
                    // 推荐id-病历id
                    Map<Long, String> map = new HashMap<Long, String>();
                    for (RecordRecomIdBO bo : recordIdList) {
                        map.put(bo.getRecomId(), bo.getRecordId());
                    }
                    // 设置病历id
                    for (PatientDrungVO pd : list) {
                        if (pd.getRecommandId() != null) {
                            String recordId = map.get(pd.getRecommandId());
                            if (recordId != null) {
                                pd.setRecordId(recordId);
                            }
                        }
                    }

                }
            }
        }
    }

}
