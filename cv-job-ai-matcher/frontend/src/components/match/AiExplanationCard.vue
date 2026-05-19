<script setup lang="ts">
defineProps<{
  explanation?: string | null;
  experienceMatch?: string | null;
  educationMatch?: string | null;
}>();
</script>

<template>
  <section class="rounded-2xl border border-outline-variant bg-white shadow-sm">
    <div class="border-b border-outline-variant bg-surface-low px-6 py-5">
      <p class="font-mono text-xs font-semibold uppercase tracking-[0.2em] text-primary">
        AI-Assisted Rationale
      </p>

      <h2 class="mt-2 text-xl font-bold text-on-surface">
        Structured Match Explanation
      </h2>
    </div>

    <div class="p-6">
      <p class="whitespace-pre-line text-sm leading-7 text-on-surface-variant">
        {{ explanation || "No AI explanation is available yet." }}
      </p>

      <div class="mt-6 grid gap-4 md:grid-cols-2">
        <div class="rounded-xl border border-outline-variant bg-surface-low p-4">
          <p class="font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
            Experience Match
          </p>
          <p class="mt-2 text-sm leading-6 text-on-surface-variant">
            {{ experienceMatch || "—" }}
          </p>
        </div>

        <div class="rounded-xl border border-outline-variant bg-surface-low p-4">
          <p class="font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
            Education Match
          </p>
          <p class="mt-2 text-sm leading-6 text-on-surface-variant">
            {{ educationMatch || "—" }}
          </p>
        </div>
      </div>
    </div>
  </section>
</template>