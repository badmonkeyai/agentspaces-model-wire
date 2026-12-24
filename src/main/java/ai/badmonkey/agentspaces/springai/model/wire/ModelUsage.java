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
 * Token usage of one model call, as a fleet usage entry.
 *
 * <p>0.8.0 adds the fields from {@code requestedModel} on (srad/agentspaces-springai-agent.md §10.5): a usage
 * record now says which model was asked for and which answered, how much of the input came from the provider's cache,
 * who asked when the call went through the fleet model service, which take or served run it belonged to, how long it
 * took, and the provider's id for it. A space decodes usage leniently, so a 0.7.0 peer ignores the new fields and a
 * 0.8.0 peer reads a 0.7.0 record with them empty or zero.
 *
 * @param model            the model that answered
 * @param provider         the provider, as the framework's observation names it
 * @param promptTokens     input tokens, cached ones included
 * @param completionTokens output tokens
 * @param totalTokens      all tokens
 * @param agent            the agent that made the call, or empty when unattributed
 * @param peer             the peer that made the call (for the fleet model service, the serving peer)
 * @param requestedModel   the model the call asked for, or empty when unknown; differs from {@code model} when a
 *                         gateway or the provider routed elsewhere
 * @param cacheReadTokens  input tokens read from the provider's prompt cache, 0 when none or unknown
 * @param cacheWriteTokens input tokens written to the provider's prompt cache, 0 when none or unknown
 * @param requester        for a call served by the fleet model service, the requester the {@code ModelRequest}
 *                         named; empty otherwise
 * @param run              the run the call belongs to, {@code <agent>:<id>}: a served Spring AI Agent's take
 *                         ({@code <agent>:<entry id>}), or a plan's root run, which a sub-agent's or a delegated worker's
 *                         calls share with their root, so a whole run's spend adds up; empty when unattributed
 * @param durationMillis   how long the call took, 0 when unknown
 * @param responseId       the provider's id for the response, or empty
 */
public record ModelUsage(String model, String provider, long promptTokens, long completionTokens,
                         long totalTokens, String agent, String peer, String requestedModel, long cacheReadTokens,
                         long cacheWriteTokens, String requester, String run, long durationMillis, String responseId) {

    /** Normalizes absent text to empty. */
    public ModelUsage {
        requestedModel = requestedModel == null ? "" : requestedModel;
        requester = requester == null ? "" : requester;
        run = run == null ? "" : run;
        responseId = responseId == null ? "" : responseId;
    }

    /** The 0.7.0 shape, the 0.8.0 fields empty or zero. */
    public ModelUsage(String model, String provider, long promptTokens, long completionTokens, long totalTokens,
                      String agent, String peer) {
        this(model, provider, promptTokens, completionTokens, totalTokens, agent, peer, "", 0, 0, "", "", 0, "");
    }
}
