<script setup lang="ts">
const props = defineProps<{
  score?: number | null;
}>();

function scoreClass(score?: number | null): string {
  if (score === null || score === undefined) {
    return "bg-surface-high text-secondary border-outline-variant";
  }

  if (score >= 80) {
    return "bg-primary/10 text-primary border-primary/20";
  }

  if (score >= 60) {
    return "bg-surface-highest text-on-surface border-outline-variant";
  }

  return "bg-error-container text-error border-error/20";
}
</script>

<template>
  <span
    class="inline-flex items-center rounded-full border px-3 py-1 font-mono text-xs font-bold"
    :class="scoreClass(props.score)"
  >
    <template v-if="score !== null && score !== undefined">
      {{ score }}%
    </template>
    <template v-else>
      —
    </template>
  </span>
</template>