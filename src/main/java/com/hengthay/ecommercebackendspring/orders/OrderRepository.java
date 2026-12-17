package com.hengthay.ecommercebackendspring.orders;

import com.hengthay.ecommercebackendspring.dashboard.CategoryIncomeDto;
import com.hengthay.ecommercebackendspring.dashboard.MonthlyIncomeDto;
import com.hengthay.ecommercebackendspring.dashboard.TopProductDto;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    @Override
    @EntityGraph(attributePaths = {"items.product", "customer", "address"})
    List<Order> findAll();

    @EntityGraph(attributePaths = {"items.product", "customer", "address"})
    @Query("select o from Order o where o.customer.id = :userId")
    List<Order> getOrderByCustomer(@Param("userId") Long userId);

    @EntityGraph(attributePaths = {"items.product", "customer", "address"})
    @Query("select o from Order o where o.id = :orderId")
    Optional<Order> getOrderWithItems(@Param("orderId") UUID orderId);

    // Dashboard Data Fetching
    // Note: All the query from JPQA must be matching to the field in Entity
    @Query("""
        select coalesce(sum(o.totalAmount), 0)
        from Order o
        where o.paymentStatus = :status
    """)
    BigDecimal getTotalIncome(@Param("status") PaymentStatus status);

    @Query("""
        select count(o)
        from Order o
        where o.paymentStatus = :status
    """)
    Long countPaidOrders(@Param("status") PaymentStatus status);

    @Query("""
        select count(o)
        from Order o
        where o.paymentStatus = :status
    """)
    Long countUnpaidOrders(@Param("status") PaymentStatus status);

    @Query("""
        select coalesce(sum(i.quantity), 0)
        from Order o
        join o.items i
        where o.paymentStatus = :status
    """)
    Long getTotalUnitsSold(@Param("status") PaymentStatus status);

    @Query("""
        select new com.hengthay.ecommercebackendspring.dashboard.MonthlyIncomeDto(
            year(o.createdAt),
            month(o.createdAt),
            coalesce(sum(o.totalAmount), 0)
        )
        from Order o
        where o.paymentStatus = :status
          and o.createdAt >= :startDate
          and o.createdAt < :endDate
        group by year(o.createdAt), month(o.createdAt)
        order by year(o.createdAt) asc, month(o.createdAt) asc
    """)
    List<MonthlyIncomeDto> getMonthlyIncomeByProduct(
            @Param("status") PaymentStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // We use pageable to limit top 4 or 5 category like
    // PageRequest.of(0, 5) mean fetch top 5
    @Query("""
        select new com.hengthay.ecommercebackendspring.dashboard.CategoryIncomeDto(
                c.name,
                coalesce(sum(i.quantity * i.priceAtPurchase), 0)
            )
            from Order o
            join o.items i
            join i.product p
            join p.category c
            where o.paymentStatus = :status
            group by c.id, c.name
            order by sum(i.quantity * i.priceAtPurchase) desc
    """)
    List<CategoryIncomeDto> getIncomeByCategory(
            @Param("status") PaymentStatus status,
            Pageable pageable
    );

    @Query("""
        select new com.hengthay.ecommercebackendspring.dashboard.TopProductDto(
            p.id,
            p.title,
            c.name,
            i.priceAtPurchase,
            coalesce(sum(i.quantity), 0),
            p.stock,
            coalesce(sum(i.quantity * i.priceAtPurchase), 0)
        )
        from Order o
        join o.items i
        join i.product p
        left join p.category c
        where o.paymentStatus = :status
        group by p.id, p.title, c.name, i.priceAtPurchase, p.stock
        order by sum(i.quantity * i.priceAtPurchase) desc
    """)
    List<TopProductDto> getTopSellingProducts(
            @Param("status") PaymentStatus status,
            Pageable pageable
    );
}