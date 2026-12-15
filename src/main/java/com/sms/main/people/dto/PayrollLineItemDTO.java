package com.sms.main.people.dto;

import com.sms.main.people.entity.PayrollLineItem;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PayrollLineItemDTO {

    private String itemName;
    private String entryType;
    private Double amount;

    public PayrollLineItemDTO(PayrollLineItem lineItem) {
        this.itemName = lineItem.getItemName();
        this.entryType = lineItem.getEntryType();
        this.amount = lineItem.getAmount();
    }
}
