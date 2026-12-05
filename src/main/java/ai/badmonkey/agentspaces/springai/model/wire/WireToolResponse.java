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

/**
 * A tool's result, returned to the model.
 *
 * @param id           the tool call's id
 * @param name         the tool's name
 * @param responseData the result as text
 * @param isError      whether the tool failed (0.8.0)
 * @param content      the result's parts when it is more than text, media for example (0.8.0); empty otherwise
 */
public record WireToolResponse(String id, String name, String responseData, boolean isError, List<WirePart> content) {

    /** Normalizes absent content. */
    public WireToolResponse {
        content = content == null ? List.of() : List.copyOf(content);
    }

    /** A text result: the 0.7.0 shape. */
    public WireToolResponse(String id, String name, String responseData) {
        this(id, name, responseData, false, List.of());
    }
}
