package com.service.wallet.processor.service;

import com.service.wallet.processor.domain.TransactionLog;
import com.service.wallet.processor.domain.Wallet;
import com.service.wallet.processor.enums.TransactionStatus;
import com.service.wallet.processor.repository.WalletRepository;
import com.service.wallet.processor.service.transactionlog.TransactionLogStatusUpdaterService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class DepositService {

    private final WalletRepository walletRepository;
    private final TransactionLogStatusUpdaterService transactionLogStatusUpdaterService;

    @Transactional
    public void execute(@Valid @NotNull TransactionLog transactionLog) {
        Wallet targetWallet = transactionLog.getTargetWallet();
        if (targetWallet == null) {
            // TODO start notification flow
            log.error("Transaction '{}' does not have a target wallet to allows the operation to be executed.", transactionLog.getCorrelationId());
            transactionLogStatusUpdaterService.update(transactionLog, TransactionStatus.ERROR);
            return;
        }

        BigDecimal newBalance = targetWallet.getBalance().add(transactionLog.getAmount());
        targetWallet.setBalance(newBalance);
        walletRepository.save(targetWallet);
        transactionLogStatusUpdaterService.update(transactionLog, TransactionStatus.SUCCESS);

        // TODO add belonging to user {}
        log.info("Deposit of {} completed in wallet {}", transactionLog.getAmount(), targetWallet.getId());
    }
}
