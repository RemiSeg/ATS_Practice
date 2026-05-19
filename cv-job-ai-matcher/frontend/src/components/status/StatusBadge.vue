<script setup lang="ts">
import type { MatchStatus } from "../../types/api";

const props = defineProps<{
  status: MatchStatus;
}>();

const statusConfig: Record<MatchStatus, { label: string; classes: string }> = {
  PENDING: {
    label: "Pending",
    classes: "bg-surface-high text-secondary border-outline-variant",
  },
  PROCESSING: {
    label: "Processing",
    classes: "bg-primary/10 text-primary border-primary/20",
  },
  COMPLETED: {
    label: "Completed",
    classes: "bg-green-50 text-green-700 border-green-200",
  },
  FAILED: {
    label: "Failed",
    classes: "bg-error-container text-error border-error/20",
  },
  REVIEWED: {
    label: "Reviewed",
    classes: "bg-surface-highest text-on-surface border-outline-variant",
  },
  APPROVED: {
    label: "Approved",
    classes: "bg-green-50 text-green-700 border-green-200",
  },
  REJECTED: {
    label: "Rejected",
    classes: "bg-error-container text-error border-error/20",
  },
};

const config = statusConfig[props.status];
</script>

<template>
  <span
    class="inline-flex items-center rounded-full border px-3 py-1 font-mono text-xs font-semibold uppercase tracking-wider"
    :class="config.classes"
  >
    {{ config.label }}
  </span>
</template>