package com.drstrong.health.assistant.strategy.warnPush;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.assistant.feign.pro.DoctorFeignPlus;
import com.drstrong.health.assistant.feign.pro.PatientFeignPlus;
import com.drstrong.health.assistant.feign.pro.RecomFeignPlus;
import com.drstrong.health.common.vo.DoctorPatientBuyStateVO;
import com.drstrong.health.message.model.request.ConstructionAlarmRequest;
import com.drstrong.health.message.remote.api.systemAlarm.SystemAlarmApi;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chuangyin
 * @date 2025/12/30 15:00
 * @description
 */
@Slf4j
@Component
public class IntentMedicationBuyStateStrategy implements HealthManagePushStrategy{

    @Autowired
    private RecomFeignPlus recomFeignPlus;
    @Resource
    private SystemAlarmApi systemAlarmApi;
    @Resource
    private PatientFeignPlus patientFeignPlus;
    @Resource
    private DoctorFeignPlus doctorFeignPlus;
    @Resource
    private UcUserFacade ucUserFacade;

    @Override
    public void pushHealthManageWarn() {

        List<DoctorPatientBuyStateVO> list = recomFeignPlus.intentMedicationBuyState();
        if (CollUtil.isEmpty(list)) {
            sendAlarmIfNotBlank("当前无患者提交购药延续服务");
            log.info("[pushHealthManageWarn] intentMedicationBuyState empty");
            return;
        }

        // ===== 1. 统计 =====
        int total = list.size();
        long noPrescriptionCount = list.stream().filter(v -> v.getBuyState() == null).count();
        long boughtCount = list.stream().filter(v -> v.getBuyState() != null && (v.getBuyState() == 1 || v.getBuyState() == 2)).count();
        long notBuyCount = list.stream().filter(v -> v.getBuyState() != null && !(v.getBuyState() == 1 || v.getBuyState() == 2)).count();


        // ===== 2. 三个 StringBuilder =====
        StringBuilder noPrescriptionSb = new StringBuilder();
        StringBuilder notBuySb = new StringBuilder();
        StringBuilder boughtSb = new StringBuilder();

        // 公共头
        String header = String.format(
                "患者购药延续服务情况\n\n" +
                        "患者提交购药服务共计%d个（%d个已购买、%d个未开方、%d个未购买）\n\n",
                total, boughtCount, noPrescriptionCount, notBuyCount
        );

        noPrescriptionSb.append(header).append("未开方：\n\n");
        int noPrescriptionStartIndex = noPrescriptionSb.length();

        notBuySb.append(header).append("未购的：\n\n");
        int notBuyStartIndex = notBuySb.length();

        boughtSb.append(header).append("已购的：\n\n");
        int boughtStartIndex = boughtSb.length();

        // ===== 3. 拼明细 =====
        for (DoctorPatientBuyStateVO vo : list) {

            Long ucDoctorId = vo.getUcDoctorId();
            Long ucPatientId = vo.getUcPatientId();

            DoctorVO doctorVO = doctorFeignPlus.selectByUcDoctorId(ucDoctorId);
            PatientVO patientVO = patientFeignPlus.selectByUcUserId(ucPatientId);
            BsUserInfoVO bdVO = getBDInfo(ucDoctorId);

            String patientName = patientVO != null ? patientVO.getName() : "-";
            String patientPhone = patientVO != null ? patientVO.getPhone() : "-";
            String doctorName = doctorVO != null ? doctorVO.getName() : "-";
            String bdName = bdVO != null ? bdVO.getUserName() : "-";

            // 你要求的格式
            String line = String.format(
                    "患者%s+%d+%s/医生%s/BD%s\n",
                    patientName, ucPatientId, patientPhone, doctorName, bdName
            );

            if (vo.getBuyState() == null) {
                // 未开方
                noPrescriptionSb.append(line);
            } else if (vo.getBuyState() == 1 || vo.getBuyState() == 2) {
                // 已购买
                boughtSb.append(line);
            } else {
                // 0 或 3：未购买
                notBuySb.append(line);
            }

        }
        if (noPrescriptionSb.length() == noPrescriptionStartIndex) {
            noPrescriptionSb.append("无\n");
        }
        if (notBuySb.length() == notBuyStartIndex) {
            notBuySb.append("无\n");
        }
        if (boughtSb.length() == boughtStartIndex) {
            boughtSb.append("无\n");
        }
        // ===== 4. 最终 3 个字符串 =====
        String noPrescriptionText = noPrescriptionSb.toString();
        String notBuyText = notBuySb.toString();
        String boughtText = boughtSb.toString();

        log.info("[pushHealthManageWarn] 未开方内容:\n{}", noPrescriptionText);
        log.info("[pushHealthManageWarn] 未购内容:\n{}", notBuyText);
        log.info("[pushHealthManageWarn] 已购内容:\n{}", boughtText);

        sendAlarmIfNotBlank(noPrescriptionText);
        sendAlarmIfNotBlank(notBuyText);
        sendAlarmIfNotBlank(boughtText);

    }

    private void sendAlarmIfNotBlank(String body) {
        if (StrUtil.isBlank(body)) {
            return;
        }
        ConstructionAlarmRequest req = new ConstructionAlarmRequest();
        req.setMessageBody(body);
        systemAlarmApi.sendPushSystemAlarm(req);
    }


    // 查询BD信息
    private BsUserInfoVO getBDInfo(Long ucDoctorId) {
        BsUserInfoVO bsUserInfoVO = ucUserFacade.selectBDByDoctorId(ucDoctorId).getData();
        if (bsUserInfoVO == null) {
            log.warn("pushAiComplaintByWorkOrderId 查询医生绑定BD信息失败，ucDoctorId:{}", ucDoctorId);
        }
        return bsUserInfoVO;
    }
    @Override
    public String getStrategyName() {
        return "患者购药延续服务情况推送策略";
    }

    @Override
    public int order() {
        return 6;
    }
}
