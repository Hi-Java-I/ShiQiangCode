package com.drstrong.health.cure.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.entity.ConsultBill;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.CureConsultOrder;
import com.drstrong.health.cure.mapper.ConsultBillMapper;
import com.drstrong.health.cure.service.IConsultBillService;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.vo.BusinessUserIdVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 账单信息表 服务实现类
 * </p>
 *
 * @author lixing
 * @since 2021-10-12
 */
@Slf4j
@Service
public class ConsultBillServiceImpl extends ServiceImpl<ConsultBillMapper, ConsultBill> implements IConsultBillService {

    @Autowired
    UcUserFacade ucUserFacade;

    @Override
    public boolean createByConsultAndConsultOrder(CureConsult consult, CureConsultOrder cureConsultOrder) {
        try {
            if (cureConsultOrder != null && cureConsultOrder.getPayStatus() == BusinessConstant.PayStatus.SUCCEED){
                //cure_consult存的是用户中心id
                Long ucDoctorId = consult.getDoctorId();
                Long ucPatientId = consult.getPatientId();

                UcUserIdDTO ucUserIdDTO = UcUserIdDTO.builder().ucDoctorId(ucDoctorId).ucPatientId(ucPatientId).build();
                Result<BusinessUserIdVO> doctorResult = ucUserFacade.ucId2businessId(ucUserIdDTO);

                if (!doctorResult.isSuccess() && Objects.nonNull(doctorResult.getData())) {
                    log.error("createByConsultAndConsultOrder:获取医生和患者旧id失败");
                }
                Long doctorId = doctorResult.getData().getDoctorId();
                Long patientId = -1L;
                List<Long> patientIds = doctorResult.getData().getPatientIds();
                if (!CollectionUtils.isEmpty(patientIds)) {
                    if (patientIds.size() > 1) {
                        log.warn("createByConsultAndConsultOrder，获取多个patientId，取patientIds.get(0)：[{}]",patientIds.get(0));
                    }
                    patientId = patientIds.get(0);
                }

                ConsultBill consultBill = new ConsultBill();
                consultBill.setPatientId(patientId)
                        .setDoctorId(doctorId)
                        .setConsultSessionId(consult.getId())
                        .setAmount(cureConsultOrder.getShouldPayAmount())
                        .setPayAmount(cureConsultOrder.getShouldPayAmount() - cureConsultOrder.getDiscountAmount())
                        .setDiscountAmount(cureConsultOrder.getDiscountAmount())
                        // 来源类型，0：正常；1：免单；2：未开启收费；3：医生主动发起
                        // 2021.10.12后只有医生才可以发起问诊
                        .setResourceType(3)
                        .setPayTime(cureConsultOrder.getPayTime())
                        // 支付状态，0：未支付；1：已支付
                        .setPayStatus(1)
                        //无效字段，生产环境都是0
                        .setPayType(0)
                        //无效字段，生产环境都是0，实际应该是1微信支付
                        .setThirdType(0)
                        //无效字段，生产环境都是0
                        .setThirdPay(0)
                        //无效字段，生产环境都是0
                        .setBalancePay(666)
                        .setCreatedAt(new Date())
                        .setUcDoctorId(ucDoctorId)
                        .setUcPatientId(ucPatientId);
                return this.save(consultBill);
            }
        } catch (Exception e) {
            log.error("createByConsultAndConsultOrder生成问诊账单时异常，caused by:",e);
        }
        return false;
    }
}
