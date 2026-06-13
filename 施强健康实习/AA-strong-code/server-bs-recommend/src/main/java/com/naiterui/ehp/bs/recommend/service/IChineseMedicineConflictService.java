package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicineSaveVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseMedicineSaveCheckResultVO;

import java.util.List;
import java.util.Set;

public interface IChineseMedicineConflictService {

    void chineseMedicineConflict(List<MedicineDetail> medicineDetails, String tip) throws BusinessException;

    /**
     * 校验是否存在相反药材
     *
     * @author liuqiuyi
     * @date 2022/12/9 14:27
     */
    Boolean chineseMedicineConflict(List<MedicineDetail> medicineDetails);

    Set<ChineseMedicineSaveCheckResultVO.ChineseMedicineConflict> chineseMedicineConflictDetail(List<ChineseMedicineSaveVO> chineseMedicineSaveVOList);
}
