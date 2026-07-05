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

package io.github.malczuuu.natspring.core;

import java.io.Serial;

/**
 * Thrown from a {@code mode = BATCH} JetStream listener to signal that the batch failed partway
 * through. Messages positioned before {@link #getFailedIndex()} are treated as successfully
 * processed and acked; the failed message and all messages after it are nacked for redelivery.
 *
 * <p>Handlers that throw this must process messages in order (e.g. an ordered MongoDB bulk write),
 * so that every message before the failed index is durably applied before the exception is thrown.
 *
 * @since 0.5.0
 */
public class BatchProcessingException extends NatsMessagingException {

  @Serial private static final long serialVersionUID = 1L;

  private final int failedIndex;

  /**
   * Creates a new {@link BatchProcessingException}.
   *
   * @param failedIndex index of the first message in the batch that failed to process
   */
  public BatchProcessingException(int failedIndex) {
    super();
    this.failedIndex = failedIndex;
  }

  /**
   * Creates a new {@link BatchProcessingException}.
   *
   * @param failedIndex index of the first message in the batch that failed to process
   * @param message the detail message
   */
  public BatchProcessingException(int failedIndex, String message) {
    super(message);
    this.failedIndex = failedIndex;
  }

  /**
   * Creates a new {@link BatchProcessingException}.
   *
   * @param failedIndex index of the first message in the batch that failed to process
   * @param message the detail message
   * @param cause the underlying cause
   */
  public BatchProcessingException(int failedIndex, String message, Throwable cause) {
    super(message, cause);
    this.failedIndex = failedIndex;
  }

  /**
   * Returns the index of the first message in the batch that failed to process. Messages before
   * this index are acked; this message and every message after it are nacked.
   *
   * @return the failed message index
   */
  public int getFailedIndex() {
    return failedIndex;
  }
}
