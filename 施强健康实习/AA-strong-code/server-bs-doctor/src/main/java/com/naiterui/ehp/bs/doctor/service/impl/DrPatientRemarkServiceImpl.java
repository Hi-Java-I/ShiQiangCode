/**
 *
 */
package com.naiterui.ehp.bs.doctor.service.impl;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.BeanMapper;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.naiterui.ehp.bs.doctor.dao.IDrPatientRemarkDao;
import com.naiterui.ehp.bs.doctor.service.IDrPatientRemarkService;
import com.naiterui.ehp.bs.doctor.vo.PatientRemarkNameVO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**

 * @Description 患者备注信息Service实现类
 * @see IDrPatientRemarkService
 * @since v1.5
 */
@Service
public class DrPatientRemarkServiceImpl implements IDrPatientRemarkService {

    @Autowired
    private IDrPatientRemarkDao drPatientRemarkDao;



    @Override
    public DrPatientRemarkname getRemarkInfo(Long doctorId, Long patientId) {
        return drPatientRemarkDao.getRemarkname(doctorId, patientId);
    }

    @Override
    public DrPatientRemarkname getRemarkInfoAndPatientProfileId(Long doctorId, Long patientId, Long patientProfileId) {
        return drPatientRemarkDao.getRemarkInfoAndPatientProfileId(doctorId, patientId, patientProfileId);
    }


    @Override
    public void saveOrUpdateRemarkInfo(DrPatientRemarkname remarkInfo) {
        drPatientRemarkDao.saveOrUpdate(remarkInfo);
    }

    @Override
    public Map<Long, DrPatientRemarkname> getRemarkInfo2Map(Long doctorId) {
        return getRemarkInfo2Map(doctorId, Lists.newArrayList());
    }

    @Override
    public Map<Long, DrPatientRemarkname> getRemarkInfo2Map(Long doctorId, List<Long> patientIds) {
        // 比较 patientProfileId，取较小的值
        return Optional.ofNullable(drPatientRemarkDao.getRemarkInfoList(doctorId, patientIds))
                .orElseGet(Collections::emptyList)
                .stream()
                .filter(remark -> remark != null && remark.getPatientId() != null)
                .collect(Collectors.toMap(
                        DrPatientRemarkname::getPatientId,
                        Function.identity(),
                        this::comparePatientProfileIds
                ));
    }

    // 辅助方法：比较两个记录的 patientProfileId
    private DrPatientRemarkname comparePatientProfileIds(DrPatientRemarkname a, DrPatientRemarkname b) {
        // 处理空值
        if (a.getPatientProfileId() == null) return b;
        if (b.getPatientProfileId() == null) return a;

        // 比较并返回较小的 patientProfileId
        return a.getPatientProfileId() <= b.getPatientProfileId() ? a : b;
    }

    @Override
    public void deleteDrPatientRemark(Long doctorId, Long patientId) {
        drPatientRemarkDao.remove(doctorId, patientId);
    }

    @Override
    public CommonResponse<List<PatientRemarkNameVO>> getDoctorPatientRemarkInfo(Long ucDoctorId, List<Long> ucPatientIds) {
        CommonResponse<List<PatientRemarkNameVO>> success = CommonResponse.success();
        List<DrPatientRemarkname> list = drPatientRemarkDao.getRemarkInfoListByUcIds(ucDoctorId, ucPatientIds);
        if (CollectionUtils.isEmpty(list)) {
            return success;
        }
        List<PatientRemarkNameVO> result = BeanMapper.mapList(list, DrPatientRemarkname.class, PatientRemarkNameVO.class);
        success.setData(result);
        return success;
    }

    /**
     *  根据就诊人ID获得医生对患者备注
     *
     * @param patientProfileId
     * @return {@link DrPatientRemarkname }
     */
    @Override
    public DrPatientRemarkname getRemarkInfoByPatientProfileId(Long doctorId, Long patientId, Long patientProfileId) {
        return drPatientRemarkDao.getRemarkInfoByPatientProfileId(doctorId, patientId, patientProfileId);
    }
}
