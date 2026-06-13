package com.naiterui.ehp.bs.recommend.gb21;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.persistence.*;
import java.util.Date;

import static javax.persistence.GenerationType.IDENTITY;

@Data
@NoArgsConstructor
public class ChineseDiagnosisGB95 {
    private Long id;
    private String code;
    private String name;
    private String ifExist;
}
