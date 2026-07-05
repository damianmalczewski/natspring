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

import io.github.malczuuu.natspring.annotation.AckMode;
import io.github.malczuuu.natspring.core.BatchProcessingException;
import io.github.malczuuu.natspring.instrument.JetStreamListenerObserver;
import io.nats.client.Message;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;

final class JetStreamBatchInvocation implements Consumer<List<Message>> {

  private static final Logger log = LoggerFactory.getLogger(JetStreamBatchInvocation.class);

  private final JetStreamListenerEndpoint endpoint;
  private final JetStreamListenerObserver observer;
  private final boolean listParameter;

  JetStreamBatchInvocation(JetStreamListenerObserver observer, JetStreamListenerEndpoint endpoint) {
    this.observer = observer;
    this.endpoint = endpoint;
    this.listParameter =
        List.class.isAssignableFrom(endpoint.getMethod().getParameters()[0].getType());
  }

  @Override
  public void accept(List<Message> messages) {
    if (messages.isEmpty()) {
      return;
    }
    for (int i = 0; i < messages.size(); i++) {
      observer.onReceived(endpoint.getSubject(), endpoint.getStream());
    }
    long start = System.nanoTime();
    try {
      Object argument = listParameter ? messages : messages.toArray(new Message[0]);
      endpoint.getMethod().invoke(endpoint.getBean(), new Object[] {argument});
      if (endpoint.getAckMode() == AckMode.AUTO) {
        for (Message message : messages) {
          message.ack();
          observer.onAcked(endpoint.getSubject(), endpoint.getStream());
        }
      }
    } catch (InvocationTargetException | IllegalAccessException e) {
      Throwable cause = e instanceof InvocationTargetException ite ? ite.getCause() : e;
      log.error(
          "Failed to invoke batch handler for NATS JetStream listener={}.{}",
          AopUtils.getTargetClass(endpoint.getBean()).getSimpleName(),
          endpoint.getMethod().getName(),
          cause);
      if (endpoint.getAckMode() == AckMode.AUTO) {
        if (cause instanceof BatchProcessingException batchFailure) {
          ackBeforeAndNakFrom(messages, clampIndex(batchFailure.getFailedIndex(), messages.size()));
        } else {
          for (Message message : messages) {
            message.nak();
            observer.onNacked(endpoint.getSubject(), endpoint.getStream());
          }
        }
      }
    } finally {
      long elapsed = System.nanoTime() - start;
      for (int i = 0; i < messages.size(); i++) {
        observer.onProcessed(endpoint.getSubject(), endpoint.getStream(), elapsed);
      }
    }
  }

  private void ackBeforeAndNakFrom(List<Message> messages, int failedIndex) {
    for (int i = 0; i < messages.size(); i++) {
      Message message = messages.get(i);
      if (i < failedIndex) {
        message.ack();
        observer.onAcked(endpoint.getSubject(), endpoint.getStream());
      } else {
        message.nak();
        observer.onNacked(endpoint.getSubject(), endpoint.getStream());
      }
    }
  }

  private static int clampIndex(int failedIndex, int size) {
    if (failedIndex < 0) {
      return 0;
    }
    return Math.min(failedIndex, size);
  }

  @Override
  public String toString() {
    return "JetStreamBatchInvocation["
        + AopUtils.getTargetClass(endpoint.getBean()).getSimpleName()
        + "."
        + endpoint.getMethod().getName()
        + "]";
  }
}
