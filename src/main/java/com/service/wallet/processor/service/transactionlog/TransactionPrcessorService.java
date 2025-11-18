package com.service.wallet.processor.service.transactionlog;

import com.service.wallet.processor.domain.TransactionLog;
import com.service.wallet.processor.enums.TransactionStatus;
import com.service.wallet.processor.repository.TransactionLogRepository;
import com.service.wallet.processor.service.DepositService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class TransactionPrcessorService {

    private final TransactionLogRepository transactionLogRepository;
    private final TransactionLogStatusUpdaterService transactionLogStatusUpdaterService;
    private final DepositService depositService;

    public void process(@NotNull UUID transactionCorrelationId) {
        Optional<TransactionLog> transactionLog = transactionLogRepository.findByCorrelationId(transactionCorrelationId);

        if (transactionLog.isEmpty()) {
            // TODO start notification flow
            log.info("Transaction '{}' was not identified.", transactionCorrelationId);
            return;
        }

        log.info("Transaction found: {}", transactionCorrelationId);
        TransactionLog transaction = transactionLog.get();
        switch (transaction.getOperation()) {
            case DEPOSIT -> depositService.execute(transaction);
            case TRANSFER -> {}
            case WITHDRAW -> {}
            default -> {
                // TODO add error message
                log.error("Transaction '{}' cannot be processed by the Deposit flow. It will be discarded!", transactionCorrelationId);
                transactionLogStatusUpdaterService.update(transaction, TransactionStatus.ERROR);
            }
        }
    }
}
