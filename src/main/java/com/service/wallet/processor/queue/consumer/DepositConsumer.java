package com.service.wallet.processor.queue.consumer;

import com.service.wallet.processor.config.sqs.DepositQueueProperty;
import com.service.wallet.processor.dto.messaging.TransactionCorrelationId;
import com.service.wallet.processor.exception.QueueException;
import com.service.wallet.processor.service.transactionlog.TransactionPrcessorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DepositConsumer {

    private final SqsConsumer sqsConsumer;
    private final DepositQueueProperty depositQueueProperty;
    private final TransactionPrcessorService transactionPrcessorService;

    // TODO add distribuited lock (redis?)
    @Scheduled(fixedDelay = 3000) // TODO move to application.yml
    public void listen() {
        try {
            Map<String, TransactionCorrelationId> transactionIds = sqsConsumer.consume(depositQueueProperty, TransactionCorrelationId.class);
            for (Map.Entry<String, TransactionCorrelationId> entry : transactionIds.entrySet()) {
                transactionPrcessorService.process(entry.getValue().correlationId());
                sqsConsumer.deleteMessage(depositQueueProperty, entry.getKey());
            }
        } catch (QueueException e) {
            // TODO send to DLQ to perform retries. If it doesn't work in the end,
            //  send a message to the API informing the failure
            log.error("{}", e.getMessage(), e);
        }
    }
}
