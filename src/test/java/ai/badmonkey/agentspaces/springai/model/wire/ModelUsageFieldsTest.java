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

import java.util.HexFormat;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The 0.8.0 usage fields (srad/agentspaces-springai-agent.md §10.5): a deliberate change with regenerated vectors in
 * WireGoldenTest. A space decodes usage as a document, leniently, so the records written by 0.7.0 peers still read,
 * their new fields empty or zero, and a 0.7.0 peer ignores the fields it does not know.
 */
class ModelUsageFieldsTest {

    /** {@code ModelUsage} and {@code ModelUsageTotal} as the 0.7.0 release encoded them (its wire-golden.properties). */
    private static final String MODEL_USAGE_0_7_0 = "bf656d6f64656c6c6770742d342e312d6d696e696870726f7669646572666f70656e61696c70726f6d7074546f6b656e730c70636f6d706c6574696f6e546f6b656e7318226b746f74616c546f6b656e73182e656167656e7467616e616c797374647065657266706565722d62ff";
    private static final String MODEL_USAGE_TOTAL_0_7_0 = "bf656d6f64656c6c6770742d342e312d6d696e69647065657266706565722d626c70726f6d7074546f6b656e73187870636f6d706c6574696f6e546f6b656e731901546b746f74616c546f6b656e731901cc6b73696e63654d696c6c69731b0000018bcfe56800ff";

    private final CborCodec codec = CborCodec.defaultCodec();

    @Test
    void aUsageRecordWrittenBy070ReadsWithTheNewFieldsEmpty() {
        ModelUsage read = codec.fromDocument(HexFormat.of().parseHex(MODEL_USAGE_0_7_0), ModelUsage.class);
        assertThat(read).isEqualTo(new ModelUsage("gpt-4.1-mini", "openai", 12, 34, 46, "analyst", "peer-b"));
        assertThat(read.requestedModel()).isEmpty();
        assertThat(read.cacheReadTokens()).isZero();
        assertThat(read.run()).isEmpty();
        assertThat(read.durationMillis()).isZero();
    }

    @Test
    void aTotalWrittenBy070ReadsWithNoCacheCounts() {
        ModelUsageTotal read = codec.fromDocument(HexFormat.of().parseHex(MODEL_USAGE_TOTAL_0_7_0),
                ModelUsageTotal.class);
        assertThat(read).isEqualTo(new ModelUsageTotal("gpt-4.1-mini", "peer-b", 120, 340, 460, 1700000000000L));
        assertThat(read.cacheReadTokens()).isZero();
    }

    @Test
    void everyNewFieldRoundTrips() {
        ModelUsage usage = new ModelUsage("gemma4-26b", "openai", 100, 20, 120, "peer/desk", "peer-b", "qwen3.8-27b",
                64, 16, "peer-c/desk", "desk:entry-1", 1250, "resp_42");
        assertThat(codec.fromDocument(codec.toBytes(usage), ModelUsage.class)).isEqualTo(usage);
    }

    @Test
    void absentTextIsEmpty() {
        ModelUsage usage = new ModelUsage("m", "p", 1, 1, 2, "", "peer", null, 0, 0, null, null, 0, null);
        assertThat(usage.requestedModel()).isEmpty();
        assertThat(usage.requester()).isEmpty();
        assertThat(usage.run()).isEmpty();
        assertThat(usage.responseId()).isEmpty();
    }
}
