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
 * One event of a session's append-only log (srad/agentspaces-springai-agent.md SAA-M-01, after spring-ai-2.md
 * §11.2): a message, a compaction boundary, or an application's own event type.
 *
 * @param eventId     the event id, unique within its session
 * @param sessionId   the session
 * @param seq         the event's position in the log, from 1; reads order by it
 * @param version     the log's version after the append that wrote this event: one append, of one event or a batch,
 *                    moves the version by one (Spring AI's {@code getEventVersion})
 * @param timestamp   when the event happened
 * @param type        {@code MESSAGE}, {@code COMPACTION}, or an application's own type name
 * @param messageType {@code USER}, {@code ASSISTANT}, {@code SYSTEM}, {@code TOOL}, or empty for an event without
 *                    a message
 * @param text        the message's text, for templates and readers that want text alone; empty without a message
 * @param message     the message with its parts, or null
 * @param payload     the event's payload (a compaction boundary's ids, an application event's fields); every value
 *                    JSON-encoded
 * @param metadata    the event's metadata ({@code synthetic}, {@code compactionSource}, {@code compactionId}, the
 *                    application's own); every value JSON-encoded
 * @param synthetic   whether the event is a synthetic summary turn, as {@code metadata.synthetic} says
 */
public record SessionEventRecord(String eventId, String sessionId, long seq, long version, Instant timestamp,
                                 String type, String messageType, String text, WireMessage message,
                                 Map<String, String> payload, Map<String, String> metadata, boolean synthetic) {

    /** Normalizes absent text and maps. */
    public SessionEventRecord {
        messageType = messageType == null ? "" : messageType;
        text = text == null ? "" : text;
        payload = payload == null ? Map.of() : Map.copyOf(payload);
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }
}
