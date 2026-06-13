package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.DrCustomCharge;

/**
 * <P>功能描述 : 医生自定义收费服务DAO </P>
 * <P>File name : IDrCustomChargeDao </P>
 * <P>Author : 王泽浩 </P>
 * <P>E-Mail : 1028625100@qq.com </P>
 * <P>Date : 2017/3/30 上午10:48</P>
 * @since 2.7
 */
public interface IDrCustomChargeDao {

    /**
     * <P>功能描述 : 通过ID获取结果 </P>
     * <P>Method Name : get </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-04-01 17:23:21</P>
     * @param id 主键ID
     * @return 个性化服务 dr custom charge
     * @since 2.7
     */
    DrCustomCharge get(long id);

    /**
     * <P>功能描述 :保存或者更新 </P>
     * <P>Method Name : saveOrUpdate </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-04-08 12:01:51</P>
     * @param customCharge 需要更新的自定义收费
     * @since 2.7
     */
    void saveOrUpdate(DrCustomCharge customCharge);

    /**
     * <P>功能描述 : 通过ID获取自定义服</P>
     * <P>Method Name : getCustomChargeByPatientId </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-03-30 21:07:12</P>
     * @param patientId 患者ID
     * @param customChargeId 自定义服务ID
     * @return 自定义服务 custom charge by patient id
     * @since 2.7
     */
    DrCustomCharge getCustomChargeByPatientId(long patientId, long customChargeId);

    /**
     * <P>功能描述 : 通过ID获取自定义服</P>
     * <P>Method Name : getCustomChargeByPatientId </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-03-30 21:07:12</P>
     * @param patientId 患者ID
     * @param customChargeId 自定义服务ID
     * @param status 支付状态
     * @return 自定义服务 custom charge by patient id
     * @since 2.7
     */
    DrCustomCharge getCustomChargeByPatientId(long patientId, long customChargeId, int status);

}
