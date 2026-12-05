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
 * A provider's opaque data for a message part, replayed to that provider verbatim: a reasoning signature, an
 * encrypted reasoning blob, a provider item id (Spring AI 2.1's {@code OpaquePayload}).
 *
 * @param provider the provider that issued it
 * @param kind     the provider's name for it
 * @param data     the data, never interpreted
 */
public record WirePayload(String provider, String kind, String data) {
}
