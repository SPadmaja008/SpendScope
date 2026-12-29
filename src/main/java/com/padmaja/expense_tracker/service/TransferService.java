package com.padmaja.expense_tracker.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.padmaja.expense_tracker.entity.AppUser;
import com.padmaja.expense_tracker.entity.Transfer;
import com.padmaja.expense_tracker.repo.AppUserRepo;
import com.padmaja.expense_tracker.repo.TransferRepo;

@Service
public class TransferService {
    private final TransferRepo transferRepo;
    private final AppUserRepo appUserRepo;

    public TransferService(TransferRepo transferRepo, AppUserRepo appUserRepo) {
        this.transferRepo = transferRepo;
        this.appUserRepo = appUserRepo;
    }

    public Transfer create(Transfer transfer, String email) {
        AppUser user = findUser(email);
        String from = normalizeWallet(transfer.getFromWallet());
        String to = normalizeWallet(transfer.getToWallet());
        if (from.equals(to)) throw new IllegalArgumentException("Choose two different wallets.");
        if (transfer.getAmount() == null || transfer.getAmount().signum() <= 0
                || transfer.getTransferDate() == null) {
            throw new IllegalArgumentException("Positive amount and transfer date are required.");
        }
        transfer.setId(null);
        transfer.setUser(user);
        transfer.setFromWallet(from);
        transfer.setToWallet(to);
        return transferRepo.save(transfer);
    }

    public List<Transfer> list(String email) {
        return transferRepo.findAllByUser_IdOrderByTransferDateDesc(findUser(email).getId());
    }

    private String normalizeWallet(String wallet) {
        String value = wallet == null ? "" : wallet.trim();
        for (String allowed : List.of("Bank", "Cash", "UPI")) {
            if (allowed.equalsIgnoreCase(value)) return allowed.toUpperCase(Locale.ROOT);
        }
        throw new IllegalArgumentException("Wallet must be Bank, Cash, or UPI.");
    }

    private AppUser findUser(String email) {
        return appUserRepo.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalStateException("Signed-in account was not found."));
    }
}
