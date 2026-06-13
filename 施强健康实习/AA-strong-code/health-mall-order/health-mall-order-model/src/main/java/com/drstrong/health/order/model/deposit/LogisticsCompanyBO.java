package com.drstrong.health.order.model.deposit;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogisticsCompanyBO implements java.io.Serializable {
    private static final long serialVersionUID = 3528857558289672380L;
    
    private Long expressUnit;

    private Long companyId;
}
