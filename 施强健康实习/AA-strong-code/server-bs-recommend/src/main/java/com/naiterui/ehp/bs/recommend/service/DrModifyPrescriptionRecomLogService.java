package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.recommend.bean.DrModifyPrescriptionRecomLog;
import com.naiterui.ehp.bs.recommend.vo.DrModifyPrescriptionRecomLogVO;

/**
* 医生修改推荐处方日志
*
* @author zzw
* @date 2021-11-01 10:09:26
*/

public interface DrModifyPrescriptionRecomLogService extends IService<DrModifyPrescriptionRecomLog>{

    DrModifyPrescriptionRecomLogVO getDrModifyPrescriptionRecomLogByRecomId(Long recomId, Long prescriptionId);
}