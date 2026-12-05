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
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * W2's message parts and the provider extras (srad/agentspaces-springai-agent.md SAA-M-10, SAA-P-01): ordinary fields
 * with regenerated vectors. Records a 0.7.0 peer wrote still decode, with no parts and no extras.
 */
class MessagePartsFieldsTest {

    private static final String MODEL_REQUEST_0_7_0 = "bf69726571756573744964657265712d31656d6f64656c6c6770742d342e312d6d696e69686d6573736167657383bf64726f6c656475736572647465787470506c616e20746865206f66667369746569746f6f6c43616c6c73806d746f6f6c526573706f6e73657380656d6564696181bf686d696d655479706569696d6167652f706e67646e616d65676d61702e706e676464617461430102036375726cf6ff686d65746164617461bf616b6176ffffbf64726f6c6569617373697374616e7464746578746069746f6f6c43616c6c7381bf6269646663616c6c2d3164747970656866756e6374696f6e646e616d656c666c6565745f70726963657269617267756d656e74736f7b226f726465724964223a2231227dff6d746f6f6c526573706f6e73657380656d6564696180686d65746164617461bfffffbf64726f6c6564746f6f6c64746578746069746f6f6c43616c6c73806d746f6f6c526573706f6e73657381bf6269646663616c6c2d31646e616d656c666c6565745f7072696365726c726573706f6e7365446174616e7b22746f74616c223a32382e357dff656d6564696180686d65746164617461bfffff676f7074696f6e73bf656d6f64656c6c6770742d342e312d6d696e696b74656d7065726174757265fb3fc999999999999a696d6178546f6b656e7319020064746f7050fb3feccccccccccccd64746f704b1828706672657175656e637950656e616c7479fb00000000000000006f70726573656e636550656e616c7479fb00000000000000006d73746f7053657175656e6365738163454e44ff65746f6f6c7381bf646e616d656c666c6565745f7072696365726b6465736372697074696f6e6f50726963657320616e206f726465726b696e707574536368656d61717b2274797065223a226f626a656374227dff6673747265616df56972657175657374657267616e616c797374ff";
    private static final String MODEL_RESPONSE_0_7_0 = "bf69726571756573744964657265712d31656d6f64656c6c6770742d342e312d6d696e696b67656e65726174696f6e7381bf666f7574707574bf64726f6c6569617373697374616e7464746578746069746f6f6c43616c6c7381bf6269646663616c6c2d3164747970656866756e6374696f6e646e616d656c666c6565745f70726963657269617267756d656e74736f7b226f726465724964223a2231227dff6d746f6f6c526573706f6e73657380656d6564696180686d65746164617461bfffff6c66696e697368526561736f6e6a544f4f4c5f43414c4c53ff657573616765bf6c70726f6d7074546f6b656e730c70636f6d706c6574696f6e546f6b656e7318226b746f74616c546f6b656e73182eff656572726f72f668736572766564427966706565722d6167617474656d707401ff";
    private static final String CONVERSATION_SNAPSHOT_0_7_0 = "bf6e636f6e766572736174696f6e496466636f6e762d316776657273696f6e02686d6573736167657381bf64726f6c656475736572647465787470506c616e20746865206f66667369746569746f6f6c43616c6c73806d746f6f6c526573706f6e73657380656d6564696181bf686d696d655479706569696d6167652f706e67646e616d65676d61702e706e676464617461430102036375726cf6ff686d65746164617461bf616b6176ffffff";

    private final CborCodec codec = CborCodec.defaultCodec();

    @Test
    void aRequestWrittenBy070ReadsWithNoPartsAndNoExtras() {
        ModelRequest read = codec.fromDocument(HexFormat.of().parseHex(MODEL_REQUEST_0_7_0), ModelRequest.class);
        assertThat(read.messages()).hasSize(3).allSatisfy(m -> assertThat(m.parts()).isEmpty());
        assertThat(read.messages().get(1).toolCalls()).singleElement()
                .satisfies(c -> assertThat(c.name()).isEqualTo("fleet_pricer"));
        assertThat(read.messages().get(2).toolResponses()).singleElement().satisfies(r -> {
            assertThat(r.isError()).isFalse();
            assertThat(r.content()).isEmpty();
        });
        assertThat(read.options().extra()).isEmpty();
        assertThat(read.options().temperature()).isEqualTo(0.2);
    }

    @Test
    void aResponseAndASnapshotWrittenBy070ReadToo() {
        assertThat(codec.fromDocument(HexFormat.of().parseHex(MODEL_RESPONSE_0_7_0), ModelResponse.class)
                .generations()).singleElement().satisfies(g -> assertThat(g.output().parts()).isEmpty());
        assertThat(codec.fromDocument(HexFormat.of().parseHex(CONVERSATION_SNAPSHOT_0_7_0), ConversationSnapshot.class)
                .messages()).singleElement().satisfies(m -> assertThat(m.text()).isEqualTo("Plan the offsite"));
    }

    @Test
    void reasoningWithItsPayloadAndAToolResultsErrorAndContentRoundTrip() {
        WirePart reasoning = new WirePart(WirePart.REASONING, "think", "summary", null, null, null,
                new WirePayload("anthropic", "signature", "sig"), Map.of("provider", "anthropic"), null, null);
        WirePart image = new WirePart(WirePart.MEDIA, null, null, null, null,
                new WireMedia("image/png", "chart.png", new byte[] {7, 8}, null), null, Map.of(), null, null);
        WireToolResponse failed = new WireToolResponse("call-2", "chart", "", true, List.of(image));
        WireMessage assistant = new WireMessage("assistant", "done", List.of(), List.of(), List.of(), Map.of(),
                List.of(reasoning, new WirePart(WirePart.UNKNOWN, "{\"x\":1}", null, null, null, null, null, Map.of(),
                        "acme", "citation")));
        WireMessage tool = new WireMessage("tool", null, List.of(), List.of(failed), List.of(), Map.of());
        ModelRequest request = new ModelRequest("r", "m", List.of(assistant, tool),
                new WireOptions("m", null, null, null, null, null, null, null, Map.of("seed", "7")), List.of(), false,
                "me");
        ModelRequest back = codec.fromDocument(codec.toBytes(request), ModelRequest.class);
        assertThat(back.messages().get(0).parts()).hasSize(2);
        assertThat(back.messages().get(0).parts().get(0).payload()).isEqualTo(reasoning.payload());
        assertThat(back.messages().get(0).parts().get(1).origin()).isEqualTo("acme");
        assertThat(back.messages().get(1).toolResponses().get(0).isError()).isTrue();
        assertThat(back.messages().get(1).toolResponses().get(0).content().get(0).media().data())
                .containsExactly(7, 8);
        assertThat(back.options().extra()).containsEntry("seed", "7");
    }
}
