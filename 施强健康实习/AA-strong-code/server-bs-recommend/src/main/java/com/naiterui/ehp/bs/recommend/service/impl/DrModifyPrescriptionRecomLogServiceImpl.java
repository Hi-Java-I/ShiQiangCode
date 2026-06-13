package com.naiterui.ehp.bs.recommend.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bp.bo.recommend.drug.DrAddDrugsBO;
import com.naiterui.ehp.bp.bo.recommend.drug.DrDeleteDrugsBO;
import com.naiterui.ehp.bp.bo.recommend.drug.DrUpdateDrugsBO;
import com.naiterui.ehp.bs.recommend.bean.DrModifyPrescriptionRecomLog;
import com.naiterui.ehp.bs.recommend.mapper.DrModifyPrescriptionRecomLogMapper;
import com.naiterui.ehp.bs.recommend.service.DrModifyPrescriptionRecomLogService;
import com.naiterui.ehp.bs.recommend.vo.DrModifyPrescriptionRecomLogVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
* 医生修改推荐处方日志
*
* @author zzw
* @date 2021-11-01 10:09:26
*/
@Service
public class DrModifyPrescriptionRecomLogServiceImpl extends ServiceImpl<DrModifyPrescriptionRecomLogMapper, DrModifyPrescriptionRecomLog> implements DrModifyPrescriptionRecomLogService {

    @Autowired
    private DrModifyPrescriptionRecomLogMapper drModifyPrescriptionRecomLogMapper;

    @Override
    public DrModifyPrescriptionRecomLogVO getDrModifyPrescriptionRecomLogByRecomId(Long recomId, Long prescriptionId) {
        Map<String, Object> columnMap = new HashMap<>();
        columnMap.put("recom_id", recomId);
        columnMap.put("prescription_recom_id", prescriptionId);
        DrModifyPrescriptionRecomLog drModifyPrescriptionRecomLogs = drModifyPrescriptionRecomLogMapper.selectByMap(columnMap).get(0);
        DrModifyPrescriptionRecomLogVO vo = new DrModifyPrescriptionRecomLogVO();
        BeanUtils.copyProperties(drModifyPrescriptionRecomLogs, vo);
        List<DrAddDrugsBO> drAddDrugsBOS = !StringUtils.isEmpty(drModifyPrescriptionRecomLogs.getAddDrugs()) ? JSON.parseArray(drModifyPrescriptionRecomLogs.getAddDrugs(),DrAddDrugsBO.class) : Collections.EMPTY_LIST;
        List<DrUpdateDrugsBO> drUpdateDrugsBOS = !StringUtils.isEmpty(drModifyPrescriptionRecomLogs.getUpdateDrugs()) ? JSON.parseArray(drModifyPrescriptionRecomLogs.getUpdateDrugs(),DrUpdateDrugsBO.class) : Collections.EMPTY_LIST;
        List<DrDeleteDrugsBO> drDeleteDrugsBOS = !StringUtils.isEmpty(drModifyPrescriptionRecomLogs.getDeleteDrugs()) ? JSON.parseArray(drModifyPrescriptionRecomLogs.getDeleteDrugs(),DrDeleteDrugsBO.class) : Collections.EMPTY_LIST;
        vo.setAddDrugs(drAddDrugsBOS);
        vo.setUpdateDrugs(drUpdateDrugsBOS);
        vo.setDeleteDrugs(drDeleteDrugsBOS);
        return vo;
    }
}