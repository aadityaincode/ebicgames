package ca.ucalgary.seng300.platform;

import ca.ucalgary.seng300.core.EventBus;
import ca.ucalgary.seng300.domain.GameStateUpdate;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EventBusTest {

	@Test
	void publish_deliversToStatusAndWildcardSubscribers() {
		EventBus bus = new EventBus();
		AtomicInteger statusHits = new AtomicInteger(0);
		AtomicInteger wildcardHits = new AtomicInteger(0);

		bus.subscribe("MOVE_APPLIED", ignored -> statusHits.incrementAndGet());
		bus.subscribe(ignored -> wildcardHits.incrementAndGet());

		GameStateUpdate event = new GameStateUpdate(
				"payload",
				"room-1",
				"MOVE_APPLIED",
				"101",
				List.of("101", "102")
		);
		bus.publish(event);

		assertEquals(1, statusHits.get());
		assertEquals(1, wildcardHits.get());
	}

	@Test
	void subscriptionHandle_canUnsubscribe() throws Exception {
		EventBus bus = new EventBus();
		AtomicInteger hitCount = new AtomicInteger(0);

		AutoCloseable handle = bus.subscribe("GAME_OVER", ignored -> hitCount.incrementAndGet());
		handle.close();

		GameStateUpdate event = new GameStateUpdate(
				"payload",
				"room-1",
				"GAME_OVER",
				"101",
				List.of("101", "102")
		);
		bus.publish(event);

		assertEquals(0, hitCount.get());
		assertEquals(0, bus.getCallbackSubscriberCount());
	}

	@Test
	void legacyNamedSubscribe_tracksNames() {
		EventBus bus = new EventBus();

		bus.subscribe("network-relay");
		bus.subscribe("analytics-observer");

		assertEquals(2, bus.getNamedSubscriberCount());
	}
}
