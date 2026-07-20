package com.projectsByVivek.razorPayM.common.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Money {
    private int amountUnits;
    private String currency;

    public static Money of(int amountUnits,String currency){
        return new Money(amountUnits,currency);
    }

    public static Money INR(int amountUnits){
        return new Money(amountUnits,"INR");
    }
    public Money add(Money money){
        if(!this.currency.equals(money.currency)){
            throw new IllegalArgumentException("currency does not match");
        }
        return new Money(this.amountUnits + money.amountUnits, this.currency);
    }

    public Money subtract(Money money){
        if(!this.currency.equals(money.currency)){
            throw new IllegalArgumentException("currency does not match");
        }
        return new Money(this.amountUnits - money.amountUnits, this.currency);
    }
}
