package com.shop.checkout;

import java.math.BigDecimal;

public interface PaymentSession {

    String getProviderCode();

    BigDecimal getAmount();

    String getCurrency();

    String getSessionId();
}
