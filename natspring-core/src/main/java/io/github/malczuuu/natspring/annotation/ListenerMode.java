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

package io.github.malczuuu.natspring.annotation;

import io.nats.client.Message;
import java.util.List;

/**
 * Delivery granularity for a JetStream listener method.
 *
 * @since 0.5.0
 */
public enum ListenerMode {

  /** Handler is invoked once per message with resolved arguments. */
  SINGLE,

  /**
   * Handler is invoked once per fetched batch. The method must declare a single {@link Message}
   * {@code []} or {@link List List&lt;Message&gt;} parameter and no other arguments. Only supported
   * for {@link ConsumerType#PULL} consumers.
   */
  BATCH
}
