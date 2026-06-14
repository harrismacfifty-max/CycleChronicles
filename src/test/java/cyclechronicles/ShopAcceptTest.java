package cyclechronicles;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

class ShopAcceptTest {

  @Test
  void tc01_acceptsRaceBikeForNewCustomerWhenQueueIsEmpty() {
    // given
    Shop shop = new Shop();
    Order order = order("Anna", Type.RACE);

    // when
    boolean accepted = shop.accept(order);

    // then
    assertTrue(accepted);
  }

  @Test
  void tc02_rejectsGravelBikeForNewCustomerWhenQueueIsEmpty() {
    // given
    Shop shop = new Shop();
    Order order = order("Anna", Type.GRAVEL);

    // when
    boolean accepted = shop.accept(order);

    // then
    assertFalse(accepted);
  }

  @Test
  void tc03_rejectsEBikeForNewCustomerWhenQueueIsEmpty() {
    // given
    Shop shop = new Shop();
    Order order = order("Anna", Type.EBIKE);

    // when
    boolean accepted = shop.accept(order);

    // then
    assertFalse(accepted);
  }

  @Test
  void tc04_rejectsOrderWhenSameCustomerAlreadyHasPendingOrder() {
    // given
    Shop shop = new Shop();
    Order firstOrder = order("Anna", Type.RACE);
    Order secondOrder = order("Anna", Type.RACE);

    // when
    boolean firstAccepted = shop.accept(firstOrder);
    boolean secondAccepted = shop.accept(secondOrder);

    // then
    assertTrue(firstAccepted);
    assertFalse(secondAccepted);
  }

  @Test
  void tc05_acceptsOrderWhenOnlyOtherCustomersHavePendingOrders() {
    // given
    Shop shop = new Shop();
    Order existingOrder = order("Ben", Type.RACE);
    Order newOrder = order("Anna", Type.RACE);

    // when
    boolean existingAccepted = shop.accept(existingOrder);
    boolean newAccepted = shop.accept(newOrder);

    // then
    assertTrue(existingAccepted);
    assertTrue(newAccepted);
  }

  @Test
  void tc06_acceptsOrderWhenFourOtherPendingOrdersExist() {
    // given
    Shop shop = new Shop();

    shop.accept(order("Ben", Type.RACE));
    shop.accept(order("Clara", Type.RACE));
    shop.accept(order("David", Type.RACE));
    shop.accept(order("Eva", Type.RACE));

    Order newOrder = order("Anna", Type.RACE);

    // when
    boolean accepted = shop.accept(newOrder);

    // then
    assertTrue(accepted);
  }

  @Test
  void tc07_rejectsOrderWhenFiveOtherPendingOrdersExist() {
    // given
    Shop shop = new Shop();

    shop.accept(order("Ben", Type.RACE));
    shop.accept(order("Clara", Type.RACE));
    shop.accept(order("David", Type.RACE));
    shop.accept(order("Eva", Type.RACE));
    shop.accept(order("Felix", Type.RACE));

    Order newOrder = order("Anna", Type.RACE);

    // when
    boolean accepted = shop.accept(newOrder);

    // then
    assertFalse(accepted);
  }

  private static Order order(String customer, Type bicycleType) {
    Order order = mock(Order.class);

    when(order.getCustomer()).thenReturn(customer);
    when(order.getBicycleType()).thenReturn(bicycleType);

    return order;
  }
}
