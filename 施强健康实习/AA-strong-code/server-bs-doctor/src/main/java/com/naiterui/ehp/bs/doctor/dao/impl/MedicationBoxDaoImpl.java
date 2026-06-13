/**
 *
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import cn.strong.org.base.util.RequestContextHolderUtil;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bp.domain.MedicationBox;
import com.naiterui.ehp.bs.doctor.dao.IMedicationBoxDao;
import com.naiterui.ehp.bs.doctor.utils.VersionUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Repository
public class MedicationBoxDaoImpl extends DefaultBaseDaoImpl<MedicationBox, Long> implements IMedicationBoxDao {

    @Value("${efficient.care.enable:false}")
    private Boolean efficientCare;

    @Value("${doctor.category.old.version:4.7.3}")
    private String oldVersionStr;

    public Boolean compareVersion() {
        String version = RequestContextHolderUtil.getRequest().getHeader("_v");
        return VersionUtil.compareGteVersion(version, oldVersionStr);
    }

    /**
     * 根据医生ID获取常用药(不包含套餐)
     *
     * @param doctorId
     * @return
     */
    @Override
    public List<MedicationBox> getMedicationBoxByDr(Long doctorId) {
        if (Objects.isNull(doctorId)) {
            return this.find("from MedicationBox where delFlag = 0");
        }
        return this.find("from MedicationBox where delFlag = 0 and doctorId = ? order by changedAt desc", doctorId);
    }

    @Override
    public List<MedicationBox> getMedicationBoxByDr(Long doctorId, int limit) {
        if (compareVersion()) {
            return this.findByLimit("from MedicationBox where delFlag = 0 and doctorId = ? order by changedAt desc", limit, doctorId);
        } else {
            return this.findByLimit("from MedicationBox where doctorId = ? order by changedAt desc", limit, doctorId);
        }
    }

    /**
     * 根据医生ID和skuid获取常用药箱记录
     * @param doctorId
     * @param skuId
     * @return
     */
    @Override
    public MedicationBox getMedicationBoxByDrPid(Long doctorId, Long skuId) {
        List<MedicationBox> boxList;
        if (compareVersion()) {
            boxList = this.find("from MedicationBox where delFlag = 0 and doctorId = ? and skuId = ? order by changedAt desc", doctorId, skuId);
        } else {
            boxList = this.find("from MedicationBox where doctorId = ? and skuId = ? order by changedAt desc", doctorId, skuId);
        }
        if (boxList != null && boxList.size() > 0) {
            return boxList.get(0);
        } else {
            return null;
        }
    }

    /**
     * 根据skuid获取常用药的记录数
     * @param skuId
     * @return
     */
    @Override
    public long getMedicationCountByPid(Long skuId) {
        if (compareVersion()) {
            return this.getCount("from MedicationBox where delFlag = 0 and pid = ? ", skuId);
        } else {
            return this.getCount("from MedicationBox where pid = ? ", skuId);
        }
    }

    /**
     * 根据医生获取常用套餐
     *
     * @param doctorId
     */
    @Override
    public Map<String, Boolean> getMedicationAddedBoolNew(Long doctorId) {
        List<MedicationBox> boxList = this.getMedicationBoxByDr(doctorId);
        Map<String, Boolean> map = new HashMap<>();
        for (MedicationBox box : boxList) {
            map.put(box.getMedicineCode(), true);
        }
        return map;
    }

    @Override
    public Map<Long, Boolean> getMedicationAddedBool(Long doctorId) {
        List<MedicationBox> boxList = this.getMedicationBoxByDr(doctorId);
        Map<Long, Boolean> map = new HashMap<>();
        for (MedicationBox box : boxList) {
            map.put(box.getSkuId(), true);
        }
        return map;
    }

    /**
     * 分页获取医生常用药列表
     * @param doctorId
     * @param pageVO
     * @return
     */
    @Override
    public Page<MedicationBox> getMeidcationByPageOffSet(Long doctorId, PageParamVO pageVO) {
        String hql = "";
        if (compareVersion()) {
            hql = " from MedicationBox where delFlag = 0 and doctorId = " + doctorId + " order by id desc";
        } else {
            hql = " from MedicationBox where doctorId = " + doctorId + " order by id desc";
        }
        Page<MedicationBox> page = super.pagedQueryOffset(hql, pageVO.getPage(), pageVO.getNum(), pageVO.getOffset());
        return page;
    }

}
