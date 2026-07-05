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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import io.github.malczuuu.natspring.annotation.AckMode;
import io.github.malczuuu.natspring.annotation.ConsumerType;
import io.github.malczuuu.natspring.annotation.DeliverPolicyType;
import io.github.malczuuu.natspring.annotation.ListenerMode;
import io.github.malczuuu.natspring.core.BatchProcessingException;
import io.github.malczuuu.natspring.instrument.JetStreamListenerObserver;
import io.nats.client.Message;
import java.lang.reflect.Method;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class JetStreamBatchInvocationTests {

  private Message first;
  private Message second;
  private Message third;
  private Listener listener;

  @BeforeEach
  void beforeEach() {
    first = Mockito.mock(Message.class);
    second = Mockito.mock(Message.class);
    third = Mockito.mock(Message.class);
    listener = new Listener();
  }

  @Test
  void givenAutoAckMode_whenHandlerSucceeds_thenAcksEveryMessageAndPassesList() {
    invocation("batchList", AckMode.AUTO, List.class).accept(List.of(first, second));

    assertThat(listener.receivedList).containsExactly(first, second);
    verify(first).ack();
    verify(second).ack();
    verify(first, never()).nak();
    verify(second, never()).nak();
  }

  @Test
  void givenMessageArrayParam_whenHandlerSucceeds_thenPassesArray() {
    invocation("batchArray", AckMode.AUTO, Message[].class).accept(List.of(first, second));

    assertThat(listener.receivedArray).containsExactly(first, second);
    verify(first).ack();
    verify(second).ack();
  }

  @Test
  void givenAutoAckMode_whenHandlerThrows_thenNaksEveryMessage() {
    invocation("batchThrowing", AckMode.AUTO, List.class).accept(List.of(first, second));

    verify(first).nak();
    verify(second).nak();
    verify(first, never()).ack();
    verify(second, never()).ack();
  }

  @Test
  void givenManualAckMode_whenHandlerSucceeds_thenNoAckNorNak() {
    invocation("batchList", AckMode.MANUAL, List.class).accept(List.of(first, second));

    verify(first, never()).ack();
    verify(second, never()).ack();
    verify(first, never()).nak();
    verify(second, never()).nak();
  }

  @Test
  void givenEmptyBatch_whenAccepted_thenHandlerNotInvoked() {
    invocation("batchList", AckMode.AUTO, List.class).accept(List.of());

    assertThat(listener.called).isFalse();
  }

  @Test
  void givenBatchProcessingException_whenThrownAtMiddleIndex_thenAcksBeforeAndNaksFrom() {
    listener.failAtIndex = 1;

    invocation("batchPartialFail", AckMode.AUTO, List.class).accept(List.of(first, second, third));

    verify(first).ack();
    verify(first, never()).nak();
    verify(second).nak();
    verify(second, never()).ack();
    verify(third).nak();
    verify(third, never()).ack();
  }

  @Test
  void givenBatchProcessingException_whenFailedIndexZero_thenNaksEveryMessage() {
    listener.failAtIndex = 0;

    invocation("batchPartialFail", AckMode.AUTO, List.class).accept(List.of(first, second));

    verify(first).nak();
    verify(second).nak();
    verify(first, never()).ack();
    verify(second, never()).ack();
  }

  @Test
  void givenBatchProcessingException_whenFailedIndexBeyondSize_thenAcksEveryMessage() {
    listener.failAtIndex = 99;

    invocation("batchPartialFail", AckMode.AUTO, List.class).accept(List.of(first, second));

    verify(first).ack();
    verify(second).ack();
    verify(first, never()).nak();
    verify(second, never()).nak();
  }

  @Test
  void givenManualAckMode_whenBatchProcessingExceptionThrown_thenNoAckNorNak() {
    listener.failAtIndex = 1;

    invocation("batchPartialFail", AckMode.MANUAL, List.class).accept(List.of(first, second));

    verify(first, never()).ack();
    verify(second, never()).ack();
    verify(first, never()).nak();
    verify(second, never()).nak();
  }

  @Test
  void givenInvocation_whenToStringCalled_thenReturnsClassNameWithBeanAndMethod() {
    assertThat(invocation("batchList", AckMode.AUTO, List.class).toString())
        .isEqualTo("JetStreamBatchInvocation[Listener.batchList]");
  }

  private JetStreamBatchInvocation invocation(
      String methodName, AckMode ackMode, Class<?> paramType) {
    try {
      Method method = Listener.class.getDeclaredMethod(methodName, paramType);
      method.setAccessible(true);
      JetStreamListenerEndpoint endpoint =
          JetStreamListenerEndpoint.builder()
              .withBean(listener)
              .withMethod(method)
              .withSubject("test-subject")
              .withStream("")
              .withDurable("")
              .withQueue("")
              .withConsumerType(ConsumerType.PULL)
              .withMode(ListenerMode.BATCH)
              .withAckMode(ackMode)
              .withDeliverPolicy(DeliverPolicyType.NEW)
              .build();
      return new JetStreamBatchInvocation(JetStreamListenerObserver.noop(), endpoint);
    } catch (NoSuchMethodException e) {
      throw new RuntimeException(e);
    }
  }

  @SuppressWarnings("unused")
  static class Listener {

    boolean called = false;
    int failAtIndex = -1;
    @Nullable List<Message> receivedList;
    Message @Nullable [] receivedArray;

    void batchList(List<Message> messages) {
      called = true;
      receivedList = messages;
    }

    void batchArray(Message[] messages) {
      called = true;
      receivedArray = messages;
    }

    void batchThrowing(List<Message> messages) {
      called = true;
      throw new RuntimeException("boom");
    }

    void batchPartialFail(List<Message> messages) {
      called = true;
      throw new BatchProcessingException(failAtIndex, "partial batch failure");
    }
  }
}
