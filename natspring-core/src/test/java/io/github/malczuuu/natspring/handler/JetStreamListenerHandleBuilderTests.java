/*
 * Copyright 2026-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.malczuuu.natspring.handler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.malczuuu.natspring.annotation.AckMode;
import io.github.malczuuu.natspring.annotation.ConsumerType;
import io.github.malczuuu.natspring.annotation.DeliverPolicyType;
import io.github.malczuuu.natspring.annotation.ListenerMode;
import io.nats.client.Message;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.jupiter.api.Test;

class JetStreamListenerHandleBuilderTests {

  private static final Object BEAN = new Object();
  private static final Method METHOD;
  private static final Method BATCH_METHOD;

  @SuppressWarnings("unused")
  static void batchHandle(List<Message> messages) {}

  static {
    try {
      METHOD = Object.class.getDeclaredMethod("toString");
      BATCH_METHOD =
          JetStreamListenerHandleBuilderTests.class.getDeclaredMethod("batchHandle", List.class);
    } catch (NoSuchMethodException e) {
      throw new RuntimeException(e);
    }
  }

  private JetStreamListenerEndpoint.Builder fullBuilder() {
    return JetStreamListenerEndpoint.builder()
        .withBean(BEAN)
        .withMethod(METHOD)
        .withSubject("orders.>")
        .withStream("ORDERS")
        .withDurable("order-processor")
        .withQueue("")
        .withConsumerType(ConsumerType.PUSH)
        .withAckMode(AckMode.AUTO)
        .withDeliverPolicy(DeliverPolicyType.ALL);
  }

  @Test
  void givenAllFields_whenBuild_thenHandleCreatedWithCorrectValues() {
    JetStreamListenerEndpoint endpoint = fullBuilder().build();

    assertThat(endpoint.getBean()).isSameAs(BEAN);
    assertThat(endpoint.getMethod()).isSameAs(METHOD);
    assertThat(endpoint.getSubject()).isEqualTo("orders.>");
    assertThat(endpoint.getStream()).isEqualTo("ORDERS");
    assertThat(endpoint.getDurable()).isEqualTo("order-processor");
    assertThat(endpoint.getQueue()).isEqualTo("");
    assertThat(endpoint.getConsumerType()).isEqualTo(ConsumerType.PUSH);
    assertThat(endpoint.getAckMode()).isEqualTo(AckMode.AUTO);
    assertThat(endpoint.getDeliverPolicy()).isEqualTo(DeliverPolicyType.ALL);
  }

  @Test
  void givenMissingBean_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(() -> fullBuilder().withBean(null).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("bean is required");
  }

  @Test
  void givenMissingMethod_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(() -> fullBuilder().withMethod(null).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("method is required");
  }

  @Test
  void givenMissingSubject_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(() -> fullBuilder().withSubject(null).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("subject is required");
  }

  @Test
  void givenMissingStream_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(() -> fullBuilder().withStream(null).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("stream is required");
  }

  @Test
  void givenMissingDurable_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(() -> fullBuilder().withDurable(null).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("durable is required");
  }

  @Test
  void givenMissingQueue_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(() -> fullBuilder().withQueue(null).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("queue is required");
  }

  @Test
  void givenMissingConsumerType_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(() -> fullBuilder().withConsumerType(null).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("consumerType is required");
  }

  @Test
  void givenMissingAckMode_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(() -> fullBuilder().withAckMode(null).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("ackMode is required");
  }

  @Test
  void givenMissingDeliverPolicy_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(() -> fullBuilder().withDeliverPolicy(null).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("deliverPolicy is required");
  }

  @Test
  void givenPullConsumerWithQueue_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(
            () -> fullBuilder().withConsumerType(ConsumerType.PULL).withQueue("some-queue").build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("queue group is not supported for pull consumers");
  }

  @Test
  void givenDlqWithoutDeadLetterDeliveries_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(() -> fullBuilder().withDeadLetterSubject("dlq.subject").build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("deadLetterDeliveries must be positive when deadLetterSubject is set");
  }

  @Test
  void givenDeadLetterDeliveriesWithoutDlq_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(() -> fullBuilder().withDeadLetterDeliveries(3).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("deadLetterSubject is required when deadLetterDeliveries is set");
  }

  @Test
  void givenDlqWithManualAckMode_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(
            () ->
                fullBuilder()
                    .withDeadLetterSubject("dlq.subject")
                    .withDeadLetterDeliveries(3)
                    .withAckMode(AckMode.MANUAL)
                    .build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("deadLetterSubject is not supported with MANUAL ack mode");
  }

  private JetStreamListenerEndpoint.Builder batchBuilder() {
    return fullBuilder()
        .withMethod(BATCH_METHOD)
        .withConsumerType(ConsumerType.PULL)
        .withMode(ListenerMode.BATCH);
  }

  @Test
  void givenBatchModeWithValidMethod_whenBuild_thenModeIsBatch() {
    JetStreamListenerEndpoint endpoint = batchBuilder().build();

    assertThat(endpoint.getMode()).isEqualTo(ListenerMode.BATCH);
  }

  @Test
  void givenBatchModeWithPushConsumer_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(() -> batchBuilder().withConsumerType(ConsumerType.PUSH).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("BATCH mode is only supported for PULL consumers");
  }

  @Test
  void givenBatchModeWithDeadLetter_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(
            () ->
                batchBuilder()
                    .withDeadLetterSubject("dlq.subject")
                    .withDeadLetterDeliveries(3)
                    .build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("deadLetterSubject is not supported in BATCH mode");
  }

  @Test
  void givenBatchModeWithInvalidMethod_whenBuild_thenThrowsIllegalArgumentException() {
    assertThatThrownBy(() -> batchBuilder().withMethod(METHOD).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining(
            "BATCH mode listener must declare exactly one Message[] or List<Message> parameter");
  }
}
