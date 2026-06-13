package com.naiterui.ehp.bs.emr.strategy;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.request.cure.HospitalMedicalRecordRequest;
import com.drstrong.health.common.response.cure.HospitalMedicalRecordResponse;
import com.naiterui.ehp.bs.emr.dto.request.HisMedicalRecordDetailRequest;
import com.naiterui.ehp.bs.emr.remote.plus.CureFeignPlus;
import com.naiterui.ehp.bs.emr.vo.offlinecase.MedicalRecordDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component("caseHisMedicalRecordStrategy")
public class CaseHisMedicalRecordStrategy implements HisMedicalRecordStrategy {
    @Resource
    private CureFeignPlus cureFeignPlus;

    @Value("${coop.hospital.disease.befor.month:-12}")
    private Integer coopHospitalBeforeMonth;
    @Override
    public MedicalRecordDetailVO getDetail(HisMedicalRecordDetailRequest request) {
        // 1. 构造HIS请求参数
        HospitalMedicalRecordRequest hisRequest = buildHospitalMedicalRecordRequest(request);

        // 2. 调用封装的Feign方法，获取病例列表
        List<HospitalMedicalRecordResponse> recordList = cureFeignPlus.getOfficeMedicalRecord(hisRequest, request.getHospitalId());
        log.info("HIS接口返回：{} 条记录，参数：{}", recordList.size(), JSONObject.toJSONString(hisRequest));
        if (recordList.isEmpty()) {return null;}

        // 3. 筛选指定病历号
        HospitalMedicalRecordResponse matched = recordList.stream().filter(r -> request.getMedicalRecordId().equals(r.getMedicalRecordId())).findFirst().orElse(null);
        if (matched == null) {
            return null;
        }

        // 4. 映射结果字段
        MedicalRecordDetailVO vo = new MedicalRecordDetailVO();
        vo.setUcPatientId(request.getUcPatientId());
        BeanUtils.copyProperties(matched, vo);

        // 5.时间统一精确到时分
        if (vo.getMedicalDate() != null) {
            vo.setMedicalDate(vo.getMedicalDate() + " 00:00");
        }
        return vo;
    }

    private HospitalMedicalRecordRequest buildHospitalMedicalRecordRequest(HisMedicalRecordDetailRequest request) {
        HospitalMedicalRecordRequest hisRequest = new HospitalMedicalRecordRequest();
        hisRequest.setPid(request.getPid());

        // 设置时间范围：当前时间 - 12个月 到 当前时间
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusMonths(Math.abs(coopHospitalBeforeMonth));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        hisRequest.setConsultStartDate(start.format(formatter));
        hisRequest.setConsultEndDate(end.format(formatter));

        return hisRequest;
    }

}
