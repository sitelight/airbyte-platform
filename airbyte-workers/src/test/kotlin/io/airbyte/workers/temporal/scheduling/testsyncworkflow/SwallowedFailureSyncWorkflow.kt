/*
 * Copyright (c) 2020-2026 Airbyte, Inc., all rights reserved.
 */

package io.airbyte.workers.temporal.scheduling.testsyncworkflow

import io.airbyte.commons.temporal.scheduling.SyncWorkflowV2
import io.airbyte.commons.temporal.scheduling.SyncWorkflowV2Input
import io.airbyte.config.FailureReason
import io.airbyte.config.StandardSyncOutput
import io.airbyte.config.StandardSyncSummary

/**
 * Returns an output that carries failure reasons but whose summary status was never set to FAILED
 * (status defaults to null). This models a sync that failed before a terminal replication status
 * could be written - e.g. a workload that never launched its replication pod. Such an output must
 * still be reported as a failure and not silently treated as a success (see apache/airbyte#72448).
 */
class SwallowedFailureSyncWorkflow : SyncWorkflowV2 {
  override fun run(input: SyncWorkflowV2Input): StandardSyncOutput =
    StandardSyncOutput()
      .withFailures(
        listOf(
          FailureReason()
            .withFailureOrigin(FailureReason.FailureOrigin.AIRBYTE_PLATFORM)
            .withExternalMessage("Workload failed to launch")
            .withTimestamp(System.currentTimeMillis()),
        ),
      ).withStandardSyncSummary(StandardSyncSummary()) // status left null
}
