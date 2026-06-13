package com.naiterui.ehp.bs.facade.stat;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.doctor.bo.BdSalesBO;
import com.naiterui.ehp.bs.doctor.constants.BigDataInvokeConstants;
import com.naiterui.ehp.bs.doctor.constants.StringConstants;
import com.naiterui.ehp.bs.doctor.dao.IBsUserInfoDao;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import com.naiterui.ehp.bs.doctor.enums.MonthTypeEnum;
import com.naiterui.ehp.bs.doctor.fegin.plus.DpaCmsUserFeignPlus;
import com.naiterui.ehp.bs.doctor.reponse.bigData.BigDataBdStatDataResponse;
import com.naiterui.ehp.bs.doctor.reponse.workbench.BdSalesResponse;
import com.naiterui.ehp.bs.doctor.request.workbench.BdSalesCommonRequest;
import com.naiterui.ehp.bs.doctor.request.workbench.BdSalesRequest;
import com.naiterui.ehp.bs.doctor.utils.DateTimeFormatUtil;
import com.naiterui.ehp.bs.doctor.utils.HttpCommonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author chengliangliang
 */
@Component
@Slf4j
public class BdStatSaleFacade extends BdCommonFacade{

    @Resource
    private DpaCmsUserFeignPlus dpaCmsUserFeignPlus;

    @Resource
    private IBsUserInfoDao iBsUserInfoDao;

    /**
     * 根据条件查询BD对应的统计数据
     *
     * @param bdSalesCommonRequest 请求对象
     * @return BdSalesResponse 响应的内容
     */
    public BdSalesResponse getBdSaleStatData(BdSalesCommonRequest bdSalesCommonRequest) {
        BdSalesResponse bdSalesResponse = new BdSalesResponse();

        log.info("前端传参,请求参数:{}，当前用户ucUserId:{}", JsonUtils.toJSONString(bdSalesCommonRequest),UserUtil.getUserId());
        BdSalesRequest bdSalesRequest = getBdSalesRequest(bdSalesCommonRequest);
        if(Objects.isNull(bdSalesRequest)){
            bdSalesResponse.setSalesVolume("0");
            bdSalesResponse.setThreeMonthSalesVolumePercent("0");
            bdSalesResponse.setLastYearSalesVolume("0");
            bdSalesResponse.setLastYearSalesVolumePercent("0");
            return bdSalesResponse;
        }

        String reqParams = JsonUtils.toJSONString(bdSalesRequest);
        //根据条件获取返回的对象
        log.info("查询BD对应的统计的销售额/同资源销售额数据,请求参数:{},当前用户ucUserId:{}", reqParams, UserUtil.getUserId());
        String reqResult = HttpCommonUtil.sendPostRequest(reqDomain + BigDataInvokeConstants.STR_BD_SALE_STAT, reqParams, appId);
        if (StringUtils.isEmpty(reqResult)) {
            return bdSalesResponse;
        }

        //转换成返回前端的响应对象
        BigDataBdStatDataResponse bigDataBdStatDataResponse = JsonUtils.parseObject(reqResult, BigDataBdStatDataResponse.class);
        if (Objects.nonNull(bigDataBdStatDataResponse) && bigDataBdStatDataResponse.isSuccess() && CollectionUtils.isNotEmpty(bigDataBdStatDataResponse.getData())) {
            List<BdSalesBO> bdSalesBOList = bigDataBdStatDataResponse.getData();
            //大数据目前只会返回一个对象的数据，特殊处理
            BdSalesBO bdSalesBO = bdSalesBOList.get(0);
            bdSalesResponse.setSalesVolume(getNewSalesVolume(bdSalesBO.getSales()));
            bdSalesResponse.setThreeMonthSalesVolume(getNewSalesVolume(bdSalesBO.getThree_month_ago_sales()));
            bdSalesResponse.setLastYearSalesVolume(getNewSalesVolume(bdSalesBO.getLast_year_sales()));
            bdSalesResponse.setThreeMonthSalesVolumePercent(getSalesVolumePercent(bdSalesBO.getSales(), bdSalesBO.getThree_month_ago_sales()));
            bdSalesResponse.setLastYearSalesVolumePercent(getSalesVolumePercent(bdSalesBO.getSales(), bdSalesBO.getLast_year_sales()));
        }
        return bdSalesResponse;
    }

    /**
     * 获取最新的销售额计算
     * @param saleVolume 销售
     * @return String
     */
    public String getNewSalesVolume(String saleVolume){
        BigDecimal firstData = new BigDecimal(saleVolume);
        BigDecimal secondData = new BigDecimal(100);
        BigDecimal bigDecimal= firstData.divide(secondData, 2, RoundingMode.HALF_UP);
        return bigDecimal.toString();
    }

    /**
     * 计算百分比
     *
     * @param saleVolume      销售额
     * @param lastSalesVolume 同资源前XX个月的销售额占比
     * @return BigDecimal
     */
    public String getSalesVolumePercent(String saleVolume, String lastSalesVolume) {
        if (StringUtils.isEmpty(lastSalesVolume)) {
            return StringConstants.STR_ZERO;
        }

        if (!StringUtils.isEmpty(saleVolume) && !StringUtils.isEmpty(lastSalesVolume) && new BigDecimal(lastSalesVolume).compareTo(BigDecimal.ZERO) > 0) {
            return String.valueOf(new BigDecimal(saleVolume).divide(new BigDecimal(lastSalesVolume), 3, RoundingMode.HALF_UP).multiply(new BigDecimal(100)).setScale(1, RoundingMode.HALF_UP));
        }
        return StringConstants.STR_ZERO;
    }

    /**
     * 返回查询的销售额请求对象
     *
     * @param bdSalesCommonRequest 请求参数
     * @return BdSalesRequest 大数据请求对象
     */
    private BdSalesRequest getBdSalesRequest(BdSalesCommonRequest bdSalesCommonRequest) {
        //获取当前用户的数据管辖范围列表
        BsUserInfo bsUserInfo = iBsUserInfoDao.getBsUserInfoByUcId(UserUtil.getUserId());
        if(Objects.isNull(bsUserInfo)){
            return null;
        }

        List<Long> manageDeptIdList = dpaCmsUserFeignPlus.getConfigDeptIdList(bsUserInfo.getErpId());

        BdSalesRequest bdSalesRequest = new BdSalesRequest();
        String firstDay = DateTimeFormatUtil.getLocalDateString(LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()), DateTimeFormatUtil.YYYY_MM_DD);

        //如果不是本月的，就是查询上一个月的第一天
        if (!MonthTypeEnum.THIS_MONTH.getCode().equals(bdSalesCommonRequest.getMonthType())) {
            firstDay = DateTimeFormatUtil.getLocalDateString(LocalDate.now().minusMonths(1).with(TemporalAdjusters.firstDayOfMonth()), DateTimeFormatUtil.YYYY_MM_DD);
        }

        bdSalesRequest.setStatMonth(firstDay);
        bdSalesRequest.setDepartment_id(CollectionUtils.isNotEmpty(manageDeptIdList)?manageDeptIdList: Collections.singletonList(StringConstants.LONG_ZERO));
        return bdSalesRequest;
    }
}
