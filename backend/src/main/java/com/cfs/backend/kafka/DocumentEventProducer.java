package com.cfs.backend.kafka;


import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import com.cfs.backend.dto.DocumentEditEvent;
import lombok.RequiredArgsConstructor;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DocumentEventProducer {

	private static final long SEND_TIMEOUT_SECONDS = 5;

	private final KafkaTemplate<String, DocumentEditEvent> kafkaTemplate;

	/**
	 * Publishes the event keyed by document ID (one partition per document keeps
	 * per-document order) and waits for the broker's acknowledgement, so a lost
	 * event surfaces as an error instead of a silent gap in the event log.
	 */
	public void publish(DocumentEditEvent documentEditEvent) {
		try {
			kafkaTemplate.send("document-events", documentEditEvent.getDocumentId(), documentEditEvent)
					.get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Interrupted while publishing event for document "
					+ documentEditEvent.getDocumentId(), e);
		} catch (ExecutionException | TimeoutException e) {
			throw new IllegalStateException("Kafka did not acknowledge event for document "
					+ documentEditEvent.getDocumentId() + " version " + documentEditEvent.getVersion(), e);
		}
	}

}
