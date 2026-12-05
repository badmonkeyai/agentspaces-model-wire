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

import java.time.Instant;
import java.util.Map;

/**
 * A conversation session in a space (srad/agentspaces-springai-agent.md SAA-M-01, after spring-ai-2.md §11.2): the
 * header of an append-only event log that Spring AI's {@code SessionRepository} and LangChain4j's chat memory store
 * both read. Its events are {@link SessionEventRecord}s with the same {@code sessionId}; writers serialize on the
 * session's {@link SessionLock}.
 *
 * @param sessionId the session id
 * @param createdAt when the session was created; a later save keeps it
 * @param expiresAt when the session expires, or null for a session that never does (its entries still carry the
 *                  writer's retention lease, as every entry is leased)
 * @param metadata  the session's metadata; every value JSON-encoded, so {@code "web"} is {@code "\"web\""} and
 *                  {@code 230} is {@code "230"}
 */
public record SessionRecord(String sessionId, Instant createdAt, Instant expiresAt, Map<String, String> metadata) {

    /** Normalizes absent metadata. */
    public SessionRecord {
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }
}
