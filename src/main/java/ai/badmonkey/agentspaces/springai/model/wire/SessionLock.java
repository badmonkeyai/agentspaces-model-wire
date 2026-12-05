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
 * The token a writer of a session's log holds while it appends, and the log's head (srad/agentspaces-springai-agent.md
 * SAA-M-02): one per session, taken before an append and written back after with the new head, so appends to one
 * session are serialized across the fleet and across runtimes. A writer that dies holding it loses it when its take
 * lease lapses, and the head it held is still right, because the head moves only when the events are written.
 *
 * @param sessionId the session
 * @param seq       the {@code seq} of the log's newest event; 0 for an empty log
 * @param version   the log's version: how many appends have changed it
 */
public record SessionLock(String sessionId, long seq, long version) {
}
