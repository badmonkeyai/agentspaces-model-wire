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

import java.util.List;
import java.util.Map;

/**
 * One ordered part of a message (srad/agentspaces-springai-agent.md SAA-M-10, after spring-ai-2.md §10.1): what the
 * flat view of {@link WireMessage} cannot carry, chiefly a model's reasoning with the provider payload that must be
 * replayed to it, and any part's attributes and payload. A message carries its parts only when its flat view would lose
 * something; otherwise {@code parts} is empty and the flat fields are the message.
 *
 * @param kind       {@code text}, {@code reasoning}, {@code tool-call}, {@code tool-result}, {@code media}, or
 *                   {@code unknown}
 * @param text       the text of a text or reasoning part; the raw JSON of an unknown part
 * @param summary    a reasoning part's summary, or empty
 * @param toolCall   a tool-call part's call, or null
 * @param toolResult a tool-result part's result, or null
 * @param media      a media part's media, or null
 * @param payload    the provider's opaque data for this part, or null
 * @param attributes the part's attributes, a provider name among them
 * @param origin     an unknown part's provider, or empty
 * @param originKind an unknown part's kind as its provider names it, or empty
 */
public record WirePart(String kind, String text, String summary, WireToolCall toolCall, WireToolResponse toolResult,
                       WireMedia media, WirePayload payload, Map<String, String> attributes, String origin,
                       String originKind) {

    public static final String TEXT = "text";
    public static final String REASONING = "reasoning";
    public static final String TOOL_CALL = "tool-call";
    public static final String TOOL_RESULT = "tool-result";
    public static final String MEDIA = "media";
    public static final String UNKNOWN = "unknown";

    /** The kinds a reader knows. */
    public static final List<String> KINDS = List.of(TEXT, REASONING, TOOL_CALL, TOOL_RESULT, MEDIA, UNKNOWN);

    /** Normalizes absent text and maps. */
    public WirePart {
        kind = kind == null ? UNKNOWN : kind;
        text = text == null ? "" : text;
        summary = summary == null ? "" : summary;
        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
        origin = origin == null ? "" : origin;
        originKind = originKind == null ? "" : originKind;
    }
}
