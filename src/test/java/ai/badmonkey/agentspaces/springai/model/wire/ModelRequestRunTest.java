/*
 * Copyright 2026 Bad Monkey, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package ai.badmonkey.agentspaces.springai.model.wire;

import ai.badmonkey.agentspaces.common.codec.CborCodec;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@code ModelRequest.run} (srad/springai-callback-updates.md D11): the caller's run, so the serving peer's usage
 * counts a run's model calls together whichever replica made them. A request written before the field reads with the
 * run empty; a peer that does not know the field ignores it (spaces decode application entries leniently).
 */
class ModelRequestRunTest {

    private final CborCodec codec = CborCodec.defaultCodec();

    @Test
    void aRequestWrittenWithoutTheRunReadsWithItEmpty() throws IOException {
        String hex;
        try (InputStream in = getClass().getResourceAsStream("/model-request-without-run.hex")) {
            hex = new String(in.readAllBytes(), StandardCharsets.US_ASCII).trim();
        }
        ModelRequest read = codec.fromDocument(HexFormat.of().parseHex(hex), ModelRequest.class);
        assertThat(read.requestId()).isEqualTo("req-1");
        assertThat(read.requester()).isEqualTo("analyst");
        assertThat(read.run()).isEmpty();
    }

    @Test
    void theRunRoundTrips() {
        ModelRequest request = new ModelRequest("r", "m", List.of(), null, List.of(), false, "peer", "desk:e-1");
        assertThat(codec.fromDocument(codec.toBytes(request), ModelRequest.class)).isEqualTo(request);
    }

    @Test
    void theOldConstructorAndAnAbsentRunGiveEmpty() {
        assertThat(new ModelRequest("r", "m", List.of(), null, List.of(), false, "peer").run()).isEmpty();
        assertThat(new ModelRequest("r", "m", List.of(), null, List.of(), false, "peer", null).run()).isEmpty();
    }
}
