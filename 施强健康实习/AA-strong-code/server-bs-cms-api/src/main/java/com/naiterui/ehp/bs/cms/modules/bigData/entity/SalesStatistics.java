package com.naiterui.ehp.bs.cms.modules.bigData.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ads_pharmacy_sku_cnt_stat_new")
public class SalesStatistics implements Serializable {


    private static final long serialVersionUID = -7386784779843819596L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long skuId;
    
    private String skuName;

    private String skuNumber;

    private Integer saleCnt;

    private Integer agencyId;

    private String agencyName;

    private Long pharmacyId;

    private String pharmacyName;

    private LocalDate statDate;


}
