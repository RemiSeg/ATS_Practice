<script setup lang="ts">
import { computed } from "vue";

const props = defineProps<{
  score?: number | null;
  recommendation?: string | null;
}>();

const radius = 54;
const circumference = 2 * Math.PI * radius;

const displayScore = computed(() => {
  if (props.score === null || props.score === undefined) return 0;
  return Math.max(0, Math.min(100, props.score));
});

const dashOffset = computed(() => circumference - (displayScore.value / 100) * circumference);

const scoreLabel = computed(() => {
  if (props.score === null || props.score === undefined) return "Awaiting Score";
  if (props.score >= 85) return "Strong Alignment";
  if (props.score >= 70) return "Good Alignment";
  if (props.score >= 50) return "Partial Alignment";
  return "Low Alignment";
});
</script>

<template>
  <section class="relative overflow-hidden rounded-2xl border border-primary/20 bg-white p-7 text-center shadow-sm">
    <div class="absolute -right-12 -top-12 h-40 w-40 rounded-full bg-primary/10 blur-3xl" />

    <div class="relative mx-auto mb-5 flex h-40 w-40 items-center justify-center">
      <svg class="h-40 w-40 -rotate-90" viewBox="0 0 128 128">
        <circle
          cx="64"
          cy="64"
          :r="radius"
          fill="transparent"
          stroke="currentColor"
          stroke-width="10"
          class="text-surface-high"
        />
        <circle
          cx="64"
          cy="64"
          :r="radius"
          fill="transparent"
          stroke="currentColor"
          stroke-width="10"
          stroke-linecap="round"
          class="text-primary"
          :stroke-dasharray="circumference"
          :stroke-dashoffset="dashOffset"
        />
      </svg>

      <div class="absolute">
        <p class="font-mono text-5xl font-bold text-on-surface">
          {{ score ?? "—" }}
        </p>
        <p class="font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
          out of 100
        </p>
      </div>
    </div>

    <p class="font-mono text-xs font-semibold uppercase tracking-[0.2em] text-primary">
      AI Match Score
    </p>

    <h2 class="mt-2 text-2xl font-bold text-on-surface">
      {{ scoreLabel }}
    </h2>

    <p class="mt-4 rounded-full border border-primary/20 bg-primary/10 px-4 py-2 text-sm font-semibold text-primary">
      {{ recommendation || "Awaiting AI recommendation" }}
    </p>

    <div class="mt-6 rounded-xl border border-outline-variant bg-surface-low p-4 text-left">
      <p class="font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
        Decision Boundary
      </p>
      <p class="mt-2 text-sm leading-6 text-on-surface-variant">
        This score is advisory. The reviewer’s final decision overrides the AI recommendation.
      </p>
    </div>
  </section>
</template>