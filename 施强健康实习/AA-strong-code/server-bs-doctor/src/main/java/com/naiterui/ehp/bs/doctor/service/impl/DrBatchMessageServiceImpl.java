package com.naiterui.ehp.bs.doctor.service.impl;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.dao.mongo.DrBatchMessageDao;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.prodocl.DrBatchMessage;
import com.naiterui.ehp.bs.doctor.service.IDrBatchMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DrBatchMessageServiceImpl implements IDrBatchMessageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DrBatchMessageServiceImpl.class);


    @Autowired
    private DrBatchMessageDao drBatchMessageDao;




    /**
     * 删除群发消息
     *
     * @param doctorId
     *
     * @Author YongYang
     * @Date 2017年3月2日
     * @since 1.0.0
     */
    @Override
    public void delete(Long doctorId, String id) throws BusinessException {

        DrBatchMessage drBatchMessage = drBatchMessageDao.getDrBatchMessageById(id);
        if (drBatchMessage == null || drBatchMessage.getDoctorId().intValue() != doctorId.intValue()) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        drBatchMessage.setStatus(DrBatchMessage.STATUS_REMOVE);
        drBatchMessageDao.update(drBatchMessage);

    }




}
