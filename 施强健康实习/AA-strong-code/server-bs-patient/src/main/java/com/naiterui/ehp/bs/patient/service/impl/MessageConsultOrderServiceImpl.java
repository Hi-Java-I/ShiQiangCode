package com.naiterui.ehp.bs.patient.service.impl;

import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.constants.PayStatus;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.DrMessageConsultOrder;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.patient.dao.IDoctorDao;
import com.naiterui.ehp.bs.patient.dao.IDrMessageConsultOrderDao;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.mapper.MessageConsultOrderMapper;
import com.naiterui.ehp.bs.patient.service.IMessageConsultOrderService;
import com.naiterui.ehp.bs.patient.utils.ImgUtil;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorVO;
import com.naiterui.ehp.bs.patient.vo.inquiry.ConsultOrderConstant;
import com.naiterui.ehp.bs.patient.vo.inquiry.MessageConsultOrderVO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author: zkp
 * @Date: 2021/6/28
 */
@Service
public class MessageConsultOrderServiceImpl implements IMessageConsultOrderService {


    private static final Logger LOGGER = LoggerFactory.getLogger(MessageConsultOrderServiceImpl.class);
    @Autowired
    private MessageConsultOrderMapper messageConsultOrderMapper;

    @Autowired
    private IPatientDao patientDao;

    @Autowired
    private IDoctorDao doctorDao;

    @Autowired
    private IDrMessageConsultOrderDao drMessageConsultOrderDao;



    @Override
    public PageVO getList(Long patientId, Integer page, Integer num) {

        //只查询三个月内的问诊订单
        Date today = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(today);
        calendar.add(Calendar.MONTH, -3);
        Date before = calendar.getTime(); //得到前3月的时间

        /*SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"); //设置时间格式
        String beforeDate = sdf.format(before);*/

        Integer start = (page - 1) * num;
        List<MessageConsultOrderVO> list = messageConsultOrderMapper.getList(patientId, start, num, before);
        int listCount = messageConsultOrderMapper.getListCount(patientId, before);
        //医生、患者信息赋值
        Patient patient = patientDao.getPatient(patientId);
        assignmentDoctorAndPatientInfo(list, patient);
        return PageVO.newBuilder().totalCount(listCount).pageSize(num).pageNo(page).result(list).build();
    }

    @Override
    public void delete(Long id) throws BusinessException {
        MessageConsultOrderVO messageConsultOrder = messageConsultOrderMapper.getMessageConsultOrder(id);
        if (ConsultOrderConstant.TO_PAY_STATUS.equals(messageConsultOrder.getStatus()) ||
                ConsultOrderConstant.DOING_STATUS.equals(messageConsultOrder.getStatus())){
            throw new BusinessException(ExceptionCodes.CONSULT_ORDER_NO_DELETE, "待支付或进行中的问诊订单无法删除！");
        }
        messageConsultOrderMapper.updateMessageConsultOrderStatus(id, ConsultOrderConstant.DEL_STATUS);
    }

    @Override
    public void cancel(){
        Date changedAt = DateUtil.plus(new Date(), -ConsultOrderConstant.AUTO_CLOSE_ORDER_MINUTE, ChronoUnit.MINUTES);
        //查询超时未支付订单列表
        List<DrMessageConsultOrder> consultOrders = messageConsultOrderMapper.findByStatusAndChangeAtBefore(ConsultOrderConstant.TO_PAY_STATUS, changedAt);
        //关单
        consultOrders.forEach(drMessageConsultOrder -> {
            drMessageConsultOrder.setPayStatus(6);
            drMessageConsultOrder.setStatus(ConsultOrderConstant.CANCEL_STATUS);
            drMessageConsultOrder.setChangedAt(new Date());
            messageConsultOrderMapper.updateById(drMessageConsultOrder);
        });
    }

    @Override
    public Map<Long, Integer> getStatus(Long patientId, List<Long> doctorIds){
        Map<Long, Integer> map = new HashMap<>();
        if (CollectionUtils.isEmpty(doctorIds)){
            return map;
        }
        List<MessageConsultOrderVO> orderStatus = messageConsultOrderMapper.getMessageConsultOrderStatus(patientId, doctorIds);
        if (CollectionUtils.isNotEmpty(orderStatus)){
            orderStatus.stream().forEach(messageConsultOrderVO -> {
                if (!map.containsKey(messageConsultOrderVO.getDoctorId())){
                    if (messageConsultOrderVO.getPrice() == 0){
                        map.put(messageConsultOrderVO.getDoctorId(), DoctorVO.FREE_CONSULT);
                    }else {
                        map.put(messageConsultOrderVO.getDoctorId(), DoctorVO.CHARGE_CONSULT);
                    }
                }
            });
        }
        doctorIds.forEach(aLong -> {
            if (!map.containsKey(aLong)){
                map.put(aLong, DoctorVO.NO_CONSULT);
            }
        });
        return map;
    }

    @Override
    public void saveConsultOrder(DrMessageConsultOrder consultOrder){
        consultOrder.setCreatedAt(new Date());
        consultOrder.setCreatedBy("system");
        consultOrder.setChangedAt(new Date());
        consultOrder.setChangedBy("system");
        messageConsultOrderMapper.insert(consultOrder);
    }


    @Override
    public void updateConsultOrder(DrMessageConsultOrder consultOrder){
        DrMessageConsultOrder consultOrderEntity = messageConsultOrderMapper.getConsultOrder(consultOrder.getPatientId(), consultOrder.getDoctorId(), DrMessageConsultOrder.DOING_STATUS);
        if (consultOrderEntity == null){
            LOGGER.info("---------------未找到问诊订单---------------");
            return;
        }
        consultOrder.setId(consultOrderEntity.getId());
        consultOrder.setChangedAt(new Date());
        consultOrder.setChangedBy("system");
        messageConsultOrderMapper.updateById(consultOrder);
    }


    /**
     * 医生、患者信息赋值
     * @param list
     */
    public void assignmentDoctorAndPatientInfo(List<MessageConsultOrderVO> list, Patient patient){
        if (CollectionUtils.isNotEmpty(list)){
            Set<Long> doctorIds = list.stream().map(MessageConsultOrderVO::getDoctorId).collect(Collectors.toSet());
            Map<Long, Doctor> doctorMap = doctorDao.getDoctorMap(doctorIds);
            list.stream().forEach(messageConsultOrderVO -> {
                if (StringUtils.isEmpty(patient.getName())){
                    messageConsultOrderVO.setPatientName(patient.getNickName());
                }else {
                    messageConsultOrderVO.setPatientName(patient.getName());
                }
                messageConsultOrderVO.setAge(patient.getAge());
                Doctor doctor = doctorMap.get(messageConsultOrderVO.getDoctorId());
                messageConsultOrderVO.setDoctorName(doctor.getName());
                messageConsultOrderVO.setHeadUrl(ImgUtil.getDoctorPhoto(doctor.getHeadUrl()));
                messageConsultOrderVO.setGender(patient.getGender());
                if (patient.getAgencyId() ==1){
                    messageConsultOrderVO.setHospital("海南施强互联网医院");
                }else {
                    messageConsultOrderVO.setHospital("桐庐施强互联网医院");
                }
            });
        }
    }



    @Override
    public void handleToPayConsultOrder(Long patientId, Long doctorId){
        //查询当前待支付的问诊订单
        DrMessageConsultOrder consultOrder = drMessageConsultOrderDao.findByPatientAndDoctorAndPayStatusAndStatus(patientId, doctorId,
                PayStatus.WAIT_PAY.getValue(), ConsultOrderConstant.TO_PAY_STATUS);
        //存在待支付问诊订单，改为取消
        if (consultOrder != null){
            consultOrder.setPayStatus(ConsultOrderConstant.CANCLE_PAY_STATUS);
            consultOrder.setStatus(ConsultOrderConstant.CANCEL_STATUS);
            consultOrder.setChangedAt(new Date());
            consultOrder.setChangedBy("free consult");
            messageConsultOrderMapper.updateById(consultOrder);
        }
    }


}
