package com.example.order;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    // Replace this value with your actual university student number.
    private static final String STUDENT_ID = "REPLACE_WITH_YOUR_STUDENT_ID";

    @Mock
    private PaymentGateway gateway;

    @InjectMocks
    private OrderService orderService;

    @Test
    public void testSuccessfulCheckout() {

        // Arrange
        when(gateway.charge("C-1", 108.0)).thenReturn(true);

        // Act
        Order order = orderService.checkout("C-1", 2, 60);

        // Assert
        assertEquals("PAID", order.getStatus());
        assertEquals(108.0, order.getTotal(), 0.001);
        assertEquals("C-1", order.getCustomerId());
        verify(gateway, times(1)).charge("C-1", 108.0);
    }

    @Test
    public void testCheckoutWhenPaymentIsDeclined() {

        // Arrange
        when(gateway.charge("C-2", 50.0)).thenReturn(false);

        // Act
        Order order = orderService.checkout("C-2", 1, 50);

        // Assert
        assertEquals("FAILED", order.getStatus());
        assertEquals(50.0, order.getTotal(), 0.001);
        verify(gateway, times(1)).charge("C-2", 50.0);
    }

    @Test
    public void testCustomerIdIsNull() {

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout(null, 1, 20));

        verifyNoInteractions(gateway);
    }

    @Test
    public void testCustomerIdIsEmpty() {

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout("", 1, 20));

        verifyNoInteractions(gateway);
    }

    @Test
    public void testCustomerIdContainsOnlySpaces() {

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout("   ", 1, 20));

        verifyNoInteractions(gateway);
    }

    @Test
    public void testQuantityIsZero() {

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout("C-1", 0, 20));

        verifyNoInteractions(gateway);
    }

    @Test
    public void testQuantityIsNegative() {

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout("C-1", -1, 20));

        verifyNoInteractions(gateway);
    }

    @Test
    public void testUnitPriceIsZero() {

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout("C-1", 1, 0));

        verifyNoInteractions(gateway);
    }

    @Test
    public void testUnitPriceIsNegative() {

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout("C-1", 1, -10));

        verifyNoInteractions(gateway);
    }

    @Test
    public void testSubtotalExactlyOneHundredHasNoDiscount() {

        // Arrange
        when(gateway.charge("C-1", 100.0)).thenReturn(true);

        // Act
        Order order = orderService.checkout("C-1", 10, 10);

        // Assert
        assertEquals(100.0, order.getTotal(), 0.001);
        verify(gateway, times(1)).charge("C-1", 100.0);
    }

    @Test
    public void testSubtotalAboveOneHundredHasTenPercentDiscount() {

        // Arrange
        when(gateway.charge("C-1", 90.9)).thenReturn(true);

        // Act
        Order order = orderService.checkout("C-1", 1, 101);

        // Assert
        assertEquals(90.9, order.getTotal(), 0.001);
        verify(gateway, times(1)).charge("C-1", 90.9);
    }
}
