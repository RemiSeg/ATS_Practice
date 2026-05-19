<script setup lang="ts">
defineProps<{
  title: string;
  items: string[];
  tone?: "matched" | "missing" | "neutral";
}>();

const toneClasses = {
  matched: "border-primary/20 bg-primary/10 text-primary",
  missing: "border-error/20 bg-error-container text-error",
  neutral: "border-outline-variant bg-surface-low text-on-surface-variant",
};
</script>

<template>
  <section>
    <h3 class="mb-3 font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
      {{ title }}
    </h3>

    <div v-if="items.length" class="flex flex-wrap gap-2">
      <span
        v-for="item in items"
        :key="item"
        class="rounded-full border px-3 py-1 font-mono text-xs font-semibold"
        :class="toneClasses[tone ?? 'neutral']"
      >
        {{ item }}
      </span>
    </div>

    <p v-else class="text-sm text-on-surface-variant">No items provided.</p>
  </section>
</template>