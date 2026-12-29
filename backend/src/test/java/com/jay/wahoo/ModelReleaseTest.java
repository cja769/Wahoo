package com.jay.wahoo;

import com.jay.wahoo.ai.DensePolicy;
import com.jay.wahoo.ai.ModelRelease;
import com.jay.wahoo.config.PolicyConfig.BotPolicies;
import com.jay.wahoo.service.GameService;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class ModelReleaseTest {
    @Test
    void actualCheckedInActorsHaveCorrectReleaseMetadata() throws Exception {
        DensePolicy current = DensePolicy.load(Path.of("../models/best.wah"));
        DensePolicy preview = DensePolicy.load(Path.of("../models/preview.wah"));
        GameService service = new GameService(mock(SimpMessagingTemplate.class), new BotPolicies(current, Optional.of(preview)));
        Map<String, Object> info = service.botInfo();
        assertEquals(current.sha256(), info.get("ppoDefaultSha256"));
        assertEquals(preview.sha256(), info.get("ppoPreviewSha256"));
        assertEquals(ModelRelease.find(current.sha256()).orElseThrow(), info.get("ppoDefaultRelease"));
        assertEquals(new ModelRelease("v10", "2026-12-29"), ModelRelease.find("fe30dd5e7c2dfd8d51e1c428ae172def4d9ca5e6957e1bea9875542f5a8fb1a0").orElseThrow());
        assertEquals(ModelRelease.find(preview.sha256()).orElseThrow(), info.get("ppoPreviewRelease"));
        assertEquals(new ModelRelease("v6", "2026-12-05"), ModelRelease.find("f0b532ff01fd31be6991567d6f83f6c5c9561d71d16e1e57da151243b476dce7").orElseThrow());
        assertTrue(ModelRelease.find("unknown").isEmpty());
    }
}
