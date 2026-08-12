package com.shop.delivery;

import com.shop.delivery.factory.DeliveryMethodCodes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryPriceServiceTest {

    private DeliveryPriceService service;

    @BeforeEach
    void setUp() {
        service = new DeliveryPriceService();
    }

    @Test
    void calculatesCourierPrice() {
        DeliveryRequest request = new DeliveryRequest(
                new BigDecimal("2.0"),
                new BigDecimal("10"),
                DeliveryMethodCodes.COURIER,
                false);

        // 120 + 10*8.50 + 2*12 = 120 + 85 + 24 = 229.00
        assertEquals(new BigDecimal("229.00"), service.calculate(request));
    }

    @Test
    void calculatesPostPriceWithinThreshold() {
        DeliveryRequest request = new DeliveryRequest(
                new BigDecimal("3.0"),
                new BigDecimal("40"),
                DeliveryMethodCodes.POST,
                false);

        // 60 + 3*9 = 87.00
        assertEquals(new BigDecimal("87.00"), service.calculate(request));
    }

    @Test
    void calculatesPostPriceWithLongDistanceFee() {
        DeliveryRequest request = new DeliveryRequest(
                new BigDecimal("1.0"),
                new BigDecimal("80"),
                DeliveryMethodCodes.POST,
                false);

        // 60 + 9 + 40 = 109.00
        assertEquals(new BigDecimal("109.00"), service.calculate(request));
    }

    @Test
    void calculatesPickupAsFree() {
        DeliveryRequest request = new DeliveryRequest(
                new BigDecimal("5.0"),
                BigDecimal.ZERO,
                DeliveryMethodCodes.PICKUP,
                false);

        assertEquals(new BigDecimal("0.00"), service.calculate(request));
    }

    @Test
    void calculatesExpressPrice() {
        DeliveryRequest request = new DeliveryRequest(
                new BigDecimal("1.5"),
                new BigDecimal("8"),
                DeliveryMethodCodes.EXPRESS,
                false);

        // 250 + 8*15 + 1.5*18 = 250 + 120 + 27 = 397.00
        assertEquals(new BigDecimal("397.00"), service.calculate(request));
    }

    @Test
    void calculatesSameDayPrice() {
        DeliveryRequest request = new DeliveryRequest(
                new BigDecimal("1.0"),
                new BigDecimal("12"),
                DeliveryMethodCodes.SAME_DAY,
                false);

        // 400 + 12*22 + 1*25 = 400 + 264 + 25 = 689.00
        assertEquals(new BigDecimal("689.00"), service.calculate(request));
    }

    @Test
    void appliesFragileSurcharge() {
        DeliveryRequest request = new DeliveryRequest(
                new BigDecimal("2.0"),
                new BigDecimal("10"),
                DeliveryMethodCodes.COURIER,
                true);

        // 229.00 * 1.15 = 263.35
        assertEquals(new BigDecimal("263.35"), service.calculate(request));
    }

    @Test
    void rejectsNegativeWeight() {
        DeliveryRequest request = new DeliveryRequest(
                new BigDecimal("-1"),
                new BigDecimal("5"),
                DeliveryMethodCodes.COURIER,
                false);

        assertThrows(InvalidDeliveryRequestException.class, () -> service.calculate(request));
    }

    @Test
    void rejectsZeroWeight() {
        DeliveryRequest request = new DeliveryRequest(
                BigDecimal.ZERO,
                new BigDecimal("5"),
                DeliveryMethodCodes.COURIER,
                false);

        assertThrows(InvalidDeliveryRequestException.class, () -> service.calculate(request));
    }

    @Test
    void rejectsNegativeDistance() {
        DeliveryRequest request = new DeliveryRequest(
                new BigDecimal("1"),
                new BigDecimal("-3"),
                DeliveryMethodCodes.COURIER,
                false);

        assertThrows(InvalidDeliveryRequestException.class, () -> service.calculate(request));
    }

    @Test
    void rejectsUnknownMethod() {
        DeliveryRequest request = new DeliveryRequest(
                new BigDecimal("1"),
                new BigDecimal("5"),
                "DRONE",
                false);

        assertThrows(InvalidDeliveryRequestException.class, () -> service.calculate(request));
    }

    @Test
    void rejectsSameDayOutsideRadius() {
        DeliveryRequest request = new DeliveryRequest(
                new BigDecimal("1"),
                new BigDecimal("45"),
                DeliveryMethodCodes.SAME_DAY,
                false);

        assertThrows(InvalidDeliveryRequestException.class, () -> service.calculate(request));
    }

    @Test
    void acceptsMethodCodeCaseInsensitive() {
        DeliveryRequest request = new DeliveryRequest(
                new BigDecimal("2.0"),
                new BigDecimal("10"),
                "courier",
                false);

        assertEquals(new BigDecimal("229.00"), service.calculate(request));
    }
}
