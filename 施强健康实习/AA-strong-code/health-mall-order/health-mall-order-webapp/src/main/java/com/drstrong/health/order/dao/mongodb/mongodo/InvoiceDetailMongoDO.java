package com.drstrong.health.order.dao.mongodb.mongodo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "invoice_detail")
public class InvoiceDetailMongoDO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    private String id;

    private String orderNo;

    private List<InvoiceSaoMaDetail> details;


}
