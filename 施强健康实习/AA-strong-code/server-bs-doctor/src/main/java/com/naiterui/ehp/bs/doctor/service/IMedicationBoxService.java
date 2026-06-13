package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bp.domain.MedicationBox;
import com.naiterui.ehp.bs.doctor.vo.HabitualMedicationVO;

import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2024/10/28 14:26
 * @ClassName: IMedicationBoxService
 * @Description : TODO 请用一句话描述该类的功能
 */
public interface IMedicationBoxService extends IService<MedicationBox> {

    /**
     * 根据医生ID获取该医生的习惯用药（包括常用药和健康用品，协定方要单独一个接口）
     *
     * @param ucUserId
     * @param skuType 但是有一个点，5也算是1的一种，5是中成药，也是中药的一种，所以传1的话，会将1和5的数据反给你
     * @param key
     * @see com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum
     * @return
     */
    HabitualMedicationVO getMedicationBoxList(Long ucUserId, Integer skuType, String key, int currPage, int pageSize);

    List<MedicationBox> getMedicationBoxByDr(List<Long> doctorIdList);

    MedicationBox getMedicationBoxByDrSkuCode(Long doctorId, String skuCode);

    Map<String,Boolean> getMedicationBoxByDoctor(Long doctorId);

}
