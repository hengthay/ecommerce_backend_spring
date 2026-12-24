package com.hengthay.ecommercebackendspring.checkout;

import com.hengthay.ecommercebackendspring.addresses.AddressNotFoundException;
import com.hengthay.ecommercebackendspring.addresses.AddressRepository;
import com.hengthay.ecommercebackendspring.auth.AuthService;
import com.hengthay.ecommercebackendspring.carts.CartEmptyException;
import com.hengthay.ecommercebackendspring.carts.CartItem;
import com.hengthay.ecommercebackendspring.carts.CartNotFoundException;
import com.hengthay.ecommercebackendspring.carts.CartRepository;
import com.hengthay.ecommercebackendspring.carts.CartService;
import com.hengthay.ecommercebackendspring.orders.Order;
import com.hengthay.ecommercebackendspring.orders.OrderRepository;
import com.hengthay.ecommercebackendspring.orders.PaymentStatus;
import com.hengthay.ecommercebackendspring.products.InsufficientStockException;
import com.hengthay.ecommercebackendspring.products.ProductNotFoundException;
import com.hengthay.ecommercebackendspring.products.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.AccessDeniedException;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CheckoutTxService {

    private final AuthService authService;
    private final CartRepository cartRepository;
    private final CartService cartService;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    // To create order
    @Transactional
    public Order createOrderAndReserveStock(CheckoutRequest request) throws AccessDeniedException {
        var currentUser = authService.getCurrentUser();

        var cart = cartRepository.findById(request.getCartId())
                .orElseThrow(() -> new CartNotFoundException("Cart not found."));

        if (!cart.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have permission to checkout this cart.");
        }

        if (cart.isEmpty()) {
            throw new CartEmptyException("Cart is empty.");
        }

        // find user active address
        var address = addressRepository.findActiveTrueById(request.getAddressId())
                .orElseThrow(() -> new AddressNotFoundException("Address not found."));

        // get item as order
        List<CartItem> sortedItems = cart.getItems().stream()
                .sorted(Comparator.comparing(item -> item.getProduct().getId()))
                .toList();

        // loop through sortedItem and find it product to reduce stock
        for (CartItem item : sortedItems) {
            int quantity = item.getQuantity();
            var product = productRepository.findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new ProductNotFoundException("Product not found."));

            if (product.getStock() < quantity) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: " + product.getTitle()
                );
            }

            product.setStock(product.getStock() - quantity);
        }

        // get order from cart, set address and payment status
        var order = Order.fromCartItem(cart, currentUser);
        order.setAddress(address);
//        order.setPaymentStatus(PaymentStatus.UNPAID);

        return orderRepository.save(order);
    }

    @Transactional
    public void clearCartSafely(UUID cartId) throws AccessDeniedException {
        cartService.clearCart(cartId);
    }

    // for cancel order and restore stock
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void cancelOrderAndRestoreStock(UUID orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null || order.getPaymentStatus() == PaymentStatus.PAID) {
            return;
        }

        // Restore stock using the same lock ordering to avoid deadlocks
        var sortedItems = order.getItems().stream()
                .sorted(Comparator.comparing(item -> item.getProduct().getId()))
                .toList();

        for (var item : sortedItems) {
            var product = productRepository.findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new ProductNotFoundException("Product not found."));
            product.setStock(product.getStock() + item.getQuantity());
        }

        order.setPaymentStatus(PaymentStatus.FAILED); // or CANCELLED if your enum has it
        orderRepository.save(order);
    }
}