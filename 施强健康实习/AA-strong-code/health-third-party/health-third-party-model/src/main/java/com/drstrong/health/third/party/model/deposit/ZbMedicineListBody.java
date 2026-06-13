package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ZbMedicineListBody implements Serializable {

    private static final long serialVersionUID = 5617311891479576114L;

    private List<ZbMedicineList> Medicine;


}
