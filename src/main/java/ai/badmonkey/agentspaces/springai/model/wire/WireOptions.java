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

/**
 * The portable chat options of a request, and the provider-specific extras the portable ones do not name.
 *
 * @param extra provider-specific options, applied by the serving peer to its provider for the keys it accepts
 *              (srad/agentspaces-springai-agent.md §3.11, SAA-P-01): Qwen3's {@code chat_template_kwargs}, a vLLM
 *              sampling switch. Values are strings; a non-string value is JSON-encoded by the writer. Empty when none
 *              (0.8.0)
 */
public record WireOptions(String model, Double temperature, Integer maxTokens, Double topP, Integer topK,
                          Double frequencyPenalty, Double presencePenalty, java.util.List<String> stopSequences,
                          java.util.Map<String, String> extra) {

    /** Normalizes absent extras. */
    public WireOptions {
        extra = extra == null ? java.util.Map.of() : java.util.Map.copyOf(extra);
    }

    /** The portable options alone: the 0.7.0 shape. */
    public WireOptions(String model, Double temperature, Integer maxTokens, Double topP, Integer topK,
                       Double frequencyPenalty, Double presencePenalty, java.util.List<String> stopSequences) {
        this(model, temperature, maxTokens, topP, topK, frequencyPenalty, presencePenalty, stopSequences,
                java.util.Map.of());
    }
}
