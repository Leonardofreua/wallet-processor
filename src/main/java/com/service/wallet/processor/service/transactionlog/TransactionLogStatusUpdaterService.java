package com.service.wallet.processor.service.transactionlog;

import com.service.wallet.processor.domain.TransactionLog;
import com.service.wallet.processor.enums.TransactionStatus;
import com.service.wallet.processor.repository.TransactionLogRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class TransactionLogStatusUpdaterService {

    private final TransactionLogRepository transactionLogRepository;

    @Transactional
    public void update(@NotNull @Valid TransactionLog transactionLog, @NotNull TransactionStatus newStatus) {
        log.debug("Updating the current status '{}' of transaction '{}' to '{}'", transactionLog.getCurrentStatus(), transactionLog.getId(), newStatus);

        transactionLog.setCurrentStatus(newStatus);
        transactionLogRepository.save(transactionLog);
    }
}
