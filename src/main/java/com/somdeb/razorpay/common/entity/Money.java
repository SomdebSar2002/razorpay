package com.somdeb.razorpay.common.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class Money {
    private Long amount;
    private String currency;
    public Money(Long amount, String currency) {
        this.amount = amount;
        this.currency = currency;
    }
    public Money of(Long amount, String currency) {
        return new Money(amount, currency);
    }
    public Money inr(Long amount) {
        return new Money(amount, "INR");
    }
    public Money add(Money a,Money b)
    {
        if(!a.getCurrency().equals(b.getCurrency()))
        {
            throw new IllegalArgumentException("Currency mismatch");
        }
        return new Money(a.getAmount()+b.getAmount(),a.getCurrency());
    }
}
