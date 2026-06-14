package cyclechronicles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class ShopRepairDeliverTest {

  @Test
  void repairReturnsEmptyOptionalWhenNoPendingOrderExists() {
    // given
    Shop shop = new Shop();

    // when
    Optional<Order> repairedOrder = shop.repair();

    // then
    assertTrue(repairedOrder.isEmpty());
  }

  @Test
  void repairReturnsOldestPendingOrder() {
    // given
    Shop shop = new Shop();

    Order firstOrder = order("Anna", Type.RACE);
    Order secondOrder = order("Ben", Type.RACE);

    shop.accept(firstOrder);
    shop.accept(secondOrder);

    // when
    Optional<Order> repairedOrder = shop.repair();

    // then
    assertTrue(repairedOrder.isPresent());
    assertSame(firstOrder, repairedOrder.get());
  }

  @Test
  void repairRemovesOrderFromPendingOrdersSoSameCustomerCanBeAcceptedAgain() {
    // given
    Shop shop = new Shop();

    Order firstOrder = order("Anna", Type.RACE);
    Order secondOrder = order("Anna", Type.RACE);

    shop.accept(firstOrder);

    // when
    Optional<Order> repairedOrder = shop.repair();
    boolean acceptedAgain = shop.accept(secondOrder);

    // then
    assertTrue(repairedOrder.isPresent());
    assertSame(firstOrder, repairedOrder.get());
    assertTrue(acceptedAgain);
  }

  @Test
  void deliverReturnsEmptyOptionalWhenNoCompletedOrderExists() {
    // given
    Shop shop = new Shop();

    // when
    Optional<Order> deliveredOrder = shop.deliver("Anna");

    // then
    assertTrue(deliveredOrder.isEmpty());
  }

  @Test
  void deliverReturnsCompletedOrderForMatchingCustomer() {
    // given
    Shop shop = new Shop();

    Order order = order("Anna", Type.RACE);

    shop.accept(order);
    shop.repair();

    // when
    Optional<Order> deliveredOrder = shop.deliver("Anna");

    // then
    assertTrue(deliveredOrder.isPresent());
    assertSame(order, deliveredOrder.get());
  }

  @Test
  void deliverDoesNotReturnCompletedOrderOfDifferentCustomer() {
    // given
    Shop shop = new Shop();

    Order order = order("Ben", Type.RACE);

    shop.accept(order);
    shop.repair();

    // when
    Optional<Order> deliveredOrder = shop.deliver("Anna");

    // then
    assertTrue(deliveredOrder.isEmpty());
  }

  @Test
  void deliverRemovesDeliveredOrderFromCompletedOrders() {
    // given
    Shop shop = new Shop();

    Order order = order("Anna", Type.RACE);

    shop.accept(order);
    shop.repair();

    // when
    Optional<Order> firstDelivery = shop.deliver("Anna");
    Optional<Order> secondDelivery = shop.deliver("Anna");

    // then
    assertTrue(firstDelivery.isPresent());
    assertSame(order, firstDelivery.get());
    assertTrue(secondDelivery.isEmpty());
  }

  @Test
  void repairProcessesPendingOrdersInFifoOrderAcrossMultipleCalls() {
    // given
    Shop shop = new Shop();

    Order firstOrder = order("Anna", Type.RACE);
    Order secondOrder = order("Ben", Type.RACE);
    Order thirdOrder = order("Clara", Type.RACE);

    shop.accept(firstOrder);
    shop.accept(secondOrder);
    shop.accept(thirdOrder);

    // when
    Optional<Order> firstRepair = shop.repair();
    Optional<Order> secondRepair = shop.repair();
    Optional<Order> thirdRepair = shop.repair();

    // then
    assertEquals(Optional.of(firstOrder), firstRepair);
    assertEquals(Optional.of(secondOrder), secondRepair);
    assertEquals(Optional.of(thirdOrder), thirdRepair);
  }

  private static Order order(String customer, Type bicycleType) {
    Order order = mock(Order.class);

    when(order.getCustomer()).thenReturn(customer);
    when(order.getBicycleType()).thenReturn(bicycleType);

    return order;
  }
}