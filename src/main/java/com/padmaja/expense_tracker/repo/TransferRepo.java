package com.padmaja.expense_tracker.repo;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.padmaja.expense_tracker.entity.Transfer;

public interface TransferRepo extends JpaRepository<Transfer, Long> {
    List<Transfer> findAllByUser_IdOrderByTransferDateDesc(Long userId);

    @Query("""
        select coalesce(sum(t.amount), 0)
        from Transfer t
        where t.user.id = :userId and t.toWallet = :wallet
        """)
    BigDecimal totalIncoming(
            @Param("userId") Long userId,
            @Param("wallet") String wallet);

    @Query("""
        select coalesce(sum(t.amount), 0)
        from Transfer t
        where t.user.id = :userId and t.fromWallet = :wallet
        """)
    BigDecimal totalOutgoing(
            @Param("userId") Long userId,
            @Param("wallet") String wallet);
}
