package com.naiterui.ehp.bs.cms.modules.report.vo.collect;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/6/30
 * @Description:
 */
@Data
public class CollectVO {

    @Excel(name = "处方医生数")
    private String doctorNum;
    @Excel(name = "总处方单数",orderNum = "1")
    private String allRecomNum;
    @Excel(name = "购买处方数",orderNum = "2")
    private String buyRecomNum;
    @Excel(name = "处方付款总金额",orderNum = "3",width = 17)
    private String buyRecomSale;
    @Excel(name = "本月销售额",orderNum = "4")
    private String monthSale;
    @Excel(name = "历史总销售额",orderNum = "5",width = 16)
    private String historySale;
}