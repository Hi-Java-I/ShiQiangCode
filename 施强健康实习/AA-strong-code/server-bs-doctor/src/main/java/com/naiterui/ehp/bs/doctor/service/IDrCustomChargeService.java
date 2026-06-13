package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.domain.DrCustomCharge;

/**
 * <P>功能描述 : 医生自定义服务 </P>
 * <P>File name : IDrCustomChargeService </P>
 * <P>Author : 王泽浩 </P>
 * <P>E-Mail : 1028625100@qq.com </P>
 * <P>Date : 2017/3/29 下午8:39</P>
 * @since 2.7
 */
public interface IDrCustomChargeService {


    /**
     * <P>功能描述 : 保存个性化服务</P>
     * <P>Method Name : save </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-04-01 17:08:33</P>
     * @param drCustomCharge the dr custom charge
     * @since 2.7
     */
    void save(DrCustomCharge drCustomCharge);


}
