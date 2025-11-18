package com.service.wallet.processor.queue.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.service.wallet.processor.config.sqs.QueueProperty;
import com.service.wallet.processor.exception.QueueException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class SqsConsumer {

    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;

    public <T> Map<String, T> consume(@Valid @NotNull QueueProperty queueProperty, Class<T> targetType) throws QueueException {
        try {
            var receiveMessageRequest = ReceiveMessageRequest.builder()
                    .queueUrl(queueProperty.getUrl())
                    .maxNumberOfMessages(queueProperty.getMaxNumberOfMessages())
                    .visibilityTimeout(100) // TODO parametrizar
                    .build();

            List<Message> messages = sqsClient.receiveMessage(receiveMessageRequest).messages();
            if (CollectionUtils.isEmpty(messages)) {
                return Map.of();
            }

            Map<String, T> messagesByReceipt = new HashMap<>();
            for (var message : messages) {
                messagesByReceipt.put(message.receiptHandle(), objectMapper.readValue(message.body(), targetType));
            }

            return messagesByReceipt;
        } catch (Exception e) {
            throw new QueueException(e.getMessage(), e);
        }
    }

    public void deleteMessage(@Valid @NotNull QueueProperty queueProperty, @NotBlank String receipt) {
        sqsClient.deleteMessage(DeleteMessageRequest.builder()
                .queueUrl(queueProperty.getUrl())
                .receiptHandle(receipt)
                .build());
    }
}
