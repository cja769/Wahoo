package com.jay.wahoo;

import com.jay.wahoo.ai.Policy;
import com.jay.wahoo.config.PolicyConfig.BotPolicies;
import com.jay.wahoo.service.GameService;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.IntUnaryOperator;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ForcedMoveLoopTest {
    record Event(Game.GameState state, long nanos) {}

    @Test
    void humanAndBotForcedMovesUseIdenticalRollMoveRollDelays() throws InterruptedException {
        for (boolean human : new boolean[]{true, false}) {
            SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
            GameService service = new GameService(template, new BotPolicies(Policy.HEURISTIC, Optional.empty()));
            ReflectionTestUtils.setField(service, "rollDelayMs", 100);
            Game game = service.createGame(false);
            if (human) service.joinGame(game, "Human", "p0");
            service.joinGame(game, "Next human", "p1");
            ReflectionTestUtils.setField(game, "dice", (IntUnaryOperator) seat -> seat == 0 ? 2 : 1);
            Marble marble = game.players[0].marbles().get(0);
            game.board().relocate(marble, 3);

            CountDownLatch latch = new CountDownLatch(3);
            List<Event> events = new CopyOnWriteArrayList<>();
            doAnswer(invocation -> {
                events.add(new Event(invocation.getArgument(1), System.nanoTime()));
                latch.countDown();
                return null;
            }).when(template).convertAndSend(eq("/topic/game/" + game.identifier), any(Object.class));

            service.startGameLoop(game);
            assertTrue(latch.await(5, TimeUnit.SECONDS), "The loop should not wait for a human click");
            assertEquals(3, events.size());
            assertTrue(events.get(0).state.diceRollUpdated);
            assertFalse(events.get(0).state.awaitingHumanMove);
            assertFalse(events.get(0).state.states.get(0).playerAreaPositions.get(0).isMovable);
            assertFalse(events.get(1).state.diceRollUpdated);
            assertEquals("p0", events.get(1).state.currentPlayerId);
            assertEquals(5, marble.position());
            assertTrue(events.get(2).state.diceRollUpdated);
            assertEquals("p1", events.get(2).state.currentPlayerId);
            assertTrue(events.get(2).state.awaitingHumanMove);
            for (int i = 1; i < 3; i++) {
                assertTrue(events.get(i).nanos - events.get(i - 1).nanos >= TimeUnit.MILLISECONDS.toNanos(90),
                    "Both move and subsequent roll must honor the configured bot delay");
            }
        }
    }
}
