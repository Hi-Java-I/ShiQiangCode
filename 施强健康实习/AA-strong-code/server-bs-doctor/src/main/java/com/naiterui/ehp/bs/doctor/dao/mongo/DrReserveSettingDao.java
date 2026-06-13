package com.naiterui.ehp.bs.doctor.dao.mongo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bs.doctor.prodocl.DrReserveSetting;

/**
 * 医生视频预约设置持久化实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class DrReserveSettingDao extends MongoBaseDao {
    /**
     * <患者档案记录的collectionName>
     */
    private static final String COLLECTION_NAME = "m_dr_reserve_setting";

    @Autowired
    @Qualifier("doctorTemplate")
    private MongoTemplate doctorTemplate;

    /**
     * 查询医生预约设置
     * DrReserveSettingDao.queryReserveSetting()
     * @Author Amber
     * @Date 2016年7月25日
     * @since 1.0.0
     * @param doctorId
     * @return
     */
    public DrReserveSetting queryReserveSetting(Long doctorId) {

        Criteria criteria = Criteria.where("doctorId").is(doctorId);
        // 查询
        Query query = Query.query(criteria);
        List<DrReserveSetting> results = super.find(query, DrReserveSetting.class, COLLECTION_NAME);
        // 返回查询结果
        return results.size() > 0 ? results.get(0) : null;
    }

    /**
     * 更新医生预约设置
     * DrReserveSettingDao.saveOrUpdate()
     * @Author Amber
     * @Date 2016年7月25日
     * @since 1.0.0
     * @param drReserveSetting
     */
    public void saveOrUpdate(DrReserveSetting drReserveSetting) {
        super.save(drReserveSetting, COLLECTION_NAME);
    }

    @Override
    protected MongoTemplate getMongoTemplate() {
        return doctorTemplate;
    }

    /**
     * 批量获取医生出诊设置信息
     * DrReserveSettingDao.queryReserveSettingByDoctors()
     * @Author Amber
     * @Date 2016年8月6日
     * @since 1.0.0
     * @param doctorIds
     * @return
     */
    public Map<Long, DrReserveSetting> queryReserveSettingByDoctors(List<Long> doctorIds) {
        Map<Long, DrReserveSetting> reserveSettingMap = new HashMap<>();

        if (doctorIds == null || doctorIds.size() == 0) {
            return reserveSettingMap;
        }

        Criteria criteria = Criteria.where("doctorId").in(doctorIds);
        // 查询
        Query query = Query.query(criteria);
        List<DrReserveSetting> results = super.find(query, DrReserveSetting.class, COLLECTION_NAME);
        if (results != null) {
            for (DrReserveSetting reserveSetting : results) {
                reserveSettingMap.put(reserveSetting.getDoctorId(), reserveSetting);
            }
        }
        return reserveSettingMap;
    }

}
